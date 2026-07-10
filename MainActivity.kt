package com.example.homework

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import kotlin.random.Random

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    GuessNumberGame()
                }
            }
        }
    }
}

@Composable
fun GuessNumberGame() {
    val secret_numb = remember { Random.nextInt(0, 101) }
    var userInput by remember { mutableStateOf("") }
    var res_message by remember { mutableStateOf("") }
    var isGuessed by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        if (isGuessed) {
            Text(
                text = "Поздравляем!",
                style = MaterialTheme.typography.headlineLarge,
                color = Color.Green
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "Вы угадали число $secret_numb!",
                style = MaterialTheme.typography.headlineMedium
            )
        } else {
            Text(
                text = "Угадайте число от 0 до 100",
                style = MaterialTheme.typography.titleLarge,
                modifier = Modifier.padding(bottom = 24.dp)
            )

            if (res_message.isNotEmpty()) {
                Text(
                    text = res_message,
                    style = MaterialTheme.typography.bodyLarge,
                    color = if (res_message.contains("меньше")) Color.Blue else Color.Red,
                    modifier = Modifier.padding(bottom = 16.dp)
                )
            }

            TextField(
                value = userInput,
                onValueChange = { newInput ->
                    if (newInput.all { it.isDigit() } || newInput.isEmpty()) {
                        userInput = newInput
                    }
                },
                label = { Text("Введите число") },
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(16.dp))

            Button(
                onClick = {
                    if (userInput.isNotEmpty()) {
                        val userNumber = userInput.toInt()
                        if (userNumber >= 0 && userNumber <= 100) {
                            if (userNumber < secret_numb) {
                                res_message = "Введенное число меньше загаданного"
                            } else if (userNumber > secret_numb) {
                                res_message = "Введенное число больше загаданного"
                            } else {
                                isGuessed = true
                            }
                        } else {
                            res_message = "Число должно быть от 0 до 100"
                        }
                    }
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Проверить")
            }
        }
    }
}