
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.platform.LocalContext

private val BG = Color(0xFF111014)
private val PURPLE = Color(0xFF9B7BFF)
private val PANEL = Color(0xFF292431)
private val WHITE = Color.White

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
    var screen by remember { mutableStateOf("ГЛАВНОЕ МЕНЮ") }

    var selectedPlayers by remember { mutableStateOf(setOf<String>()) }
    var questionDeck by remember {
        mutableStateOf(emptyList<GameQuestion>())
    }
    var questionIndex by remember { mutableIntStateOf(0) }
    var playerIndex by remember { mutableIntStateOf(0) }
    var answerCount by remember { mutableIntStateOf(0) }
    var drinkCount by remember { mutableIntStateOf(0) }

    fun savePlayers(updated: List<String>) {
        players = updated
        prefs.edit().putStringSet("players", updated.toSet()).apply()
    }

    fun startGame() {
        questionDeck = Questions.relationships.shuffled()
        questionIndex = 0
        playerIndex = 0
        answerCount = 0
        drinkCount = 0
        screen = "ИГРА"
    }

    fun nextQuestion(answered: Boolean) {
        if (answered) {
            answerCount++
        } else {
            drinkCount++
        }

        questionIndex++
        playerIndex = (playerIndex + 1) % selectedPlayers.size
    }

    MaterialTheme {
        Surface(
            modifier = Modifier.fillMaxSize(),
            color = BG
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(20.dp)
            ) {
                if (screen != "ГЛАВНОЕ МЕНЮ") {
                    TextButton(
                        onClick = {
                            screen = if (screen == "ИТОГИ") {
                                "ГЛАВНОЕ МЕНЮ"
                            } else {
                                "НОВАЯ ИГРА"
                            }
                        }
                    ) {
                        Text("← НАЗАД", color = PURPLE)
                    }
                }

                when (screen) {
                    "ГЛАВНОЕ МЕНЮ" -> {
                        MainMenu(onOpen = {
                            if (it == "НОВАЯ ИГРА") {
                                selectedPlayers = emptySet()
                            }
                            screen = it
                        })
                    }

                    "МОИ ИГРОКИ" -> {
                        PlayersScreen(
                            players = players,
                            newPlayer = newPlayer,
                            onNameChange = { newPlayer = it },
                            onAdd = {
                                val name = newPlayer.trim()
                                if (
                                    name.isNotEmpty() &&
                                    name !in players &&
                                    players.size < 20
                                ) {
                                    savePlayers(players + name)
                                    newPlayer = ""
                                }
                            },
                            onDelete = { player ->
                                savePlayers(players.filter { it != player })
                            }
                        )
                    }

                    "НОВАЯ ИГРА" -> {
                        NewGameScreen(
                            players = players,
                            selectedPlayers = selectedPlayers,
                            onToggle = { player ->
                                selectedPlayers =
                                    if (player in selectedPlayers) {
                                        selectedPlayers - player
                                    } else if (selectedPlayers.size < 20) {
                                        selectedPlayers + player
                                    } else {
                                        selectedPlayers
                                    }
                            },
                            onStart = { startGame() }
                        )
                    }

                    "ИГРА" -> {
                        if (questionIndex < questionDeck.size) {
                            GameScreen(
                                question = questionDeck[questionIndex],
                                number = questionIndex + 1,
                                total = questionDeck.size,
                                player = selectedPlayers.toList()[playerIndex],
                                onAnswer = { nextQuestion(true) },
                                onDrink = { nextQuestion(false) }
                            )
                        } else {
                            screen = "ИТОГИ"
                        }
                    }

                    "ИТОГИ" -> {
                        ResultsScreen(
                            answerCount = answerCount,
                            drinkCount = drinkCount,
                            onHome = { screen = "ГЛАВНОЕ МЕНЮ" }
                        )
                    }

                    "СТАТИСТИКА" -> PlaceholderScreen(
                        "СТАТИСТИКА",
                        "Здесь будет статистика игроков и итоги партий."
                    )

                    "МОИ ВОПРОСЫ" -> PlaceholderScreen(
                        "МОИ ВОПРОСЫ",
                        "Здесь появится редактор собственных вопросов."
                    )

                    "ПРАВИЛА ИГРЫ" -> PlaceholderScreen(
                        "ПРАВИЛА ИГРЫ",
                        "Здесь будут правила игры."
                    )

                    "КОЛЕСО ФОРТУНЫ" -> PlaceholderScreen(
                        "КОЛЕСО ФОРТУНЫ",
                        "Здесь будет колесо с редактируемыми секторами."
                    )

                    "НАСТРОЙКИ" -> PlaceholderScreen(
                        "НАСТРОЙКИ",
                        "Здесь появятся настройки приложения."
                    )
                }
            }
        }
    }
}

