
package com.example.pravdailipey

import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val BG = Color(0xFF111014)
private val PURPLE = Color(0xFF9B7BFF)
private val PANEL = Color(0xFF292431)
private val WHITE = Color.White
private val GRAY = Color.LightGray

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
        modifier = Modifier
            .fillMaxSize()
            .background(BG),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(Modifier.height(30.dp))

        Text(
            "ПРАВДА",
            color = WHITE,
            fontSize = 36.sp,
            fontWeight = FontWeight.Black
        )

        Text(
            "ИЛИ ПЕЙ!",
            color = PURPLE,
            fontSize = 36.sp,
            fontWeight = FontWeight.Black
        )

        Text("П И П", color = GRAY, fontSize = 15.sp)

        Spacer(Modifier.height(38.dp))

        val rows = listOf(
            listOf("НОВАЯ ИГРА" to onNewGame, "СТАТИСТИКА" to onStats),
            listOf("МОИ ИГРОКИ" to onPlayers, "МОИ ВОПРОСЫ" to onQuestions),
            listOf("ПРАВИЛА ИГРЫ" to onRules, "КОЛЕСО ФОРТУНЫ" to onWheel)
        )

        rows.forEach { row ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                row.forEach { (title, action) ->
                    MenuButton(
                        text = title,
                        modifier = Modifier.weight(1f),
                        onClick = action
                    )
                }
            }
            Spacer(Modifier.height(12.dp))
        }

        MenuButton(
            text = "НАСТРОЙКИ",
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 4.dp),
            onClick = onSettings
        )

        Spacer(Modifier.weight(1f))

        Text(
            "ВЫБИРАЙ. ОТВЕЧАЙ. ИГРАЙ.",
            color = Color.Gray,
            fontSize = 11.sp
        )

        Spacer(Modifier.height(15.dp))
    }
}

@Composable
fun MenuButton(
    text: String,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Button(
        onClick = onClick,
        modifier = modifier.height(76.dp),
        shape = RoundedCornerShape(16.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = PANEL
        )
    ) {
        Text(
            text,
            color = WHITE,
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center
        )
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
        modifier = Modifier
            .fillMaxSize()
            .background(BG),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            category,
            color = PURPLE,
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold
        )

        Spacer(Modifier.height(20.dp))

        Text(
            "ВОПРОС $number ИЗ $total",
            color = GRAY,
            fontSize = 13.sp
        )

        Spacer(Modifier.height(30.dp))

        Text("СЕЙЧАС ХОДИТ", color = GRAY, fontSize = 12.sp)

        Text(
            player,
            color = WHITE,
            fontSize = 25.sp,
            fontWeight = FontWeight.Bold
        )

        Spacer(Modifier.height(35.dp))

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(PANEL, RoundedCornerShape(22.dp))
                .padding(24.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                question.text,
                color = WHITE,
                fontSize = 22.sp,
                fontWeight = FontWeight.Medium,
                textAlign = TextAlign.Center
            )
        }

        Spacer(Modifier.height(35.dp))

        Button(
            onClick = onAnswer,
            modifier = Modifier
                .fillMaxWidth()
                .height(58.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = PURPLE
            ),
            shape = RoundedCornerShape(15.dp)
        ) {
            Text(
                "ОТВЕТИТЬ",
                color = WHITE,
                fontWeight = FontWeight.Bold
            )
        }

        Spacer(Modifier.height(12.dp))

        OutlinedButton(
            onClick = onDrink,
            modifier = Modifier
                .fillMaxWidth()
                .height(58.dp),
            shape = RoundedCornerShape(15.dp)
        ) {
            Text(
                "ПЕЙ!",
                color = PURPLE,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
fun ResultsScreen(
    answers: Map<String, Int>,
    drinks: Map<String, Int>,
    onHome: () -> Unit
) {
    val maxAnswers = answers.values.maxOrNull() ?: 0
    val maxDrinks = drinks.values.maxOrNull() ?: 0

    val honestWinners = answers
        .filter { it.value == maxAnswers }
        .keys
        .joinToString(", ")

    val drinkWinners = drinks
        .filter { it.value == maxDrinks }
        .keys
        .joinToString(", ")

    Column(
    modifier = Modifier
        .fillMaxSize()
        .background(BG)
        .padding(horizontal = 4.dp)
        .verticalScroll(rememberScrollState()),
    horizontalAlignment = Alignment.CenterHorizontally
) {
        Spacer(Modifier.height(20.dp))

        Text(
            "ПАРТИЯ ЗАВЕРШЕНА!",
            color = PURPLE,
            fontSize = 27.sp,
            fontWeight = FontWeight.Black
        )

        Spacer(Modifier.height(25.dp))

        NominationCard(
            emoji = "🏆",
            title = "САМЫЙ ЧЕСТНЫЙ",
            winner = honestWinners.ifEmpty { "Нет данных" },
            detail = "Ответов: $maxAnswers"
        )

        Spacer(Modifier.height(15.dp))

        NominationCard(
            emoji = "🍻",
            title = "САМЫЙ ПЬЯНЫЙ",
            winner = drinkWinners.ifEmpty { "Нет данных" },
            detail = "Нажатий «ПЕЙ!»: $maxDrinks"
        )

        Spacer(Modifier.height(25.dp))

        Text(
            "СТАТИСТИКА ПАРТИИ",
            color = WHITE,
            fontWeight = FontWeight.Bold,
            fontSize = 18.sp
        )

        Spacer(Modifier.height(12.dp))

        answers.keys.forEach { player ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 5.dp)
                    .background(PANEL, RoundedCornerShape(12.dp))
                    .padding(12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    player,
                    color = WHITE,
                    fontWeight = FontWeight.Bold
                )

                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        "Ответы: ${answers[player] ?: 0}",
                        color = GRAY,
                        fontSize = 12.sp
                    )
                    Text(
                        "ПЕЙ!: ${drinks[player] ?: 0}",
                        color = PURPLE,
                        fontSize = 12.sp
                    )
                }
            }
        }

        Spacer(Modifier.height(25.dp))

        Button(
            onClick = onHome,
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = PURPLE
            ),
            shape = RoundedCornerShape(15.dp)
        ) {
            Text("В ГЛАВНОЕ МЕНЮ", color = WHITE)
        }

        Spacer(Modifier.height(20.dp))
    }
}

