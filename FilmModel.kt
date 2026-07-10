package com.example.films

data class FilmModel(
    val id: String,
    val posterResource: Int,
    val name: String,
    val description: String?,
    val releaseDate: Int
)