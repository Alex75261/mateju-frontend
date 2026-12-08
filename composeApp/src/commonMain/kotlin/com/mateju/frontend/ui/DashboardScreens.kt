package com.mateju.frontend.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.background
import androidx.compose.foundation.BorderStroke
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.Alignment
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mateju.frontend.data.LoginResponse
import kotlinx.coroutines.launch

@Composable
fun StudentDashboard(session: LoginResponse, onLogout: () -> Unit) {
    var activeLesson by remember { mutableStateOf<Int?>(null) }
    var completed by remember { mutableStateOf(setOf<Int>()) }
    val currentLesson = activeLesson
    if (currentLesson != null) {
        PracticeScreen(lesson = lessons[currentLesson], onExit = { activeLesson = null }, onComplete = { completed = completed + currentLesson })
        return
    }
    DashboardScaffold(
        eyebrow = "ESPACIO DEL ESTUDIANTE",
        title = "¡Hola, ${session.displayName}!",
        subtitle = "Tu siguiente paso está listo.",
        onLogout = onLogout,
    ) {
        val progress by animateFloatAsState(completed.size.toFloat() / lessons.size, animationSpec = tween(700))
        Card(shape = RoundedCornerShape(26.dp), colors = CardDefaults.cardColors(containerColor = Green), modifier = Modifier.fillMaxWidth()) {
            Column(Modifier.padding(22.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text("TU AVENTURA DE HOY  ✦", color = Color(0xFFCBF2D5), fontWeight = FontWeight.Bold, style = MaterialTheme.typography.labelLarge)
                Text("Cada paso cuenta", color = Color.White, fontWeight = FontWeight.Black, style = MaterialTheme.typography.headlineSmall)
                Text("${completed.size} de ${lessons.size} misiones completadas en esta sesión", color = Color(0xFFE5F8E9))
                LinearProgressIndicator(progress = { progress }, modifier = Modifier.fillMaxWidth().height(10.dp), color = Color(0xFFFAD77C), trackColor = Color(0xFF60A887))
            }
        }
        Spacer(Modifier.height(4.dp))
        Text("Tu ruta de aprendizaje", style = MaterialTheme.typography.headlineSmall, color = Ink, fontWeight = FontWeight.ExtraBold)
        Text("Elige una misión y aprende junto a Toro.", color = Color(0xFF687F76))
        lessons.forEachIndexed { lessonIndex, lesson ->
            val done = lessonIndex in completed
            Card(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(24.dp), colors = CardDefaults.cardColors(containerColor = Color.White), border = BorderStroke(1.dp, Color(0xFFE2ECE4)), elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)) {
                Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                        Box(Modifier.size(52.dp).background(if (done) Color(0xFFDDF3DF) else Color(0xFFFFEDC9), RoundedCornerShape(17.dp)), contentAlignment = Alignment.Center) { Text(if (done) "✓" else "${lessonIndex + 1}", color = Green, fontSize = 22.sp, fontWeight = FontWeight.Black) }
                        Column(Modifier.weight(1f)) {
                            Text(if (done) "MISIÓN COMPLETADA" else "MISIÓN ${lessonIndex + 1}", color = Green, style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
                            Text(lesson.title, color = Ink, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.ExtraBold)
                        }
                    }
                    Text(lesson.description, color = Color(0xFF687F76), style = MaterialTheme.typography.bodyMedium)
                    Button(onClick = { activeLesson = lessonIndex }, modifier = Modifier.fillMaxWidth().height(48.dp), shape = RoundedCornerShape(15.dp), colors = androidx.compose.material3.ButtonDefaults.buttonColors(containerColor = Green)) { Text(if (done) "PRACTICAR DE NUEVO ↻" else "COMENZAR MISIÓN  →", fontWeight = FontWeight.ExtraBold) }
                }
            }
        }
        Text("El progreso dura solo mientras mantengas abierta la sesión; aún no se guarda en tu cuenta.", color = Color(0xFF687F76), style = MaterialTheme.typography.bodySmall)
    }
}

private data class PracticeQuestion(val prompt: String, val choices: List<String>, val answer: Int, val explanation: String)
private data class Lesson(val title: String, val description: String, val questions: List<PracticeQuestion>)

private val practiceQuestions = listOf(
    PracticeQuestion("Al lanzar una moneda equilibrada, ¿cuál es la probabilidad de obtener cara?", listOf("1/2", "1/4", "1"), 0, "Hay dos resultados igualmente probables y uno es cara."),
    PracticeQuestion("¿Cuál es la media de 2, 4 y 6?", listOf("3", "4", "6"), 1, "Sumamos 2 + 4 + 6 y dividimos entre 3."),
    PracticeQuestion("En un dado de seis caras, ¿cuántos resultados pares hay?", listOf("2", "3", "6"), 1, "Los resultados pares son 2, 4 y 6."),
)

