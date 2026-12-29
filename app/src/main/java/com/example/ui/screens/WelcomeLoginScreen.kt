package com.example.ui.screens

import android.annotation.SuppressLint
import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.content.Intent
import android.util.Log
import android.util.Patterns
import android.view.ViewGroup
import android.webkit.WebResourceRequest
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.PersonAdd
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.core.view.WindowCompat
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.credentials.CredentialManager
import androidx.credentials.CustomCredential
import androidx.credentials.GetCredentialRequest
import androidx.credentials.exceptions.GetCredentialCancellationException
import com.example.R
import com.example.data.launch.LaunchBridge
import com.google.android.libraries.identity.googleid.GetSignInWithGoogleOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential.Companion.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL
import com.google.firebase.Firebase
import com.google.firebase.auth.GoogleAuthProvider
import com.google.firebase.auth.auth
import com.google.firebase.auth.userProfileChangeRequest
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await

private val PvDeepPurple = Color(0xFF1E103B)
private val PvMutedPurple = Color(0xFF564B6E)
private val PvYellowTop = Color(0xFFFFEA00)
private val PvYellowBottom = Color(0xFFFFC900)
private val PvOutlineSoft = Color(0xFFE0D9EA)
private val DiscordBlurple = Color(0xFF6B4EFF)
private val WeChatGreen = Color(0xFF07C160)

private enum class SocialWebProvider(
    val providerKey: String,
    val title: String,
    val loginUrl: String,
    val packageName: String,
    val accent: Color
) {
    DISCORD(
        providerKey = "Discord",
        title = "Discord Login",
        loginUrl = "https://discord.com/login",
        packageName = "com.discord",
        accent = DiscordBlurple
    ),
    WECHAT(
        providerKey = "WeChat",
        title = "WeChat Login",
        loginUrl = "https://login.weixin.qq.com/",
        packageName = "com.tencent.mm",
        accent = WeChatGreen
    )
}

