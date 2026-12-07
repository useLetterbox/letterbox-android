package com.useletterbox.demo

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.useletterbox.Letterbox
import com.useletterbox.LetterboxChat
import kotlinx.coroutines.launch

/** Acme's own colors: neutral greys and its coral, the same as its logo and its chat look. */
private val Coral = Color(0xFFD44F24)
private val CoralDark = Color(0xFFFF946B)
private val LightColors = lightColorScheme(
    primary = Coral, onPrimary = Color.White, primaryContainer = Color(0xFFFBE3DA), onPrimaryContainer = Color(0xFF4A1405),
    secondary = Color(0xFF5C5E64), secondaryContainer = Color(0xFFE4E5E8), onSecondaryContainer = Color(0xFF1A1B1E),
    background = Color(0xFFF6F6F8), surface = Color(0xFFF6F6F8), onSurface = Color(0xFF1A1B1E), onSurfaceVariant = Color(0xFF5C5E64),
    surfaceContainer = Color(0xFFFFFFFF), surfaceContainerHigh = Color(0xFFEDEEF0), surfaceContainerHighest = Color(0xFFE4E5E8),
    outline = Color(0xFF8D8F96), outlineVariant = Color(0xFFDADBDF), surfaceTint = Color.Transparent,
)
private val DarkColors = darkColorScheme(
    primary = CoralDark, onPrimary = Color(0xFF3A0E00), primaryContainer = Color(0xFF5A2312), onPrimaryContainer = Color(0xFFFBE3DA),
    secondary = Color(0xFFC3C5CB), secondaryContainer = Color(0xFF34363A), onSecondaryContainer = Color(0xFFE4E4E7),
    background = Color(0xFF111214), surface = Color(0xFF111214), onSurface = Color(0xFFE4E4E7), onSurfaceVariant = Color(0xFFC3C5CB),
    surfaceContainer = Color(0xFF1D1E21), surfaceContainerHigh = Color(0xFF27292B), surfaceContainerHighest = Color(0xFF323436),
    outline = Color(0xFF8D8F96), outlineVariant = Color(0xFF424448), surfaceTint = Color.Transparent,
)

