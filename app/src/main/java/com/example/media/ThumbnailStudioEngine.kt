package com.example.media

import android.content.ContentValues
import android.content.Context
import android.graphics.BitmapFactory
import android.os.Build
import android.provider.MediaStore
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Shader
import android.graphics.Typeface
import java.io.File
import java.io.FileOutputStream

class ThumbnailStudioEngine(private val context: Context) {

    /**
     * Renders Kiara's branded 1280x720 thumbnail layout to a real PNG file.
     * Note: Generative photographic backgrounds via Gemini Nano Banana 2.1 require enabling Firebase AI Logic.
     */
    fun createBrandedThumbnailPng(
        headline: String,
        subLabel: String,
        accentHex: String = "#9D4EDD",
        secondaryHex: String = "#00E5FF"
    ): File {
        val width = 1280
        val height = 720
        val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)

        val bgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = LinearGradient(
                0f, 0f, width.toFloat(), height.toFloat(),
                intArrayOf(
                    Color.parseColor("#090912"),
                    Color.parseColor(accentHex),
                    Color.parseColor("#121324")
                ),
                floatArrayOf(0f, 0.55f, 1f),
                Shader.TileMode.CLAMP
            )
        }
        canvas.drawRect(0f, 0f, width.toFloat(), height.toFloat(), bgPaint)

        // Glowing diagonal accent stripe
        val stripePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor(secondaryHex)
            alpha = 65
        }
        canvas.drawCircle(width * 0.82f, height * 0.25f, 220f, stripePaint)

        // Crisp dark scrim for readability
        val scrimPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.argb(145, 9, 9, 18)
        }
        canvas.drawRoundRect(56f, 150f, width - 56f, height - 110f, 36f, 36f, scrimPaint)

        // Border glow
        val borderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = 6f
            color = Color.parseColor(secondaryHex)
        }
        canvas.drawRoundRect(56f, 150f, width - 56f, height - 110f, 36f, 36f, borderPaint)

        // Sub-label badge
        val badgePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor(secondaryHex)
            textSize = 36f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        canvas.drawText(subLabel.uppercase().take(36), 104f, 232f, badgePaint)

        // Main bold headline (wrapped cleanly into up to 2 lines)
        val titlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.WHITE
            textSize = 94f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            setShadowLayer(14f, 0f, 6f, Color.BLACK)
        }
        val words = headline.trim().ifBlank { "CREATOR PRO GUIDE" }.uppercase().split(" ")
        val line1 = words.take(3).joinToString(" ")
        val line2 = words.drop(3).take(3).joinToString(" ")
        canvas.drawText(line1, 104f, 370f, titlePaint)
        if (line2.isNotBlank()) {
            canvas.drawText(line2, 104f, 485f, titlePaint)
        }

        // Brand footer
        val footerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#C77DFF")
            textSize = 30f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        canvas.drawText("KIARA STUDIO  •  SHIVAM CREATOR ORG", 104f, height - 150f, footerPaint)

        val dir = File(context.filesDir, "thumbnails").apply { mkdirs() }
        val file = File(dir, "thumb_${System.currentTimeMillis()}.png")
        FileOutputStream(file).use { out ->
            bitmap.compress(Bitmap.CompressFormat.PNG, 100, out)
        }
        bitmap.recycle()
        return file
    }

    /** AI se aayi image bytes ko PNG file bana kar app ke andar rakhta hai (preview ke liye). */
    fun saveImageBytes(bytes: ByteArray): File? {
        val bmp = BitmapFactory.decodeByteArray(bytes, 0, bytes.size) ?: return null
        val dir = File(context.filesDir, "thumbnails").apply { mkdirs() }
        val file = File(dir, "thumb_${System.currentTimeMillis()}.png")
        FileOutputStream(file).use { out ->
            bmp.compress(Bitmap.CompressFormat.PNG, 100, out)
        }
        bmp.recycle()
        return file
    }

    /** Phone ki Gallery (Pictures/PriyaThumbnails) mein save karta hai. */
    fun saveToGallery(file: File): Boolean {
        return try {
            val values = ContentValues().apply {
                put(MediaStore.Images.Media.DISPLAY_NAME, file.name)
                put(MediaStore.Images.Media.MIME_TYPE, "image/png")
                if (Build.VERSION.SDK_INT >= 29) {
                    put(MediaStore.Images.Media.RELATIVE_PATH, "Pictures/PriyaThumbnails")
                    put(MediaStore.Images.Media.IS_PENDING, 1)
                }
            }
            val resolver = context.contentResolver
            val uri = resolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, values) ?: return false
            val out = resolver.openOutputStream(uri) ?: return false
            out.use { o -> file.inputStream().use { it.copyTo(o) } }
            if (Build.VERSION.SDK_INT >= 29) {
                val done = ContentValues().apply { put(MediaStore.Images.Media.IS_PENDING, 0) }
                resolver.update(uri, done, null, null)
            }
            true
        } catch (e: Exception) {
            false
        }
    }
}