@Composable
fun WelcomeLoginScreen(
    initialUsername: String,
    onLoginSuccess: (username: String, gamerTag: String, provider: String, avatarUri: String) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val view = LocalView.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }

    DisposableEffect(view) {
        val window = context.findLoginActivity()?.window
        val controller = window?.let { WindowCompat.getInsetsController(it, view) }
        val prevLightStatus = controller?.isAppearanceLightStatusBars ?: false
        val prevLightNav = controller?.isAppearanceLightNavigationBars ?: false
        controller?.isAppearanceLightStatusBars = true
        controller?.isAppearanceLightNavigationBars = true
        onDispose {
            controller?.isAppearanceLightStatusBars = prevLightStatus
            controller?.isAppearanceLightNavigationBars = prevLightNav
        }
    }

    var googleLoading by remember { mutableStateOf(false) }
    var authError by remember { mutableStateOf<String?>(null) }
    var showGuestDialog by remember { mutableStateOf(false) }
    var showSignUpDialog by remember { mutableStateOf(false) }
    var activeSocialWeb by remember { mutableStateOf<SocialWebProvider?>(null) }
    var showLegalDialog by remember { mutableStateOf<String?>(null) }

    if (showGuestDialog) {
        var guestName by remember { mutableStateOf(initialUsername.ifBlank { "GuestGamer" }) }
        AlertDialog(
            onDismissRequest = { showGuestDialog = false },
            containerColor = Color.White,
            title = { Text("Continue as Guest", color = PvDeepPurple, fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Pick your local gamer display name:", color = PvMutedPurple, fontSize = 13.sp)
                    OutlinedTextField(
                        value = guestName,
                        onValueChange = { guestName = it },
                        label = { Text("Gamer Name") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth().testTag("welcome_guest_name_input")
                    )
                }
            },
            dismissButton = {
                TextButton(onClick = { showGuestDialog = false }) {
                    Text("Cancel", color = PvMutedPurple)
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val finalName = guestName.trim().ifEmpty { "GuestGamer" }
                        showGuestDialog = false
                        onLoginSuccess(finalName, "#PVGUEST", "Guest", "")
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = PvYellowBottom, contentColor = PvDeepPurple)
                ) {
                    Text("Enter PlayVerse", fontWeight = FontWeight.Bold)
                }
            }
        )
    }

    if (showSignUpDialog) {
        SignUpAccountDialog(
            onDismiss = { showSignUpDialog = false },
            onUseGoogleInstead = {
                showSignUpDialog = false
                googleLoading = true
                authError = null
                launchGoogleCredentialSignIn(
                    context = context,
                    credentialManager = credentialManager,
                    scope = scope,
                    onSuccess = { name, tag, avatar ->
                        googleLoading = false
                        onLoginSuccess(name, tag, "Google", avatar)
                    },
                    onError = { msg ->
                        googleLoading = false
                        authError = msg
                    },
                    onCancelled = { googleLoading = false }
                )
            },
            onCreated = { name, tag, provider ->
                showSignUpDialog = false
                onLoginSuccess(name, tag, provider, "")
            }
        )
    }

    activeSocialWeb?.let { social ->
        SocialOAuthWebDialog(
            provider = social,
            onOpenNativeApp = {
                runCatching {
                    val launch = context.packageManager.getLaunchIntentForPackage(social.packageName)
                    if (launch != null) {
                        launch.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                        context.startActivity(launch)
                    }
                }
            },
            isNativeInstalled = LaunchBridge.isPackageInstalled(context, social.packageName),
            onConfirmHandle = { handle ->
                activeSocialWeb = null
                val clean = handle.trim().ifEmpty { "${social.providerKey}Player" }
                onLoginSuccess(clean, "#${social.providerKey.uppercase()}", social.providerKey, "")
            },
            onDismiss = { activeSocialWeb = null }
        )
    }

    showLegalDialog?.let { legalTitle ->
        AlertDialog(
            onDismissRequest = { showLegalDialog = null },
            containerColor = Color.White,
            title = { Text(legalTitle, color = PvDeepPurple, fontWeight = FontWeight.Bold) },
            text = {
                Text(
                    if (legalTitle == "Terms of Service") {
                        "Play Verse Cloud Gaming lets you browse your Steam library, organize cloud-compatible games, test gamepads, and connect to official cloud streaming services (GeForce NOW, Xbox Cloud, Boosteroid, JioGamesCloud) or your own Sunshine/Moonlight host. You are responsible for owning licenses to the games you stream."
                    } else {
                        "Play Verse stores local preferences (gamer tag, controller settings, and host URLs) on your device. Google Sign-In uses official Android Credential Manager and Firebase Authentication; third-party Discord/WeChat logins open directly on their official sites and Play Verse never captures or saves your passwords."
                    },
                    color = PvMutedPurple,
                    fontSize = 13.sp,
                    lineHeight = 19.sp
                )
            },
            confirmButton = {
                Button(
                    onClick = { showLegalDialog = null },
                    colors = ButtonDefaults.buttonColors(containerColor = PvYellowBottom, contentColor = PvDeepPurple)
                ) {
                    Text("Got it", fontWeight = FontWeight.Bold)
                }
            }
        )
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color.White)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .navigationBarsPadding(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Top PlayVerse Hero Illustration (Mascot + Logo + Yellow Clouds extending behind status bar)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.horizontalGradient(
                            listOf(Color.White, Color(0xFFFFF8CC), Color(0xFFFFEA00))
                        )
                    )
                    .statusBarsPadding(),
                contentAlignment = Alignment.Center
            ) {
                Image(
                    painter = painterResource(id = R.drawable.img_welcome_hero),
                    contentDescription = "PlayVerse Cloud Gaming hero",
                    contentScale = ContentScale.FillWidth,
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 520.dp)
                )
            }

            // Rounded White Sheet overlapping slightly upward over the bottom of the hero
            Surface(
                shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
                color = Color.White,
                shadowElevation = 0.dp,
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 480.dp)
                    .offset(y = (-20).dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 22.dp, vertical = 14.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(9.dp)
                ) {
                    // "Welcome Back!" with playful yellow bursts on left & right
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        YellowBurstRays(flipRight = false)
                        Text(
                            text = "Welcome Back!",
                            color = PvDeepPurple,
                            fontSize = 26.sp,
                            fontWeight = FontWeight.ExtraBold,
                            letterSpacing = (-0.5).sp
                        )
                        YellowBurstRays(flipRight = true)
                    }

                    Text(
                        text = "Login to continue your gaming journey",
                        color = PvMutedPurple,
                        fontSize = 13.5.sp,
                        fontWeight = FontWeight.Medium,
                        textAlign = TextAlign.Center
                    )

                    Spacer(modifier = Modifier.height(1.dp))

                    // 1. Continue as Guest (Signature PlayVerse Yellow Pill)
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .shadow(4.dp, RoundedCornerShape(999.dp))
                            .clip(RoundedCornerShape(999.dp))
                            .background(Brush.verticalGradient(listOf(PvYellowTop, PvYellowBottom)))
                            .clickable {
                                onLoginSuccess(
                                    initialUsername.ifBlank { "GuestGamer" },
                                    "#PVGUEST",
                                    "Guest",
                                    ""
                                )
                            }
                            .testTag("welcome_guest_btn"),
                        contentAlignment = Alignment.Center
                    ) {
                        // Subtle top glossy rim
                        Box(
                            modifier = Modifier
                                .align(Alignment.TopCenter)
                                .fillMaxWidth(0.9f)
                                .padding(top = 3.dp)
                                .height(6.dp)
                                .clip(RoundedCornerShape(999.dp))
                                .background(Color.White.copy(alpha = 0.35f))
                        )
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 20.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                Icons.Rounded.Person,
                                contentDescription = null,
                                tint = PvDeepPurple,
                                modifier = Modifier.size(24.dp)
                            )
                            Text(
                                text = "Continue as Guest",
                                color = PvDeepPurple,
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.weight(1f)
                            )
                            Icon(
                                Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                                contentDescription = null,
                                tint = PvDeepPurple,
                                modifier = Modifier.size(24.dp)
                            )
                        }
                    }

                    // 1b. Quick edit name option under guest or Sign Up
                    // 2. Sign Up Pill
                    Surface(
                        shape = RoundedCornerShape(999.dp),
                        color = Color.White,
                        border = BorderStroke(1.2.dp, PvOutlineSoft),
                        shadowElevation = 2.dp,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .clip(RoundedCornerShape(999.dp))
                            .clickable { showSignUpDialog = true }
                            .testTag("welcome_signup_btn")
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(horizontal = 20.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                Icons.Rounded.PersonAdd,
                                contentDescription = null,
                                tint = PvDeepPurple,
                                modifier = Modifier.size(22.dp)
                            )
                            Text(
                                text = "Sign Up",
                                color = PvDeepPurple,
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.weight(1f)
                            )
                            Icon(
                                Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                                contentDescription = null,
                                tint = PvDeepPurple,
                                modifier = Modifier.size(24.dp)
                            )
                        }
                    }

                    // Divider "OR"
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 2.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        HorizontalDivider(modifier = Modifier.weight(1f), color = PvOutlineSoft)
                        Text(
                            text = "OR",
                            color = PvDeepPurple,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold
                        )
                        HorizontalDivider(modifier = Modifier.weight(1f), color = PvOutlineSoft)
                    }

                    // 3. Continue with Google (Real CredentialManager + Firebase Auth)
                    Surface(
                        shape = RoundedCornerShape(999.dp),
                        color = Color.White,
                        border = BorderStroke(1.2.dp, PvOutlineSoft),
                        shadowElevation = 2.dp,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .clip(RoundedCornerShape(999.dp))
                            .clickable(enabled = !googleLoading) {
                                googleLoading = true
                                authError = null
                                launchGoogleCredentialSignIn(
                                    context = context,
                                    credentialManager = credentialManager,
                                    scope = scope,
                                    onSuccess = { name, tag, avatar ->
                                        googleLoading = false
                                        onLoginSuccess(name, tag, "Google", avatar)
                                    },
                                    onError = { msg ->
                                        googleLoading = false
                                        authError = msg
                                    },
                                    onCancelled = { googleLoading = false }
                                )
                            }
                            .testTag("welcome_google_btn")
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(horizontal = 20.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            if (googleLoading) {
                                CircularProgressIndicator(
                                    color = PvDeepPurple,
                                    strokeWidth = 2.dp,
                                    modifier = Modifier.size(22.dp)
                                )
                            } else {
                                GoogleMultiColorLogo(modifier = Modifier.size(24.dp))
                            }
                            Text(
                                text = if (googleLoading) "Signing in with Google..." else "Continue with Google",
                                color = PvDeepPurple,
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.weight(1f)
                            )
                            Icon(
                                Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                                contentDescription = null,
                                tint = PvDeepPurple,
                                modifier = Modifier.size(24.dp)
                            )
                        }
                    }

                    // 4. Continue with Discord
                    Surface(
                        shape = RoundedCornerShape(999.dp),
                        color = DiscordBlurple,
                        shadowElevation = 3.dp,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .clip(RoundedCornerShape(999.dp))
                            .clickable { activeSocialWeb = SocialWebProvider.DISCORD }
                            .testTag("welcome_discord_btn")
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(horizontal = 20.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            DiscordClydeIcon(modifier = Modifier.size(24.dp))
                            Text(
                                text = "Continue with Discord",
                                color = Color.White,
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.weight(1f)
                            )
                            Icon(
                                Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(24.dp)
                            )
                        }
                    }

                    // 5. Continue with WeChat (Added per user request!)
                    Surface(
                        shape = RoundedCornerShape(999.dp),
                        color = WeChatGreen,
                        shadowElevation = 3.dp,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .clip(RoundedCornerShape(999.dp))
                            .clickable { activeSocialWeb = SocialWebProvider.WECHAT }
                            .testTag("welcome_wechat_btn")
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(horizontal = 20.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            WeChatBubbleIcon(modifier = Modifier.size(25.dp))
                            Text(
                                text = "Continue with WeChat",
                                color = Color.White,
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.weight(1f)
                            )
                            Icon(
                                Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(24.dp)
                            )
                        }
                    }

                    authError?.let { err ->
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = Color(0xFFFFF3CD),
                            border = BorderStroke(1.dp, Color(0xFFFFCA28)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = err,
                                    color = PvDeepPurple,
                                    fontSize = 11.sp,
                                    lineHeight = 15.sp,
                                    modifier = Modifier.weight(1f)
                                )
                                TextButton(onClick = { showGuestDialog = true }) {
                                    Text("Guest", color = PvDeepPurple, fontWeight = FontWeight.Bold, fontSize = 11.sp)
                                }
                            }
                        }
                    }

                    // Terms of Service and Privacy Policy row
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Box(
                            modifier = Modifier
                                .size(24.dp)
                                .clip(CircleShape)
                                .background(PvYellowBottom.copy(alpha = 0.25f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                Icons.Rounded.VerifiedUser,
                                contentDescription = null,
                                tint = Color(0xFFE0A800),
                                modifier = Modifier.size(15.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Column(horizontalAlignment = Alignment.Start) {
                            Text(
                                text = "By continuing, you agree to our",
                                color = PvMutedPurple,
                                fontSize = 11.sp
                            )
                            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text(
                                    text = buildAnnotatedString {
                                        withStyle(
                                            SpanStyle(
                                                color = Color(0xFFD99A00),
                                                fontWeight = FontWeight.SemiBold,
                                                textDecoration = TextDecoration.Underline
                                            )
                                        ) {
                                            append("Terms of Service")
                                        }
                                    },
                                    fontSize = 11.sp,
                                    modifier = Modifier.clickable { showLegalDialog = "Terms of Service" }
                                )
                                Text("and", color = PvMutedPurple, fontSize = 11.sp)
                                Text(
                                    text = buildAnnotatedString {
                                        withStyle(
                                            SpanStyle(
                                                color = Color(0xFFD99A00),
                                                fontWeight = FontWeight.SemiBold,
                                                textDecoration = TextDecoration.Underline
                                            )
                                        ) {
                                            append("Privacy Policy")
                                        }
                                    },
                                    fontSize = 11.sp,
                                    modifier = Modifier.clickable { showLegalDialog = "Privacy Policy" }
                                )
                                Text(".", color = PvMutedPurple, fontSize = 11.sp)
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.weight(1f, fill = true))

            // Bottom Mascot Corner + "Let's Play!" Wave Banner
            Image(
                painter = painterResource(id = R.drawable.img_welcome_bottom),
                contentDescription = "Let's Play mascot footer",
                contentScale = ContentScale.FillWidth,
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 520.dp)
                    .offset(y = (-6).dp)
            )
        }
    }
}

