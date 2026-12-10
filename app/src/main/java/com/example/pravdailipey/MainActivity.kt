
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
            .padding(
                start = 20.dp,
                end = 20.dp,
                top = 50.dp,
                bottom = 20.dp
            )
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
            singleLine = true,
            colors = OutlinedTextFieldDefaults.colors(
                focusedTextColor = Color.White,
                unfocusedTextColor = Color.White,
                disabledTextColor = Color.Gray,
                cursorColor = Color(0xFF9B7BFF),
                focusedBorderColor = Color(0xFF9B7BFF),
                unfocusedBorderColor = Color(0xFF77717F),
                focusedLabelColor = Color(0xFF9B7BFF),
                unfocusedLabelColor = Color.LightGray
            ),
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

        AppBackButton(onClick = onBack)
    }
}
