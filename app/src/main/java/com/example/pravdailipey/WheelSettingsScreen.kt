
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

@Composable
fun WheelSettingsScreen(
    drinks: List<String>,
    onAdd: (String) -> Unit,
    onRemove: (Int) -> Unit,
    onBack: () -> Unit
) {
    var newDrink by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF111014))
            .padding(20.dp)
    ) {
        Text(
            "НАСТРОЙКА КОЛЕСА",
            color = Color.White,
            fontSize = 25.sp,
            fontWeight = FontWeight.Bold
        )

        Spacer(Modifier.height(12.dp))

        Text(
            "Добавляй напитки, которые будут выпадать на колесе.",
            color = Color.LightGray
        )

        Spacer(Modifier.height(20.dp))

        OutlinedTextField(
            value = newDrink,
            onValueChange = { newDrink = it },
            label = { Text("Название напитка") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(Modifier.height(8.dp))

        Button(
            onClick = {
                val drink = newDrink.trim()
                if (drink.isNotBlank()) {
                    onAdd(drink)
                    newDrink = ""
                }
            },
            enabled = newDrink.isNotBlank(),
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("ДОБАВИТЬ НАПИТОК")
        }

        Spacer(Modifier.height(20.dp))

        Text(
            "МОИ НАПИТКИ: ${drinks.size}",
            color = Color(0xFF9B7BFF),
            fontWeight = FontWeight.Bold
        )

        Spacer(Modifier.height(8.dp))

        LazyColumn(
            modifier = Modifier.weight(1f)
        ) {
            itemsIndexed(drinks) { index, drink ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 6.dp)
                        .background(
                            Color(0xFF292431),
                            shape = MaterialTheme.shapes.medium
                        )
                        .padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        drink,
                        color = Color.White,
                        modifier = Modifier.weight(1f)
                    )

                    TextButton(
                        onClick = { onRemove(index) }
                    ) {
                        Text(
                            "УДАЛИТЬ",
                            color = Color(0xFFFF6B6B)
                        )
                    }
                }
            }
        }

        if (drinks.isEmpty()) {
            Text(
                "Пока напитков нет. Добавь хотя бы один вариант.",
                color = Color.LightGray
            )
        }

        Button(
            onClick = onBack,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("СОХРАНИТЬ И НАЗАД")
        }
    }
}