@Composable
private fun SignUpAccountDialog(
    onDismiss: () -> Unit,
    onUseGoogleInstead: () -> Unit,
    onCreated: (username: String, gamerTag: String, provider: String) -> Unit
) {
    val scope = rememberCoroutineScope()
    var displayName by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var confirmPassword by remember { mutableStateOf("") }
    var loading by remember { mutableStateOf(false) }
    var errorMsg by remember { mutableStateOf<String?>(null) }
    var successMsg by remember { mutableStateOf<String?>(null) }

    Dialog(
        onDismissRequest = { if (!loading) onDismiss() },
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = Color.White,
            border = BorderStroke(1.5.dp, PvYellowBottom),
            modifier = Modifier
                .fillMaxWidth(0.92f)
                .verticalScroll(rememberScrollState())
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text("Create PlayVerse Account", color = PvDeepPurple, fontWeight = FontWeight.ExtraBold, fontSize = 18.sp)
                        Text("Register your Play Verse Cloud Gaming account", color = PvMutedPurple, fontSize = 11.sp)
                    }
                    IconButton(onClick = { if (!loading) onDismiss() }) {
                        Icon(Icons.Rounded.Close, contentDescription = "Close", tint = PvDeepPurple)
                    }
                }

                OutlinedTextField(
                    value = displayName,
                    onValueChange = { displayName = it; errorMsg = null },
                    label = { Text("Username *") },
                    singleLine = true,
                    enabled = !loading,
                    modifier = Modifier.fillMaxWidth().testTag("signup_name_input")
                )
                OutlinedTextField(
                    value = email,
                    onValueChange = { email = it; errorMsg = null },
                    label = { Text("Email Address *") },
                    singleLine = true,
                    enabled = !loading,
                    modifier = Modifier.fillMaxWidth().testTag("signup_email_input")
                )
                OutlinedTextField(
                    value = password,
                    onValueChange = { password = it; errorMsg = null },
                    label = { Text("Password (6+ chars) *") },
                    visualTransformation = PasswordVisualTransformation(),
                    singleLine = true,
                    enabled = !loading,
                    modifier = Modifier.fillMaxWidth().testTag("signup_password_input")
                )
                OutlinedTextField(
                    value = confirmPassword,
                    onValueChange = { confirmPassword = it; errorMsg = null },
                    label = { Text("Confirm Password *") },
                    visualTransformation = PasswordVisualTransformation(),
                    singleLine = true,
                    enabled = !loading,
                    modifier = Modifier.fillMaxWidth().testTag("signup_confirm_password_input")
                )

                errorMsg?.let { msg ->
                    Text(msg, color = Color(0xFFB45309), fontSize = 11.5.sp, lineHeight = 15.sp)
                }

                successMsg?.let { msg ->
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = Color(0xFFE8F5E9),
                        border = BorderStroke(1.dp, Color(0xFF2E7D32)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = msg,
                            color = Color(0xFF1B5E20),
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.padding(10.dp)
                        )
                    }
                }

                Button(
                    onClick = {
                        val name = displayName.trim()
                        val cleanEmail = email.trim()
                        when {
                            name.length < 2 -> {
                                errorMsg = "Please enter a username (at least 2 characters)."
                            }
                            cleanEmail.isEmpty() || !Patterns.EMAIL_ADDRESS.matcher(cleanEmail).matches() -> {
                                errorMsg = "Please enter a valid email address."
                            }
                            password.length < 6 -> {
                                errorMsg = "Password must be at least 6 characters."
                            }
                            password != confirmPassword -> {
                                errorMsg = "Passwords do not match. Please re-enter Confirm Password."
                            }
                            else -> {
                                loading = true
                                errorMsg = null
                                successMsg = null
                                scope.launch {
                                    try {
                                        val result = Firebase.auth
                                            .createUserWithEmailAndPassword(cleanEmail, password)
                                            .await()
                                        result.user?.updateProfile(
                                            userProfileChangeRequest { setDisplayName(name) }
                                        )?.await()
                                        loading = false
                                        successMsg = "Account created for $name! Starting PlayVerse..."
                                        delay(550)
                                        onCreated(name, "#PVUSER", "Email")
                                    } catch (e: CancellationException) {
                                        throw e
                                    } catch (e: Exception) {
                                        loading = false
                                        errorMsg = e.localizedMessage
                                            ?: "Registration failed on Firebase Auth. Try another email or Continue with Google."
                                    }
                                }
                            }
                        }
                    },
                    enabled = !loading,
                    colors = ButtonDefaults.buttonColors(containerColor = PvYellowBottom, contentColor = PvDeepPurple),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth().height(48.dp).testTag("signup_submit_btn")
                ) {
                    if (loading) {
                        CircularProgressIndicator(color = PvDeepPurple, strokeWidth = 2.dp, modifier = Modifier.size(20.dp))
                    } else {
                        Text("Create Account", fontWeight = FontWeight.ExtraBold)
                    }
                }

                OutlinedButton(
                    onClick = onUseGoogleInstead,
                    enabled = !loading,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth().height(48.dp)
                ) {
                    GoogleMultiColorLogo(modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Or Continue / Restore with Google", color = PvDeepPurple, fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                }
            }
        }
    }
}

