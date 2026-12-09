
package com.example.pravdailipey

import android.content.Context
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

object TextColorSettings {

    private const val PREFS = "pip_text_color"
    private const val KEY = "selected_color"

    val colors = listOf(
        0xFFFFFFFF,
        0xFF9B7BFF,
        0xFFFF5C8A,
        0xFF4FC3F7,
        0xFF66BB6A,
        0xFFFFB74D,
        0xFFFF7043,
        0xFF26A69A
    )

    fun load(context: Context): Long {
        return context.getSharedPreferences(
            PREFS,
            Context.MODE_PRIVATE
        ).getLong(KEY, 0xFFFFFFFF)
    }

    fun save(context: Context, color: Long) {
        context.getSharedPreferences(
            PREFS,
            Context.MODE_PRIVATE
        ).edit()
            .putLong(KEY, color)
            .apply()
    }
}

@Composable
fun TextColorSettingsScreen(
    selectedColor: Long,
    onColorSelected: (Long) -> Unit,
    onBack: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF111014))
            .padding(20.dp)
    ) {
        Text(
            "НАСТРОЙКИ",
            color = Color.White,
            fontSize = 27.sp,
            fontWeight = FontWeight.Black
        )

        Spacer(Modifier.height(12.dp))

        Text(
            "ЦВЕТ ПОЛЬЗОВАТЕЛЬСКОГО ТЕКСТА",
            color = Color(0xFF9B7BFF),
            fontWeight = FontWeight.Bold
        )

        Spacer(Modifier.height(8.dp))

        Text(
            "Выбранный цвет будет применяться к твоим категориям, вопросам, колёсам и напиткам.",
            color = Color.LightGray,
            fontSize = 14.sp
        )

        Spacer(Modifier.height(24.dp))

        Card(
            colors = CardDefaults.cardColors(
                containerColor = Color(0xFF292431)
            ),
            shape = RoundedCornerShape(16.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(18.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    "ПРИМЕР ТЕКСТА",
                    color = Color.LightGray,
                    fontSize = 12.sp
                )

                Spacer(Modifier.height(12.dp))

                Text(
                    "Моя категория",
                    color = Color(selectedColor),
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold
                )

                Text(
                    "Мой пользовательский вопрос",
                    color = Color(selectedColor),
                    fontSize = 16.sp
                )
            }
        }

        Spacer(Modifier.height(24.dp))

        Text(
            "ВЫБЕРИ ЦВЕТ",
            color = Color.White,
            fontWeight = FontWeight.Bold
        )

        Spacer(Modifier.height(16.dp))

        TextColorSettings.colors.chunked(4).forEach { rowColors ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                rowColors.forEach { color ->
                    Box(
                        modifier = Modifier
                            .size(52.dp)
                            .background(
                                Color(color),
                                CircleShape
                            )
                            .clickable {
                                onColorSelected(color)
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        if (selectedColor == color) {
                            Text(
                                "✓",
                                color = if (color == 0xFFFFFFFF) {
                                    Color.Black
                                } else {
                                    Color.White
                                },
                                fontSize = 24.sp,
                                fontWeight = FontWeight.Black
                            )
                        }
                    }
                }
            }

            Spacer(Modifier.height(14.dp))
        }

        Spacer(Modifier.weight(1f))

        Button(
            onClick = onBack,
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = Color(0xFF9B7BFF)
            )
        ) {
            Text("СОХРАНИТЬ И НАЗАД")
        }
    }
}
