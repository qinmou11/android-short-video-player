package com.example.mediatest.ui.page2.model

enum class ContentType {

    TEXT,
    

    IMAGE,
    

    VIDEO
}

data class ContentData(
    val title: String,
    val content: String = ""
)
