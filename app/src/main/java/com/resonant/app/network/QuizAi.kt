package com.resonant.app.network

import android.content.Context
import android.util.Log
import com.resonant.app.content.MaterialContext
import com.resonant.app.content.QuizGenerator
import com.resonant.app.content.QuizSet
import com.resonant.app.phoneai.PhoneAi
import com.resonant.app.phoneai.PhoneAiSupport
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withTimeoutOrNull

/**
 * Asks whichever AI is reachable for a quiz, in the same order Chat answers questions: the cloud
 * model, then the PC server, then the model on the phone. The first reply that parses into a
 * usable quiz wins; null means none of them could make one. Not streamed: a quiz is one JSON
 * object, only useful whole.
 */
object QuizAi {

    private const val TAG = "ResonantQuizAi"

    /** For the whole reply, thinking included. A small phone model is slow, so this is generous. */
    private const val TIMEOUT_MS = 150_000L

    /** A cloud model can read a lot; a quiz needs no more than this much of the material. */
    private const val CLOUD_SOURCE_CHARS = 20_000

    suspend fun generate(context: Context, material: String, request: String, id: String): QuizSet? {
        suspend fun attempt(name: String, sourceChars: Int, stream: (List<ChatMessage>) -> Flow<String>): QuizSet? {
            val history = listOf(
                ChatMessage("system", QuizGenerator.systemPrompt),
                ChatMessage("user", QuizGenerator.userPrompt(material.take(sourceChars), request))
            )
            val text = try {
                withTimeoutOrNull(TIMEOUT_MS) {
                    val out = StringBuilder()
                    stream(history).collect { out.append(it) }
                    out.toString()
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.w(TAG, "$name could not make a quiz", e)
                null
            }
            val quiz = text?.let { QuizGenerator.parse(it, id) }
            if (quiz == null) Log.w(TAG, "$name gave no usable quiz")
            return quiz
        }

        if (CloudAiConfig.usable) {
            attempt("Cloud AI", CLOUD_SOURCE_CHARS) { OpenAiClient.chatStream(it) }?.let { return it }
        }
        if (!PhoneAiSupport.noServerConfigured(OllamaConfig.BASE_URL)) {
            attempt("PC server", MaterialContext.MAX_CHARS) { OllamaClient.chatStream(it) }?.let { return it }
        }
        if (PhoneAi.isReady(context)) {
            attempt("Phone AI", MaterialContext.MAX_CHARS) { PhoneAi.chatStream(context, it) }?.let { return it }
        }
        return null
    }
}
