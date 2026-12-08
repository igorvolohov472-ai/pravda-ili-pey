package com.example.pravdailipey

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            GameApp()
        }
    }
}

@Composable
fun GameApp() {
    var screen by remember { mutableStateOf("menu") }

    val background = Color(0xFF111014)
    val purple = Color(0xFF9B7BFF)

    MaterialTheme {
        Surface(
            modifier = Modifier.fillMaxSize(),
            color = background
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Text(
                    text = "ПРАВДА ИЛИ ПЕЙ!",
                    color = Color.White,
                    fontSize = 30.sp,
                    fontWeight = FontWeight.Black
                )

                Spacer(modifier = Modifier.height(12.dp))

                Text(
                    text = "ПИП",
                    color = purple,
                    fontSize = 22.sp
                )

                Spacer(modifier = Modifier.height(40.dp))

                if (screen == "menu") {
                    listOf(
                        "НОВАЯ ИГРА",
                        "СТАТИСТИКА",
                        "МОИ ИГРОКИ",
                        "МОИ ВОПРОСЫ",
                        "ПРАВИЛА ИГРЫ",
                        "КОЛЕСО ФОРТУНЫ",
                        "НАСТРОЙКИ"
                    ).forEach { item ->
                        Button(
                            onClick = { screen = item },
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 5.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Color(0xFF292431)
                            ),
                            shape = RoundedCornerShape(14.dp)
                        ) {
                            Text(item, color = Color.White)
                        }
                    }
                } else {
                    Text(
                        text = screen,
                        color = purple,
                        fontSize = 24.sp
                    )

                    Spacer(modifier = Modifier.height(25.dp))

                    Button(onClick = { screen = "menu" }) {
                        Text("НАЗАД")
                    }
                }
            }
        }
    }
}
