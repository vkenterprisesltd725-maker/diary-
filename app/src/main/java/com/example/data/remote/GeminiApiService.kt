package com.example.data.remote

import com.example.BuildConfig
import com.squareup.moshi.JsonClass
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import retrofit2.http.Body
import retrofit2.http.POST
import retrofit2.http.Query
import java.util.concurrent.TimeUnit

@JsonClass(generateAdapter = true)
data class GeminiPart(
    val text: String? = null
)

@JsonClass(generateAdapter = true)
data class GeminiContent(
    val parts: List<GeminiPart>
)

@JsonClass(generateAdapter = true)
data class GeminiRequest(
    val contents: List<GeminiContent>
)

@JsonClass(generateAdapter = true)
data class GeminiCandidate(
    val content: GeminiContent?
)

@JsonClass(generateAdapter = true)
data class GeminiResponse(
    val candidates: List<GeminiCandidate>?
)

interface GeminiRestApi {
    @POST("v1beta/models/gemini-3.5-flash:generateContent")
    suspend fun generateContent(
        @Query("key") apiKey: String,
        @Body request: GeminiRequest
    ): GeminiResponse
}

object GeminiApiClient {
    private const val BASE_URL = "https://generativelanguage.googleapis.com/"

    private val okHttpClient = OkHttpClient.Builder()
        .connectTimeout(60, TimeUnit.SECONDS)
        .readTimeout(60, TimeUnit.SECONDS)
        .writeTimeout(60, TimeUnit.SECONDS)
        .build()

    private val moshi = Moshi.Builder()
        .addLast(KotlinJsonAdapterFactory())
        .build()

    val api: GeminiRestApi by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(okHttpClient)
            .addConverterFactory(MoshiConverterFactory.create(moshi))
            .build()
            .create(GeminiRestApi::class.java)
    }

    suspend fun enhanceDiaryText(originalText: String, stylePrompt: String): String = withContext(Dispatchers.IO) {
        val apiKey = BuildConfig.GEMINI_API_KEY
        if (apiKey.isEmpty() || apiKey == "MY_GEMINI_API_KEY") {
            // Friendly fallback if API key is not configured in Secrets
            return@withContext enhanceLocally(originalText, stylePrompt)
        }

        val fullPrompt = """
            You are a helpful AI assistant inside a cozy, personal daily diary app.
            Your task is to rewrite, enhance, or polish the user's diary entry according to the chosen style.
            Keep the emotional authenticity and personal tone.
            
            Style instructions: $stylePrompt
            
            Original Diary Text:
            "$originalText"
            
            Return ONLY the improved diary entry text without surrounding markdown quotes or meta commentary.
        """.trimIndent()

        val request = GeminiRequest(
            contents = listOf(
                GeminiContent(
                    parts = listOf(GeminiPart(text = fullPrompt))
                )
            )
        )

        try {
            val response = api.generateContent(apiKey, request)
            val resultText = response.candidates
                ?.firstOrNull()
                ?.content
                ?.parts
                ?.firstOrNull()
                ?.text
                ?.trim()

            if (!resultText.isNullOrEmpty()) {
                resultText
            } else {
                enhanceLocally(originalText, stylePrompt)
            }
        } catch (e: Exception) {
            e.printStackTrace()
            enhanceLocally(originalText, stylePrompt)
        }
    }

    private fun enhanceLocally(originalText: String, stylePrompt: String): String {
        return when {
            stylePrompt.contains("Poetic", ignoreCase = true) -> {
                "✨ [Cozy Polish]\n$originalText\n\n~ As evening gently unfolds, these moments shine like warm embers in the heart."
            }
            stylePrompt.contains("Grammar", ignoreCase = true) -> {
                originalText.replaceFirstChar { it.uppercase() } + (if (!originalText.endsWith(".")) "." else "")
            }
            stylePrompt.contains("Summary", ignoreCase = true) -> {
                "📌 Summary: ${originalText.take(120)}..."
            }
            else -> {
                "$originalText\n\n(Reflections: A moment of peace and growth worth remembering.)"
            }
        }
    }
}
