package com.moneyquest.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val Ink = Color(0xFF17223B)
private val Mint = Color(0xFF38D6A5)
private val Gold = Color(0xFFFFC857)
private val Background = Color(0xFFF4F7FB)

data class Question(val category: String, val question: String, val choices: List<String>, val answer: Int, val explanation: String)

private val questions = listOf(
    Question("Ahorro", "Recibes $50.000. ¿Qué hábito ayuda a cumplir una meta de ahorro?", listOf("Gastar todo hoy", "Separar una parte y definir una meta", "Comprar por impulso"), 1, "Ahorrar funciona mejor cuando defines una meta y apartas una cantidad de forma constante."),
    Question("Presupuestos", "¿Para qué sirve un presupuesto?", listOf("Para planear ingresos y gastos", "Para gastar sin mirar", "Para pedir más préstamos"), 0, "Un presupuesto te ayuda a decidir cómo usar el dinero y anticipar gastos."),
    Question("Inversiones", "¿Qué significa diversificar una inversión?", listOf("Poner todo en una sola opción", "Repartir el dinero entre distintas opciones", "Invertir sin informarte"), 1, "Diversificar puede reducir la dependencia de una sola inversión, aunque no elimina los riesgos."),
    Question("Intereses y bancos", "¿Qué son los intereses de un ahorro?", listOf("Un costo o rendimiento por usar dinero", "Un impuesto al supermercado", "Una comisión por retirar efectivo siempre"), 0, "Según el producto, los intereses pueden ser lo que recibes por ahorrar o lo que pagas al pedir dinero prestado."),
    Question("Negocios", "¿Qué conviene conocer antes de fijar el precio de un producto?", listOf("Solo el color del empaque", "Costos y clientes", "El precio más alto posible"), 1, "Conocer costos y clientes ayuda a establecer un precio razonable y sostenible."),
    Question("Emprendimiento", "¿Qué es validar una idea de negocio?", listOf("Comprobar si resuelve una necesidad real", "Comprar muchas cosas primero", "Elegir un nombre y no preguntar nada"), 0, "Hablar con posibles clientes y probar una versión sencilla permite aprender antes de invertir más."),
    Question("Educación financiera", "¿Qué debes revisar antes de aceptar un crédito?", listOf("Solo el valor de la cuota", "Tasa, plazo, costos y capacidad de pago", "El color de la tarjeta"), 1, "El costo total depende de la tasa, el plazo y otros cobros. La cuota por sí sola no cuenta toda la historia.")
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val prefs = getSharedPreferences("moneyquest", MODE_PRIVATE)
        setContent {
            var xp by remember { mutableIntStateOf(prefs.getInt("xp", 0)) }
            var coins by remember { mutableIntStateOf(prefs.getInt("coins", 0)) }
            var completed by remember { mutableIntStateOf(prefs.getInt("completed", 0)) }
            var screen by remember { mutableStateOf("home") }
            var selected by remember { mutableStateOf(questions.first()) }
            var chosen by remember { mutableIntStateOf(-1) }
            var answered by remember { mutableStateOf(false) }
            var feedback by remember { mutableStateOf("") }
            val save: () -> Unit = {
                prefs.edit().putInt("xp", xp).putInt("coins", coins).putInt("completed", completed).apply()
            }

            MaterialTheme(colorScheme = lightColorScheme(
                primary = Ink, secondary = Mint, background = Background, surface = Color.White
            )) {
                Surface(modifier = Modifier.fillMaxSize(), color = Background) {
                    when (screen) {
                        "home" -> HomeScreen(xp, coins, completed,
                            onPlay = { screen = "map" },
                            onLearn = { screen = "learn" })
                        "map" -> MapScreen(onBack = { screen = "home" }, onPick = {
                            selected = it; chosen = -1; answered = false; feedback = ""; screen = "quiz"
                        })
                        "quiz" -> QuizScreen(selected, chosen, answered, feedback,
                            onChoose = { chosen = it },
                            onCheck = {
                                if (!answered && chosen >= 0) {
                                    answered = true
                                    if (chosen == selected.answer) {
                                        xp += 20; coins += 10; completed += 1
                                        feedback = "¡Correcto! +20 XP y +10 monedas."
                                    } else {
                                        feedback = "¡Buen intento! ${selected.explanation}"
                                    }
                                    save()
                                }
                            },
                            onNext = { screen = "map" },
                            onBack = { screen = "map" })
                        else -> LearnScreen(onBack = { screen = "home" })
                    }
                }
            }
        }
    }
}