@SuppressLint("SetJavaScriptEnabled")
@Composable
private fun SocialOAuthWebDialog(
    provider: SocialWebProvider,
    isNativeInstalled: Boolean,
    onOpenNativeApp: () -> Unit,
    onConfirmHandle: (String) -> Unit,
    onDismiss: () -> Unit
) {
    var handleDraft by remember { mutableStateOf("") }
    var dialogWebViewRef by remember { mutableStateOf<WebView?>(null) }
    DisposableEffect(Unit) {
        onDispose {
            runCatching {
                dialogWebViewRef?.stopLoading()
                dialogWebViewRef?.destroy()
            }
            dialogWebViewRef = null
        }
    }
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            shape = RoundedCornerShape(20.dp),
            color = Color.White,
            modifier = Modifier
                .fillMaxWidth(0.95f)
                .height(600.dp)
        ) {
            Column(modifier = Modifier.fillMaxSize()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(provider.accent)
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(provider.title, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                        Text(provider.loginUrl, color = Color.White.copy(alpha = 0.85f), fontSize = 10.sp)
                    }
                    if (isNativeInstalled) {
                        TextButton(onClick = onOpenNativeApp) {
                            Text("Open App", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                        }
                    }
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Rounded.Close, contentDescription = "Close", tint = Color.White)
                    }
                }

                AndroidView(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    factory = { ctx ->
                        WebView(ctx).apply {
                            layoutParams = ViewGroup.LayoutParams(
                                ViewGroup.LayoutParams.MATCH_PARENT,
                                ViewGroup.LayoutParams.MATCH_PARENT
                            )
                            settings.javaScriptEnabled = true
                            settings.domStorageEnabled = true
                            settings.useWideViewPort = true
                            settings.loadWithOverviewMode = true
                            webViewClient = object : WebViewClient() {
                                override fun shouldOverrideUrlLoading(
                                    view: WebView?,
                                    request: WebResourceRequest?
                                ): Boolean {
                                    val scheme = request?.url?.scheme?.lowercase().orEmpty()
                                    return scheme != "http" && scheme != "https"
                                }

                                override fun onRenderProcessGone(
                                    view: WebView?,
                                    detail: android.webkit.RenderProcessGoneDetail?
                                ): Boolean {
                                    return true
                                }
                            }
                            dialogWebViewRef = this
                            loadUrl(provider.loginUrl)
                        }
                    }
                )

                Surface(color = Color(0xFFF8F7FB), modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedTextField(
                            value = handleDraft,
                            onValueChange = { handleDraft = it },
                            placeholder = { Text("Your ${provider.providerKey} display name") },
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                        Button(
                            onClick = { onConfirmHandle(handleDraft) },
                            colors = ButtonDefaults.buttonColors(containerColor = provider.accent, contentColor = Color.White),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.height(48.dp)
                        ) {
                            Text("Continue", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }
}

private fun launchGoogleCredentialSignIn(
    context: Context,
    credentialManager: CredentialManager,
    scope: CoroutineScope,
    onSuccess: (username: String, gamerTag: String, avatarUrl: String) -> Unit,
    onError: (String) -> Unit,
    onCancelled: () -> Unit
) {
    val activity = context.findLoginActivity() ?: run {
        onError("Unable to launch Google Sign-In outside an Activity context.")
        return
    }
    val clientId = try {
        val resId = context.resources.getIdentifier(
            "default_web_client_id",
            "string",
            context.packageName
        )
        if (resId != 0) context.getString(resId) else ""
    } catch (_: Exception) {
        ""
    }
    if (clientId.isBlank()) {
        onError("Google Sign-In configuration missing.")
        return
    }
    val signInOption = GetSignInWithGoogleOption.Builder(serverClientId = clientId).build()
    val request = GetCredentialRequest.Builder().addCredentialOption(signInOption).build()

    scope.launch {
        try {
            val cred = credentialManager.getCredential(activity, request).credential
            if (cred is CustomCredential && cred.type == TYPE_GOOGLE_ID_TOKEN_CREDENTIAL) {
                val googleCred = GoogleIdTokenCredential.createFrom(cred.data)
                val authResult = Firebase.auth
                    .signInWithCredential(GoogleAuthProvider.getCredential(googleCred.idToken, null))
                    .await()
                val user = authResult.user
                val name = user?.displayName?.takeIf { it.isNotBlank() }
                    ?: googleCred.displayName?.takeIf { it.isNotBlank() }
                    ?: user?.email?.substringBefore("@")
                    ?: "GoogleGamer"
                val avatar = user?.photoUrl?.toString().orEmpty()
                onSuccess(name, "#GOOGLE", avatar)
            } else {
                onError("Unexpected credential type received.")
            }
        } catch (e: GetCredentialCancellationException) {
            Log.w("Auth", "Google Sign-In cancelled: ${e.message}", e)
            onCancelled()
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e("Auth", "Google Sign-In failed", e)
            onError(e.localizedMessage ?: "No Google account available on this device. Add one in Settings or tap Guest.")
        }
    }
}

private tailrec fun Context?.findLoginActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findLoginActivity()
    else -> null
}

@Composable
private fun YellowBurstRays(flipRight: Boolean) {
    Canvas(modifier = Modifier.size(26.dp)) {
        val w = size.width
        val h = size.height
        val rays = listOf(
            Offset(0.18f, 0.25f) to Offset(0.82f, 0.42f),
            Offset(0.08f, 0.56f) to Offset(0.78f, 0.58f),
            Offset(0.24f, 0.85f) to Offset(0.82f, 0.72f)
        )
        rays.forEach { (a, b) ->
            val sx = if (flipRight) (1f - a.x) * w else a.x * w
            val ex = if (flipRight) (1f - b.x) * w else b.x * w
            drawLine(
                color = PvYellowBottom,
                start = Offset(sx, a.y * h),
                end = Offset(ex, b.y * h),
                strokeWidth = 6f,
                cap = StrokeCap.Round
            )
        }
    }
}

@Composable
private fun GoogleMultiColorLogo(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val strokeW = size.minDimension * 0.22f
        val inset = strokeW / 2f
        val arcSize = Size(size.width - strokeW, size.height - strokeW)
        val tl = Offset(inset, inset)
        // Red top-left
        drawArc(Color(0xFFEA4335), startAngle = 200f, sweepAngle = 115f, useCenter = false, topLeft = tl, size = arcSize, style = Stroke(strokeW, cap = StrokeCap.Butt))
        // Yellow bottom-left
        drawArc(Color(0xFFFBBC05), startAngle = 135f, sweepAngle = 68f, useCenter = false, topLeft = tl, size = arcSize, style = Stroke(strokeW, cap = StrokeCap.Butt))
        // Green bottom
        drawArc(Color(0xFF34A853), startAngle = 35f, sweepAngle = 102f, useCenter = false, topLeft = tl, size = arcSize, style = Stroke(strokeW, cap = StrokeCap.Butt))
        // Blue right
        drawArc(Color(0xFF4285F4), startAngle = -10f, sweepAngle = 55f, useCenter = false, topLeft = tl, size = arcSize, style = Stroke(strokeW, cap = StrokeCap.Butt))
        // Horizontal G crossbar
        drawLine(
            color = Color(0xFF4285F4),
            start = Offset(size.width * 0.52f, size.height * 0.50f),
            end = Offset(size.width * 0.94f, size.height * 0.50f),
            strokeWidth = strokeW * 0.92f,
            cap = StrokeCap.Square
        )
    }
}

