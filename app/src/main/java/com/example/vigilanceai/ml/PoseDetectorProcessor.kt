package com.example.vigilanceai.ml

import android.graphics.Bitmap
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.pose.Pose
import com.google.mlkit.vision.pose.PoseDetection
import com.google.mlkit.vision.pose.PoseDetector
import com.google.mlkit.vision.pose.accurate.AccuratePoseDetectorOptions
import javax.inject.Inject
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException
import kotlin.coroutines.suspendCoroutine

class PoseDetectorProcessor @Inject constructor() {

    private val options = AccuratePoseDetectorOptions.Builder()
        .setDetectorMode(AccuratePoseDetectorOptions.STREAM_MODE)
        .build()

    private val poseDetector: PoseDetector = PoseDetection.getClient(options)

    suspend fun processImage(bitmap: Bitmap): PoseDetectionResult = suspendCoroutine { continuation ->
        val image = InputImage.fromBitmap(bitmap, 0)
        poseDetector.process(image)
            .addOnSuccessListener { pose ->
                // TODO: Analyze pose for suspicious behavior
                val isSuspicious = false // Placeholder
                val confidence = 0.0f // Placeholder
                continuation.resume(PoseDetectionResult(pose, isSuspicious, confidence))
            }
            .addOnFailureListener { e ->
                continuation.resumeWithException(e)
            }
    }
}

data class PoseDetectionResult(
    val pose: Pose?,
    val isSuspicious: Boolean,
    val confidence: Float
)