private val lessons = listOf(
    Lesson("Primeros pasos", "Monedas, promedios y dados · 3 preguntas", practiceQuestions),
    Lesson("Explora la probabilidad", "Resultados posibles y eventos · 3 preguntas", listOf(
        PracticeQuestion("¿Cuál es la probabilidad de obtener un 6 al lanzar un dado equilibrado?", listOf("1/6", "1/2", "6/6"), 0, "Solo una de las seis caras muestra un 6."),
        PracticeQuestion("Una bolsa tiene 2 bolas rojas y 2 azules. ¿Probabilidad de sacar una roja?", listOf("1/4", "1/2", "3/4"), 1, "Dos de las cuatro bolas son rojas: 2/4 = 1/2."),
        PracticeQuestion("¿Qué probabilidad tiene un evento imposible?", listOf("0", "1/2", "1"), 0, "Un evento imposible tiene probabilidad cero."),
    )),
    Lesson("Piensa con datos", "Mediana, moda y porcentajes · 3 preguntas", listOf(
        PracticeQuestion("¿Cuál es la mediana de 2, 5 y 9?", listOf("2", "5", "9"), 1, "La mediana es el valor que queda en el centro."),
        PracticeQuestion("¿Cuál es la moda de 1, 2, 2 y 4?", listOf("1", "2", "4"), 1, "La moda es el valor que aparece más veces."),
        PracticeQuestion("¿Cuánto es el 25 % de 20?", listOf("5", "10", "15"), 0, "El 25 % es una cuarta parte; 20 dividido entre 4 es 5."),
    )),
    Lesson("Fracciones en acción", "Equivalencias y operaciones · 3 preguntas", listOf(
        PracticeQuestion("¿Qué fracción equivale a 1/2?", listOf("2/4", "1/4", "2/3"), 0, "Multiplicar numerador y denominador por 2 produce 2/4."),
        PracticeQuestion("¿Cuánto es 1/4 + 1/4?", listOf("1/2", "1/8", "2/8"), 0, "Con igual denominador se suman numeradores: 2/4 = 1/2."),
        PracticeQuestion("¿Qué fracción es mayor?", listOf("1/3", "1/2", "1/4"), 1, "Una mitad es mayor que un tercio y un cuarto."),
    )),
    Lesson("Álgebra esencial", "Operaciones y ecuaciones · 3 preguntas", listOf(
        PracticeQuestion("Si x + 3 = 7, ¿cuánto vale x?", listOf("3", "4", "10"), 1, "Restamos 3 a ambos lados: x = 4."),
        PracticeQuestion("¿Cuánto vale 3 × (2 + 4)?", listOf("18", "10", "24"), 0, "Primero resolvemos el paréntesis: 3 × 6 = 18."),
        PracticeQuestion("Si 2x = 10, ¿cuánto vale x?", listOf("2", "5", "20"), 1, "Dividimos ambos lados entre 2."),
    )),
    Lesson("Retos de porcentajes", "Descuentos y proporciones · 3 preguntas", listOf(
        PracticeQuestion("¿Cuánto es el 10 % de 80?", listOf("8", "10", "18"), 0, "El 10 % equivale a dividir entre 10."),
        PracticeQuestion("Un artículo cuesta 100 y tiene 20 % de descuento. ¿Precio final?", listOf("20", "80", "120"), 1, "El descuento es 20, así que quedan 80."),
        PracticeQuestion("¿Qué porcentaje representa 1 de cada 4?", listOf("10 %", "25 %", "50 %"), 1, "Una cuarta parte equivale a 25 %."),
    )),
)

@Composable
private fun PracticeScreen(lesson: Lesson, onExit: () -> Unit, onComplete: () -> Unit) {
    var index by remember { mutableStateOf(0) }
    var selected by remember { mutableStateOf<Int?>(null) }
    var score by remember { mutableStateOf(0) }
    val questions = lesson.questions
    val finished = index >= questions.size
    val scroll = rememberScrollState()
    Box(Modifier.fillMaxSize().background(Cream)) {
    Column(Modifier.fillMaxSize().verticalScroll(scroll).padding(start = 24.dp, end = 24.dp, top = 24.dp, bottom = 96.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
        OutlinedButton(onClick = onExit) { Text("← Volver") }
        Text("MISIÓN · ${lesson.title.uppercase()}", color = Green, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.labelLarge)
        val progress by animateFloatAsState(index.toFloat() / questions.size, animationSpec = tween(500))
        LinearProgressIndicator(progress = { progress }, modifier = Modifier.fillMaxWidth().height(10.dp), color = Green)
        Toro(Modifier.size(100.dp))
        if (finished) {
            Text("¡Misión completada! 🎉", style = MaterialTheme.typography.headlineMedium, color = Ink, fontWeight = FontWeight.ExtraBold)
            Text("Respuestas correctas: $score de ${questions.size}", style = MaterialTheme.typography.titleLarge)
            Text("Tu resultado se muestra durante esta sesión; todavía no se guarda.")
            Button(onClick = { index = 0; selected = null; score = 0 }, modifier = Modifier.fillMaxWidth()) { Text("Practicar de nuevo") }
            OutlinedButton(onClick = onExit, modifier = Modifier.fillMaxWidth()) { Text("Volver al inicio") }
        } else {
            val question = questions[index]
            Text("Pregunta ${index + 1} de ${questions.size}", color = Green, fontWeight = FontWeight.Bold)
            AnimatedContent(targetState = index, label = "pregunta") { _ ->
                Text(question.prompt, style = MaterialTheme.typography.headlineSmall, color = Ink, fontWeight = FontWeight.Bold)
            }
            question.choices.forEachIndexed { choiceIndex, choice ->
                OutlinedButton(onClick = { if (selected == null) { selected = choiceIndex; if (choiceIndex == question.answer) score++ } }, enabled = selected == null, modifier = Modifier.fillMaxWidth().heightIn(min = 60.dp), shape = RoundedCornerShape(16.dp)) { Text(choice, fontWeight = FontWeight.Bold) }
            }
            AnimatedVisibility(visible = selected != null) {
              selected?.let {
               Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                DashboardCard(if (it == question.answer) "¡Correcto! ✨" else "Casi, sigue intentando 💪", question.explanation, if (it == question.answer) Color(0xFFE5F7EC) else Color(0xFFFFF1D6))
                Button(onClick = { if (index == questions.lastIndex) onComplete(); index++; selected = null }, modifier = Modifier.fillMaxWidth()) { Text(if (index == questions.lastIndex) "Ver resultado" else "Continuar →") }
               }
              }
            }
        }
    }
    ScrollControls(scroll, Modifier.align(Alignment.BottomEnd).padding(16.dp))
    }
}

