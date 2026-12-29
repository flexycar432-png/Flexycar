package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ContentPaste
import androidx.compose.material.icons.rounded.Mouse
import androidx.compose.material.icons.rounded.Send
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun TouchMouseTrackpadOverlay(
    onMoveCursor: (dxNorm: Float, dyNorm: Float) -> Unit,
    onActionFeedback: (String) -> Unit,
    onClose: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = Color(0xE810132A),
        border = BorderStroke(1.dp, RealCloudBlue.copy(alpha = 0.7f)),
        modifier = modifier
            .width(240.dp)
            .testTag("cloud_pc_touch_mouse_pad")
    ) {
        Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Icon(Icons.Rounded.Mouse, contentDescription = null, tint = Color(0xFF93C5FD), modifier = Modifier.size(16.dp))
                    Text("Touch Mouse", color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                }
                IconButton(onClick = onClose) {
                    Icon(Icons.Rounded.Close, contentDescription = "Close touch mouse", tint = Color.White, modifier = Modifier.size(16.dp))
                }
            }
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(104.dp)
                    .background(Color.White.copy(alpha = 0.06f), RoundedCornerShape(12.dp))
                    .pointerInput(Unit) {
                        detectDragGestures { change, dragAmount ->
                            change.consume()
                            val dx = dragAmount.x / size.width.coerceAtLeast(1) * 0.55f
                            val dy = dragAmount.y / size.height.coerceAtLeast(1) * 0.55f
                            onMoveCursor(dx, dy)
                        }
                    },
                contentAlignment = Alignment.Center
            ) {
                Text("Drag to move cursor", color = Color.White.copy(alpha = 0.48f), fontSize = 10.sp)
            }
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth()) {
                OutlinedButton(
                    onClick = { onActionFeedback("Left click action ready (remote pointer uses native client)") },
                    modifier = Modifier.weight(1f).height(48.dp)
                ) { Text("Left", color = Color.White, fontSize = 11.sp) }
                OutlinedButton(
                    onClick = { onActionFeedback("Right click / context menu trigger") },
                    modifier = Modifier.weight(1f).height(48.dp)
                ) { Text("Right", color = Color(0xFFC4B5FD), fontSize = 11.sp) }
            }
        }
    }
}

@Composable
fun VirtualKeyboardBar(
    onCopyToClipboard: (label: String, text: String) -> Unit,
    onReadClipboard: () -> String,
    onClose: () -> Unit,
    modifier: Modifier = Modifier
) {
    var draft by remember { mutableStateOf("") }
    val pcKeys = listOf("Esc", "Tab", "Ctrl", "Alt", "Win", "F5", "F11", "Ctrl+C", "Ctrl+V", "Alt+Tab")

    Surface(
        shape = RoundedCornerShape(14.dp),
        color = Color(0xF210132A),
        border = BorderStroke(1.dp, RealCloudPurple.copy(alpha = 0.7f)),
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 8.dp)
            .testTag("cloud_pc_virtual_keyboard_bar")
    ) {
        Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                OutlinedTextField(
                    value = draft,
                    onValueChange = { draft = it },
                    placeholder = { Text("Type text or command to copy to remote PC", fontSize = 11.sp) },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = RealCloudBlue,
                        unfocusedBorderColor = Color.White.copy(alpha = 0.2f),
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White
                    ),
                    modifier = Modifier.weight(1f).testTag("virtual_keyboard_text_input")
                )
                IconButton(onClick = { draft = onReadClipboard() }) {
                    Icon(Icons.Rounded.ContentPaste, contentDescription = "Paste clipboard", tint = Color(0xFF93C5FD))
                }
                Button(
                    onClick = {
                        if (draft.isNotBlank()) {
                            onCopyToClipboard("Remote Input", draft)
                            draft = ""
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = RealCloudBlue, contentColor = Color.White),
                    modifier = Modifier.height(48.dp)
                ) {
                    Icon(Icons.Rounded.Send, contentDescription = "Copy text for remote PC", modifier = Modifier.size(16.dp))
                }
                IconButton(onClick = onClose) {
                    Icon(Icons.Rounded.Close, contentDescription = "Hide virtual keyboard bar", tint = Color.White)
                }
            }
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                pcKeys.forEach { key ->
                    OutlinedButton(
                        onClick = { onCopyToClipboard("PC Shortcut", key) },
                        shape = RoundedCornerShape(8.dp),
                        border = BorderStroke(0.8.dp, RealCloudBlue.copy(alpha = 0.45f)),
                        modifier = Modifier.height(48.dp)
                    ) {
                        Text(key, color = Color(0xFFE0E7FF), fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                    }
                }
            }
        }
    }
}
