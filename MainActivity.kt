package com.example.films

import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.enableEdgeToEdge
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.widget.doOnTextChanged  // ✅ ДОБАВЬТЕ ЭТОТ ИМПОРТ
import android.content.Intent

class MainActivity : ComponentActivity() {

    private lateinit var editTextNumber: EditText
    private lateinit var buttonGenerate: Button
    private lateinit var buttonNext: Button

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        editTextNumber = findViewById(R.id.editTextNumber)
        buttonGenerate = findViewById(R.id.buttonGenerate)
        buttonNext = findViewById(R.id.buttonNext)

        buttonGenerate.isEnabled = false
        buttonNext.isEnabled = false

        editTextNumber.doOnTextChanged { text, _, _, _ ->
            val number = text?.toString()?.toIntOrNull()
            buttonGenerate.isEnabled = number != null && number > 0
        }

        buttonGenerate.setOnClickListener {
            generateFilmsList()
        }

        buttonNext.setOnClickListener {
            openSecondScreen()
        }
    }

    private fun generateFilmsList() {
        val count = editTextNumber.text.toString().toIntOrNull()

        if (count == null || count <= 0) {
            showToast("Введите положительное число!")
            return
        }

        val films = mutableListOf<FilmModel>()

        for (i in 1..count) {
            val film = createRandomFilm(i)
            films.add(film)
        }

        DataRepository.setFilmsList(films)
        buttonNext.isEnabled = true
        showToast("Сгенерировано $count фильмов!")
    }

    private fun createRandomFilm(index: Int): FilmModel {
        val filmsData = listOf(
            Triple("Shutter Island", "Остров проклятых", 2010),
            Triple("Inception", "Начало", 2010),
            Triple("Blood Diamond", "Кровавый алмаз", 2006),
            Triple("Snatch", "Большой куш", 2000),
            Triple("The Matrix", "Матрица", 1999),
            Triple("Interstellar", "Интерстеллар", 2014),
            Triple("The Dark Knight", "Тёмный рыцарь", 2008),
            Triple("Pulp Fiction", "Криминальное чтиво", 1994),
            Triple("Fight Club", "Бойцовский клуб", 1999),
            Triple("Forrest Gump", "Форрест Гамп", 1994),
            Triple("Titanic", "Титаник", 1997),

            Triple("The Vampire Diaries", "Дневники вампира", 2009),
            Triple("Magnificent Century", "Великолепный век", 2011),
            Triple("Game of Thrones", "Игра престолов", 2011),
            Triple("The Walking Dead", "Ходячие мертвецы", 2010),
            Triple("Friends", "Друзья", 1994),
            Triple("The Big Bang Theory", "Теория большого взрыва", 2007),
            Triple("Stranger Things", "Очень странные дела", 2016),
            Triple("The Witcher", "Ведьмак", 2019),
            Triple("Wednesday", "Уэнздей", 2022),

            Triple("Brat", "Брат", 1997),
            Triple("Brat 2", "Брат 2", 2000),
            Triple("Night Watch", "Ночной дозор", 2004),
            Triple("Day Watch", "Дневной дозор", 2006),
            Triple("The Irony of Fate", "Ирония судьбы", 1975),
            Triple("Kavkazskaya Plennitsa", "Кавказская пленница", 1967),
            Triple("Ivan Vasilievich", "Иван Васильевич меняет профессию", 1973),
            Triple("The Diamond Arm", "Бриллиантовая рука", 1969),
            Triple("Mimino", "Мимино", 1977),
            Triple("Moscow Does Not Believe in Tears", "Москва слезам не верит", 1980),

            Triple("Muhtesem Yuzyil", "Великолепный век", 2011),
            Triple("Kara Sevda", "Чёрная любовь", 2015),
            Triple("Aşk-ı Memnu", "Запретная любовь", 2008),
            Triple("Gümüş", "Нур", 2005),
            Triple("Kuzey Güney", "Кюзей Гюней", 2011),

            Triple("Crash Landing on You", "Аварийная посадка любви", 2019),
            Triple("Squid Game", "Игра в кальмара", 2021),
            Triple("Descendants of the Sun", "Потомки солнца", 2016),
            Triple("Goblin", "Гоблин", 2016),
            Triple("Business Proposal", "Деловое предложение", 2022)
        )

        val filmData = filmsData[(index - 1) % filmsData.size]

        return FilmModel(
            id = index.toString(),
            posterUrl = "https://picsum.photos/seed/$index/200/300",
            name = "${filmData.first} $index",
            description = filmData.second,
            releaseDate = filmData.third
        )
    }

    private fun openSecondScreen() {
        if (DataRepository.filmsList.isEmpty()) {
            showToast("Сначала сгенерируйте список фильмов!")
            return
        }

        val intent = Intent(this, SecondActivity::class.java)
        startActivity(intent)
    }

    private fun showToast(message: String) {
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show()
    }
}