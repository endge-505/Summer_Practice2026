//package com.example.homework
//
//import androidx.compose.foundation.layout.*
//import androidx.compose.material3.*
//import androidx.compose.runtime.*
//import androidx.compose.ui.Alignment
//import androidx.compose.ui.Modifier
//import androidx.compose.ui.unit.dp
//import coil.compose.AsyncImage
//import kotlin.random.Random
//
//@Composable
//fun GuessNumberGame() {
//    // Логика игры здесь
//    val secretNumber = remember { Random.nextInt(0, 101) }
//    var userInput by remember { mutableStateOf("") }
//    var message by remember { mutableStateOf("") }
//    var isGuessed by remember { mutableStateOf(false) }
//
//    Column(
//        modifier = Modifier.fillMaxSize().padding(24.dp),
//        horizontalAlignment = Alignment.CenterHorizontally,
//        verticalArrangement = Arrangement.Center
//    ) {
//        TextField(
//            value = userInput,
//            onValueChange = { userInput = it },
//            label = { Text("Введите число 0-100") }
//        )
//
//        Spacer(modifier = Modifier.height(16.dp))
//
//        Button(onClick = {
//            val number = userInput.toIntOrNull()
//            if (number != null) {
//                when {
//                    number < secretNumber -> message = "Меньше загаданного"
//                    number > secretNumber -> message = "Больше загаданного"
//                    else -> isGuessed = true
//                }
//            }
//        }) {
//            Text("Проверить")
//        }
//
//        Spacer(modifier = Modifier.height(24.dp))
//
//        if (isGuessed) {
//            AsyncImage(
//                model = "https://example.com/win.gif",
//                contentDescription = "Win",
//                modifier = Modifier.size(200.dp)
//            )
//        } else {
//            Text(message)
//        }
//    }
//}