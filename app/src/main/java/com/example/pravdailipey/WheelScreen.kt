package com.example.pravdailipey

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.launch
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

private val WheelBackground = Color(0xFF111014)
private val WheelPurple = Color(0xFF9B7BFF)
private val WheelPanel = Color(0xFF292431)
private val WheelWhite = Color.White

private val WheelColors = listOf(
    Color(0xFF7547C8),
    Color(0xFF473078),
    Color(0xFF9B7BFF),
    Color(0xFF5B3B91),
    Color(0xFF35234F),
    Color(0xFF8460D6)
)

@Composable
fun WheelScreen(
    drinks: List<String>,
    onBack: () -> Unit,
    onNext: () -> Unit,
    textColor: Color = WheelPurple
) {
    val rotation = remember { Animatable(0f) }
    val scope = rememberCoroutineScope()

    var spinning by remember { mutableStateOf(false) }
    var selectedDrink by remember { mutableStateOf<String?>(null) }

    val options = drinks.distinct()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(WheelBackground)
            .padding(
                start = 16.dp,
                end = 16.dp,
                top = 76.dp,
                bottom = 16.dp
            ),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            "КОЛЕСО ФОРТУНЫ",
            color = WheelPurple,
            fontSize = 27.sp,
            fontWeight = FontWeight.Black
        )

        Spacer(Modifier.height(12.dp))

        Text(
            "Крутите колесо и узнайте, что выпало!",
            color = Color.LightGray,
            fontSize = 14.sp,
            textAlign = TextAlign.Center
        )

        Spacer(Modifier.height(28.dp))

        if (options.isEmpty()) {
            Text(
                "Список напитков пуст.\nДобавьте напитки в настройках.",
                color = WheelWhite,
                fontSize = 18.sp,
                textAlign = TextAlign.Center
            )

            Spacer(Modifier.height(25.dp))

            AppBackButton(onClick = onBack)
        } else {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(1f),
                contentAlignment = Alignment.Center
            ) {
                Canvas(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(12.dp)
                        .rotate(rotation.value)
                ) {
                    val count = options.size
                    val sweep = 360f / count
                    val radius = size.minDimension / 2f

                    options.forEachIndexed { index, drink ->
                        drawArc(
                            color = WheelColors[index % WheelColors.size],
                            startAngle = -90f + index * sweep,
                            sweepAngle = sweep,
                            useCenter = true
                        )

                        val middleAngle =
                            Math.toRadians(
                                (-90f + index * sweep + sweep / 2f).toDouble()
                            )

                        val textRadius = radius * 0.62f

                        val x = center.x +
                            cos(middleAngle).toFloat() * textRadius

                        val y = center.y +
                            sin(middleAngle).toFloat() * textRadius

                        drawCircle(
                            color = Color.White.copy(alpha = 0.9f),
                            radius = 2.dp.toPx(),
                            center = androidx.compose.ui.geometry.Offset(x, y)
                        )

                        drawArc(
                            color = Color.White.copy(alpha = 0.35f),
                            startAngle = -90f + index * sweep,
                            sweepAngle = sweep,
                            useCenter = false,
                            style = Stroke(width = 2.dp.toPx())
                        )
                    }

                    drawCircle(
                        color = Color.White.copy(alpha = 0.8f),
                        radius = radius,
                        style = Stroke(width = 3.dp.toPx())
                    )
                }

                Box(
                    modifier = Modifier
                        .size(58.dp)
                        .background(WheelWhite, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        "ПЕЙ",
                        color = WheelPurple,
                        fontWeight = FontWeight.Black,
                        fontSize = 14.sp
                    )
                }

                Canvas(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(top = 2.dp)
                ) {
                    val path = Path().apply {
                        moveTo(size.width / 2f, 0f)
                        lineTo(
                            size.width / 2f - 17.dp.toPx(),
                            35.dp.toPx()
                        )
                        lineTo(
                            size.width / 2f + 17.dp.toPx(),
                            35.dp.toPx()
                        )
                        close()
                    }

                    drawPath(
                        path = path,
                        color = Color(0xFFFFD54F)
                    )
                }
            }

            Spacer(Modifier.height(20.dp))

            if (selectedDrink == null) {
                Button(
                    onClick = {
                        if (!spinning) {
                            spinning = true

                            val winnerIndex = Random.nextInt(options.size)
                            val sweep = 360f / options.size

                            val targetAngle =
                                360f - (winnerIndex * sweep + sweep / 2f)

                            val currentAngle = rotation.value % 360f

                            val correction =
                                (targetAngle - currentAngle + 360f) % 360f

                            val finalAngle =
                                rotation.value + 360f * 5f + correction

                            scope.launch {
                                rotation.animateTo(
                                    targetValue = finalAngle,
                                    animationSpec = tween(
                                        durationMillis = 4500,
                                        easing = FastOutSlowInEasing
                                    )
                                )

                                selectedDrink = options[winnerIndex]
                                spinning = false
                            }
                        }
                    },
                    enabled = !spinning,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(58.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = WheelPurple
                    ),
                    shape = RoundedCornerShape(15.dp)
                ) {
                    Text(
                        if (spinning) {
                            "КОЛЕСО КРУТИТСЯ..."
                        } else {
                            "КРУТИТЬ КОЛЕСО"
                        },
                        color = WheelWhite,
                        fontWeight = FontWeight.Bold
                    )
                }
            } else {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            WheelPanel,
                            RoundedCornerShape(18.dp)
                        )
                        .padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        "ВЫПАЛО:",
                        color = Color.LightGray,
                        fontSize = 14.sp
                    )

                    Spacer(Modifier.height(8.dp))

                    Text(
                        selectedDrink!!,
                        color = textColor,
                        fontSize = 28.sp,
                        fontWeight = FontWeight.Black,
                        textAlign = TextAlign.Center
                    )

                    Spacer(Modifier.height(20.dp))

                    Button(
                        onClick = onNext,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(55.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = WheelPurple
                        ),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Text(
                            "ДАЛЬШЕ",
                            color = WheelWhite,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            Spacer(Modifier.height(15.dp))

            AppBackButton(
                onClick = onBack,
                enabled = !spinning
            )
        }
    }
}
