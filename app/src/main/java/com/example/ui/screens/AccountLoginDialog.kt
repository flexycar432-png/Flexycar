package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccountCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Code
import androidx.compose.material.icons.rounded.Email
import androidx.compose.material.icons.rounded.Forum
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties

private data class SignInProviderOption(
    val id: String,
    val label: String,
    val badgeBg: Color,
    val icon: ImageVector,
    val officialUrl: String
)

private val signInProviders = listOf(
    SignInProviderOption("google", "Continue with Google", Color(0xFF4285F4), Icons.Rounded.AccountCircle, "https://accounts.google.com/"),
    SignInProviderOption("discord", "Continue with Discord", Color(0xFF6B4EFF), Icons.Rounded.Forum, "https://discord.com/login"),
    SignInProviderOption("wechat", "Continue with WeChat", Color(0xFF07C160), Icons.Rounded.Forum, "https://login.weixin.qq.com/"),
    SignInProviderOption("gmail", "Sign up with Gmail", Color(0xFFEA4335), Icons.Rounded.Email, "https://accounts.google.com/signup"),
    SignInProviderOption("github", "Continue with GitHub", Color(0xFF24292E), Icons.Rounded.Code, "https://github.com/login"),
    SignInProviderOption("facebook", "Continue with Facebook", Color(0xFF1877F2), Icons.Rounded.Public, "https://www.facebook.com/login/")
)

/**
 * Clean honest Sign-In & Guest Setup dialog.
 * Never asks for or stores passwords inside Play Verse:
 * - Guest Mode saves your chosen local display name immediately.
 * - External providers (Google, Gmail, GitHub, Facebook, WeChat) honestly open their official
 *   sign-in pages in the browser (full in-app OAuth requires configured backend client keys).
 */
@Composable
internal fun AccountSignInDialog(
    currentName: String,
    onContinueAsGuest: (guestName: String) -> Unit,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    var guestDraft by remember(currentName) { mutableStateOf(currentName.ifBlank { "GuestGamer" }) }
    var infoMessage by remember { mutableStateOf<String?>(null) }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            shape = RoundedCornerShape(22.dp),
            color = MaterialTheme.colorScheme.surfaceContainer,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.4f)),
            modifier = Modifier
                .fillMaxWidth(0.92f)
                .padding(vertical = 16.dp)
        ) {
            Column(
                modifier = Modifier.padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text("Sign In / Account", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                        Text("Play Verse Cloud Gaming", fontSize = 11.sp, color = MaterialTheme.colorScheme.primary)
                    }
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Rounded.Close, contentDescription = "Close")
                    }
                }

                // Instant Guest Mode (100% functional locally!)
                OutlinedTextField(
                    value = guestDraft,
                    onValueChange = { guestDraft = it },
                    label = { Text("Guest / Player Name") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("guest_name_input")
                )
                Button(
                    onClick = { onContinueAsGuest(guestDraft.trim().ifEmpty { "GuestGamer" }) },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth().height(48.dp).testTag("continue_guest_btn")
                ) {
                    Icon(Icons.Rounded.Person, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Continue as Guest Mode", fontWeight = FontWeight.Bold)
                }

                Text(
                    "Or open an official provider sign-in page:",
                    fontSize = 11.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(top = 4.dp)
                )

                signInProviders.forEach { provider ->
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(0.8.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .clickable {
                                infoMessage = "Opened official ${provider.label.removePrefix("Continue with ").removePrefix("Sign up with ")} page. Direct in-app OAuth requires configured backend keys, so your local profile stays active in Guest Mode."
                                runCatching {
                                    context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(provider.officialUrl)).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
                                }
                            }
                            .testTag("signin_${provider.id}_btn")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Box(
                                modifier = Modifier.size(30.dp).clip(CircleShape).background(provider.badgeBg),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(provider.icon, contentDescription = null, tint = Color.White, modifier = Modifier.size(17.dp))
                            }
                            Text(provider.label, fontSize = 13.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1f))
                            Icon(Icons.Rounded.Language, contentDescription = "Open official site", tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(16.dp))
                        }
                    }
                }

                infoMessage?.let { msg ->
                    Text(msg, fontSize = 10.sp, color = MaterialTheme.colorScheme.primary, textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth())
                }
                Text(
                    "Security note: Play Verse never collects or stores Google, Gmail, GitHub, Facebook, or WeChat passwords.",
                    fontSize = 10.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}
