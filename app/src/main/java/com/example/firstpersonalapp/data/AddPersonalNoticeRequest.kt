package com.example.firstpersonalapp.data

import kotlinx.serialization.Serializable

@Serializable
data class AddPersonalNoticeRequest(
    val title: String,
    val content: String
)
