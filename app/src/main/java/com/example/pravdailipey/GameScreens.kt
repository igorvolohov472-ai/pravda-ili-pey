
package com.example.pravdailipey

import android.os.Bundle
import android.content.Context
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.platform.LocalContext

data class PlayerStats(
    val answers: Int = 0,
    val drinks: Int = 0,
    val games: Int = 0
)

data class GameRoundQuestion(
    val question: GameQuestion,
    val category: String
)

private val GAME_CATEGORIES = listOf(
    "❤️ ОТНОШЕНИЯ",
    "🤫 СЕКРЕТЫ",
    "👥 ДРУЗЬЯ",
    "🔞 ПОШЛЫЕ 18+",
    "🔥 ЖЁСТКИЕ",
    "😂 СМЕШНЫЕ",
    "☠️ ПОЛНЫЙ ПИЗДЕЦ"
)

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
    val context = LocalContext.current

    val prefs = remember {
        context.getSharedPreferences("pip_players", Context.MODE_PRIVATE)
    }

    val players = remember {
        mutableStateListOf<String>().apply {
            addAll(prefs.getStringSet("players", emptySet()) ?: emptySet())
        }
    }

    val customWheels = remember {
        mutableStateListOf<CustomWheel>().apply {
            addAll(CustomWheelStorage.load(context))
        }
    }

    val customCategories = remember {
        mutableStateListOf<CustomCategory>().apply {
            addAll(CustomQuestionStorage.load(context))
        }
    }

    var screen by remember { mutableStateOf("ГЛАВНОЕ МЕНЮ") }

    var wheelFromGame by remember { mutableStateOf(false) }

    var selectedWheelId by remember { mutableStateOf<String?>(null) }

    var showWheelPrompt by remember { mutableStateOf(false) }
    var showWheelPicker by remember { mutableStateOf(false) }
    var returnToWheelPicker by remember { mutableStateOf(false) }

    var selectedPlayers by remember {
        mutableStateOf(setOf<String>())
    }

    var selectedCategories by remember {
        mutableStateOf(setOf("❤️ ОТНОШЕНИЯ"))
    }

    var questionDeck by remember {
        mutableStateOf(listOf<GameRoundQuestion>())
    }

    var questionIndex by remember { mutableIntStateOf(0) }

    var gameAnswers by remember {
        mutableStateOf<Map<String, Int>>(emptyMap())
    }

    var gameDrinks by remember {
        mutableStateOf<Map<String, Int>>(emptyMap())
    }

    var savedStats by remember {
        mutableStateOf<Map<String, PlayerStats>>(emptyMap())
    }

    var showExitDialog by remember { mutableStateOf(false) }

    val selectedWheel = customWheels.find {
        it.id == selectedWheelId
    }

    fun savePlayers() {
        prefs.edit()
            .putStringSet("players", players.toSet())
            .apply()
    }

    fun saveCustomWheels() {
        CustomWheelStorage.save(context, customWheels.toList())
    }

    fun addCustomWheel(name: String) {
        val cleanName = name.trim()

        if (
            cleanName.isNotBlank() &&
            customWheels.none {
                it.name.equals(cleanName, ignoreCase = true)
            }
        ) {
            customWheels.add(CustomWheel(name = cleanName))
            saveCustomWheels()
        }
    }

    fun renameCustomWheel(id: String, name: String) {
        val cleanName = name.trim()
        val index = customWheels.indexOfFirst { it.id == id }

        if (
            index >= 0 &&
            cleanName.isNotBlank() &&
            customWheels.none {
                it.id != id &&
                    it.name.equals(cleanName, ignoreCase = true)
            }
        ) {
            customWheels[index] =
                customWheels[index].copy(name = cleanName)
            saveCustomWheels()
        }
    }

    fun deleteCustomWheel(id: String) {
        customWheels.removeAll { it.id == id }

        if (selectedWheelId == id) {
            selectedWheelId = null
        }

        saveCustomWheels()
    }

    fun addDrinkToWheel(id: String, drink: String) {
        val index = customWheels.indexOfFirst { it.id == id }
        val cleanDrink = drink.trim()

        if (index >= 0 && cleanDrink.isNotBlank()) {
            val wheel = customWheels[index]

            if (
                wheel.drinks.size < 30 &&
                wheel.drinks.none {
                    it.equals(cleanDrink, ignoreCase = true)
                }
            ) {
                customWheels[index] = wheel.copy(
                    drinks = wheel.drinks + cleanDrink
                )
                saveCustomWheels()
            }
        }
    }

    fun removeDrinkFromWheel(id: String, drinkIndex: Int) {
        val index = customWheels.indexOfFirst { it.id == id }

        if (index >= 0) {
            val wheel = customWheels[index]

            if (drinkIndex in wheel.drinks.indices) {
                val updated = wheel.drinks.toMutableList()
                updated.removeAt(drinkIndex)

                customWheels[index] = wheel.copy(
                    drinks = updated
                )
                saveCustomWheels()
            }
        }
    }

    fun saveCustomCategories() {
        CustomQuestionStorage.save(context, customCategories.toList())
    }

    fun addCustomCategory(name: String, color: Long) {
        val cleanName = name.trim()

        if (
            cleanName.isNotBlank() &&
            customCategories.none {
                it.name.equals(cleanName, ignoreCase = true)
            }
        ) {
            customCategories.add(
                CustomCategory(name = cleanName, color = color)
            )
            saveCustomCategories()
        }
    }

    fun renameCustomCategory(id: String, name: String) {
        val cleanName = name.trim()
        val index = customCategories.indexOfFirst { it.id == id }

        if (
            index >= 0 &&
            cleanName.isNotBlank() &&
            customCategories.none {
                it.id != id &&
                    it.name.equals(cleanName, ignoreCase = true)
            }
        ) {
            customCategories[index] =
                customCategories[index].copy(name = cleanName)
            saveCustomCategories()
        }
    }

    fun changeCustomCategoryColor(id: String, color: Long) {
        val index = customCategories.indexOfFirst { it.id == id }

        if (index >= 0) {
            customCategories[index] =
                customCategories[index].copy(color = color)
            saveCustomCategories()
        }
    }

    fun deleteCustomCategory(id: String) {
        customCategories.removeAll { it.id == id }
        selectedCategories = selectedCategories - "custom:$id"
        saveCustomCategories()
    }

    fun addCustomQuestion(categoryId: String, question: String) {
        val cleanQuestion = question.trim()
        val index = customCategories.indexOfFirst {
            it.id == categoryId
        }

        if (index >= 0 && cleanQuestion.isNotBlank()) {
            val category = customCategories[index]

            customCategories[index] = category.copy(
                questions = category.questions + cleanQuestion
            )

            saveCustomCategories()
        }
    }

    fun editCustomQuestion(
        categoryId: String,
        questionIndex: Int,
        question: String
    ) {
        val cleanQuestion = question.trim()
        val categoryPosition = customCategories.indexOfFirst {
            it.id == categoryId
        }

        if (categoryPosition >= 0 && cleanQuestion.isNotBlank()) {
            val category = customCategories[categoryPosition]

            if (questionIndex in category.questions.indices) {
                val updatedQuestions = category.questions.toMutableList()
                updatedQuestions[questionIndex] = cleanQuestion

                customCategories[categoryPosition] =
                    category.copy(questions = updatedQuestions)

                saveCustomCategories()
            }
        }
    }

    fun deleteCustomQuestion(
        categoryId: String,
        questionIndex: Int
    ) {
        val categoryPosition = customCategories.indexOfFirst {
            it.id == categoryId
        }

        if (categoryPosition >= 0) {
            val category = customCategories[categoryPosition]

            if (questionIndex in category.questions.indices) {
                val updatedQuestions = category.questions.toMutableList()
                updatedQuestions.removeAt(questionIndex)

                customCategories[categoryPosition] =
                    category.copy(questions = updatedQuestions)

                saveCustomCategories()
            }
        }
    }

    fun prepareGame() {
        val deck = mutableListOf<GameRoundQuestion>()

        if ("❤️ ОТНОШЕНИЯ" in selectedCategories) {
            Questions.relationships.forEach {
                deck.add(GameRoundQuestion(it, "❤️ ОТНОШЕНИЯ"))
            }
        }

        if ("🤫 СЕКРЕТЫ" in selectedCategories) {
            Questions.secrets.forEach {
                deck.add(GameRoundQuestion(it, "🤫 СЕКРЕТЫ"))
            }
        }

        if ("👥 ДРУЗЬЯ" in selectedCategories) {
            Questions.friends.forEach {
                deck.add(GameRoundQuestion(it, "👥 ДРУЗЬЯ"))
            }
        }

        if ("🔞 ПОШЛЫЕ 18+" in selectedCategories) {
            Questions.spicy.forEach {
                deck.add(GameRoundQuestion(it, "🔞 ПОШЛЫЕ 18+"))
            }
        }

        if ("🔥 ЖЁСТКИЕ" in selectedCategories) {
            Questions.hard.forEach {
                deck.add(GameRoundQuestion(it, "🔥 ЖЁСТКИЕ"))
            }
        }

        if ("😂 СМЕШНЫЕ" in selectedCategories) {
            Questions.funny.forEach {
                deck.add(GameRoundQuestion(it, "😂 СМЕШНЫЕ"))
            }
        }

        if ("☠️ ПОЛНЫЙ ПИЗДЕЦ" in selectedCategories) {
            Questions.fullPizdec.forEach {
                deck.add(GameRoundQuestion(it, "☠️ ПОЛНЫЙ ПИЗДЕЦ"))
            }
        }

        customCategories
            .filter { "custom:${it.id}" in selectedCategories }
            .forEach { category ->
                category.questions.forEach { questionText ->
                    deck.add(
                        GameRoundQuestion(
                            GameQuestion(
                                id = 100000 + deck.size,
                                text = questionText
                            ),
                            category.name
                        )
                    )
                }
            }

        if (deck.isEmpty() || selectedPlayers.size < 2) {
            return
        }

        questionDeck = deck.shuffled()
        questionIndex = 0

        gameAnswers = selectedPlayers.associateWith { 0 }
        gameDrinks = selectedPlayers.associateWith { 0 }

        selectedWheelId = null
        showWheelPrompt = true
    }

    fun startGameWithoutWheel() {
        selectedWheelId = null
        showWheelPrompt = false
        showWheelPicker = false
        screen = "ИГРА"
    }

    fun startGameWithWheel(id: String) {
        val wheel = customWheels.find { it.id == id }

        if (wheel != null && wheel.drinks.isNotEmpty()) {
            selectedWheelId = id
            showWheelPrompt = false
            showWheelPicker = false
            screen = "ИГРА"
        }
    }

    fun finishGame() {
        selectedPlayers.forEach { player ->
            val old = savedStats[player] ?: PlayerStats()

            savedStats = savedStats + (
                player to old.copy(
                    answers = old.answers + (gameAnswers[player] ?: 0),
                    drinks = old.drinks + (gameDrinks[player] ?: 0),
                    games = old.games + 1
                )
            )
        }

        screen = "ИТОГИ"
    }

    fun nextQuestion(answered: Boolean) {
        val playerList = selectedPlayers.toList()

        if (playerList.isEmpty() || questionDeck.isEmpty()) {
            return
        }

        val player = playerList[questionIndex % playerList.size]

        if (answered) {
            gameAnswers = gameAnswers + (
                player to ((gameAnswers[player] ?: 0) + 1)
            )
        } else {
            gameDrinks = gameDrinks + (
                player to ((gameDrinks[player] ?: 0) + 1)
            )
        }

        if (questionIndex + 1 >= questionDeck.size) {
            finishGame()
        } else {
            questionIndex++
        }
    }

    fun leaveWheel() {
        if (wheelFromGame) {
            screen = "ИГРА"
        } else {
            screen = "ГЛАВНОЕ МЕНЮ"
        }
    }

    fun completeWheel() {
        if (wheelFromGame) {
            wheelFromGame = false
            nextQuestion(false)

            if (screen != "ИТОГИ") {
                screen = "ИГРА"
            }
        } else {
            screen = "ГЛАВНОЕ МЕНЮ"
        }
    }

    BackHandler {
        when {
            showWheelPicker -> {
                showWheelPicker = false
                showWheelPrompt = true
            }

            showWheelPrompt -> {
                showWheelPrompt = false
            }

            screen == "ИГРА" -> {
                showExitDialog = true
            }

            screen == "КОЛЕСО ФОРТУНЫ" -> {
                leaveWheel()
            }

            screen == "ГЛАВНОЕ МЕНЮ" -> {
                showExitDialog = true
            }

            else -> {
                screen = "ГЛАВНОЕ МЕНЮ"
            }
        }
    }

    MaterialTheme {
        Surface(
            modifier = Modifier.fillMaxSize(),
            color = Color(0xFF111014)
        ) {
            when (screen) {

                "ГЛАВНОЕ МЕНЮ" -> {
                    MainMenu(
                        onNewGame = {
                            screen = "НОВАЯ ИГРА"
                        },
                        onStats = {
                            screen = "СТАТИСТИКА"
                        },
                        onPlayers = {
                            screen = "ИГРОКИ"
                        },
                        onQuestions = {
                            screen = "МОИ ВОПРОСЫ"
                        },
                        onRules = {
                            screen = "ПРАВИЛА ИГРЫ"
                        },
                        onWheel = {
                            wheelFromGame = false
                            returnToWheelPicker = false
                            screen = "КОЛЕСО ФОРТУНЫ"
                        },
                        onSettings = {
                            screen = "НАСТРОЙКИ"
                        }
                    )
                }

                "ИГРОКИ" -> {
                    PlayersScreen(
                        players = players.toList(),
                        onAdd = { name ->
                            if (
                                name.isNotBlank() &&
                                players.size < 20 &&
                                name !in players
                            ) {
                                players.add(name)
                                savePlayers()
                            }
                        },
                        onRemove = { name ->
                            players.remove(name)
                            selectedPlayers = selectedPlayers - name
                            savePlayers()
                        },
                        onBack = {
                            screen = "ГЛАВНОЕ МЕНЮ"
                        }
                    )
                }

                "НОВАЯ ИГРА" -> {
                    NewGameScreen(
                        players = players.toList(),
                        selectedPlayers = selectedPlayers,
                        selectedCategories = selectedCategories,
                        customCategories = customCategories.toList(),
                        onTogglePlayer = { name ->
                            selectedPlayers =
                                if (name in selectedPlayers) {
                                    selectedPlayers - name
                                } else {
                                    selectedPlayers + name
                                }
                        },
                        onToggleCategory = { category ->
                            selectedCategories =
                                if (category in selectedCategories) {
                                    selectedCategories - category
                                } else {
                                    selectedCategories + category
                                }
                        },
                        onStart = {
                            prepareGame()
                        },
                        onBack = {
                            screen = "ГЛАВНОЕ МЕНЮ"
                        }
                    )
                }

                "ИГРА" -> {
                    if (questionDeck.isNotEmpty()) {
                        val current = questionDeck[questionIndex]
                        val playerList = selectedPlayers.toList()

                        if (playerList.isNotEmpty()) {
                            val currentPlayer =
                                playerList[questionIndex % playerList.size]

                            GameScreen(
                                question = current.question,
                                category = current.category,
                                number = questionIndex + 1,
                                total = questionDeck.size,
                                player = currentPlayer,
                                onAnswer = {
                                    nextQuestion(true)
                                },
                                onDrink = {
                                    if (
                                        selectedWheel != null &&
                                        selectedWheel.drinks.isNotEmpty()
                                    ) {
                                        wheelFromGame = true
                                        screen = "КОЛЕСО ФОРТУНЫ"
                                    } else {
                                        nextQuestion(false)
                                    }
                                }
                            )
                        }
                    }
                }

                "КОЛЕСО ФОРТУНЫ" -> {
                    if (wheelFromGame) {
                        WheelScreen(
                            drinks = selectedWheel?.drinks ?: emptyList(),
                            onBack = {
                                leaveWheel()
                            },
                            onNext = {
                                completeWheel()
                            }
                        )
                    } else {
                        WheelSettingsScreen(
                            wheels = customWheels.toList(),
                            onAddWheel = { name ->
                                addCustomWheel(name)
                            },
                            onRenameWheel = { id, name ->
                                renameCustomWheel(id, name)
                            },
                            onDeleteWheel = { id ->
                                deleteCustomWheel(id)
                            },
                            onAddDrink = { id, drink ->
                                addDrinkToWheel(id, drink)
                            },
                            onRemoveDrink = { id, index ->
                                removeDrinkFromWheel(id, index)
                            },
                            onBack = {
                                if (returnToWheelPicker) {
                                    returnToWheelPicker = false
                                    screen = "НОВАЯ ИГРА"
                                    showWheelPicker = true
                                } else {
                                    screen = "ГЛАВНОЕ МЕНЮ"
                                }
                            }
                        )
                    }
                }

                "ИТОГИ" -> {
                    ResultsScreen(
                        answers = gameAnswers,
                        drinks = gameDrinks,
                        onHome = {
                            screen = "ГЛАВНОЕ МЕНЮ"
                        }
                    )
                }

                "СТАТИСТИКА" -> {
                    StatsScreen(
                        players = players.toList(),
                        stats = savedStats
                    )
                }

                "МОИ ВОПРОСЫ" -> {
                    CustomQuestionsScreen(
                        categories = customCategories.toList(),
                        onAddCategory = { name, color ->
                            addCustomCategory(name, color)
                        },
                        onRenameCategory = { id, name ->
                            renameCustomCategory(id, name)
                        },
                        onChangeCategoryColor = { id, color ->
                            changeCustomCategoryColor(id, color)
                        },
                        onDeleteCategory = { id ->
                            deleteCustomCategory(id)
                        },
                        onAddQuestion = { categoryId, question ->
                            addCustomQuestion(categoryId, question)
                        },
                        onEditQuestion = { categoryId, index, question ->
                            editCustomQuestion(categoryId, index, question)
                        },
                        onDeleteQuestion = { categoryId, index ->
                            deleteCustomQuestion(categoryId, index)
                        },
                        onBack = {
                            screen = "ГЛАВНОЕ МЕНЮ"
                        }
                    )
                }

                "ПРАВИЛА ИГРЫ" -> {
                    RulesScreen(
                        onBack = {
                            screen = "ГЛАВНОЕ МЕНЮ"
                        }
                    )
                }

                "НАСТРОЙКИ" -> {
                    PlaceholderScreen(
                        title = "НАСТРОЙКИ",
                        description = "Дополнительные настройки появятся здесь."
                    )
                }
            }

            if (showWheelPrompt) {
                AlertDialog(
                    onDismissRequest = {
                        showWheelPrompt = false
                        startGameWithoutWheel()
                    },
                    title = {
                        Text("КОЛЕСО ФОРТУНЫ")
                    },
                    text = {
                        Text("Хотели бы добавить колесо фортуны?")
                    },
                    confirmButton = {
                        TextButton(
                            onClick = {
                                showWheelPrompt = false
                                showWheelPicker = true
                            }
                        ) {
                            Text("ДА")
                        }
                    },
                    dismissButton = {
                        TextButton(
                            onClick = {
                                startGameWithoutWheel()
                            }
                        ) {
                            Text("НЕТ")
                        }
                    }
                )
            }

            if (showWheelPicker) {
                AlertDialog(
                    onDismissRequest = {
                        showWheelPicker = false
                        showWheelPrompt = true
                    },
                    title = {
                        Text("ВЫБЕРИ КОЛЕСО")
                    },
                    text = {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(max = 400.dp)
                        ) {
                            if (customWheels.isEmpty()) {
                                Text(
                                    "У тебя пока нет сохранённых колёс.",
                                    modifier = Modifier.padding(vertical = 8.dp)
                                )
                            }

                            LazyColumn {
                                items(customWheels) { wheel ->
                                    Card(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(vertical = 4.dp),
                                        onClick = {
                                            startGameWithWheel(wheel.id)
                                        },
                                        colors = CardDefaults.cardColors(
                                            containerColor = Color(0xFF292431)
                                        )
                                    ) {
                                        Column(
                                            modifier = Modifier.padding(12.dp)
                                        ) {
                                            Text(
                                                wheel.name,
                                                color = Color.White,
                                                fontWeight = FontWeight.Bold
                                            )
                                            Text(
                                                "Напитков: ${wheel.drinks.size}",
                                                color = Color.LightGray
                                            )

                                            if (wheel.drinks.isEmpty()) {
                                                Text(
                                                    "Добавь напитки в редакторе",
                                                    color = Color(0xFFFF9B9B)
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    },
                    confirmButton = {
                        TextButton(
                            onClick = {
                                showWheelPicker = false
                                returnToWheelPicker = true
                                wheelFromGame = false
                                screen = "КОЛЕСО ФОРТУНЫ"
                            }
                        ) {
                            Text("ДОБАВИТЬ НОВОЕ КОЛЕСО")
                        }
                    },
                    dismissButton = {
                        TextButton(
                            onClick = {
                                showWheelPicker = false
                                showWheelPrompt = true
                            }
                        ) {
                            Text("НАЗАД")
                        }
                    }
                )
            }

            if (showExitDialog) {
                AlertDialog(
                    onDismissRequest = {
                        showExitDialog = false
                    },
                    title = {
                        Text("Выйти из игры?")
                    },
                    text = {
                        Text(
                            "Ты действительно хочешь вернуться в главное меню?"
                        )
                    },
                    confirmButton = {
                        TextButton(
                            onClick = {
                                showExitDialog = false
                                wheelFromGame = false
                                selectedWheelId = null
                                screen = "ГЛАВНОЕ МЕНЮ"
                            }
                        ) {
                            Text("ДА")
                        }
                    },
                    dismissButton = {
                        TextButton(
                            onClick = {
                                showExitDialog = false
                            }
                        ) {
                            Text("НЕТ")
                        }
                    }
                )
            }
        }
    }
}

@Composable
fun PlayersScreen(
    players: List<String>,
    onAdd: (String) -> Unit,
    onRemove: (String) -> Unit,
    onBack: () -> Unit
) {
    var name by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF111014))
            .padding(20.dp)
    ) {
        Text(
            "МОИ ИГРОКИ",
            color = Color.White,
            fontSize = 26.sp,
            fontWeight = FontWeight.Bold
        )

        Spacer(Modifier.height(20.dp))

        OutlinedTextField(
            value = name,
            onValueChange = { name = it },
            label = { Text("Имя игрока") },
            modifier = Modifier.fillMaxWidth()
        )

        Button(
            onClick = {
                onAdd(name.trim())
                name = ""
            },
            enabled = name.isNotBlank() && players.size < 20,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("ДОБАВИТЬ ИГРОКА")
        }

        Spacer(Modifier.height(20.dp))

        LazyColumn(
            modifier = Modifier.weight(1f)
        ) {
            items(players) { player ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 6.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(player, color = Color.White)

                    TextButton(
                        onClick = { onRemove(player) }
                    ) {
                        Text("УДАЛИТЬ")
                    }
                }
            }
        }

        Button(
            onClick = onBack,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("НАЗАД")
        }
    }
}

@Composable
fun NewGameScreen(
    players: List<String>,
    selectedPlayers: Set<String>,
    selectedCategories: Set<String>,
    customCategories: List<CustomCategory>,
    onTogglePlayer: (String) -> Unit,
    onToggleCategory: (String) -> Unit,
    onStart: () -> Unit,
    onBack: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF111014))
            .padding(20.dp)
    ) {
        Text(
            "НОВАЯ ИГРА",
            color = Color.White,
            fontSize = 26.sp,
            fontWeight = FontWeight.Bold
        )

        Spacer(Modifier.height(16.dp))

        Text(
            "ВЫБЕРИ ИГРОКОВ",
            color = Color(0xFF9B7BFF)
        )

        LazyColumn(
            modifier = Modifier.weight(1f)
        ) {
            items(players) { player ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 5.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Checkbox(
                        checked = player in selectedPlayers,
                        onCheckedChange = {
                            onTogglePlayer(player)
                        }
                    )

                    Text(player, color = Color.White)
                }
            }
        }

        Divider(color = Color.DarkGray)

        Spacer(Modifier.height(12.dp))

        Text(
            "ВЫБЕРИ КАТЕГОРИИ",
            color = Color(0xFF9B7BFF)
        )

        GAME_CATEGORIES.forEach { category ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Checkbox(
                    checked = category in selectedCategories,
                    onCheckedChange = {
                        onToggleCategory(category)
                    }
                )

                Text(category, color = Color.White)

                Spacer(Modifier.weight(1f))

                val count = when (category) {
                    "❤️ ОТНОШЕНИЯ" -> Questions.relationships.size
                    "🤫 СЕКРЕТЫ" -> Questions.secrets.size
                    "👥 ДРУЗЬЯ" -> Questions.friends.size
                    "🔞 ПОШЛЫЕ 18+" -> Questions.spicy.size
                    "🔥 ЖЁСТКИЕ" -> Questions.hard.size
                    "😂 СМЕШНЫЕ" -> Questions.funny.size
                    "☠️ ПОЛНЫЙ ПИЗДЕЦ" -> Questions.fullPizdec.size
                    else -> 0
                }

                Text("$count", color = Color.LightGray)
            }
        }

        if (customCategories.isNotEmpty()) {
            Spacer(Modifier.height(10.dp))

            Text(
                "МОИ КАТЕГОРИИ",
                color = Color(0xFF9B7BFF),
                fontWeight = FontWeight.Bold
            )

            customCategories.forEach { category ->
                val categoryKey = "custom:${category.id}"

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Checkbox(
                        checked = categoryKey in selectedCategories,
                        onCheckedChange = {
                            onToggleCategory(categoryKey)
                        }
                    )

                    Text(
                        text = category.name,
                        color = Color(category.color),
                        modifier = Modifier.weight(1f)
                    )

                    Text(
                        "${category.questions.size}",
                        color = Color.LightGray
                    )
                }
            }
        }

        Spacer(Modifier.height(16.dp))

        Text(
            "Игроков выбрано: ${selectedPlayers.size}",
            color = Color.White
        )

        Text(
            "Категорий выбрано: ${selectedCategories.size}",
            color = Color.White
        )

        Button(
            onClick = onStart,
            enabled = selectedPlayers.size >= 2 &&
                selectedCategories.isNotEmpty(),
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("НАЧАТЬ ИГРУ")
        }

        TextButton(
            onClick = onBack,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("НАЗАД")
        }
    }
}