@Composable
fun HomeScreen(xp: Int, coins: Int, completed: Int, onPlay: () -> Unit, onLearn: () -> Unit) {
    LazyColumn(modifier = Modifier.fillMaxSize(), contentPadding = PaddingValues(20.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
        item {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text("MONEY QUEST", fontSize = 27.sp, fontWeight = FontWeight.Black, color = Ink)
                    Text("Tu aventura para dominar el dinero", color = Color.Gray, fontSize = 13.sp)
                }
                Text("💰", fontSize = 38.sp)
            }
        }
        item {
            Box(Modifier.fillMaxWidth().background(Brush.linearGradient(listOf(Ink, Color(0xFF354B75))), RoundedCornerShape(24.dp)).padding(20.dp)) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("¡Hola, explorador!", color = Gold, fontWeight = FontWeight.Bold)
                    Text("Cada decisión inteligente\nte acerca a tus metas.", color = Color.White, fontSize = 22.sp, fontWeight = FontWeight.Bold)
                    Text("Aprende jugando. Avanza a tu ritmo.", color = Color.White.copy(alpha = .8f))
                    Button(onClick = onPlay, colors = ButtonDefaults.buttonColors(containerColor = Mint), shape = RoundedCornerShape(14.dp)) {
                        Text("EMPEZAR AVENTURA  →", color = Ink, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                StatCard("⭐ XP", xp.toString(), Modifier.weight(1f))
                StatCard("🪙 Monedas", coins.toString(), Modifier.weight(1f))
                StatCard("🏆 Retos", completed.toString(), Modifier.weight(1f))
            }
        }
        item { Text("Tu mapa de aprendizaje", fontSize = 19.sp, fontWeight = FontWeight.Bold, color = Ink) }
        item { CategoryTile("🐷", "Ahorro y presupuestos", "Aprende a planear y guardar dinero", onPlay) }
        item { CategoryTile("📈", "Inversiones y bancos", "Conoce intereses y riesgos", onPlay) }
        item { CategoryTile("🚀", "Negocios y emprendimiento", "Convierte ideas en proyectos", onPlay) }
        item {
            OutlinedButton(onClick = onLearn, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(14.dp)) {
                Icon(Icons.Default.MenuBook, contentDescription = null)
                Spacer(Modifier.width(8.dp)); Text("Abrir biblioteca financiera")
            }
        }
        item { Text("Aprende con ejemplos simulados. Las monedas del juego no son dinero real ni recomendaciones de inversión.", color = Color.Gray, fontSize = 11.sp) }
    }
}

@Composable
fun StatCard(label: String, value: String, modifier: Modifier = Modifier) {
    Card(modifier, shape = RoundedCornerShape(16.dp), colors = CardDefaults.cardColors(containerColor = Color.White)) {
        Column(Modifier.padding(12.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Text(label, fontSize = 11.sp, color = Color.Gray)
            Text(value, fontSize = 21.sp, fontWeight = FontWeight.Bold, color = Ink)
        }
    }
}

@Composable
fun CategoryTile(emoji: String, title: String, subtitle: String, onClick: () -> Unit) {
    Card(Modifier.fillMaxWidth().clickable(onClick = onClick), shape = RoundedCornerShape(18.dp), colors = CardDefaults.cardColors(containerColor = Color.White)) {
        Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Text(emoji, fontSize = 30.sp); Spacer(Modifier.width(14.dp))
            Column(Modifier.weight(1f)) {
                Text(title, fontWeight = FontWeight.Bold, color = Ink)
                Text(subtitle, color = Color.Gray, fontSize = 12.sp)
            }
            Icon(Icons.Default.ChevronRight, contentDescription = "Abrir", tint = Mint)
        }
    }
}

@Composable
fun MapScreen(onBack: () -> Unit, onPick: (Question) -> Unit) {
    Column(Modifier.fillMaxSize().padding(20.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack) { Icon(Icons.Default.ArrowBack, contentDescription = "Volver") }
            Text("Mapa de misiones", fontSize = 23.sp, fontWeight = FontWeight.Bold, color = Ink)
        }
        Text("Elige una misión y gana experiencia resolviendo situaciones.", color = Color.Gray)
        LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            items(questions.size) { i ->
                val q = questions[i]
                CategoryTile(listOf("🐷","🧾","📈","🏦","🏪","🚀","🧠")[i], q.category, "Misión ${i+1} · +20 XP por respuesta correcta") { onPick(q) }
            }
        }
    }
}

