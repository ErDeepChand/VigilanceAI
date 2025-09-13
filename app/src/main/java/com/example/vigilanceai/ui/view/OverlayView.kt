package com.example.vigilanceai.ui.view

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.util.AttributeSet
import android.view.View
import com.google.mlkit.vision.pose.Pose
import com.google.mlkit.vision.pose.PoseLandmark

class OverlayView(context: Context, attrs: AttributeSet?) : View(context, attrs) {

    private var pose: Pose? = null
    private val paint = Paint().apply {
        color = Color.RED
        strokeWidth = 5f
        style = Paint.Style.FILL
    }
    private val linePaint = Paint().apply {
        color = Color.GREEN
        strokeWidth = 5f
        style = Paint.Style.STROKE
    }

    fun setPose(pose: Pose?) {
        this.pose = pose
        postInvalidate() // Request a redraw
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        pose?.let {
            currentPose ->
            // Draw landmarks
            for (landmark in currentPose.allPoseLandmarks) {
                canvas.drawCircle(landmark.position.x, landmark.position.y, 10f, paint)
            }

            // Draw connections (simplified for brevity, you'd typically draw all connections)
            drawLine(canvas, currentPose, PoseLandmark.NOSE, PoseLandmark.LEFT_EYE)
            drawLine(canvas, currentPose, PoseLandmark.NOSE, PoseLandmark.RIGHT_EYE)
            drawLine(canvas, currentPose, PoseLandmark.LEFT_EYE, PoseLandmark.LEFT_EAR)
            drawLine(canvas, currentPose, PoseLandmark.RIGHT_EYE, PoseLandmark.RIGHT_EAR)
            drawLine(canvas, currentPose, PoseLandmark.LEFT_SHOULDER, PoseLandmark.RIGHT_SHOULDER)
            drawLine(canvas, currentPose, PoseLandmark.LEFT_SHOULDER, PoseLandmark.LEFT_ELBOW)
            drawLine(canvas, currentPose, PoseLandmark.LEFT_ELBOW, PoseLandmark.LEFT_WRIST)
            drawLine(canvas, currentPose, PoseLandmark.RIGHT_SHOULDER, PoseLandmark.RIGHT_ELBOW)
            drawLine(canvas, currentPose, PoseLandmark.RIGHT_ELBOW, PoseLandmark.RIGHT_WRIST)
            drawLine(canvas, currentPose, PoseLandmark.LEFT_SHOULDER, PoseLandmark.LEFT_HIP)
            drawLine(canvas, currentPose, PoseLandmark.RIGHT_SHOULDER, PoseLandmark.RIGHT_HIP)
            drawLine(canvas, currentPose, PoseLandmark.LEFT_HIP, PoseLandmark.RIGHT_HIP)
            drawLine(canvas, currentPose, PoseLandmark.LEFT_HIP, PoseLandmark.LEFT_KNEE)
            drawLine(canvas, currentPose, PoseLandmark.LEFT_KNEE, PoseLandmark.LEFT_ANKLE)
            drawLine(canvas, currentPose, PoseLandmark.RIGHT_HIP, PoseLandmark.RIGHT_KNEE)
            drawLine(canvas, currentPose, PoseLandmark.RIGHT_KNEE, PoseLandmark.RIGHT_ANKLE)
        }
    }

    private fun drawLine(canvas: Canvas, pose: Pose, startLandmark: Int, endLandmark: Int) {
        val start = pose.getPoseLandmark(startLandmark)?.position
        val end = pose.getPoseLandmark(endLandmark)?.position
        if (start != null && end != null) {
            canvas.drawLine(start.x, start.y, end.x, end.y, linePaint)
        }
    }
}