@Composable
fun RulesScreen(
    onBack: () -> Unit
) {
    val rules = listOf(
        "1. ПОДГОТОВКА" to listOf(
            "Соберите компанию минимум из двух игроков.",
            "Добавьте имена всех участников.",
            "Выберите категории вопросов.",
            "По желанию подключите колесо фортуны."
        ),
        "2. КАК ИГРАТЬ" to listOf(
            "Игроки ходят по очереди.",
            "На экране появляется вопрос.",
            "Отвечайте честно или выбирайте «ПЕЙ!».",
            "Не хотите отвечать — можете отказаться от вопроса."
        ),
        "3. ГЛАВНЫЙ ЗАКОН" to listOf(
            "Не заставляйте других игроков отвечать.",
            "Не высмеивайте человека за честный ответ.",
            "Не подглядывайте в будущие вопросы.",
            "Не меняйте правила в свою пользу."
        ),
        "4. КОЛЕСО ФОРТУНЫ" to listOf(
            "Если колесо подключено, кнопка «ПЕЙ!» запускает его.",
            "Выполняйте выпавшее задание только по собственному желанию."
        ),
        "5. УВАЖЕНИЕ И БЕЗОПАСНОСТЬ" to listOf(
            "Любой игрок может отказаться от вопроса или задания.",
            "Алкоголь можно заменить безалкогольным напитком.",
            "Не нужно пить залпом или соревноваться в количестве выпитого.",
            "Если кто-то хочет остановиться, не давите на него."
        ),
        "6. САМОЕ ГЛАВНОЕ" to listOf(
            "Игра создана для весёлой компании, неожиданных признаний и хорошего настроения.",
            "Не воспринимайте всё слишком серьёзно и уважайте друг друга!"
        )
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF111014))
            .padding(20.dp)
    ) {
        Text(
            text = "ПРАВИЛА ИГРЫ",
            color = Color.White,
            fontSize = 26.sp,
            fontWeight = FontWeight.Bold
        )

        Spacer(Modifier.height(16.dp))

        LazyColumn(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(rules) { section ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(
                        containerColor = Color(0xFF292431)
                    )
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp)
                    ) {
                        Text(
                            text = section.first,
                            color = Color(0xFFB69AFF),
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold
                        )

                        Spacer(Modifier.height(10.dp))

                        section.second.forEach { rule ->
                            Text(
                                text = "• $rule",
                                color = Color.White,
                                fontSize = 15.sp,
                                lineHeight = 22.sp,
                                modifier = Modifier.padding(bottom = 7.dp)
                            )
                        }
                    }
                }
            }
        }

        Spacer(Modifier.height(12.dp))

        Button(
            onClick = onBack,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("НАЗАД")
        }
    }
}
