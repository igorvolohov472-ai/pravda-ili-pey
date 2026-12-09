
package com.example.pravdailipey

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val CustomBG = Color(0xFF111014)
private val CustomPanel = Color(0xFF292431)
private val CustomPurple = Color(0xFF9B7BFF)
private val CustomWhite = Color.White
private val CustomGray = Color.LightGray

private val CategoryColors = listOf(
    0xFF9B7BFF,
    0xFFFF5C8A,
    0xFF4FC3F7,
    0xFF66BB6A,
    0xFFFFB74D,
    0xFFFF7043,
    0xFFBA68C8,
    0xFF26A69A
)

@Composable
fun CustomQuestionsScreen(
    categories: List<CustomCategory>,
    onAddCategory: (String, Long) -> Unit,
    onRenameCategory: (String, String) -> Unit,
    onChangeCategoryColor: (String, Long) -> Unit,
    onDeleteCategory: (String) -> Unit,
    onAddQuestion: (String, String) -> Unit,
    onEditQuestion: (String, Int, String) -> Unit,
    onDeleteQuestion: (String, Int) -> Unit,
    onBack: () -> Unit
) {
    var expandedCategory by remember {
        mutableStateOf<String?>(null)
    }

    var showCategoryDialog by remember {
        mutableStateOf(false)
    }

    var categoryToRename by remember {
        mutableStateOf<CustomCategory?>(null)
    }

    var categoryToDelete by remember {
        mutableStateOf<CustomCategory?>(null)
    }

    var questionCategory by remember {
        mutableStateOf<String?>(null)
    }

    var editingQuestionIndex by remember {
        mutableIntStateOf(-1)
    }

    var questionToDelete by remember {
        mutableStateOf<Pair<String, Int>?>(null)
    }

    var categoryName by remember {
        mutableStateOf("")
    }

    var selectedColor by remember {
        mutableLongStateOf(CategoryColors.first())
    }

    var questionText by remember {
        mutableStateOf("")
    }

    val editingCategory = categories.firstOrNull {
        it.id == categoryToRename?.id
    }

    val editingQuestion = categories
        .firstOrNull { it.id == questionCategory }
        ?.questions
        ?.getOrNull(editingQuestionIndex)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(CustomBG)
            .padding(16.dp)
    ) {
        Text(
            "МОИ ВОПРОСЫ",
            color = CustomPurple,
            fontSize = 27.sp,
            fontWeight = FontWeight.Black
        )

        Spacer(Modifier.height(8.dp))

        Text(
            "Создавай собственные категории и вопросы",
            color = CustomGray,
            fontSize = 13.sp
        )

        Spacer(Modifier.height(18.dp))

        Button(
            onClick = {
                categoryName = ""
                selectedColor = CategoryColors.first()
                showCategoryDialog = true
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = CustomPurple
            ),
            shape = RoundedCornerShape(14.dp)
        ) {
            Text(
                "＋ СОЗДАТЬ КАТЕГОРИЮ",
                color = CustomWhite,
                fontWeight = FontWeight.Bold
            )
        }

        Spacer(Modifier.height(16.dp))

        if (categories.isEmpty()) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    "Пока нет собственных категорий.\nСоздай первую!",
                    color = CustomGray,
                    textAlign = TextAlign.Center,
                    fontSize = 16.sp
                )
            }
        } else {
            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(
                    items = categories,
                    key = { it.id }
                ) { category ->

                    val categoryColor = Color(category.color)
                    val expanded = expandedCategory == category.id

                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(
                                CustomPanel,
                                RoundedCornerShape(16.dp)
                            )
                            .padding(14.dp)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    expandedCategory =
                                        if (expanded) null else category.id
                                },
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(12.dp)
                                    .background(
                                        categoryColor,
                                        RoundedCornerShape(50)
                                    )
                            )

                            Spacer(Modifier.width(10.dp))

                            Column(
                                modifier = Modifier.weight(1f)
                            ) {
                                Text(
                                    category.name,
                                    color = CustomWhite,
                                    fontSize = 17.sp,
                                    fontWeight = FontWeight.Bold
                                )

                                Text(
                                    "Вопросов: ${category.questions.size}",
                                    color = CustomGray,
                                    fontSize = 12.sp
                                )
                            }

                            Text(
                                if (expanded) "▲" else "▼",
                                color = categoryColor
                            )
                        }

                        if (expanded) {
                            Spacer(Modifier.height(12.dp))

                            HorizontalDivider(
                                color = Color.DarkGray
                            )

                            Spacer(Modifier.height(10.dp))

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                TextButton(
                                    onClick = {
                                        categoryName = category.name
                                        selectedColor = category.color
                                        categoryToRename = category
                                    }
                                ) {
                                    Text("ИЗМЕНИТЬ", color = CustomPurple)
                                }

                                TextButton(
                                    onClick = {
                                        categoryToDelete = category
                                    }
                                ) {
                                    Text("УДАЛИТЬ", color = Color(0xFFFF6B6B))
                                }
                            }

                            Button(
                                onClick = {
                                    questionCategory = category.id
                                    editingQuestionIndex = -1
                                    questionText = ""
                                },
                                modifier = Modifier.fillMaxWidth(),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = CustomPurple
                                )
                            ) {
                                Text(
                                    "＋ ДОБАВИТЬ ВОПРОС",
                                    color = CustomWhite
                                )
                            }

                            Spacer(Modifier.height(8.dp))

                            if (category.questions.isEmpty()) {
                                Text(
                                    "В этой категории пока нет вопросов.",
                                    color = CustomGray,
                                    fontSize = 13.sp
                                )
                            } else {
                                category.questions.forEachIndexed { index, question ->
                                    Column(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(vertical = 6.dp)
                                            .background(
                                                CustomBG,
                                                RoundedCornerShape(12.dp)
                                            )
                                            .padding(12.dp)
                                    ) {
                                        Text(
                                            "${index + 1}. $question",
                                            color = CustomWhite,
                                            fontSize = 14.sp
                                        )

                                        Row(
                                            horizontalArrangement = Arrangement.End,
                                            modifier = Modifier.fillMaxWidth()
                                        ) {
                                            TextButton(
                                                onClick = {
                                                    questionCategory = category.id
                                                    editingQuestionIndex = index
                                                    questionText = question
                                                }
                                            ) {
                                                Text(
                                                    "ИЗМЕНИТЬ",
                                                    color = CustomPurple,
                                                    fontSize = 11.sp
                                                )
                                            }

                                            TextButton(
                                                onClick = {
                                                    questionToDelete =
                                                        category.id to index
                                                }
                                            ) {
                                                Text(
                                                    "УДАЛИТЬ",
                                                    color = Color(0xFFFF6B6B),
                                                    fontSize = 11.sp
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        Spacer(Modifier.height(12.dp))

        OutlinedButton(
            onClick = onBack,
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp)
        ) {
            Text("НАЗАД", color = CustomPurple)
        }
    }

    // Создание категории

    if (showCategoryDialog) {
        AlertDialog(
            onDismissRequest = {
                showCategoryDialog = false
            },
            title = {
                Text("Новая категория")
            },
            text = {
                Column {
                    OutlinedTextField(
                        value = categoryName,
                        onValueChange = { categoryName = it },
                        label = { Text("Название категории") },
                        singleLine = true
                    )

                    Spacer(Modifier.height(16.dp))

                    Text("Выбери цвет:")

                    Spacer(Modifier.height(10.dp))

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        CategoryColors.take(4).forEach { color ->
                            ColorChoice(
                                color = color,
                                selected = selectedColor == color,
                                onClick = { selectedColor = color }
                            )
                        }
                    }

                    Spacer(Modifier.height(8.dp))

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        CategoryColors.drop(4).forEach { color ->
                            ColorChoice(
                                color = color,
                                selected = selectedColor == color,
                                onClick = { selectedColor = color }
                            )
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        if (categoryName.isNotBlank()) {
                            onAddCategory(
                                categoryName.trim(),
                                selectedColor
                            )
                            showCategoryDialog = false
                        }
                    },
                    enabled = categoryName.isNotBlank()
                ) {
                    Text("СОЗДАТЬ")
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        showCategoryDialog = false
                    }
                ) {
                    Text("ОТМЕНА")
                }
            }
        )
    }

    // Переименование категории

    if (categoryToRename != null) {
        AlertDialog(
            onDismissRequest = {
                categoryToRename = null
            },
            title = {
                Text("Изменить категорию")
            },
            text = {
                Column {
                    OutlinedTextField(
                        value = categoryName,
                        onValueChange = { categoryName = it },
                        label = { Text("Название") },
                        singleLine = true
                    )

                    Spacer(Modifier.height(12.dp))

                    Text("Цвет категории:")

                    Spacer(Modifier.height(8.dp))

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        CategoryColors.take(4).forEach { color ->
                            ColorChoice(
                                color = color,
                                selected = selectedColor == color,
                                onClick = { selectedColor = color }
                            )
                        }
                    }

                    Spacer(Modifier.height(8.dp))

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        CategoryColors.drop(4).forEach { color ->
                            ColorChoice(
                                color = color,
                                selected = selectedColor == color,
                                onClick = { selectedColor = color }
                            )
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        val category = editingCategory

                        if (
                            category != null &&
                            categoryName.isNotBlank()
                        ) {
                            onRenameCategory(
                                category.id,
                                categoryName.trim()
                            )

                            onChangeCategoryColor(
                                category.id,
                                selectedColor
                            )

                            categoryToRename = null
                        }
                    },
                    enabled = categoryName.isNotBlank()
                ) {
                    Text("СОХРАНИТЬ")
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        categoryToRename = null
                    }
                ) {
                    Text("ОТМЕНА")
                }
            }
        )
    }

    // Удаление категории

    if (categoryToDelete != null) {
        AlertDialog(
            onDismissRequest = {
                categoryToDelete = null
            },
            title = {
                Text("Удалить категорию?")
            },
            text = {
                Text(
                    "Все вопросы внутри этой категории тоже будут удалены."
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        categoryToDelete?.let {
                            onDeleteCategory(it.id)
                        }
                        categoryToDelete = null
                        expandedCategory = null
                    }
                ) {
                    Text("УДАЛИТЬ", color = Color.Red)
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        categoryToDelete = null
                    }
                ) {
                    Text("ОТМЕНА")
                }
            }
        )
    }

    // Добавление и изменение вопроса

    if (questionCategory != null) {
        AlertDialog(
            onDismissRequest = {
                questionCategory = null
                editingQuestionIndex = -1
            },
            title = {
                Text(
                    if (editingQuestionIndex == -1) {
                        "Новый вопрос"
                    } else {
                        "Изменить вопрос"
                    }
                )
            },
            text = {
                OutlinedTextField(
                    value = questionText,
                    onValueChange = { questionText = it },
                    label = { Text("Текст вопроса") },
                    modifier = Modifier.fillMaxWidth(),
                    minLines = 3,
                    maxLines = 6
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        val categoryId = questionCategory
                        val text = questionText.trim()

                        if (
                            categoryId != null &&
                            text.isNotBlank()
                        ) {
                            if (editingQuestionIndex == -1) {
                                onAddQuestion(categoryId, text)
                            } else {
                                onEditQuestion(
                                    categoryId,
                                    editingQuestionIndex,
                                    text
                                )
                            }

                            questionCategory = null
                            editingQuestionIndex = -1
                        }
                    },
                    enabled = questionText.isNotBlank()
                ) {
                    Text("СОХРАНИТЬ")
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        questionCategory = null
                        editingQuestionIndex = -1
                    }
                ) {
                    Text("ОТМЕНА")
                }
            }
        )
    }

    // Удаление вопроса

    if (questionToDelete != null) {
        AlertDialog(
            onDismissRequest = {
                questionToDelete = null
            },
            title = {
                Text("Удалить вопрос?")
            },
            text = {
                Text("Вопрос будет удалён без возможности восстановления.")
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        questionToDelete?.let { (id, index) ->
                            onDeleteQuestion(id, index)
                        }
                        questionToDelete = null
                    }
                ) {
                    Text("УДАЛИТЬ", color = Color.Red)
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        questionToDelete = null
                    }
                ) {
                    Text("ОТМЕНА")
                }
            }
        )
    }
}

@Composable
private fun ColorChoice(
    color: Long,
    selected: Boolean,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .size(36.dp)
            .background(
                Color(color),
                RoundedCornerShape(50)
            )
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        if (selected) {
            Text(
                "✓",
                color = Color.White,
                fontWeight = FontWeight.Black
            )
        }
    }
}
