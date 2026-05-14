package com.example.finalproject.data

import com.squareup.moshi.JsonClass

@JsonClass(generateAdapter = true)
data class Poem(
    val id: Int,
    val title: String,
    val poet: String,
    val era: String,
    val form: String,
    val verse: String,
    val bhavartha: String,
    val audioPath: String
)
