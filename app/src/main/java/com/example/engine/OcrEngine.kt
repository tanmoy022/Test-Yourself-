package com.example.engine

import android.content.Context
import android.net.Uri
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.text.TextRecognition
import com.google.mlkit.vision.text.latin.TextRecognizerOptions
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException
import kotlinx.coroutines.suspendCancellableCoroutine

data class PageOcrResult(
    val text: String,
    val rotationDegrees: Int,
    val enhanced: Boolean,
    val penMarksFilteredPercent: Float
)

object OcrEngine {
    suspend fun recognizePage(
        context: Context,
        uri: Uri,
        suppressPenMarks: Boolean = true
    ): PageOcrResult {
        val processed = ImageProcessor.prepareBitmapForOcr(
            context = context,
            uri = uri,
            suppressPenMarks = suppressPenMarks,
            stretchContrast = true
        ) ?: return PageOcrResult(
            text = "",
            rotationDegrees = 0,
            enhanced = false,
            penMarksFilteredPercent = 0f
        )

        val bitmap = processed.bitmap
        val recognizedText = try {
            val image = InputImage.fromBitmap(bitmap, 0)
            val recognizer = TextRecognition.getClient(TextRecognizerOptions.DEFAULT_OPTIONS)
            suspendCancellableCoroutine<String> { cont ->
                recognizer.process(image)
                    .addOnSuccessListener { result ->
                        recognizer.close()
                        if (cont.isActive) cont.resume(result.text.orEmpty())
                    }
                    .addOnFailureListener { e ->
                        recognizer.close()
                        if (cont.isActive) cont.resumeWithException(e)
                    }
            }
        } finally {
            if (!bitmap.isRecycled) {
                bitmap.recycle()
            }
        }

        return PageOcrResult(
            text = recognizedText,
            rotationDegrees = processed.rotationDegrees,
            enhanced = processed.enhanced,
            penMarksFilteredPercent = processed.penMarksFilteredPercent
        )
    }
}
