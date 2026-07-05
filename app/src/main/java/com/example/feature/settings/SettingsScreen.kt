package com.example.feature.settings

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.feature.editor.MainViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    viewModel: MainViewModel,
    onNavigateBack: () -> Unit
) {
    val uiState by viewModel.uiState.collectAsState()
    val context = LocalContext.current

    var selectedLanguage by remember { mutableStateOf("English") }
    var useLiveAiProvider by remember { mutableStateOf(false) }
    var mockCacheSize by remember { mutableStateOf("28.4 MB") }

    var showPrivacyDialog by remember { mutableStateOf(false) }
    var showLicensesDialog by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = {
                    Text(
                        "Settings & Preferences",
                        color = Color.White,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back",
                            tint = Color.White
                        )
                    }
                },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                    containerColor = Color(0xFF0A0A0A)
                )
            )
        },
        containerColor = Color(0xFF0A0A0A)
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // CATEGORY 1: INTERNATIONALIZATION
            item {
                Text(
                    text = "App Customization",
                    color = Color(0xFF00E5FF),
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.sp,
                    modifier = Modifier.padding(top = 8.dp)
                )
            }

            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color(0xFF141414))
                ) {
                    // Language Selection option
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                selectedLanguage = if (selectedLanguage == "English") "Hindi (हिन्दी)" else "English"
                                Toast.makeText(context, "Language switched to $selectedLanguage", Toast.LENGTH_SHORT).show()
                            }
                            .padding(16.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(imageVector = Icons.Default.Language, contentDescription = "Language", tint = Color.LightGray)
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                                Text("Language", color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                                Text("Toggle between English and Hindi", color = Color.Gray, fontSize = 10.sp)
                            }
                        }
                        Text(
                            text = selectedLanguage,
                            color = Color(0xFF00E5FF),
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    Divider(color = Color(0xFF1E1E1E))

                    // Theme selector (Force dark premium)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(imageVector = Icons.Default.Brightness4, contentDescription = "Theme", tint = Color.LightGray)
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                                Text("Visual Interface", color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                                Text("Optimized Obsidian Dark UI only", color = Color.Gray, fontSize = 10.sp)
                            }
                        }
                        Box(
                            modifier = Modifier
                                .background(Color(0xFF222222), RoundedCornerShape(4.dp))
                                .padding(horizontal = 10.dp, vertical = 4.dp)
                        ) {
                            Text("OBSIDIAN", color = Color.White, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }

            // CATEGORY 2: AI BACKEND EXPERIMENTAL ENGINE
            item {
                Text(
                    text = "AI Processing Sandbox",
                    color = Color(0xFF00E5FF),
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.sp
                )
            }

            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color(0xFF141414))
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(modifier = Modifier.weight(1f), verticalAlignment = Alignment.CenterVertically) {
                            Icon(imageVector = Icons.Default.CloudQueue, contentDescription = "Live AI", tint = Color.LightGray)
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                                Text("Use Live Cloud Models", color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                                Text("Uses remote server AI instead of offline backup models", color = Color.Gray, fontSize = 10.sp)
                            }
                        }
                        Switch(
                            checked = useLiveAiProvider,
                            onCheckedChange = {
                                useLiveAiProvider = it
                                Toast.makeText(context, if (it) "Swapped to Remote Cloud AI" else "Swapped to Offline Mock engine", Toast.LENGTH_SHORT).show()
                            },
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = Color(0xFF9E00FF),
                                checkedTrackColor = Color(0xFF9E00FF).copy(0.4f)
                            )
                        )
                    }
                }
            }

            // CATEGORY 3: STORAGE AND MEMORY MANAGEMENT
            item {
                Text(
                    text = "Storage & Memory",
                    color = Color(0xFF00E5FF),
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.sp
                )
            }

            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color(0xFF141414))
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                mockCacheSize = "0.0 B"
                                Toast.makeText(context, "Temporary editor cache cleared", Toast.LENGTH_SHORT).show()
                            }
                            .padding(16.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(imageVector = Icons.Default.DeleteSweep, contentDescription = "Clear cache", tint = Color.LightGray)
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                                Text("Clear Temp Render Cache", color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                                Text("Frees up cached canvas layers and background assets", color = Color.Gray, fontSize = 10.sp)
                            }
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            Text(mockCacheSize, color = Color.LightGray, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            Text("Clear", color = Color.Red.copy(0.8f), fontSize = 10.sp)
                        }
                    }
                }
            }

            // CATEGORY 4: COMPLIANCE / PRIVACY
            item {
                Text(
                    text = "Compliance & Security",
                    color = Color(0xFF00E5FF),
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.sp
                )
            }

            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color(0xFF141414))
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { showPrivacyDialog = true }
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(imageVector = Icons.Default.PrivacyTip, contentDescription = "Privacy Policy", tint = Color.LightGray)
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text("Privacy Notice", color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                            Text("Learn how your local media is processed securely", color = Color.Gray, fontSize = 10.sp)
                        }
                    }

                    Divider(color = Color(0xFF1E1E1E))

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { showLicensesDialog = true }
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(imageVector = Icons.Default.Terminal, contentDescription = "Licenses", tint = Color.LightGray)
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text("Open Source Software Licenses", color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                            Text("View library attributions and dependencies used", color = Color.Gray, fontSize = 10.sp)
                        }
                    }
                }
            }

            // Version Label footer
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 12.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text("AI Photo Studio Pro", color = Color.Gray, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    Text("Version 1.0.4 (Production Stable)", color = Color.DarkGray, fontSize = 9.sp)
                }
            }
        }
    }

    // PRIVACY POLICY POPUP DIALOG
    if (showPrivacyDialog) {
        AlertDialog(
            onDismissRequest = { showPrivacyDialog = false },
            title = { Text("Privacy & Security Notice", fontWeight = FontWeight.Bold, color = Color.White, fontSize = 16.sp) },
            text = {
                Text(
                    text = "Your media privacy is of utmost importance to us. AI Photo Studio Pro processes your photographs entirely offline by default using state-of-the-art native filters. Whenever you trigger our cloud-based AI tools (like Generative Fill or outpainting), the transmission is encrypted via HTTPS, and we never store your photo assets on external servers after completion. You retain 100% ownership of your artwork.",
                    color = Color.LightGray,
                    fontSize = 12.sp,
                    lineHeight = 16.sp
                )
            },
            confirmButton = {
                TextButton(onClick = { showPrivacyDialog = false }) {
                    Text("I Understand", color = Color(0xFF00E5FF))
                }
            },
            containerColor = Color(0xFF141414),
            shape = RoundedCornerShape(12.dp)
        )
    }

    // OPEN SOURCE SOFTWARE LICENSES POPUP DIALOG
    if (showLicensesDialog) {
        AlertDialog(
            onDismissRequest = { showLicensesDialog = false },
            title = { Text("Attributions & Licenses", fontWeight = FontWeight.Bold, color = Color.White, fontSize = 16.sp) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("• Jetpack Compose & Material 3 - Apache License 2.0", color = Color.LightGray, fontSize = 11.sp)
                    Text("• AndroidX CameraX Core & Lifecycle - Apache License 2.0", color = Color.LightGray, fontSize = 11.sp)
                    Text("• Room database SQLite persistence engine - Apache License 2.0", color = Color.LightGray, fontSize = 11.sp)
                    Text("• Coil image loading framework - Apache License 2.0", color = Color.LightGray, fontSize = 11.sp)
                    Text("• Coroutines & Kotlin flow - Apache License 2.0", color = Color.LightGray, fontSize = 11.sp)
                }
            },
            confirmButton = {
                TextButton(onClick = { showLicensesDialog = false }) {
                    Text("Close", color = Color(0xFF00E5FF))
                }
            },
            containerColor = Color(0xFF141414),
            shape = RoundedCornerShape(12.dp)
        )
    }
}
