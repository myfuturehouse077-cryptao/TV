package com.tvapp.lite.model

data class VideoItem(
    val id: String,
    val title: String,
    val channel: String,
    val thumbnail: String,
    val duration: String = "",
    val views: String = "",
    val description: String = ""
) {
    // URL de embed para reprodução
    val embedUrl: String get() = "https://www.youtube.com/embed/$id?autoplay=1&controls=1"
    // URL do invidious player
    val invidiousUrl: String get() = "https://inv.nadeko.net/watch?v=$id"
}