@Composable
private fun DiscordClydeIcon(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val body = Path().apply {
            moveTo(w * 0.20f, h * 0.24f)
            quadraticTo(w * 0.34f, h * 0.16f, w * 0.42f, h * 0.22f)
            lineTo(w * 0.58f, h * 0.22f)
            quadraticTo(w * 0.66f, h * 0.16f, w * 0.80f, h * 0.24f)
            quadraticTo(w * 0.94f, h * 0.46f, w * 0.88f, h * 0.74f)
            quadraticTo(w * 0.76f, h * 0.84f, w * 0.66f, h * 0.78f)
            lineTo(w * 0.61f, h * 0.70f)
            lineTo(w * 0.39f, h * 0.70f)
            lineTo(w * 0.34f, h * 0.78f)
            quadraticTo(w * 0.24f, h * 0.84f, w * 0.12f, h * 0.74f)
            quadraticTo(w * 0.06f, h * 0.46f, w * 0.20f, h * 0.24f)
            close()
        }
        drawPath(body, color = Color.White)
        drawCircle(color = DiscordBlurple, radius = w * 0.095f, center = Offset(w * 0.36f, h * 0.51f))
        drawCircle(color = DiscordBlurple, radius = w * 0.095f, center = Offset(w * 0.64f, h * 0.51f))
    }
}