@Composable
fun ProfessorDashboard(session: LoginResponse, onLogout: () -> Unit) {
    DashboardScaffold(
        eyebrow = "PANEL DEL DOCENTE",
        title = "Hola, ${session.displayName}",
        subtitle = "Revisa la actividad de tus grupos.",
        onLogout = onLogout,
    ) {
        DashboardCard("Cursos activos", "3 materias en seguimiento", Color(0xFFEAF3FF))
        DashboardCard("Actividad hoy", "28 estudiantes completaron una práctica", Color(0xFFE5F7EC))
        DashboardCard("Por revisar", "8 respuestas abiertas", Color(0xFFFFF1D6))
    }
}

@Composable
fun AdminDashboard(session: LoginResponse, onLogout: () -> Unit) {
    DashboardScaffold(
        eyebrow = "ADMINISTRACIÓN",
        title = "Bienvenida, ${session.displayName}",
        subtitle = "Resumen operativo de Mateju.",
        onLogout = onLogout,
    ) {
        DashboardCard("Usuarios", "146 cuentas activas", Color(0xFFE5F7EC))
        DashboardCard("Materias", "12 rutas de aprendizaje disponibles", Color(0xFFEAF3FF))
        DashboardCard("Solicitudes", "3 revisiones pendientes", Color(0xFFFFF1D6))
    }
}

@Composable
private fun DashboardScaffold(
    eyebrow: String,
    title: String,
    subtitle: String,
    onLogout: () -> Unit,
    body: @Composable () -> Unit,
) {
    val scroll = rememberScrollState()
    Box(modifier = Modifier.fillMaxSize().background(Cream), contentAlignment = Alignment.TopCenter) {
    Column(
        modifier = Modifier.widthIn(max = 720.dp).fillMaxWidth().verticalScroll(scroll).padding(start = 24.dp, end = 24.dp, top = 24.dp, bottom = 96.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Text(
            text = "mateju",
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.ExtraBold,
            color = Color(0xFF168A4A),
        )
        Text(text = eyebrow, style = MaterialTheme.typography.labelLarge, color = Color(0xFF168A4A))
        Toro(Modifier.size(110.dp))
        Text(text = title, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
        Text(text = subtitle, style = MaterialTheme.typography.bodyLarge)
        Text(text = "VISTA DE DEMOSTRACIÓN · Datos de ejemplo", color = Color(0xFF687F76), style = MaterialTheme.typography.labelMedium)
        body()
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
            Button(onClick = onLogout) {
                Text("Cerrar sesión")
            }
        }
    }
    ScrollControls(scroll, Modifier.align(Alignment.BottomEnd).padding(16.dp))
    }
}

@Composable
private fun ScrollControls(scroll: ScrollState, modifier: Modifier = Modifier) {
    val scope = rememberCoroutineScope()
    if (scroll.maxValue > 0) {
        Row(modifier, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(onClick = { scope.launch { scroll.animateScrollTo((scroll.value - 500).coerceAtLeast(0)) } }, enabled = scroll.value > 0, shape = RoundedCornerShape(16.dp)) { Text("↑ Subir") }
            Button(onClick = { scope.launch { scroll.animateScrollTo((scroll.value + 500).coerceAtMost(scroll.maxValue)) } }, enabled = scroll.value < scroll.maxValue, shape = RoundedCornerShape(16.dp)) { Text("↓ Bajar") }
        }
    }
}

@Composable
private fun DashboardCard(title: String, detail: String, color: Color) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = color),
    ) {
        Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(text = title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            Text(text = detail, style = MaterialTheme.typography.bodyMedium)
        }
    }
}