@Composable
fun NominationCard(
    emoji: String,
    title: String,
    winner: String,
    detail: String
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(PANEL, RoundedCornerShape(20.dp))
            .padding(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(emoji, fontSize = 35.sp)

        Spacer(Modifier.height(8.dp))

        Text(
            title,
            color = PURPLE,
            fontSize = 17.sp,
            fontWeight = FontWeight.Bold
        )

        Spacer(Modifier.height(10.dp))

        Text(
            winner,
            color = WHITE,
            fontSize = 21.sp,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center
        )

        Spacer(Modifier.height(6.dp))

        Text(detail, color = GRAY, fontSize = 13.sp)
    }
}

@Composable
fun StatsScreen(
    players: List<String>,
    stats: Map<String, PlayerStats>
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(BG)
    ) {
        Text(
            "СТАТИСТИКА ИГРОКОВ",
            color = PURPLE,
            fontSize = 25.sp,
            fontWeight = FontWeight.Bold
        )

        Spacer(Modifier.height(15.dp))

        if (players.isEmpty()) {
            Text("Пока нет игроков.", color = GRAY)
        } else {
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(players) { player ->
                    val data = stats[player] ?: PlayerStats()

                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(PANEL, RoundedCornerShape(14.dp))
                            .padding(16.dp)
                    ) {
                        Text(
                            player,
                            color = WHITE,
                            fontSize = 19.sp,
                            fontWeight = FontWeight.Bold
                        )

                        Spacer(Modifier.height(8.dp))

                        Text("Сыграно партий: ${data.games}", color = GRAY)
                        Text("Ответов: ${data.answers}", color = GRAY)
                        Text("Нажатий «ПЕЙ!»: ${data.drinks}", color = GRAY)
                    }
                }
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
        modifier = Modifier
            .fillMaxSize()
            .background(BG)
            .padding(top = 35.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            title,
            color = PURPLE,
            fontSize = 25.sp,
            fontWeight = FontWeight.Bold
        )

        Spacer(Modifier.height(25.dp))

        Text(
            description,
            color = WHITE,
            fontSize = 16.sp,
            textAlign = TextAlign.Center
        )

        Spacer(Modifier.height(20.dp))

        Text(
            "РАЗДЕЛ В РАЗРАБОТКЕ",
            color = Color.Gray,
            fontSize = 12.sp
        )
    }
}
