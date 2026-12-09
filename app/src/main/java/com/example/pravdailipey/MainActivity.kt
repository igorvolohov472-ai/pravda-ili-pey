
package com.example.pravdailipey

import android.os.Bundle
import android.content.Context
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { GameApp() }
    }
}

@Composable
fun GameApp() {
    val context = LocalContext.current
    val prefs = remember {
        context.getSharedPreferences("pip_players", Context.MODE_PRIVATE)
    }

    var players by remember {
        mutableStateOf(
            prefs.getStringSet("players", emptySet())
                ?.toList() ?: emptyList()
        )
    }

    var newPlayer by remember { mutableStateOf("") }

    fun savePlayers(updated: List<String>) {
        players = updated
        prefs.edit().putStringSet("players", updated.toSet()).apply()
    }

    val bg = Color(0xFF111014)
    val purple = Color(0xFF9B7BFF)
    val panel = Color(0xFF292431)

    MaterialTheme {
        Surface(
            modifier = Modifier.fillMaxSize(),
            color = bg
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(22.dp)
            ) {
                Text(
                    "ПРАВДА ИЛИ ПЕЙ!",
                    color = Color.White,
                    fontSize = 27.sp,
                    fontWeight = FontWeight.Black
                )

                Text(
                    "МОИ ИГРОКИ",
                    color = purple,
                    fontSize = 20.sp,
                    modifier = Modifier.padding(top = 24.dp)
                )

                Spacer(Modifier.height(20.dp))

                Row(verticalAlignment = Alignment.CenterVertically) {
                    BasicTextField(
                        value = newPlayer,
                        onValueChange = { newPlayer = it },
                        modifier = Modifier
                            .weight(1f)
                            .background(panel, RoundedCornerShape(12.dp))
                            .padding(16.dp),
                        singleLine = true,
                        textStyle = TextStyle(
                            color = Color.White,
                            fontSize = 16.sp
                        ),
                        decorationBox = { inner ->
                            Box {
                                if (newPlayer.isEmpty()) {
                                    Text("Имя игрока", color = Color.Gray)
                                }
                                inner()
                            }
                        }
                    )

                    Spacer(Modifier.width(8.dp))

                    Button(
                        onClick = {
                            val name = newPlayer.trim()
                            if (
                                name.isNotEmpty() &&
                                !players.contains(name) &&
                                players.size < 20
                            ) {
                                savePlayers(players + name)
                                newPlayer = ""
                            }
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = purple
                        )
                    ) {
                        Text("+")
                    }
                }

                Spacer(Modifier.height(20.dp))

                Text(
                    "Игроки: ${players.size}/20",
                    color = Color.LightGray
                )

                Spacer(Modifier.height(10.dp))

                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    itemsIndexed(players) { index, player ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(
                                    panel,
                                    RoundedCornerShape(14.dp)
                                )
                                .padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                "${index + 1}. $player",
                                color = Color.White,
                                modifier = Modifier.weight(1f),
                                fontSize = 17.sp
                            )

                            TextButton(
                                onClick = {
                                    savePlayers(
                                        players.filter { it != player }
                                    )
                                }
                            ) {
                                Text(
                                    "УДАЛИТЬ",
                                    color = Color(0xFFFF6B81)
                                )
                            }
                        }
                    }
                }

                Spacer(Modifier.weight(1f))

                Text(
                    "Игроки сохраняются автоматически",
                    color = Color.Gray,
                    fontSize = 12.sp
                )
            }
        }
    }
}
