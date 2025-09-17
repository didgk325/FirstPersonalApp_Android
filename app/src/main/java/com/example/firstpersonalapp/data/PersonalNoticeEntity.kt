package com.example.firstpersonalapp.data

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class PersonalNoticeEntity(
    @kotlinx.serialization.SerialName("id") // Supabase 테이블의 컬럼명과 일치하도록
    val id: Int,
    @SerialName("title")
    val title: String,
    @SerialName("content")
    val content: String,
    @SerialName("created_at")
    val createdAt: String? = null
)
