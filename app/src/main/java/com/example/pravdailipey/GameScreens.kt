package com.example.pravdailipey

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val BG = Color(0xFF111014)
private val CARD = Color(0xFF292431)
private val PURPLE = Color(0xFF9B7BFF)
private val LIGHT_PURPLE = Color(0xFFB69AFF)

// ГЛАВНОЕ МЕНЮ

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
    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(BG)
    ) {
        val buttonHeight = (maxHeight * 0.105f).coerceIn(64.dp, 86.dp)
        val settingsHeight = (buttonHeight * 1.12f).coerceIn(76.dp, 100.dp)

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 20.dp, vertical = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceAround
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "ПРАВДА",
                    color = PURPLE,
                    fontSize = 38.sp,
                    fontWeight = FontWeight.Black,
                    textAlign = TextAlign.Center
                )

                Text(
                    text = "ИЛИ ПЕЙ!",
                    color = Color.White,
                    fontSize = 38.sp,
                    fontWeight = FontWeight.Black,
                    textAlign = TextAlign.Center
                )
            }

            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    MenuImageButton(
                        image = R.drawable.game,
                        description = "Новая игра",
                        modifier = Modifier.weight(1f),
                        height = buttonHeight,
                        imageScale = 1.5f,
                        onClick = onNewGame
                    )

                    MenuImageButton(
                        image = R.drawable.players,
                        description = "Игроки",
                        modifier = Modifier.weight(1f),
                        height = buttonHeight,
                        imageScale = 1.5f,
                        onClick = onPlayers
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    MenuImageButton(
                        image = R.drawable.questions,
                        description = "Мои вопросы",
                        modifier = Modifier.weight(1f),
                        height = buttonHeight,
                        imageScale = 1.5f,
                        onClick = onQuestions
                    )

                    MenuImageButton(
                        image = R.drawable.wheel,
                        description = "Колесо фортуны",
                        modifier = Modifier.weight(1f),
                        height = buttonHeight,
                        imageScale = 1.5f,
                        onClick = onWheel
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    MenuImageButton(
                        image = R.drawable.statistics,
                        description = "Статистика",
                        modifier = Modifier.weight(1f),
                        height = buttonHeight,
                        imageScale = 1.5f,
                        onClick = onStats
                    )

                    MenuImageButton(
                        image = R.drawable.rules,
                        description = "Правила игры",
                        modifier = Modifier.weight(1f),
                        height = buttonHeight,
                        imageScale = 1.5f,
                        onClick = onRules
                    )
                }
            }

            MenuImageButton(
                image = R.drawable.settings,
                description = "Настройки",
                modifier = Modifier.fillMaxWidth(),
                height = settingsHeight,
                imageScale = 1.15f,
                onClick = onSettings
            )
        }
    }
}

// КНОПКИ ГЛАВНОГО МЕНЮ

@Composable
private fun MenuImageButton(
    image: Int,
    description: String,
    modifier: Modifier = Modifier,
    height: Dp = 86.dp,
    imageScale: Float = 1.5f,
    onClick: () -> Unit
) {
    val interactionSource = remember { MutableInteractionSource() }

    Box(
        modifier = modifier.height(height),
        contentAlignment = Alignment.Center
    ) {
        Image(
            painter = painterResource(id = image),
            contentDescription = description,
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight()
                .graphicsLayer {
                    scaleX = imageScale
                    scaleY = imageScale
                }
                .clickable(
                    interactionSource = interactionSource,
                    indication = null,
                    role = Role.Button,
                    onClick = onClick
                ),
            contentScale = ContentScale.FillBounds
        )
    }
}

// ИГРОВОЙ ЭКРАН

