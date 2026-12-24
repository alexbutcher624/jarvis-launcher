package com.jarvis.launcher.ui.jarvis

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.jarvis.launcher.ai.ChatMessage
import com.jarvis.launcher.ai.JarvisState
import com.jarvis.launcher.ai.JarvisViewModel
import com.jarvis.launcher.ui.theme.LocalLauncherTheme

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun JarvisSheet(
    viewModel: JarvisViewModel,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    val theme = LocalLauncherTheme.current
    val messages by viewModel.messages.collectAsState()
    val streaming by viewModel.streaming.collectAsState()
    val state by viewModel.state.collectAsState()
    val listState = rememberLazyListState()

    LaunchedEffect(messages.size, streaming) {
        if (messages.isNotEmpty() || streaming.isNotEmpty()) {
            listState.animateScrollToItem((messages.size + 1).coerceAtLeast(1) - 1)
        }
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp))
            .background(
                Brush.verticalGradient(
                    listOf(theme.surface.copy(alpha = 0.97f), theme.background.copy(alpha = 0.98f))
                )
            )
            .padding(20.dp)
            .height(520.dp)
    ) {
        Text("JARVIS", color = theme.accentGlow, fontSize = 15.sp, fontWeight = FontWeight.Bold)
        Text(greeting(), color = theme.textSecondary, fontSize = 12.sp)

        val routines by viewModel.routines.collectAsState()

        if (messages.isEmpty() && streaming.isEmpty()) {
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.padding(vertical = 10.dp)
            ) {
                routines.forEach { (name, command) ->
                    Chip("▶ $name") { viewModel.runRoutine(name, command) }
                }
                listOf("Open Chrome", "Set an alarm for 7:30", "What time is it?", "Tell me a joke in Hindi", "Turn on Wi-Fi").forEach { suggestion ->
                    Chip(suggestion) { viewModel.send(suggestion) }
                }
            }
        }

        LazyColumn(modifier = Modifier.weight(1f), state = listState, verticalArrangement = Arrangement.spacedBy(10.dp)) {
            items(messages) { msg -> MessageBubble(msg, theme)
            }
            if (streaming.isNotEmpty()) {
                item { MessageBubble(ChatMessage("jarvis", streaming), theme) }
            }
            if (state == JarvisState.Thinking && streaming.isEmpty()) {
                item { Text("Thinking…", color = theme.textSecondary, fontSize = 13.sp) }
            }
        }

        // Response area sits directly above the JARVIS icon at bottom centre
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = {
                    if (state == JarvisState.Listening) viewModel.stopListening() else viewModel.startListening()
                },
                modifier = Modifier
                    .size(56.dp)
                    .clip(CircleShape)
                    .background(if (state == JarvisState.Listening) Color(0xFFFF4D5E) else theme.primary)
            ) {
                Icon(
                    if (state == JarvisState.Listening) Icons.Filled.Stop else Icons.Filled.Mic,
                    contentDescription = "Talk to JARVIS",
                    tint = Color.White
                )
            }
        }
        Spacer(modifier = Modifier.height(6.dp))
        Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
            ListeningGlow(state)
        }
    }
}

@Composable
@Composable
private fun Chip(label: String, onClick: () -> Unit) {
    val theme = LocalLauncherTheme.current
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(50.dp))
            .background(theme.surfaceTranslucent)
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 8.dp)
    ) {
        Text(label, color = theme.textPrimary, fontSize = 13.sp)
    }
}

private fun greeting(): String {
    val hour = java.util.Calendar.getInstance().get(java.util.Calendar.HOUR_OF_DAY)
    return when (hour) {
        in 5..11 -> "Good morning, sir."
        in 12..16 -> "Good afternoon, sir."
        in 17..21 -> "Good evening, sir."
        else -> "Working late, sir?"
    }
}

@Composable
private fun MessageBubble(msg: ChatMessage, theme: com.jarvis.launcher.data.LauncherTheme) {
    val isUser = msg.role == "user"
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = if (isUser) Arrangement.End else Arrangement.Start
    ) {
        Text(
            text = msg.text,
            color = if (isUser) theme.onPrimary else theme.textPrimary,
            fontSize = 14.sp,
            modifier = Modifier
                .clip(RoundedCornerShape(18.dp))
                .background(if (isUser) theme.primary else theme.surfaceTranslucent)
                .padding(horizontal = 14.dp, vertical = 10.dp)
                .fillMaxWidth(0.8f)
        )
    }
}

@Composable
private fun ListeningGlow(state: JarvisState) {
    val transition = rememberInfiniteTransition(label = "glow")
    val alpha by transition.animateFloat(
        initialValue = 0.3f, targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(700), RepeatMode.Reverse), label = "a"
    )
    if (state == JarvisState.Listening || state == JarvisState.Thinking) {
        ArcReactor(size = 44.dp, glowAlpha = alpha)
    } else {
        ArcReactor(size = 44.dp, glowAlpha = 0.8f)
    }
}
