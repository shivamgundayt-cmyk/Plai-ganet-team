package com.example.data

import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONObject
import retrofit2.Response
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import retrofit2.http.Field
import retrofit2.http.FormUrlEncoded
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.POST
import retrofit2.http.Path
import retrofit2.http.Query
import java.net.URLEncoder
import java.util.concurrent.TimeUnit

data class YouTubeChannelStats(
    val channelTitle: String,
    val subscriberCount: String,
    val viewCount: String,
    val videoCount: String
)

data class YouTubeCommentItem(
    val commentId: String,
    val authorName: String,
    val text: String,
    val likeCount: Int,
    val publishedAt: String
)

data class InstagramProfileStats(
    val username: String,
    val followersCount: Int,
    val mediaCount: Int
)

data class InstagramMediaItem(
    val id: String,
    val caption: String,
    val mediaType: String,
    val likeCount: Int,
    val commentsCount: Int,
    val timestamp: String
)

data class InstagramCommentItem(
    val id: String,
    val username: String,
    val text: String,
    val timestamp: String
)

data class WebResearchSummary(
    val sourceTitle: String,
    val summary: String,
    val sourceUrl: String
)

interface YouTubeApiService {
    @GET("youtube/v3/channels")
    suspend fun getMyChannel(
        @Header("Authorization") bearerToken: String,
        @Query("part") part: String = "snippet,statistics",
        @Query("mine") mine: Boolean = true
    ): Response<Map<String, Any>>

    @GET("youtube/v3/channels")
    suspend fun getChannelById(
        @Header("Authorization") bearerToken: String,
        @Query("part") part: String = "snippet,statistics",
        @Query("id") channelId: String
    ): Response<Map<String, Any>>

    @GET("youtube/v3/commentThreads")
    suspend fun getCommentThreads(
        @Header("Authorization") bearerToken: String,
        @Query("part") part: String = "snippet",
        @Query("allThreadsRelatedToChannelId") channelId: String,
        @Query("maxResults") maxResults: Int = 15
    ): Response<Map<String, Any>>
}

interface InstagramGraphApiService {
    @GET("v21.0/{accountId}")
    suspend fun getProfile(
        @Path("accountId") accountId: String,
        @Query("fields") fields: String = "username,followers_count,media_count",
        @Query("access_token") accessToken: String
    ): Response<Map<String, Any>>

    @GET("v21.0/{accountId}/media")
    suspend fun getRecentMedia(
        @Path("accountId") accountId: String,
        @Query("fields") fields: String = "id,caption,media_type,like_count,comments_count,timestamp",
        @Query("limit") limit: Int = 10,
        @Query("access_token") accessToken: String
    ): Response<Map<String, Any>>

    @GET("v21.0/{mediaId}/comments")
    suspend fun getMediaComments(
        @Path("mediaId") mediaId: String,
        @Query("fields") fields: String = "id,text,username,timestamp",
        @Query("access_token") accessToken: String
    ): Response<Map<String, Any>>

    @FormUrlEncoded
    @POST("v21.0/{commentId}/replies")
    suspend fun replyToComment(
        @Path("commentId") commentId: String,
        @Field("message") message: String,
        @Field("access_token") accessToken: String
    ): Response<Map<String, Any>>
}

class SocialAndWebRepository {
    private val httpClient = OkHttpClient.Builder()
        .connectTimeout(15, TimeUnit.SECONDS)
        .readTimeout(15, TimeUnit.SECONDS)
        .build()

    private val moshi = Moshi.Builder()
        .addLast(KotlinJsonAdapterFactory())
        .build()

    private val youtubeApi: YouTubeApiService by lazy {
        Retrofit.Builder()
            .baseUrl("https://www.googleapis.com/")
            .client(httpClient)
            .addConverterFactory(MoshiConverterFactory.create(moshi))
            .build()
            .create(YouTubeApiService::class.java)
    }

    private val instagramApi: InstagramGraphApiService by lazy {
        Retrofit.Builder()
            .baseUrl("https://graph.facebook.com/")
            .client(httpClient)
            .addConverterFactory(MoshiConverterFactory.create(moshi))
            .build()
            .create(InstagramGraphApiService::class.java)
    }

