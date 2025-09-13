package com.example.vigilanceai.camera

import androidx.camera.core.ImageAnalysis
import androidx.camera.core.ImageProxy
import com.example.vigilanceai.ml.PoseDetectionResult
import com.example.vigilanceai.ml.PoseDetectorProcessor
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import javax.inject.Inject
import androidx.core.graphics.scale

class ImageAnalyzer @Inject constructor(
    private val poseDetectorProcessor: PoseDetectorProcessor
) : ImageAnalysis.Analyzer {

    private var onDetectionResult: ((PoseDetectionResult) -> Unit)? = null
    private var lastFrameTime = 0L
    private val scope = CoroutineScope(Dispatchers.Default)

    fun setOnDetectionResultListener(listener: (PoseDetectionResult) -> Unit) {
        onDetectionResult = listener
    }

    @androidx.annotation.OptIn(androidx.camera.core.ExperimentalGetImage::class)
    override fun analyze(image: ImageProxy) {
        val currentTime = System.currentTimeMillis()
        if (currentTime - lastFrameTime >= 2000) { // Capture frame every 2 seconds
            val bitmap = image.toBitmap()
            val resizedBitmap = bitmap.scale(640,
                                             480,
                                             false)

            scope.launch {
                try {
                    val result = poseDetectorProcessor.processImage(resizedBitmap)
                    onDetectionResult?.invoke(result)
                } catch (e: Exception) {
                    e.printStackTrace()
                }
            }
            lastFrameTime = currentTime
        }
        image.close()
    }
}
