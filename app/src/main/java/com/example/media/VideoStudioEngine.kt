package com.example.media

import android.content.Context
import android.media.MediaMetadataRetriever
import android.net.Uri
import android.os.Handler
import android.os.Looper
import androidx.annotation.OptIn
import androidx.media3.common.Effect
import androidx.media3.common.MediaItem
import androidx.media3.common.MimeTypes
import androidx.media3.common.util.UnstableApi
import androidx.media3.effect.Presentation
import androidx.media3.transformer.Composition
import androidx.media3.transformer.EditedMediaItem
import androidx.media3.transformer.Effects
import androidx.media3.transformer.ExportException
import androidx.media3.transformer.ExportResult
import androidx.media3.transformer.ProgressHolder
import androidx.media3.transformer.Transformer
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.io.File

sealed interface VideoExportState {
    data object Idle : VideoExportState
    data class Processing(val percent: Int, val label: String) : VideoExportState
    data class Completed(
        val outputPath: String,
        val subtitlePath: String?,
        val fileSizeKb: Long
    ) : VideoExportState

    data class Failed(val message: String) : VideoExportState
}

@OptIn(UnstableApi::class)
class VideoStudioEngine(private val context: Context) {
    private val mainHandler = Handler(Looper.getMainLooper())
    private var activeTransformer: Transformer? = null
    private var progressRunnable: Runnable? = null

    private val _exportState = MutableStateFlow<VideoExportState>(VideoExportState.Idle)
    val exportState: StateFlow<VideoExportState> = _exportState.asStateFlow()

    fun probeDurationMs(uri: Uri): Long {
        val retriever = MediaMetadataRetriever()
        return try {
            retriever.setDataSource(context, uri)
            retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_DURATION)
                ?.toLongOrNull() ?: 0L
        } catch (_: Exception) {
            0L
        } finally {
            try {
                retriever.release()
            } catch (_: Exception) {
            }
        }
    }

    fun exportEditedVideo(
        sourceUri: Uri,
        trimStartMs: Long,
        trimEndMs: Long,
        verticalShort9x16: Boolean,
        removeAudio: Boolean,
        subtitleLines: List<String>,
        outputPrefix: String
    ) {
        cancelExport()

        val mediaDir = File(context.filesDir, "media").apply { mkdirs() }
        val stamp = System.currentTimeMillis()
        val outFile = File(mediaDir, "${outputPrefix}_$stamp.mp4")

        val subtitleFile: File? = if (subtitleLines.isNotEmpty()) {
            File(mediaDir, "${outputPrefix}_$stamp.srt").apply {
                writeText(buildSrtContent(subtitleLines))
            }
        } else {
            null
        }

        val mediaItemBuilder = MediaItem.Builder().setUri(sourceUri)
        if (trimEndMs > trimStartMs && trimEndMs > 0L) {
            mediaItemBuilder.setClippingConfiguration(
                MediaItem.ClippingConfiguration.Builder()
                    .setStartPositionMs(trimStartMs.coerceAtLeast(0L))
                    .setEndPositionMs(trimEndMs)
                    .build()
            )
        }

        val videoEffects = mutableListOf<Effect>()
        if (verticalShort9x16) {
            videoEffects.add(
                Presentation.createForWidthAndHeight(
                    720,
                    1280,
                    Presentation.LAYOUT_SCALE_TO_FIT_WITH_CROP
                )
            )
        } else {
            videoEffects.add(Presentation.createForHeight(720))
        }

        val editedItem = EditedMediaItem.Builder(mediaItemBuilder.build())
            .setRemoveAudio(removeAudio)
            .setEffects(Effects(emptyList(), videoEffects))
            .build()

        _exportState.value = VideoExportState.Processing(
            percent = 2,
            label = if (verticalShort9x16) "Riya converting to 9:16 Reel..." else "Meera exporting edited MP4..."
        )

        mainHandler.post {
            val transformer = Transformer.Builder(context)
                .setVideoMimeType(MimeTypes.VIDEO_H264)
                .addListener(object : Transformer.Listener {
                    override fun onCompleted(composition: Composition, exportResult: ExportResult) {
                        stopProgressPolling()
                        activeTransformer = null
                        val sizeKb = (outFile.length() / 1024L).coerceAtLeast(1L)
                        _exportState.value = VideoExportState.Completed(
                            outputPath = outFile.absolutePath,
                            subtitlePath = subtitleFile?.absolutePath,
                            fileSizeKb = sizeKb
                        )
                    }

                    override fun onError(
                        composition: Composition,
                        exportResult: ExportResult,
                        exportException: ExportException
                    ) {
                        stopProgressPolling()
                        activeTransformer = null
                        _exportState.value = VideoExportState.Failed(
                            exportException.localizedMessage ?: "Media3 Transformer export failed."
                        )
                    }
                })
                .build()

            activeTransformer = transformer
            transformer.start(editedItem, outFile.absolutePath)
            startProgressPolling(transformer, verticalShort9x16)
        }
    }

    private fun startProgressPolling(transformer: Transformer, vertical: Boolean) {
        val holder = ProgressHolder()
        val runnable = object : Runnable {
            override fun run() {
                val state = transformer.getProgress(holder)
                if (state == Transformer.PROGRESS_STATE_AVAILABLE) {
                    _exportState.value = VideoExportState.Processing(
                        percent = holder.progress.coerceIn(1, 99),
                        label = if (vertical) "Rendering 9:16 Shorts/Reel (${holder.progress}%)..."
                        else "Meera rendering MP4 (${holder.progress}%)..."
                    )
                }
                if (state != Transformer.PROGRESS_STATE_NOT_STARTED) {
                    mainHandler.postDelayed(this, 400L)
                }
            }
        }
        progressRunnable = runnable
        mainHandler.postDelayed(runnable, 400L)
    }

    private fun stopProgressPolling() {
        progressRunnable?.let { mainHandler.removeCallbacks(it) }
        progressRunnable = null
    }

    fun cancelExport() {
        stopProgressPolling()
        mainHandler.post {
            try {
                activeTransformer?.cancel()
            } catch (_: Exception) {
            }
            activeTransformer = null
        }
    }

    fun resetState() {
        _exportState.value = VideoExportState.Idle
    }

    private fun buildSrtContent(lines: List<String>): String = buildString {
        lines.forEachIndexed { idx, line ->
            val startSec = idx * 3
            val endSec = startSec + 3
            appendLine(idx + 1)
            appendLine("${formatSrtTime(startSec)} --> ${formatSrtTime(endSec)}")
            appendLine(line.trim())
            appendLine()
        }
    }

    private fun formatSrtTime(totalSec: Int): String {
        val hrs = totalSec / 3600
        val mins = (totalSec % 3600) / 60
        val secs = totalSec % 60
        return String.format("%02d:%02d:%02d,000", hrs, mins, secs)
    }
}
