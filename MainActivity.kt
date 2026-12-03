package com.example.clashroyaleai

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

private val situations = listOf(
    "Противник атакует мою башню",
    "Можно начать атаку",
    "Нужно защищаться и копить эликсир",
    "У противника мало эликсира",
    "Неясная ситуация"
)

private data class Advice(val title: String, val detail: String)

private fun recommend(elixir: Int, situation: String): Advice {
    return when {
        situation.startsWith("Противник атакует") && elixir >= 4 -> Advice(
            "Сначала защита",
            "Выбери недорогую карту, которая отвечает именно на замеченную угрозу. Не трать весь эликсир одной постановкой."
        )
        situation.startsWith("Противник атакует") -> Advice(
            "Защищайся экономно",
            "Эликсира мало. Рассмотри самую дешёвую подходящую защиту и избегай лишних трат."
        )
        situation.startsWith("Можно начать") && elixir >= 7 -> Advice(
            "Осторожная атака возможна",
            "Можно начать небольшую атаку, сохранив запас на ответ соперника. Не отправляй все ресурсы сразу."
        )
        situation.startsWith("Можно начать") -> Advice(
            "Подожди выгодного момента",
            "Сначала восстанови запас эликсира или разыграй недорогую карту, если это безопасно."
        )
        situation.startsWith("Нужно защищаться") -> Advice(
            "Сохрани ресурсы",
            "Не начинай дорогую атаку. Следи за картами соперника и оставь эликсир на ответ."
        )
        situation.startsWith("У противника") -> Advice(
            "Ищи безопасное давление",
            "Если оценка верна, можно оказать давление, но оставь достаточно эликсира для защиты."
        )
        else -> Advice(
            "Собери больше информации",
            "Посмотри на последнюю карту соперника, состояние обеих башен и свой запас эликсира. Пока избегай рискованного хода."
        )
    }
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme {
                var elixir by remember { mutableFloatStateOf(5f) }
                var situation by remember { mutableStateOf(situations.last()) }
                var shown by remember { mutableStateOf(false) }
                val advice = recommend(elixir.toInt(), situation)

                Scaffold { padding ->
                    Column(
                        modifier = Modifier
                            .padding(padding)
                            .fillMaxSize()
                            .verticalScroll(rememberScrollState())
                            .padding(20.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        Text("Clash Royale AI", style = MaterialTheme.typography.headlineMedium)
                        Text("Тактический помощник · версия 0.1", style = MaterialTheme.typography.bodyMedium)
                        Card {
                            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Text("Твой эликсир: ${elixir.toInt()}/10", style = MaterialTheme.typography.titleMedium)
                                Slider(value = elixir, onValueChange = { elixir = it }, valueRange = 0f..10f, steps = 9)
                            }
                        }
                        Text("Что сейчас происходит?", style = MaterialTheme.typography.titleMedium)
                        situations.forEach { option ->
                            Row {
                                RadioButton(selected = situation == option, onClick = { situation = option; shown = false })
                                Text(option, modifier = Modifier.padding(top = 12.dp))
                            }
                        }
                        Button(onClick = { shown = true }, modifier = Modifier.fillMaxWidth()) {
                            Text("Проанализировать ситуацию")
                        }
                        if (shown) {
                            Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer)) {
                                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Text(advice.title, style = MaterialTheme.typography.titleLarge)
                                    Text(advice.detail)
                                    Text("Это базовая эвристика, а не распознавание реального матча.", style = MaterialTheme.typography.bodySmall)
                                }
                            }
                        }
                        Text(
                            "Важно: приложение пока не подключается к игре и не нажимает кнопки. Оно помогает разбирать ситуацию вручную.",
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                }
            }
        }
    }
}
