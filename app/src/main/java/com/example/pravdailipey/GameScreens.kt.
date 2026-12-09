package com.example.pravdailipey

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val BG = Color(0xFF111014)
private val PURPLE = Color(0xFF9B7BFF)
private val PANEL = Color(0xFF292431)
private val WHITE = Color.White

@Composable
fun MainMenu(
    onNewGame: () -> Unit,
    onStats: () -> Unit,
    onPlayers: () -> Unit,
    onQuestions: () -> Unit,
    onRules: () -> Unit,
    onWheel: () -> Unit,
    onSettings: () -> Unit
) {
    Column(
        modifier = Modifier.fillMaxSize().background(BG).padding(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text("ПРАВДА ИЛИ ПЕЙ!", color = WHITE, fontSize = 30.sp, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(30.dp))

        val buttons = listOf(
            "НОВАЯ ИГРА" to onNewGame,
            "СТАТИСТИКА" to onStats,
            "МОИ ИГРОКИ" to onPlayers,
            "МОИ ВОПРОСЫ" to onQuestions,
            "ПРАВИЛА ИГРЫ" to onRules,
            "КОЛЕСО ФОРТУНЫ" to onWheel,
            "НАСТРОЙКИ" to onSettings
        )

        buttons.forEach { (title, action) ->
            Button(
                onClick = action,
                modifier = Modifier.fillMaxWidth().padding(vertical = 5.dp),
                colors = ButtonDefaults.buttonColors(containerColor = PANEL)
            ) {
                Text(title, color = WHITE)
            }
        }
    }
}

@Composable
fun GameScreen(
    question: GameQuestion,
    category: String,
    number: Int,
    total: Int,
    player: String,
    onAnswer: () -> Unit,
    onDrink: () -> Unit
) {
    Column(
        modifier = Modifier.fillMaxSize().background(BG).padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(category, color = PURPLE, fontSize = 20.sp, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(20.dp))
        Text("$number / $total", color = WHITE)
        Spacer(Modifier.height(20.dp))
        Text(player, color = PURPLE, fontSize = 22.sp)
        Spacer(Modifier.height(24.dp))
        Text(question.text, color = WHITE, fontSize = 24.sp)
        Spacer(Modifier.height(40.dp))

        Button(onClick = onAnswer) {
            Text("ОТВЕТИТЬ")
        }

        Spacer(Modifier.height(12.dp))

        Button(onClick = onDrink) {
            Text("ПЕЙ!")
        }
    }
}

@Composable
fun ResultsScreen(
    answers: Int,
    drinks: Int,
    onHome: () -> Unit
) {
    Column(
        modifier = Modifier.fillMaxSize().background(BG).padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text("ИГРА ОКОНЧЕНА!", color = WHITE, fontSize = 28.sp)
        Spacer(Modifier.height(24.dp))
        Text("Ответов: $answers", color = WHITE)
        Text("ПЕЙ!: $drinks", color = WHITE)
        Spacer(Modifier.height(30.dp))
        Button(onClick = onHome) {
            Text("В ГЛАВНОЕ МЕНЮ")
        }
    }
}

@Composable
fun StatsScreen(
    players: List<String>,
    stats: Map<String, PlayerStats>
) {
    Column(
        modifier = Modifier.fillMaxSize().background(BG).padding(20.dp)
    ) {
        Text("СТАТИСТИКА", color = WHITE, fontSize = 26.sp)
        LazyColumn {
            items(players) { player ->
                val stat = stats[player] ?: PlayerStats()
                Text(
                    "$player — игр: ${stat.games}, ответов: ${stat.answers}, ПЕЙ!: ${stat.drinks}",
                    color = WHITE,
                    modifier = Modifier.padding(10.dp)
                )
            }
        }
    }
}

@Composable
fun PlaceholderScreen(
    title: String,
    description: String
) {
    Column(
        modifier = Modifier.fillMaxSize().background(BG).padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(title, color = WHITE, fontSize = 26.sp)
        Spacer(Modifier.height(16.dp))
        Text(description, color = WHITE)
    }
}
