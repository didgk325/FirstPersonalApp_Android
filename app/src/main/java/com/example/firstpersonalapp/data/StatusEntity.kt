package com.example.firstpersonalapp.data

import kotlinx.serialization.Serializable

@Serializable
data class StatusEntity(
    val id: Int,
    val title: String
)