    suspend fun fetchYouTubeStats(
        accessToken: String,
        channelId: String
    ): Result<Pair<YouTubeChannelStats, List<YouTubeCommentItem>>> = withContext(Dispatchers.IO) {
        if (accessToken.isBlank()) {
            return@withContext Result.failure(IllegalStateException("YouTube OAuth Access Token required in Settings."))
        }
        try {
            val bearer = "Bearer ${accessToken.trim()}"
            val resp = if (channelId.isBlank()) {
                youtubeApi.getMyChannel(bearer)
            } else {
                youtubeApi.getChannelById(bearer, channelId = channelId.trim())
            }
            if (!resp.isSuccessful) {
                return@withContext Result.failure(
                    IllegalStateException("YouTube API error HTTP ${resp.code()}: ${resp.message()}")
                )
            }
            val items = (resp.body()?.get("items") as? List<*>)
                ?.filterIsInstance<Map<*, *>>()
                .orEmpty()
            val first = items.firstOrNull()
                ?: return@withContext Result.failure(IllegalStateException("No YouTube channel returned for this token."))
            val resolvedId = (first["id"] as? String).orEmpty()
            val snippet = first["snippet"] as? Map<*, *>
            val stats = first["statistics"] as? Map<*, *>
            val channelStats = YouTubeChannelStats(
                channelTitle = snippet?.get("title")?.toString() ?: "My Channel",
                subscriberCount = stats?.get("subscriberCount")?.toString() ?: "0",
                viewCount = stats?.get("viewCount")?.toString() ?: "0",
                videoCount = stats?.get("videoCount")?.toString() ?: "0"
            )

            val comments = mutableListOf<YouTubeCommentItem>()
            if (resolvedId.isNotBlank()) {
                val cResp = youtubeApi.getCommentThreads(bearer, channelId = resolvedId)
                if (cResp.isSuccessful) {
                    val threadItems = (cResp.body()?.get("items") as? List<*>)
                        ?.filterIsInstance<Map<*, *>>()
                        .orEmpty()
                    threadItems.forEach { thread ->
                        val top = ((thread["snippet"] as? Map<*, *>)?.get("topLevelComment") as? Map<*, *>)
                        val cId = top?.get("id")?.toString().orEmpty()
                        val cSnip = top?.get("snippet") as? Map<*, *>
                        if (cId.isNotBlank() && cSnip != null) {
                            comments.add(
                                YouTubeCommentItem(
                                    commentId = cId,
                                    authorName = cSnip["authorDisplayName"]?.toString() ?: "Viewer",
                                    text = cSnip["textDisplay"]?.toString().orEmpty(),
                                    likeCount = (cSnip["likeCount"] as? Number)?.toInt() ?: 0,
                                    publishedAt = cSnip["publishedAt"]?.toString().orEmpty()
                                )
                            )
                        }
                    }
                }
            }
            Result.success(channelStats to comments)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun fetchInstagramDashboard(
        accessToken: String,
        accountId: String
    ): Result<Triple<InstagramProfileStats, List<InstagramMediaItem>, List<InstagramCommentItem>>> =
        withContext(Dispatchers.IO) {
            if (accessToken.isBlank() || accountId.isBlank()) {
                return@withContext Result.failure(
                    IllegalStateException("Instagram Graph Access Token & Account ID required in Settings.")
                )
            }
            try {
                val profileResp = instagramApi.getProfile(accountId.trim(), accessToken = accessToken.trim())
                if (!profileResp.isSuccessful) {
                    return@withContext Result.failure(
                        IllegalStateException("Instagram API error HTTP ${profileResp.code()}: ${profileResp.message()}")
                    )
                }
                val pBody = profileResp.body().orEmpty()
                val profile = InstagramProfileStats(
                    username = pBody["username"]?.toString() ?: "Creator",
                    followersCount = (pBody["followers_count"] as? Number)?.toInt() ?: 0,
                    mediaCount = (pBody["media_count"] as? Number)?.toInt() ?: 0
                )

                val mediaResp = instagramApi.getRecentMedia(accountId.trim(), accessToken = accessToken.trim())
                val mediaList = ((mediaResp.body()?.get("data") as? List<*>)
                    ?.filterIsInstance<Map<*, *>>()
                    .orEmpty()).map { m ->
                    InstagramMediaItem(
                        id = m["id"]?.toString().orEmpty(),
                        caption = m["caption"]?.toString().orEmpty(),
                        mediaType = m["media_type"]?.toString() ?: "IMAGE",
                        likeCount = (m["like_count"] as? Number)?.toInt() ?: 0,
                        commentsCount = (m["comments_count"] as? Number)?.toInt() ?: 0,
                        timestamp = m["timestamp"]?.toString().orEmpty()
                    )
                }

                val comments = mutableListOf<InstagramCommentItem>()
                mediaList.take(3).forEach { media ->
                    if (media.id.isNotBlank()) {
                        val cResp = instagramApi.getMediaComments(media.id, accessToken = accessToken.trim())
                        if (cResp.isSuccessful) {
                            val cList = (cResp.body()?.get("data") as? List<*>)
                                ?.filterIsInstance<Map<*, *>>()
                                .orEmpty()
                            cList.forEach { c ->
                                comments.add(
                                    InstagramCommentItem(
                                        id = c["id"]?.toString().orEmpty(),
                                        username = c["username"]?.toString() ?: "user",
                                        text = c["text"]?.toString().orEmpty(),
                                        timestamp = c["timestamp"]?.toString().orEmpty()
                                    )
                                )
                            }
                        }
                    }
                }
                Result.success(Triple(profile, mediaList, comments))
            } catch (e: Exception) {
                Result.failure(e)
            }
        }

    suspend fun publishInstagramCommentReply(
        commentId: String,
        replyText: String,
        accessToken: String
    ): Result<Unit> = withContext(Dispatchers.IO) {
        if (accessToken.isBlank()) {
            return@withContext Result.failure(IllegalStateException("Instagram Graph Token required to send reply."))
        }
        try {
            val resp = instagramApi.replyToComment(commentId, replyText, accessToken.trim())
            if (resp.isSuccessful) Result.success(Unit)
            else Result.failure(IllegalStateException("Reply failed HTTP ${resp.code()}"))
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * Sana's real live web research via Wikipedia REST Summary API + DuckDuckGo Instant Answer.
     */
    suspend fun searchLiveWeb(query: String): Result<List<WebResearchSummary>> = withContext(Dispatchers.IO) {
        val clean = query.trim()
        if (clean.isBlank()) return@withContext Result.success(emptyList())
        val results = mutableListOf<WebResearchSummary>()
        try {
            val encodedWiki = URLEncoder.encode(clean.replace(" ", "_"), "UTF-8")
            val wikiReq = Request.Builder()
                .url("https://en.wikipedia.org/api/rest_v1/page/summary/$encodedWiki")
                .header("User-Agent", "PriyaAI-Android/1.0")
                .build()
            httpClient.newCall(wikiReq).execute().use { resp ->
                if (resp.isSuccessful) {
                    val json = JSONObject(resp.body?.string().orEmpty())
                    val extract = json.optString("extract")
                    if (extract.isNotBlank()) {
                        results.add(
                            WebResearchSummary(
                                sourceTitle = "Wikipedia: ${json.optString("title", clean)}",
                                summary = extract,
                                sourceUrl = json.optJSONObject("content_urls")
                                    ?.optJSONObject("desktop")
                                    ?.optString("page")
                                    .orEmpty()
                            )
                        )
                    }
                }
            }
        } catch (_: Exception) {
        }

        try {
            val encodedDdg = URLEncoder.encode(clean, "UTF-8")
            val ddgReq = Request.Builder()
                .url("https://api.duckduckgo.com/?q=$encodedDdg&format=json&no_html=1&skip_disambig=1")
                .header("User-Agent", "PriyaAI-Android/1.0")
                .build()
            httpClient.newCall(ddgReq).execute().use { resp ->
                if (resp.isSuccessful) {
                    val json = JSONObject(resp.body?.string().orEmpty())
                    val abs = json.optString("AbstractText")
                    if (abs.isNotBlank()) {
                        results.add(
                            WebResearchSummary(
                                sourceTitle = "DuckDuckGo: ${json.optString("Heading", clean)}",
                                summary = abs,
                                sourceUrl = json.optString("AbstractURL")
                            )
                        )
                    }
                }
            }
        } catch (_: Exception) {
        }

        Result.success(results)
    }
}
