package com.example.pravdailipey

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val WheelFieldColors
    @Composable get() = OutlinedTextFieldDefaults.colors(
        focusedTextColor = Color.White,
        unfocusedTextColor = Color.White,
        disabledTextColor = Color.Gray,
        cursorColor = Color(0xFF9B7BFF),
        focusedBorderColor = Color(0xFF9B7BFF),
        unfocusedBorderColor = Color(0xFF77717F),
        focusedLabelColor = Color(0xFF9B7BFF),
        unfocusedLabelColor = Color.LightGray
    )

@Composable
fun WheelSettingsScreen(
    wheels: List<CustomWheel>,
    onAddWheel: (String) -> Unit,
    onRenameWheel: (String, String) -> Unit,
    onDeleteWheel: (String) -> Unit,
    onAddDrink: (String, String) -> Unit,
    onRemoveDrink: (String, Int) -> Unit,
    onBack: () -> Unit,
    textColor: Color = Color.White
) {
    var newWheelName by remember { mutableStateOf("") }
    var newDrink by remember { mutableStateOf("") }
    var editingWheelId by remember { mutableStateOf<String?>(null) }
    var showRenameDialog by remember { mutableStateOf(false) }
    var renameValue by remember { mutableStateOf("") }
    var renamingWheelId by remember { mutableStateOf<String?>(null) }

    val editingWheel = wheels.find {
        it.id == editingWheelId
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF111014))
            .padding(
                start = 20.dp,
                end = 20.dp,
                top = 50.dp,
                bottom = 20.dp
            )
    ) {
        Text(
            "КОЛЁСА ФОРТУНЫ",
            color = Color.White,
            fontSize = 25.sp,
            fontWeight = FontWeight.Bold
        )

        Spacer(Modifier.height(16.dp))

        if (editingWheel == null) {

            Text(
                "СОЗДАТЬ НОВОЕ КОЛЕСО",
                color = Color(0xFF9B7BFF),
                fontWeight = FontWeight.Bold
            )

            Spacer(Modifier.height(8.dp))

            OutlinedTextField(
                value = newWheelName,
                onValueChange = { newWheelName = it },
                label = { Text("Название колеса") },
                singleLine = true,
                colors = WheelFieldColors,
                modifier = Modifier.fillMaxWidth()
            )

            Button(
                onClick = {
                    val name = newWheelName.trim()
                    if (name.isNotBlank()) {
                        onAddWheel(name)
                        newWheelName = ""
                    }
                },
                enabled = newWheelName.isNotBlank(),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("СОЗДАТЬ КОЛЕСО")
            }

            Spacer(Modifier.height(20.dp))

            Text(
                "СОХРАНЁННЫЕ КОЛЁСА: ${wheels.size}",
                color = Color(0xFF9B7BFF),
                fontWeight = FontWeight.Bold
            )

            Spacer(Modifier.height(8.dp))

            LazyColumn(
                modifier = Modifier.weight(1f)
            ) {
                itemsIndexed(wheels) { _, wheel ->
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 6.dp)
                            .background(
                                Color(0xFF292431),
                                MaterialTheme.shapes.medium
                            )
                            .padding(12.dp)
                    ) {
                        Text(
                            wheel.name,
                            color = textColor,
                            fontWeight = FontWeight.Bold,
                            fontSize = 18.sp
                        )

                        Text(
                            "Напитков: ${wheel.drinks.size}",
                            color = Color.LightGray
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            TextButton(
                                onClick = {
                                    editingWheelId = wheel.id
                                }
                            ) {
                                Text("РЕДАКТИРОВАТЬ")
                            }

                            TextButton(
                                onClick = {
                                    renameValue = wheel.name
                                    renamingWheelId = wheel.id
                                    showRenameDialog = true
                                }
                            ) {
                                Text("ПЕРЕИМЕНОВАТЬ")
                            }

                            TextButton(
                                onClick = {
                                    onDeleteWheel(wheel.id)
                                }
                            ) {
                                Text(
                                    "УДАЛИТЬ",
                                    color = Color(0xFFFF6B6B)
                                )
                            }
                        }
                    }
                }
            }

            if (wheels.isEmpty()) {
                Text(
                    "Пока колёс нет. Создай своё первое колесо!",
                    color = Color.LightGray
                )
            }

        } else {

            Text(
                editingWheel.name,
                color = textColor,
                fontSize = 21.sp,
                fontWeight = FontWeight.Bold
            )

            Spacer(Modifier.height(12.dp))

            OutlinedTextField(
                value = newDrink,
                onValueChange = { newDrink = it },
                label = { Text("Название напитка") },
                singleLine = true,
                colors = WheelFieldColors,
                modifier = Modifier.fillMaxWidth()
            )

            Button(
                onClick = {
                    val drink = newDrink.trim()
                    if (drink.isNotBlank()) {
                        onAddDrink(editingWheel.id, drink)
                        newDrink = ""
                    }
                },
                enabled = newDrink.isNotBlank(),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("ДОБАВИТЬ НАПИТОК")
            }

            Spacer(Modifier.height(16.dp))

            Text(
                "НАПИТКИ: ${editingWheel.drinks.size}",
                color = Color(0xFF9B7BFF),
                fontWeight = FontWeight.Bold
            )

            LazyColumn(
                modifier = Modifier.weight(1f)
            ) {
                itemsIndexed(editingWheel.drinks) { index, drink ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 5.dp)
                            .background(
                                Color(0xFF292431),
                                MaterialTheme.shapes.medium
                            )
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            drink,
                            color = textColor,
                            modifier = Modifier.weight(1f)
                        )

                        TextButton(
                            onClick = {
                                onRemoveDrink(editingWheel.id, index)
                            }
                        ) {
                            Text(
                                "УДАЛИТЬ",
                                color = Color(0xFFFF6B6B)
                            )
                        }
                    }
                }
            }

            if (editingWheel.drinks.isEmpty()) {
                Text(
                    "Добавь хотя бы один напиток.",
                    color = Color.LightGray
                )
            }

            AppBackButton(
                onClick = {
                    editingWheelId = null
                    newDrink = ""
                },
                text = "СОХРАНИТЬ И НАЗАД"
            )
        }

        Spacer(Modifier.height(8.dp))

        AppBackButton(
            onClick = onBack,
            text = "В ГЛАВНОЕ МЕНЮ"
        )
    }

    if (showRenameDialog) {
        AlertDialog(
            onDismissRequest = {
                showRenameDialog = false
                renamingWheelId = null
            },
            title = {
                Text("ПЕРЕИМЕНОВАТЬ КОЛЕСО")
            },
            text = {
                OutlinedTextField(
                    value = renameValue,
                    onValueChange = { renameValue = it },
                    label = { Text("Новое название") },
                    colors = WheelFieldColors
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        val wheelId = renamingWheelId

                        if (
                            !wheelId.isNullOrBlank() &&
                            renameValue.isNotBlank()
                        ) {
                            onRenameWheel(
                                wheelId,
                                renameValue.trim()
                            )
                        }

                        showRenameDialog = false
                        renamingWheelId = null
                    },
                    enabled = renameValue.isNotBlank()
                ) {
                    Text("СОХРАНИТЬ")
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        showRenameDialog = false
                        renamingWheelId = null
                    }
                ) {
                    Text("ОТМЕНА")
                }
            }
        )
    }
}
