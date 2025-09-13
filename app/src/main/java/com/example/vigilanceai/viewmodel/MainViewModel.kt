package com.example.vigilanceai.viewmodel

import android.graphics.Bitmap
import android.util.Base64
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.vigilanceai.camera.CameraManager
import com.example.vigilanceai.camera.ImageAnalyzer
import com.example.vigilanceai.data.model.SuspiciousEvent
import com.example.vigilanceai.network.GeminiApiRequest
import com.example.vigilanceai.network.GeminiApiService
import com.example.vigilanceai.network.Content
import com.example.vigilanceai.network.InlineData
import com.example.vigilanceai.network.Part
import com.google.firebase.firestore.FirebaseFirestore
import com.google.mlkit.vision.pose.Pose
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import java.io.ByteArrayOutputStream
import javax.inject.Inject

@HiltViewModel
class MainViewModel @Inject constructor(
    val cameraManager: CameraManager,
    private val imageAnalyzer: ImageAnalyzer,
    private val geminiApiService: GeminiApiService,
    private val firestore: FirebaseFirestore
) : ViewModel() {

    private val _currentPose = MutableStateFlow<Pose?>(null)
    val currentPose: StateFlow<Pose?> = _currentPose

    fun onPermissionGranted() {
        imageAnalyzer.setOnDetectionResultListener {
            _currentPose.value = it.pose
            handlePoseDetectionResult(it.isSuspicious, it.confidence)
        }
    }

    private fun handlePoseDetectionResult(isSuspicious: Boolean, confidence: Float) {
        if (isSuspicious) {
            // TODO: Capture the actual bitmap here from ImageAnalyzer
            // For now, we'll use a placeholder bitmap
            val placeholderBitmap = Bitmap.createBitmap(640, 480, Bitmap.Config.ARGB_8888)
            sendFrameToGemini(placeholderBitmap, confidence)
        }
    }

    private fun sendFrameToGemini(bitmap: Bitmap, mlKitConfidence: Float) {
        viewModelScope.launch {
            try {
                val base64Image = bitmapToBase64(bitmap)
                val request = GeminiApiRequest(
                    contents = listOf(
                        Content(
                            parts = listOf(
                                Part(text = "Is this action suspicious? (e.g., putting item in pocket)"),
                                Part(inlineData = InlineData(mimeType = "image/jpeg", data = base64Image))
                            )
                        )
                    )
                )
                val response = geminiApiService.generateContent(request)
                // TODO: Parse Gemini API response and trigger toast/log to Firestore
                // For now, just log the response
                println("Gemini API Response: $response")

                // Placeholder for parsing Gemini response
                val geminiConfirmedSuspicious = response.candidates.firstOrNull()?.content?.parts?.firstOrNull()?.text?.contains("suspicious", ignoreCase = true) ?: false
                val geminiConfidence = 0.0f // Placeholder for actual confidence from Gemini

                if (geminiConfirmedSuspicious) {
                    logSuspiciousEvent(mlKitConfidence, geminiConfidence)
                    // TODO: Trigger toast notification
                }

            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    private fun bitmapToBase64(bitmap: Bitmap): String {
        val byteArrayOutputStream = ByteArrayOutputStream()
        bitmap.compress(Bitmap.CompressFormat.JPEG, 80, byteArrayOutputStream)
        val byteArray = byteArrayOutputStream.toByteArray()
        return Base64.encodeToString(byteArray, Base64.DEFAULT)
    }

    private fun logSuspiciousEvent(mlKitConfidence: Float, geminiConfidence: Float) {
        val event = SuspiciousEvent(
            cameraId = "camera_001", // Placeholder
            description = "Suspicious activity detected (ML Kit confidence: $mlKitConfidence, Gemini confidence: $geminiConfidence)"
        )
        firestore.collection("suspicious_events").add(event)
            .addOnSuccessListener { documentReference ->
                println("Event logged with ID: ${documentReference.id}")
            }
            .addOnFailureListener { e ->
                println("Error logging event: $e")
            }
    }
}

