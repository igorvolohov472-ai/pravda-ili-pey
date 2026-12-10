package com.example.pravdailipey

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

private val AppPurple = Color(0xFF9B7BFF)
private val AppWhite = Color.White

@Composable
fun AppBackButton(
    onClick: () -> Unit,
    text: String = "НАЗАД"
) {
    Button(
        onClick = onClick,
        modifier = Modifier
            .fillMaxWidth()
            .height(52.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = AppPurple
        ),
        shape = RoundedCornerShape(14.dp)
    ) {
        Text(
            text = text,
            color = AppWhite,
            fontWeight = FontWeight.Bold
        )
    }
}