@Composable
fun MainMenu(onOpen: (String) -> Unit) {
    Column(
        modifier = Modifier.fillMaxSize(),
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

        Text("П И П", color = Color.LightGray, fontSize = 15.sp)

        Spacer(Modifier.height(38.dp))

        val rows = listOf(
            listOf("НОВАЯ ИГРА", "СТАТИСТИКА"),
            listOf("МОИ ИГРОКИ", "МОИ ВОПРОСЫ"),
            listOf("ПРАВИЛА ИГРЫ", "КОЛЕСО ФОРТУНЫ")
        )

        rows.forEach { row ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                row.forEach { item ->
                    MenuButton(
                        text = item,
                        modifier = Modifier.weight(1f),
                        onClick = { onOpen(item) }
                    )
                }
            }
            Spacer(Modifier.height(12.dp))
        }

        MenuButton(
            text = "НАСТРОЙКИ",
            modifier = Modifier.fillMaxWidth(),
            onClick = { onOpen("НАСТРОЙКИ") }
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
            fontWeight = FontWeight.Bold
        )
    }
}

@Composable
fun PlayersScreen(
    players: List<String>,
    newPlayer: String,
    onNameChange: (String) -> Unit,
    onAdd: () -> Unit,
    onDelete: (String) -> Unit
) {
    Column(modifier = Modifier.fillMaxSize()) {
        Text(
            "МОИ ИГРОКИ",
            color = PURPLE,
            fontSize = 26.sp,
            fontWeight = FontWeight.Bold
        )

        Spacer(Modifier.height(20.dp))

        Row(verticalAlignment = Alignment.CenterVertically) {
            BasicTextField(
                value = newPlayer,
                onValueChange = onNameChange,
                modifier = Modifier
                    .weight(1f)
                    .background(PANEL, RoundedCornerShape(12.dp))
                    .padding(16.dp),
                singleLine = true,
                textStyle = TextStyle(
                    color = WHITE,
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
                onClick = onAdd,
                colors = ButtonDefaults.buttonColors(
                    containerColor = PURPLE
                )
            ) {
                Text("+", fontSize = 22.sp)
            }
        }

        Spacer(Modifier.height(20.dp))

        Text(
            "ИГРОКИ: ${players.size}/20",
            color = Color.LightGray
        )

        Spacer(Modifier.height(12.dp))

        LazyColumn(
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            itemsIndexed(players) { index, player ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(PANEL, RoundedCornerShape(14.dp))
                        .padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        "${index + 1}. $player",
                        color = WHITE,
                        modifier = Modifier.weight(1f),
                        fontSize = 16.sp
                    )

                    TextButton(
                        onClick = { onDelete(player) }
                    ) {
                        Text("УДАЛИТЬ", color = Color(0xFFFF6B81))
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

@Composable
fun NewGameScreen(
    players: List<String>,
    selectedPlayers: Set<String>,
    onToggle: (String) -> Unit,
    onStart: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
    ) {
        Text(
            "НОВАЯ ИГРА",
            color = PURPLE,
            fontSize = 27.sp,
            fontWeight = FontWeight.Black
        )

        Spacer(Modifier.height(10.dp))

        Text(
            "ВЫБЕРИ ИГРОКОВ",
            color = WHITE,
            fontSize = 17.sp,
            fontWeight = FontWeight.Bold
        )

        Text(
            "Выбрано: ${selectedPlayers.size}/20",
            color = Color.Gray
        )

        Spacer(Modifier.height(12.dp))

        if (players.isEmpty()) {
            Text(
                "У тебя пока нет игроков. Добавь минимум двух в разделе «МОИ ИГРОКИ».",
                color = Color.LightGray
            )
        } else {
            players.forEach { player ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 5.dp)
                        .background(PANEL, RoundedCornerShape(12.dp))
                        .padding(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Checkbox(
                        checked = player in selectedPlayers,
                        onCheckedChange = { onToggle(player) },
                        colors = CheckboxDefaults.colors(
                            checkedColor = PURPLE
                        )
                    )
                    Text(player, color = WHITE)
                }
            }
        }

        Spacer(Modifier.height(25.dp))

        Text(
            "КАТЕГОРИЯ",
            color = WHITE,
            fontSize = 17.sp,
            fontWeight = FontWeight.Bold
        )

        Spacer(Modifier.height(10.dp))

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(PANEL, RoundedCornerShape(14.dp))
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                "❤️ ОТНОШЕНИЯ",
                color = PURPLE,
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold
            )
            Spacer(Modifier.weight(1f))
            Text("50 вопросов", color = Color.LightGray)
        }

        Spacer(Modifier.height(25.dp))

        Button(
            onClick = onStart,
            enabled = selectedPlayers.size >= 2,
            modifier = Modifier
                .fillMaxWidth()
                .height(60.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = PURPLE,
                disabledContainerColor = PANEL
            ),
            shape = RoundedCornerShape(16.dp)
        ) {
            Text(
                "НАЧАТЬ ИГРУ",
                color = WHITE,
                fontWeight = FontWeight.Bold
            )
        }

        if (selectedPlayers.size < 2) {
            Spacer(Modifier.height(8.dp))
            Text(
                "Для начала игры выбери минимум двух игроков",
                color = Color.Gray,
                fontSize = 12.sp
            )
        }
    }
}

@Composable
fun GameScreen(
    question: GameQuestion,
    number: Int,
    total: Int,
    player: String,
    onAnswer: () -> Unit,
    onDrink: () -> Unit
) {
    Column(
        modifier = Modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            "❤️ ОТНОШЕНИЯ",
            color = PURPLE,
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold
        )

        Spacer(Modifier.height(20.dp))

        Text(
            "ВОПРОС $number ИЗ $total",
            color = Color.Gray,
            fontSize = 13.sp
        )

        Spacer(Modifier.height(30.dp))

        Text(
            "СЕЙЧАС ХОДИТ",
            color = Color.Gray,
            fontSize = 12.sp
        )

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
                fontWeight = FontWeight.Medium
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
    answerCount: Int,
    drinkCount: Int,
    onHome: () -> Unit
) {
    Column(
        modifier = Modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            "ПАРТИЯ ЗАВЕРШЕНА!",
            color = PURPLE,
            fontSize = 27.sp,
            fontWeight = FontWeight.Black
        )

        Spacer(Modifier.height(30.dp))

        Text(
            "ОТВЕТОВ: $answerCount",
            color = WHITE,
            fontSize = 20.sp
        )

        Spacer(Modifier.height(12.dp))

        Text(
            "НАЖАТИЙ «ПЕЙ!»: $drinkCount",
            color = WHITE,
            fontSize = 20.sp
        )

        Spacer(Modifier.height(35.dp))

        Button(
            onClick = onHome,
            colors = ButtonDefaults.buttonColors(
                containerColor = PURPLE
            )
        ) {
            Text("В ГЛАВНОЕ МЕНЮ", color = WHITE)
        }
    }
}

@Composable
fun PlaceholderScreen(title: String, description: String) {
    Column(
        modifier = Modifier
            .fillMaxSize()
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
            fontSize = 16.sp
        )

        Spacer(Modifier.height(20.dp))

        Text(
            "РАЗДЕЛ В РАЗРАБОТКЕ",
            color = Color.Gray,
            fontSize = 12.sp
        )
    }
}
