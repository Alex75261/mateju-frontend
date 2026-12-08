package com.mateju.frontend.ui

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.*
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.*

internal val Ink = Color(0xFF193C36)
internal val Green = Color(0xFF15845F)
internal val Cream = Color(0xFFF6FAF3)

@Composable
internal fun Toro(modifier: Modifier = Modifier) {
    val transition = rememberInfiniteTransition()
    val bob by transition.animateFloat(0f, 7f, infiniteRepeatable(tween(1800, easing = FastOutSlowInEasing), RepeatMode.Reverse))
    Canvas(modifier.offset(y = bob.dp)) {
        val w = size.width; val h = size.height
        drawCircle(Color(0xFFDDF2DF), radius = w * .48f, center = Offset(w * .5f, h * .52f))
        drawOval(Color(0xFF543E38), Offset(w*.12f,h*.30f), Size(w*.22f,h*.20f))
        drawOval(Color(0xFF543E38), Offset(w*.66f,h*.30f), Size(w*.22f,h*.20f))
        drawCircle(Color(0xFFFFE2A1), w*.13f, Offset(w*.26f,h*.22f))
        drawCircle(Color(0xFFFFE2A1), w*.13f, Offset(w*.74f,h*.22f))
        drawOval(Color(0xFF795546), Offset(w*.19f,h*.20f), Size(w*.62f,h*.59f))
        drawOval(Color(0xFFF5CFB2), Offset(w*.27f,h*.51f), Size(w*.46f,h*.23f))
        drawCircle(Ink,w*.025f,Offset(w*.37f,h*.43f)); drawCircle(Ink,w*.025f,Offset(w*.63f,h*.43f))
        drawCircle(Color(0xFF9C7163),w*.016f,Offset(w*.42f,h*.61f)); drawCircle(Color(0xFF9C7163),w*.016f,Offset(w*.58f,h*.61f))
    }
}

@Composable
fun LoginScreen(state: LoginUiState, onUsernameChange: (String) -> Unit, onPasswordChange: (String) -> Unit, onLogin: () -> Unit, onRegister: () -> Unit, onToggleRegistration: () -> Unit, onDisplayNameChange: (String) -> Unit) {
    Box(Modifier.fillMaxSize().background(Brush.verticalGradient(listOf(Color(0xFFEAF8ED), Cream, Color(0xFFEAF6F3))))) {
        Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 22.dp, vertical = 24.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Row(Modifier.fillMaxWidth().widthIn(max = 500.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                Text("mateju", color = Green, fontSize = 28.sp, fontWeight = FontWeight.Black)
                Text("APRENDE A TU RITMO  ✦", color = Green, style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
            }
            Spacer(Modifier.height(20.dp))
            Toro(Modifier.size(145.dp))
            Text("¡Hola! Soy Toro", color = Green, fontWeight = FontWeight.ExtraBold, style = MaterialTheme.typography.titleMedium)
            Spacer(Modifier.height(4.dp))
            Text("Tu próxima gran idea\ncomienza aquí.", color = Ink, fontWeight = FontWeight.Black, textAlign = TextAlign.Center, style = MaterialTheme.typography.headlineMedium, lineHeight = 36.sp)
            Spacer(Modifier.height(8.dp))
            Text("Aprende, practica y avanza paso a paso.", color = Color(0xFF5D7770), textAlign = TextAlign.Center)
            Spacer(Modifier.height(24.dp))
            Card(Modifier.fillMaxWidth().widthIn(max = 480.dp), shape = RoundedCornerShape(28.dp), colors = CardDefaults.cardColors(containerColor = Color.White), elevation = CardDefaults.cardElevation(defaultElevation = 5.dp)) {
                Column(Modifier.padding(24.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    Text(if (state.registering) "Crea tu cuenta" else "¡Qué gusto verte!", color = Ink, fontWeight = FontWeight.ExtraBold, style = MaterialTheme.typography.headlineSmall)
                    Text(if (state.registering) "Únete como estudiante. Usuario en minúsculas, sin espacios." else "Inicia sesión para continuar aprendiendo.", color = Color(0xFF71847D), style = MaterialTheme.typography.bodyMedium)
                    TextButton(onClick = onToggleRegistration, enabled = !state.isLoading, modifier = Modifier.fillMaxWidth()) { Text(if (state.registering) "Ya tengo cuenta · Iniciar sesión" else "¿No tienes cuenta? Crear cuenta", color = Green, fontWeight = FontWeight.Bold) }
                    if (state.registering) OutlinedTextField(value = state.displayName, onValueChange = onDisplayNameChange, modifier = Modifier.fillMaxWidth(), singleLine = true, label = { Text("Nombre") }, shape = RoundedCornerShape(16.dp))
                    OutlinedTextField(value = state.username, onValueChange = onUsernameChange, modifier = Modifier.fillMaxWidth(), singleLine = true, label = { Text("Usuario") }, placeholder = { Text("Tu nombre de usuario") }, shape = RoundedCornerShape(16.dp))
                    OutlinedTextField(value = state.password, onValueChange = onPasswordChange, modifier = Modifier.fillMaxWidth(), singleLine = true, label = { Text("Contraseña") }, visualTransformation = PasswordVisualTransformation(), shape = RoundedCornerShape(16.dp))
                    state.errorMessage?.let { Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodyMedium) }
                    state.message?.let { Text(it, color = Green, style = MaterialTheme.typography.bodyMedium) }
                    Button(onClick = { if (state.registering) onRegister() else onLogin() }, enabled = !state.isLoading, modifier = Modifier.fillMaxWidth().height(56.dp), shape = RoundedCornerShape(16.dp), colors = ButtonDefaults.buttonColors(containerColor = Green)) {
                        if (state.isLoading) CircularProgressIndicator(Modifier.size(22.dp), color = Color.White, strokeWidth = 2.dp) else Text(if (state.registering) "CREAR CUENTA" else "ENTRAR A MATEJU  →", fontWeight = FontWeight.ExtraBold)
                    }
                }
            }
            Spacer(Modifier.height(20.dp))
            Text("PEQUEÑOS PASOS, GRANDES LOGROS  ✨", color = Color(0xFF86A299), style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
            Spacer(Modifier.height(8.dp))
            Text("Axel Tapia Montalvo · Kevin Javier Razo Rodriguez", color = Color(0xFF86A299), style = MaterialTheme.typography.labelSmall, textAlign = TextAlign.Center)
        }
    }
}
