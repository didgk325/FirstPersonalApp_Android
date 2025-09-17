package com.example.firstpersonalapp.data

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class MaintenanceEntity(
    @kotlinx.serialization.SerialName("id")
    val id: Int,
    @SerialName("title")
    val title: String,
    @SerialName("content")
    val content: String,
    @SerialName("type")
    val type: Int,
    @SerialName("status_type")
    val statusType: Int,
)