@Composable
private fun WeChatBubbleIcon(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        // Large back chat bubble
        drawOval(
            color = Color.White,
            topLeft = Offset(w * 0.05f, h * 0.12f),
            size = Size(w * 0.66f, h * 0.56f)
        )
        val tail1 = Path().apply {
            moveTo(w * 0.16f, h * 0.62f)
            lineTo(w * 0.10f, h * 0.76f)
            lineTo(w * 0.28f, h * 0.66f)
            close()
        }
        drawPath(tail1, color = Color.White)

        // Smaller front chat bubble (green outline + white fill)
        drawOval(
            color = WeChatGreen,
            topLeft = Offset(w * 0.37f, h * 0.36f),
            size = Size(w * 0.58f, h * 0.49f)
        )
        drawOval(
            color = Color.White,
            topLeft = Offset(w * 0.40f, h * 0.39f),
            size = Size(w * 0.52f, h * 0.43f)
        )
        val tail2 = Path().apply {
            moveTo(w * 0.74f, h * 0.78f)
            lineTo(w * 0.86f, h * 0.90f)
            lineTo(w * 0.85f, h * 0.74f)
            close()
        }
        drawPath(tail2, color = Color.White)

        // Two eyes on back bubble
        drawCircle(color = WeChatGreen, radius = w * 0.045f, center = Offset(w * 0.27f, h * 0.34f))
        drawCircle(color = WeChatGreen, radius = w * 0.045f, center = Offset(w * 0.47f, h * 0.34f))
        // Two eyes on front bubble
        drawCircle(color = WeChatGreen, radius = w * 0.038f, center = Offset(w * 0.58f, h * 0.58f))
        drawCircle(color = WeChatGreen, radius = w * 0.038f, center = Offset(w * 0.74f, h * 0.58f))
    }
}
