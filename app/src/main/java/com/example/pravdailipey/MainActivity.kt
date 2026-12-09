‎
‎package com.example.pravdailipey
‎
‎import android.os.Bundle
‎import android.content.Context
‎import androidx.activity.ComponentActivity
‎import androidx.activity.compose.BackHandler
‎import androidx.activity.compose.setContent
‎import androidx.compose.foundation.background
‎import androidx.compose.foundation.layout.*
‎import androidx.compose.foundation.lazy.LazyColumn
‎import androidx.compose.foundation.lazy.items
‎import androidx.compose.foundation.lazy.itemsIndexed
‎import androidx.compose.foundation.rememberScrollState
‎import androidx.compose.foundation.shape.RoundedCornerShape
‎import androidx.compose.foundation.text.BasicTextField
‎import androidx.compose.foundation.verticalScroll
‎import androidx.compose.material3.*
‎import androidx.compose.runtime.*
‎import androidx.compose.ui.Alignment
‎import androidx.compose.ui.Modifier
‎import androidx.compose.ui.graphics.Color
‎import androidx.compose.ui.text.TextStyle
‎import androidx.compose.ui.text.font.FontWeight
‎import androidx.compose.ui.unit.dp
‎import androidx.compose.ui.unit.sp
‎import androidx.compose.ui.platform.LocalContext
‎
‎private val BG = Color(0xFF111014)
‎private val PURPLE = Color(0xFF9B7BFF)
‎private val PANEL = Color(0xFF292431)
‎private val WHITE = Color.White
‎
‎data class PlayerStats(
‎    val answers: Int = 0,
‎    val drinks: Int = 0,
‎    val games: Int = 0
‎)
‎
‎data class GameRoundQuestion(
‎    val question: GameQuestion,
‎    val category: String
‎)
‎
‎private val GAME_CATEGORIES = listOf(
‎    "❤️ ОТНОШЕНИЯ",
‎    "🤫 СЕКРЕТЫ"
‎)
‎
‎class MainActivity : ComponentActivity() {
‎    override fun onCreate(savedInstanceState: Bundle?) {
‎        super.onCreate(savedInstanceState)
‎        setContent { GameApp() }
‎    }
‎}
‎
‎@Composable
‎fun GameApp() {
‎    val context = LocalContext.current
‎    val prefs = remember {
‎        context.getSharedPreferences("pip_players", Context.MODE_PRIVATE)
‎    }
‎
‎    var players by remember {
‎        mutableStateOf(
‎            prefs.getStringSet("players", emptySet())
‎                ?.toList() ?: emptyList()
‎        )
‎    }
‎
‎    var newPlayer by remember { mutableStateOf("") }
‎    var screen by remember { mutableStateOf("ГЛАВНОЕ МЕНЮ") }
‎    var showExitDialog by remember { mutableStateOf(false) }
‎    var statsRefresh by remember { mutableIntStateOf(0) }
‎
‎    var selectedPlayers by remember {
‎        mutableStateOf(setOf<String>())
‎    }
‎
‎    var selectedCategories by remember {
‎        mutableStateOf(setOf("❤️ ОТНОШЕНИЯ"))
‎    }
‎
‎    var questionDeck by remember {
‎        mutableStateOf(emptyList<GameRoundQuestion>())
‎    }
‎
‎    var questionIndex by remember { mutableIntStateOf(0) }
‎    var playerIndex by remember { mutableIntStateOf(0) }
‎
‎    var gameAnswers by remember { mutableStateOf(mapOf<String, Int>()) }
‎    var gameDrinks by remember { mutableStateOf(mapOf<String, Int>()) }
‎
‎    fun savePlayers(updated: List<String>) {
‎        players = updated
‎        prefs.edit().putStringSet("players", updated.toSet()).apply()
‎    }
‎
‎    fun loadPlayerStats(player: String): PlayerStats {
‎        return PlayerStats(
‎            answers = prefs.getInt("answers_$player", 0),
‎            drinks = prefs.getInt("drinks_$player", 0),
‎            games = prefs.getInt("games_$player", 0)
‎        )
‎    }
‎
‎    val savedStats = remember(players, statsRefresh) {
‎        players.associateWith { loadPlayerStats(it) }
‎    }
‎
‎    fun startGame() {
‎        val allQuestions = mutableListOf<GameRoundQuestion>()
‎
‎        if ("❤️ ОТНОШЕНИЯ" in selectedCategories) {
‎            Questions.relationships.forEach {
‎                allQuestions.add(
‎                    GameRoundQuestion(it, "❤️ ОТНОШЕНИЯ")
‎                )
‎            }
‎        }
‎
‎        if ("🤫 СЕКРЕТЫ" in selectedCategories) {
‎            Questions.secrets.forEach {
‎                allQuestions.add(
‎                    GameRoundQuestion(it, "🤫 СЕКРЕТЫ")
‎                )
‎            }
‎        }
‎
‎        questionDeck = allQuestions.shuffled()
‎        questionIndex = 0
‎        playerIndex = 0
‎        gameAnswers = selectedPlayers.associateWith { 0 }
‎        gameDrinks = selectedPlayers.associateWith { 0 }
‎        screen = "ИГРА"
‎    }
‎
‎    fun finishGame(
‎        answers: Map<String, Int>,
‎        drinks: Map<String, Int>
‎    ) {
‎        val editor = prefs.edit()
‎
‎        selectedPlayers.forEach { player ->
‎            val old = loadPlayerStats(player)
‎
‎            editor.putInt(
‎                "answers_$player",
‎                old.answers + (answers[player] ?: 0)
‎            )
‎
‎            editor.putInt(
‎                "drinks_$player",
‎                old.drinks + (drinks[player] ?: 0)
‎            )
‎
‎            editor.putInt(
‎                "games_$player",
‎                old.games + 1
‎            )
‎        }
‎
‎        editor.apply()
‎
‎        gameAnswers = answers
‎        gameDrinks = drinks
‎        statsRefresh++
‎        screen = "ИТОГИ"
‎    }
‎
‎    fun nextQuestion(answered: Boolean) {
‎        val currentPlayer = selectedPlayers.toList()[playerIndex]
‎
‎        val updatedAnswers = gameAnswers.toMutableMap()
‎        val updatedDrinks = gameDrinks.toMutableMap()
‎
‎        if (answered) {
‎            updatedAnswers[currentPlayer] =
‎                (updatedAnswers[currentPlayer] ?: 0) + 1
‎        } else {
‎            updatedDrinks[currentPlayer] =
‎                (updatedDrinks[currentPlayer] ?: 0) + 1
‎        }
‎
‎        if (questionIndex + 1 >= questionDeck.size) {
‎            finishGame(updatedAnswers, updatedDrinks)
‎        } else {
‎            gameAnswers = updatedAnswers
‎            gameDrinks = updatedDrinks
‎            questionIndex++
‎            playerIndex = (playerIndex + 1) % selectedPlayers.size
‎        }
‎    }
‎
‎    BackHandler(enabled = screen != "ГЛАВНОЕ МЕНЮ") {
‎        if (screen == "ИГРА") {
‎            showExitDialog = true
‎        } else {
‎            screen = "ГЛАВНОЕ МЕНЮ"
‎        }
‎    }
‎
‎    MaterialTheme {
‎        Surface(
‎            modifier = Modifier.fillMaxSize(),
‎            color = BG
‎        ) {
‎            Column(
‎                modifier = Modifier
‎                    .fillMaxSize()
‎                    .padding(20.dp)
‎            ) {
‎                if (screen != "ГЛАВНОЕ МЕНЮ") {
‎                    TextButton(
‎                        onClick = {
‎                            if (screen == "ИГРА") {
‎                                showExitDialog = true
‎                            } else {
‎                                screen = "ГЛАВНОЕ МЕНЮ"
‎                            }
‎                        }
‎                    ) {
‎                        Text("← НАЗАД", color = PURPLE)
‎                    }
‎                }
‎
‎                when (screen) {
‎                    "ГЛАВНОЕ МЕНЮ" -> {
‎                        MainMenu(onOpen = {
‎                            if (it == "НОВАЯ ИГРА") {
‎                                selectedPlayers = emptySet()
‎                            }
‎                            screen = it
‎                        })
‎                    }
‎
‎                    "МОИ ИГРОКИ" -> {
‎                        PlayersScreen(
‎                            players = players,
‎                            newPlayer = newPlayer,
‎                            onNameChange = { newPlayer = it },
‎                            onAdd = {
‎                                val name = newPlayer.trim()
‎
‎                                if (
‎                                    name.isNotEmpty() &&
‎                                    name !in players &&
‎                                    players.size < 20
‎                                ) {
‎                                    savePlayers(players + name)
‎                                    newPlayer = ""
‎                                }
‎                            },
‎                            onDelete = { player ->
‎                                savePlayers(players.filter { it != player })
‎                            }
‎                        )
‎                    }
‎
‎                    "НОВАЯ ИГРА" -> {
‎                        NewGameScreen(
‎                            players = players,
‎                            selectedPlayers = selectedPlayers,
‎                            selectedCategories = selectedCategories,
‎                            onTogglePlayer = { player ->
‎                                selectedPlayers =
‎                                    if (player in selectedPlayers) {
‎                                        selectedPlayers - player
‎                                    } else if (selectedPlayers.size < 20) {
‎                                        selectedPlayers + player
‎                                    } else {
‎                                        selectedPlayers
‎                                    }
‎                            },
‎                            onToggleCategory = { category ->
‎                                selectedCategories =
‎                                    if (category in selectedCategories) {
‎                                        selectedCategories - category
‎                                    } else {
‎                                        selectedCategories + category
‎                                    }
‎                            },
‎                            onStart = { startGame() }
‎                        )
‎                    }
‎
‎                    "ИГРА" -> {
‎                        if (questionIndex < questionDeck.size) {
‎                            val currentQuestion = questionDeck[questionIndex]
‎
‎                            GameScreen(
‎                                question = currentQuestion.question,
‎                                category = currentQuestion.category,
‎                                number = questionIndex + 1,
‎                                total = questionDeck.size,
‎                                player = selectedPlayers.toList()[playerIndex],
‎                                onAnswer = { nextQuestion(true) },
‎                                onDrink = { nextQuestion(false) }
‎                            )
‎                        }
‎                    }
‎
‎                    "ИТОГИ" -> {
‎                        ResultsScreen(
‎                            answers = gameAnswers,
‎                            drinks = gameDrinks,
‎                            onHome = { screen = "ГЛАВНОЕ МЕНЮ" }
‎                        )
‎                    }
‎
‎                    "СТАТИСТИКА" -> {
‎                        StatsScreen(
‎                            players = players,
‎                            stats = savedStats
‎                        )
‎                    }
‎
‎                    "МОИ ВОПРОСЫ" -> PlaceholderScreen(
‎                        "МОИ ВОПРОСЫ",
‎                        "Здесь появится редактор собственных вопросов."
‎                    )
‎
‎                    "ПРАВИЛА ИГРЫ" -> PlaceholderScreen(
‎                        "ПРАВИЛА ИГРЫ",
‎                        "Здесь будут правила игры."
‎                    )
‎
‎                    "КОЛЕСО ФОРТУНЫ" -> PlaceholderScreen(
‎                        "КОЛЕСО ФОРТУНЫ",
‎                        "Здесь будет колесо с редактируемыми секторами."
‎                    )
‎
‎                    "НАСТРОЙКИ" -> PlaceholderScreen(
‎                        "НАСТРОЙКИ",
‎                        "Здесь появятся настройки приложения."
‎                    )
‎                }
‎            }
‎
‎            if (showExitDialog) {
‎                AlertDialog(
‎                    onDismissRequest = { showExitDialog = false },
‎                    containerColor = PANEL,
‎                    title = {
‎                        Text("ЗАКОНЧИТЬ ИГРУ?", color = WHITE)
‎                    },
‎                    text = {
‎                        Text(
‎                            "Текущая партия будет прервана. Её результаты не сохранятся.",
‎                            color = Color.LightGray
‎                        )
‎                    },
‎                    confirmButton = {
‎                        TextButton(
‎                            onClick = {
‎                                showExitDialog = false
‎                                screen = "ГЛАВНОЕ МЕНЮ"
‎                            }
‎                        ) {
‎                            Text("ВЫЙТИ", color = PURPLE)
‎                        }
‎                    },
‎                    dismissButton = {
‎                        TextButton(
‎                            onClick = { showExitDialog = false }
‎                        ) {
‎                            Text("ПРОДОЛЖИТЬ", color = WHITE)
‎                        }
‎                    }
‎                )
‎            }
‎        }
‎    }
‎}
‎@Composable
‎fun MainMenu(onOpen: (String) -> Unit) {
‎    Column(
‎        modifier = Modifier.fillMaxSize(),
‎        horizontalAlignment = Alignment.CenterHorizontally
‎    ) {
‎        Spacer(Modifier.height(30.dp))
‎
‎        Text(
‎            "ПРАВДА",
‎            color = WHITE,
‎            fontSize = 36.sp,
‎            fontWeight = FontWeight.Black
‎        )
‎
‎        Text(
‎            "ИЛИ ПЕЙ!",
‎            color = PURPLE,
‎            fontSize = 36.sp,
‎            fontWeight = FontWeight.Black
‎        )
‎
‎        Text("П И П", color = Color.LightGray, fontSize = 15.sp)
‎
‎        Spacer(Modifier.height(38.dp))
‎
‎        val rows = listOf(
‎            listOf("НОВАЯ ИГРА", "СТАТИСТИКА"),
‎            listOf("МОИ ИГРОКИ", "МОИ ВОПРОСЫ"),
‎            listOf("ПРАВИЛА ИГРЫ", "КОЛЕСО ФОРТУНЫ")
‎        )
‎
‎        rows.forEach { row ->
‎            Row(
‎                modifier = Modifier.fillMaxWidth(),
‎                horizontalArrangement = Arrangement.spacedBy(10.dp)
‎            ) {
‎                row.forEach { item ->
‎                    MenuButton(
‎                        text = item,
‎                        modifier = Modifier.weight(1f),
‎                        onClick = { onOpen(item) }
‎                    )
‎                }
‎            }
‎
‎            Spacer(Modifier.height(12.dp))
‎        }
‎
‎        MenuButton(
‎            text = "НАСТРОЙКИ",
‎            modifier = Modifier.fillMaxWidth(),
‎            onClick = { onOpen("НАСТРОЙКИ") }
‎        )
‎
‎        Spacer(Modifier.weight(1f))
‎
‎        Text(
‎            "ВЫБИРАЙ. ОТВЕЧАЙ. ИГРАЙ.",
‎            color = Color.Gray,
‎            fontSize = 11.sp
‎        )
‎
‎        Spacer(Modifier.height(15.dp))
‎    }
‎}
‎
‎@Composable
‎fun MenuButton(
‎    text: String,
‎    modifier: Modifier = Modifier,
‎    onClick: () -> Unit
‎) {
‎    Button(
‎        onClick = onClick,
‎        modifier = modifier.height(76.dp),
‎        shape = RoundedCornerShape(16.dp),
‎        colors = ButtonDefaults.buttonColors(
‎            containerColor = PANEL
‎        )
‎    ) {
‎        Text(
‎            text,
‎            color = WHITE,
‎            fontSize = 12.sp,
‎            fontWeight = FontWeight.Bold
‎        )
‎    }
‎}
‎
‎@Composable
‎fun PlayersScreen(
‎    players: List<String>,
‎    newPlayer: String,
‎    onNameChange: (String) -> Unit,
‎    onAdd: () -> Unit,
‎    onDelete: (String) -> Unit
‎) {
‎    Column(modifier = Modifier.fillMaxSize()) {
‎        Text(
‎            "МОИ ИГРОКИ",
‎            color = PURPLE,
‎            fontSize = 26.sp,
‎            fontWeight = FontWeight.Bold
‎        )
‎
‎        Spacer(Modifier.height(20.dp))
‎
‎        Row(verticalAlignment = Alignment.CenterVertically) {
‎            BasicTextField(
‎                value = newPlayer,
‎                onValueChange = onNameChange,
‎                modifier = Modifier
‎                    .weight(1f)
‎                    .background(PANEL, RoundedCornerShape(12.dp))
‎                    .padding(16.dp),
‎                singleLine = true,
‎                textStyle = TextStyle(
‎                    color = WHITE,
‎                    fontSize = 16.sp
‎                ),
‎                decorationBox = { inner ->
‎                    Box {
‎                        if (newPlayer.isEmpty()) {
‎                            Text("Имя игрока", color = Color.Gray)
‎                        }
‎                        inner()
‎                    }
‎                }
‎            )
‎
‎            Spacer(Modifier.width(8.dp))
‎
‎            Button(
‎                onClick = onAdd,
‎                colors = ButtonDefaults.buttonColors(
‎                    containerColor = PURPLE
‎                )
‎            ) {
‎                Text("+", fontSize = 22.sp)
‎            }
‎        }
‎
‎        Spacer(Modifier.height(20.dp))
‎
‎        Text(
‎            "ИГРОКИ: ${players.size}/20",
‎            color = Color.LightGray
‎        )
‎
‎        Spacer(Modifier.height(12.dp))
‎
‎        LazyColumn(
‎            verticalArrangement = Arrangement.spacedBy(10.dp)
‎        ) {
‎            itemsIndexed(players) { index, player ->
‎                Row(
‎                    modifier = Modifier
‎                        .fillMaxWidth()
‎                        .background(PANEL, RoundedCornerShape(14.dp))
‎                        .padding(12.dp),
‎                    verticalAlignment = Alignment.CenterVertically
‎                ) {
‎                    Text(
‎                        "${index + 1}. $player",
‎                        color = WHITE,
‎                        modifier = Modifier.weight(1f),
‎                        fontSize = 16.sp
‎                    )
‎
‎                    TextButton(
‎                        onClick = { onDelete(player) }
‎                    ) {
‎                        Text("УДАЛИТЬ", color = Color(0xFFFF6B81))
‎                    }
‎                }
‎            }
‎        }
‎
‎        Spacer(Modifier.weight(1f))
‎
‎        Text(
‎            "Игроки сохраняются автоматически",
‎            color = Color.Gray,
‎            fontSize = 12.sp
‎        )
‎    }
‎}
‎
‎@Composable
‎fun NewGameScreen(
‎    players: List<String>,
‎    selectedPlayers: Set<String>,
‎    selectedCategories: Set<String>,
‎    onTogglePlayer: (String) -> Unit,
‎    onToggleCategory: (String) -> Unit,
‎    onStart: () -> Unit
‎) {
‎    Column(
‎        modifier = Modifier
‎            .fillMaxSize()
‎            .verticalScroll(rememberScrollState())
‎    ) {
‎        Text(
‎            "НОВАЯ ИГРА",
‎            color = PURPLE,
‎            fontSize = 27.sp,
‎            fontWeight = FontWeight.Black
‎        )
‎
‎        Spacer(Modifier.height(10.dp))
‎
‎        Text(
‎            "ВЫБЕРИ ИГРОКОВ",
‎            color = WHITE,
‎            fontSize = 17.sp,
‎            fontWeight = FontWeight.Bold
‎        )
‎
‎        Text(
‎            "Выбрано: ${selectedPlayers.size}/20",
‎            color = Color.Gray
‎        )
‎
‎        Spacer(Modifier.height(12.dp))
‎
‎        if (players.isEmpty()) {
‎            Text(
‎                "У тебя пока нет игроков. Добавь минимум двух в разделе «МОИ ИГРОКИ».",
‎                color = Color.LightGray
‎            )
‎        } else {
‎            players.forEach { player ->
‎                Row(
‎                    modifier = Modifier
‎                        .fillMaxWidth()
‎                        .padding(vertical = 5.dp)
‎                        .background(PANEL, RoundedCornerShape(12.dp))
‎                        .padding(10.dp),
‎                    verticalAlignment = Alignment.CenterVertically
‎                ) {
‎                    Checkbox(
‎                        checked = player in selectedPlayers,
‎                        onCheckedChange = { onTogglePlayer(player) },
‎                        colors = CheckboxDefaults.colors(
‎                            checkedColor = PURPLE
‎                        )
‎                    )
‎
‎                    Text(player, color = WHITE)
‎                }
‎            }
‎        }
‎
‎        Spacer(Modifier.height(25.dp))
‎
‎        Text(
‎            "ВЫБЕРИ КАТЕГОРИИ",
‎            color = WHITE,
‎            fontSize = 17.sp,
‎            fontWeight = FontWeight.Bold
‎        )
‎
‎        Text(
‎            "Можно выбрать несколько категорий",
‎            color = Color.Gray,
‎            fontSize = 12.sp
‎        )
‎
‎        Spacer(Modifier.height(10.dp))
‎
‎        GAME_CATEGORIES.forEach { category ->
‎            val questionCount = when (category) {
‎                "❤️ ОТНОШЕНИЯ" -> Questions.relationships.size
‎                "🤫 СЕКРЕТЫ" -> Questions.secrets.size
‎                else -> 0
‎            }
‎
‎            Row(
‎                modifier = Modifier
‎                    .fillMaxWidth()
‎                    .padding(vertical = 5.dp)
‎                    .background(PANEL, RoundedCornerShape(14.dp))
‎                    .padding(12.dp),
‎                verticalAlignment = Alignment.CenterVertically
‎            ) {
‎                Checkbox(
‎                    checked = category in selectedCategories,
‎                    onCheckedChange = {
‎                        onToggleCategory(category)
‎                    },
‎                    colors = CheckboxDefaults.colors(
‎                        checkedColor = PURPLE
‎                    )
‎                )
‎
‎                Column(modifier = Modifier.weight(1f)) {
‎                    Text(
‎                        category,
‎                        color = PURPLE,
‎                        fontSize = 15.sp,
‎                        fontWeight = FontWeight.Bold
‎                    )
‎
‎                    Text(
‎                        "$questionCount вопросов",
‎                        color = Color.LightGray,
‎                        fontSize = 12.sp
‎                    )
‎                }
‎            }
‎        }
‎
‎        Spacer(Modifier.height(25.dp))
‎
‎        Button(
‎            onClick = onStart,
‎            enabled = selectedPlayers.size >= 2 &&
‎                selectedCategories.isNotEmpty(),
‎            modifier = Modifier
‎                .fillMaxWidth()
‎                .height(60.dp),
‎            colors = ButtonDefaults.buttonColors(
‎                containerColor = PURPLE,
‎                disabledContainerColor = PANEL
‎            ),
‎            shape = RoundedCornerShape(16.dp)
‎        ) {
‎            Text(
‎                "НАЧАТЬ ИГРУ",
‎                color = WHITE,
‎                fontWeight = FontWeight.Bold
‎            )
‎        }
‎
‎        if (selectedPlayers.size < 2) {
‎            Spacer(Modifier.height(8.dp))
‎
‎            Text(
‎                "Для начала игры выбери минимум двух игроков",
‎                color = Color.Gray,
‎                fontSize = 12.sp
‎            )
‎        }
‎
‎        if (selectedCategories.isEmpty()) {
‎            Spacer(Modifier.height(8.dp))
‎
‎            Text(
‎                "Выбери хотя бы одну категорию",
‎                color = Color.Gray,
‎                fontSize = 12.sp
‎            )
‎        }
‎    }
‎}
‎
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
        modifier = Modifier.fillMaxSize(),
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
    answers: Map<String, Int>,
    drinks: Map<String, Int>,
    onHome: () -> Unit
) {
    val maxAnswers = answers.values.maxOrNull() ?: 0
    val maxDrinks = drinks.values.maxOrNull() ?: 0

    val honestWinners = answers
        .filterValues { it == maxAnswers }
        .keys
        .joinToString(", ")

    val drinkWinners = drinks
        .filterValues { it == maxDrinks }
        .keys
        .joinToString(", ")

    Column(
        modifier = Modifier
            .fillMaxSize()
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

        Text("🏆 САМЫЙ ЧЕСТНЫЙ", color = PURPLE, fontSize = 19.sp)

        Text(
            honestWinners.ifEmpty { "Нет данных" },
            color = WHITE,
            fontSize = 22.sp,
            fontWeight = FontWeight.Bold
        )

        Text("Ответов: $maxAnswers", color = Color.LightGray)

        Spacer(Modifier.height(25.dp))

        Text("🍻 САМЫЙ ПЬЯНЫЙ", color = PURPLE, fontSize = 19.sp)

        Text(
            drinkWinners.ifEmpty { "Нет данных" },
            color = WHITE,
            fontSize = 22.sp,
            fontWeight = FontWeight.Bold
        )

        Text("Нажатий «ПЕЙ!»: $maxDrinks", color = Color.LightGray)

        Spacer(Modifier.height(25.dp))

        Text(
            "СТАТИСТИКА ПАРТИИ",
            color = WHITE,
            fontWeight = FontWeight.Bold
        )

        answers.keys.forEach { player ->
            Spacer(Modifier.height(10.dp))

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(PANEL, RoundedCornerShape(12.dp))
                    .padding(12.dp),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(player, color = WHITE)

                Text(
                    "Ответы: ${answers[player] ?: 0}  •  ПЕЙ: ${drinks[player] ?: 0}",
                    color = Color.LightGray
                )
            }
        }

        Spacer(Modifier.height(30.dp))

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
fun StatsScreen(
    players: List<String>,
    stats: Map<String, PlayerStats>
) {
    Column(modifier = Modifier.fillMaxSize()) {
        Text(
            "СТАТИСТИКА ИГРОКОВ",
            color = PURPLE,
            fontSize = 25.sp,
            fontWeight = FontWeight.Bold
        )

        Spacer(Modifier.height(15.dp))

        if (players.isEmpty()) {
            Text("Пока нет игроков.", color = Color.LightGray)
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

                        Text(
                            "Сыграно партий: ${data.games}",
                            color = Color.LightGray
                        )

                        Text(
                            "Ответов: ${data.answers}",
                            color = Color.LightGray
                        )

                        Text(
                            "Нажатий «ПЕЙ!»: ${data.drinks}",
                            color = Color.LightGray
                        )
                    }
                }
            }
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
