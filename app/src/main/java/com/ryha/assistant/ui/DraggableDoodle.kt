package com.ryha.assistant.ui

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.ryha.assistant.ui.theme.RyhaAssistantTheme
import kotlin.math.roundToInt

@Composable
fun DraggableDoodle(
    isListening: Boolean = false,
    onDismiss: () -> Unit = {}
) {
    var offset by remember { mutableStateOf(Offset.Zero) }
    var showChat by remember { mutableStateOf(false) }
    val color by animateColorAsState(
        targetValue = if (isListening) Color.Green else Color.Cyan, label = ""
    )

    if (showChat) {
        ChatPanel(onDismiss = {
            showChat = false
            onDismiss()
        })
    }

    Box(
        modifier = Modifier
            .offset { IntOffset(offset.x.roundToInt(), offset.y.roundToInt()) }
            .pointerInput(Unit) {
                detectDragGestures { change, dragAmount ->
                    change.consume()
                    offset = offset.plus(dragAmount)
                }
            }
            .pointerInput(Unit) {
                detectTapGestures(
                    onTap = { showChat = true }
                )
            }
    ) {
        Canvas(modifier = Modifier.size(80.dp)) {
            drawCircle(
                color = color.copy(alpha = 0.5f),
                radius = size.minDimension / 2,
                style = Stroke(width = 8.dp.toPx())
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
fun DefaultPreview() {
    RyhaAssistantTheme {
        DraggableDoodle()
    }
}