@Composable
fun GameScreen(
    question: GameQuestion,
    category: String,
    number: Int,
    total: Int,
    player: String,
    onAnswer: () -> Unit,
    onDrink: () -> Unit,
    isCustomQuestion: Boolean = false,
    textColor: Color = Color.White
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(BG)
            .padding(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = "ВОПРОС $number / $total",
            color = LIGHT_PURPLE,
            fontSize = 15.sp,
            fontWeight = FontWeight.Bold
        )

        Spacer(Modifier.height(20.dp))

        Text(
            text = player,
            color = Color.White,
            fontSize = 27.sp,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center
        )

        Spacer(Modifier.height(12.dp))

        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(
                containerColor = CARD
            )
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(22.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = category,
                    color = if (isCustomQuestion) textColor else PURPLE,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold
                )

                Spacer(Modifier.height(20.dp))

                Text(
                    text = question.text,
                    color = if (isCustomQuestion) textColor else Color.White,
                    fontSize = 23.sp,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center,
                    lineHeight = 30.sp
                )
            }
        }

        Spacer(Modifier.height(30.dp))

        Button(
            onClick = onAnswer,
            modifier = Modifier
                .fillMaxWidth()
                .height(58.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = PURPLE
            )
        ) {
            Text(
                "ОТВЕТИТЬ",
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold
            )
        }

        Spacer(Modifier.height(12.dp))

        Button(
            onClick = onDrink,
            modifier = Modifier
                .fillMaxWidth()
                .height(58.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = Color(0xFF8E303B)
            )
        ) {
            Text(
                "ПЕЙ!",
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

// ЭКРАН ИТОГОВ

@Composable
fun ResultsScreen(
    answers: Map<String, Int>,
    drinks: Map<String, Int>,
    onHome: () -> Unit
) {
    val allPlayers = (answers.keys + drinks.keys).distinct()

    val mostHonest = answers.maxByOrNull { it.value }
    val mostDrunk = drinks.maxByOrNull { it.value }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(BG)
            .padding(20.dp)
    ) {
        Text(
            text = "ИТОГИ ИГРЫ",
            color = Color.White,
            fontSize = 28.sp,
            fontWeight = FontWeight.Bold
        )

        Spacer(Modifier.height(20.dp))

        LazyColumn(
            modifier = Modifier.weight(1f)
        ) {
            item {
                if (mostHonest != null) {
                    NominationCard(
                        title = "🏆 САМЫЙ ЧЕСТНЫЙ",
                        player = mostHonest.key,
                        score = "Ответов: ${mostHonest.value}"
                    )
                }

                if (mostDrunk != null) {
                    NominationCard(
                        title = "🍹 САМЫЙ ПЬЯНЫЙ",
                        player = mostDrunk.key,
                        score = "Нажатий «ПЕЙ!»: ${mostDrunk.value}"
                    )
                }

                Spacer(Modifier.height(12.dp))

                Text(
                    text = "СТАТИСТИКА ИГРОКОВ",
                    color = PURPLE,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold
                )

                Spacer(Modifier.height(8.dp))
            }

            items(allPlayers) { player ->
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 5.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = CARD
                    )
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp)
                    ) {
                        Text(
                            player,
                            color = Color.White,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold
                        )

                        Text(
                            "Ответов: ${answers[player] ?: 0}",
                            color = Color.LightGray
                        )

                        Text(
                            "Нажатий «ПЕЙ!»: ${drinks[player] ?: 0}",
                            color = Color.LightGray
                        )
                    }
                }
            }
        }

        Button(
            onClick = onHome,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("В ГЛАВНОЕ МЕНЮ")
        }
    }
}

@Composable
private fun NominationCard(
    title: String,
    player: String,
    score: String
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp),
        colors = CardDefaults.cardColors(
            containerColor = CARD
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                title,
                color = LIGHT_PURPLE,
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold
            )

            Spacer(Modifier.height(8.dp))

            Text(
                player,
                color = Color.White,
                fontSize = 23.sp,
                fontWeight = FontWeight.Bold
            )

            Text(
                score,
                color = Color.LightGray,
                fontSize = 14.sp
            )
        }
    }
}

// СТАТИСТИКА

@Composable
fun StatsScreen(
    players: List<String>,
    stats: Map<String, PlayerStats>
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(BG)
            .padding(20.dp)
    ) {
        Text(
            text = "СТАТИСТИКА",
            color = Color.White,
            fontSize = 28.sp,
            fontWeight = FontWeight.Bold
        )

        Spacer(Modifier.height(20.dp))

        if (players.isEmpty()) {
            Text(
                text = "Пока нет добавленных игроков.",
                color = Color.LightGray,
                fontSize = 16.sp
            )
        } else {
            LazyColumn {
                items(players) { player ->
                    val playerStats = stats[player] ?: PlayerStats()

                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 6.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = CARD
                        )
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp)
                        ) {
                            Text(
                                player,
                                color = Color.White,
                                fontSize = 20.sp,
                                fontWeight = FontWeight.Bold
                            )

                            Spacer(Modifier.height(8.dp))

                            Text(
                                "Сыграно игр: ${playerStats.games}",
                                color = Color.LightGray
                            )

                            Text(
                                "Дано ответов: ${playerStats.answers}",
                                color = Color.LightGray
                            )

                            Text(
                                "Нажатий «ПЕЙ!»: ${playerStats.drinks}",
                                color = Color.LightGray
                            )
                        }
                    }
                }
            }
        }
    }
}

// ЗАГЛУШКА ДЛЯ НАСТРОЕК

@Composable
fun PlaceholderScreen(
    title: String,
    description: String
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(BG)
            .padding(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = title,
            color = Color.White,
            fontSize = 26.sp,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center
        )

        Spacer(Modifier.height(16.dp))

        Text(
            text = description,
            color = Color.LightGray,
            fontSize = 16.sp,
            textAlign = TextAlign.Center
        )
    }
}

// ПРАВИЛА ИГРЫ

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
            .background(BG)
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
                        containerColor = CARD
                    )
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp)
                    ) {
                        Text(
                            text = section.first,
                            color = LIGHT_PURPLE,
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
