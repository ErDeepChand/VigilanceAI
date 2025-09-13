package com.example.vigilanceai.data.model

import com.google.firebase.firestore.ServerTimestamp
import java.util.Date

data class SuspiciousEvent(
    val cameraId: String = "",
    val description: String = "",
    @ServerTimestamp
    val timestamp: Date? = null
)
