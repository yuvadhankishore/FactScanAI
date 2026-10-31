package com.simats.factscanai.data.local

import android.content.Context
import android.graphics.Bitmap
import android.net.Uri
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.text.TextRecognition
import com.google.mlkit.vision.text.latin.TextRecognizerOptions
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlin.coroutines.resume

object OcrHelper {

    private val recognizer by lazy {
        TextRecognition.getClient(TextRecognizerOptions.DEFAULT_OPTIONS)
    }

    suspend fun extractTextFromUri(context: Context, uri: Uri): String = suspendCancellableCoroutine { cont ->
        try {
            val image = InputImage.fromFilePath(context, uri)
            recognizer.process(image)
                .addOnSuccessListener { visionText ->
                    val rawText = visionText.text
                    val cleaned = rawText.replace("\n", " ").replace(Regex("\\s+"), " ").trim()
                    cont.resume(cleaned)
                }
                .addOnFailureListener { e ->
                    cont.resume("")
                }
        } catch (e: Exception) {
            cont.resume("")
        }
    }

    suspend fun extractTextFromBitmap(bitmap: Bitmap): String = suspendCancellableCoroutine { cont ->
        try {
            val image = InputImage.fromBitmap(bitmap, 0)
            recognizer.process(image)
                .addOnSuccessListener { visionText ->
                    val rawText = visionText.text
                    val cleaned = rawText.replace("\n", " ").replace(Regex("\\s+"), " ").trim()
                    cont.resume(cleaned)
                }
                .addOnFailureListener { e ->
                    cont.resume("")
                }
        } catch (e: Exception) {
            cont.resume("")
        }
    }
}