@Composable
fun QuizScreen(q: Question, chosen: Int, answered: Boolean, feedback: String, onChoose: (Int) -> Unit, onCheck: () -> Unit, onNext: () -> Unit, onBack: () -> Unit) {
    Column(Modifier.fillMaxSize().padding(20.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack) { Icon(Icons.Default.ArrowBack, contentDescription = "Volver") }
            Text(q.category.uppercase(), color = Mint, fontWeight = FontWeight.Bold)
        }
        Text("RETO FINANCIERO", color = Color.Gray, fontWeight = FontWeight.Bold, fontSize = 12.sp)
        Text(q.question, fontSize = 24.sp, fontWeight = FontWeight.Bold, color = Ink)
        q.choices.forEachIndexed { index, option ->
            val isSelected = chosen == index
            Card(
                Modifier.fillMaxWidth().clickable(enabled = !answered) { onChoose(index) },
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = if (isSelected) Color(0xFFE0F8F0) else Color.White),
                border = if (isSelected) androidx.compose.foundation.BorderStroke(2.dp, Mint) else null
            ) {
                Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                    RadioButton(selected = isSelected, onClick = { if (!answered) onChoose(index) })
                    Spacer(Modifier.width(8.dp)); Text(option, color = Ink)
                }
            }
        }
        if (answered) {
            Card(colors = CardDefaults.cardColors(containerColor = Color(0xFFEAF6F1)), shape = RoundedCornerShape(16.dp)) {
                Text(feedback, Modifier.padding(16.dp), color = Ink, fontWeight = FontWeight.Medium)
            }
        }
        Spacer(Modifier.weight(1f))
        if (!answered) {
            Button(onClick = onCheck, enabled = chosen >= 0, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(14.dp)) { Text("COMPROBAR RESPUESTA") }
        } else {
            Button(onClick = onNext, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(14.dp)) { Text("SIGUIENTE MISIÓN") }
        }
    }
}

@Composable
fun LearnScreen(onBack: () -> Unit) {
    LazyColumn(Modifier.fillMaxSize(), contentPadding = PaddingValues(20.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
        item {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onBack) { Icon(Icons.Default.ArrowBack, contentDescription = "Volver") }
                Text("Biblioteca financiera", fontSize = 22.sp, fontWeight = FontWeight.Bold, color = Ink)
            }
        }
        item { Lesson("🐷 Ahorro", "Ahorrar es reservar una parte del dinero para una meta futura. Puedes empezar con una meta pequeña, un plazo y un plan realista.") }
        item { Lesson("🧾 Presupuesto", "Un presupuesto registra cuánto dinero entra y cuánto sale. Separa gastos necesarios, gastos opcionales y metas; revísalo con frecuencia.") }
        item { Lesson("📈 Inversiones", "Invertir significa poner dinero en un activo esperando un resultado futuro. Toda inversión tiene riesgos: infórmate, diversifica y evita promesas de ganancias garantizadas.") }
        item { Lesson("🏦 Intereses y bancos", "El interés es el costo de pedir dinero prestado o el rendimiento que puede generar un ahorro. Compara tasas, comisiones, plazos y condiciones.") }
        item { Lesson("🚀 Negocios y emprendimiento", "Un negocio ofrece un producto o servicio para resolver una necesidad. Antes de empezar, identifica clientes, calcula costos y prueba tu idea a pequeña escala.") }
        item { Lesson("🧠 Educación financiera", "La educación financiera ayuda a tomar decisiones informadas sobre ahorro, gastos, crédito, protección y metas personales.") }
    }
}

@Composable
fun Lesson(title: String, body: String) {
    Card(colors = CardDefaults.cardColors(containerColor = Color.White), shape = RoundedCornerShape(18.dp)) {
        Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(title, fontWeight = FontWeight.Bold, fontSize = 18.sp, color = Ink)
            Text(body, color = Color.DarkGray, lineHeight = 21.sp)
        }
    }
}
