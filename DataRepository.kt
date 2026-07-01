package com.example.films

object DataRepository {
    var filmsList: MutableList<FilmModel> = mutableListOf()
        private set
    fun setFilmsList(films: List<FilmModel>) {
        filmsList = films.toMutableList()
    }
    fun clearList() {
        filmsList.clear()
    }
}