/** Stands in for a customer's app: a Help button that opens the Letterbox chat. */
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        // A tapped Letterbox alert opens its chat.
        Letterbox.handleIntent(this, intent)
        setContent {
            MaterialTheme(colorScheme = if (isSystemInDarkTheme()) DarkColors else LightColors) {
                var inline by rememberSaveable { mutableStateOf(false) }
                if (inline) {
                    BackHandler { inline = false }
                    LetterboxChat(onClose = { inline = false })
                } else {
                    Home(onOpenInline = { inline = true })
                }
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        Letterbox.handleIntent(this, intent)
    }

    @OptIn(ExperimentalMaterial3Api::class)
    @Composable
    private fun Home(onOpenInline: () -> Unit) {
        var unread by remember { mutableIntStateOf(Letterbox.unreadCount) }
        var appTheme by remember { mutableStateOf(DemoTheme.isOn(this)) }
        var signedIn by rememberSaveable { mutableStateOf(false) }
        val scope = rememberCoroutineScope()
        DisposableEffect(Unit) {
            Letterbox.onUnreadChange = { unread = it }
            onDispose { Letterbox.onUnreadChange = null }
        }
        Scaffold(
            containerColor = MaterialTheme.colorScheme.background,
            topBar = {
                TopAppBar(
                    title = {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            Image(painterResource(R.drawable.demo_logo), null, Modifier.size(32.dp).clip(RoundedCornerShape(9.dp)))
                            Text("Acme")
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.background),
                )
            },
        ) { padding ->
            Column(
                Modifier.fillMaxSize().padding(padding).verticalScroll(rememberScrollState()).padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                // The Help card: where a customer's app puts its Help button.
                Card {
                    Column(Modifier.padding(20.dp)) {
                        Text("Need help?", style = MaterialTheme.typography.titleLarge)
                        Spacer(Modifier.height(6.dp))
                        Text(
                            "Chat with our team. Replies show up here and as notifications.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        Spacer(Modifier.height(18.dp))
                        BadgedBox(badge = { if (unread > 0) Badge { Text("$unread") } }, modifier = Modifier.fillMaxWidth()) {
                            Button(
                                onClick = { Letterbox.show(this@MainActivity) },
                                modifier = Modifier.fillMaxWidth().height(52.dp),
                            ) {
                                Text("Chat with us", style = MaterialTheme.typography.titleSmall)
                            }
                        }
                        Spacer(Modifier.height(8.dp))
                        OutlinedButton(onClick = onOpenInline, modifier = Modifier.fillMaxWidth().height(52.dp)) {
                            Text("Open inside this screen", style = MaterialTheme.typography.titleSmall)
                        }
                    }
                }

                // Or a row in the app's own Settings: the button can look like anything.
                Section("Legal & support") {
                    Row(
                        Modifier.fillMaxWidth().clickable { Letterbox.show(this@MainActivity) }.padding(horizontal = 20.dp, vertical = 14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Image(painterResource(R.drawable.demo_logo), null, Modifier.size(36.dp).clip(RoundedCornerShape(10.dp)))
                        Spacer(Modifier.size(16.dp))
                        Column(Modifier.weight(1f)) {
                            Text("Chat with support", style = MaterialTheme.typography.bodyLarge)
                            Text(
                                "Message the Acme team in the app",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                        if (unread > 0) Badge { Text("$unread") }
                    }
                }

                Section("Look") {
                    Row(
                        Modifier.fillMaxWidth().clickable {
                            appTheme = !appTheme
                            DemoTheme.set(this@MainActivity, appTheme)
                        }.padding(horizontal = 20.dp, vertical = 16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(Modifier.weight(1f)) {
                            Text("Use the app's own look", style = MaterialTheme.typography.bodyLarge)
                            Text(
                                if (appTheme) "This app's color, font and logo, set in code." else "The colors and logo from Letterbox Settings.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                        Spacer(Modifier.size(12.dp))
                        Switch(
                            checked = appTheme,
                            onCheckedChange = {
                                appTheme = it
                                DemoTheme.set(this@MainActivity, it)
                            },
                            colors = SwitchDefaults.colors(
                                uncheckedTrackColor = MaterialTheme.colorScheme.surfaceContainerHighest,
                                uncheckedBorderColor = MaterialTheme.colorScheme.outline,
                                uncheckedThumbColor = MaterialTheme.colorScheme.outline,
                            ),
                        )
                    }
                }

                Section("Account") {
                    if (signedIn) {
                        Row("Signed in as Jo Park", "Sign out") {
                            Letterbox.logout()
                            signedIn = false
                        }
                        HorizontalDivider(Modifier.padding(horizontal = 20.dp), color = MaterialTheme.colorScheme.outlineVariant)
                        Row("Delete my account", null, destructive = true) {
                            scope.launch {
                                runCatching { Letterbox.deleteData() }
                                signedIn = false
                            }
                        }
                    } else {
                        Row("Not signed in", "Sign in as Jo Park") {
                            Letterbox.identify("demo-jo", name = "Jo Park", email = "jo@example.com")
                            Letterbox.setAttributes(mapOf("plan" to "Pro", "seats" to 5))
                            signedIn = true
                        }
                    }
                }

                Text(
                    "Letterbox server: ${BuildConfig.LETTERBOX_BASE_URL}",
                    Modifier.padding(start = 20.dp, bottom = 24.dp),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.outline,
                )
            }
        }
    }

    @Composable
    private fun Card(content: @Composable () -> Unit) {
        Surface(shape = RoundedCornerShape(24.dp), color = MaterialTheme.colorScheme.surfaceContainer, modifier = Modifier.fillMaxWidth(), content = content)
    }

    @Composable
    private fun Section(title: String, content: @Composable () -> Unit) {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                title,
                Modifier.padding(start = 20.dp),
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Card { Column { content() } }
        }
    }

    @Composable
    private fun Row(label: String, action: String?, destructive: Boolean = false, onClick: () -> Unit) {
        Row(
            Modifier.fillMaxWidth().clickable(onClick = onClick).padding(horizontal = 20.dp, vertical = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                label,
                Modifier.weight(1f),
                style = MaterialTheme.typography.bodyLarge,
                color = if (destructive) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurface,
            )
            if (action != null) {
                Text(action, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
            }
        }
    }
}
