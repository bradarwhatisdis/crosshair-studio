package com.example.ui.screens

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.provider.Settings
import androidx.compose.animation.*
import androidx.compose.animation.core.tween
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.geometry.Offset
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.database.PresetEntity
import com.example.data.model.CrosshairConfig
import com.example.data.model.CrosshairLayer
import com.example.ui.components.CrosshairDrawer
import com.example.service.OverlayStateManager
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*
import kotlin.math.roundToInt

@Composable
fun CustomThemeWrapper(
    themeSelection: String,
    content: @Composable () -> Unit
) {
    val isSystemDark = isSystemInDarkTheme()
    val isDark = when (themeSelection) {
        "Light" -> false
        "Dark", "Amoled" -> true
        else -> isSystemDark
    }

    val colorScheme = if (isDark) {
        if (themeSelection == "Amoled") {
            darkColorScheme(
                primary = Color(0xFFA8C7FA),
                secondary = Color(0xFF00FF9C),
                background = Color.Black,
                surface = Color(0xFF0C0D0E),
                surfaceVariant = Color(0xFF16181D),
                onBackground = Color.White,
                onSurface = Color.White,
                primaryContainer = Color(0xFF1F2229),
                onPrimaryContainer = Color(0xFFA8C7FA),
                outline = Color(0xFF25272F)
            )
        } else {
            darkColorScheme(
                primary = Color(0xFFA8C7FA),
                secondary = Color(0xFF00FF9C),
                background = Color(0xFF0B0C0E),
                surface = Color(0xFF16181D),
                surfaceVariant = Color(0xFF1F2229),
                onBackground = Color(0xFFF1F3F9),
                onSurface = Color(0xFFF1F3F9),
                onSurfaceVariant = Color(0xFF9EABB8),
                primaryContainer = Color(0xFF16181D),
                onPrimaryContainer = Color(0xFFA8C7FA),
                outline = Color(0xFF2A2D35)
            )
        }
    } else {
        lightColorScheme(
            primary = Color(0xFF1B4E91),
            secondary = Color(0xFF00A36C),
            background = Color(0xFFF1F3F5),
            surface = Color.White,
            surfaceVariant = Color(0xFFEAEEF2),
            onBackground = Color(0xFF111215),
            onSurface = Color(0xFF111215),
            onSurfaceVariant = Color(0xFF5A6675),
            primaryContainer = Color(0xFFEAEEF2),
            onPrimaryContainer = Color(0xFF1B4E91),
            outline = Color(0xFFD0D7DE)
        )
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = com.example.ui.theme.Typography,
        content = content
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainDashboard(viewModel: MainViewModel) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }

    val themeSelection by viewModel.themeSelection.collectAsState()
    val activeConfig by viewModel.activeConfig.collectAsState()
    val isOverlayActive by viewModel.isOverlayActive.collectAsState()

    // Screen state: "ONBOARDING", "HOME", "LIBRARY", "EDITOR", "SETTINGS", "CLOUD"
    val prefs = remember { context.getSharedPreferences("crosshair_studio_prefs", Context.MODE_PRIVATE) }
    var currentScreen by remember {
        mutableStateOf(if (prefs.getBoolean("onboarding_complete", false)) "HOME" else "ONBOARDING")
    }

    // Capture Toast notification events from VM
    LaunchedEffect(Unit) {
        viewModel.uiNotification.collectLatest { msg ->
            snackbarHostState.showSnackbar(message = msg, duration = SnackbarDuration.Short)
        }
    }

    CustomThemeWrapper(themeSelection = themeSelection) {
        Scaffold(
            snackbarHost = { SnackbarHost(snackbarHostState) },
            bottomBar = {
                if (currentScreen != "ONBOARDING") {
                    NavigationBar(
                        containerColor = MaterialTheme.colorScheme.surface,
                        tonalElevation = 0.dp
                    ) {
                        NavigationBarItem(
                            selected = currentScreen == "HOME",
                            onClick = { currentScreen = "HOME" },
                            icon = { Icon(Icons.Default.Dashboard, contentDescription = "Home") },
                            label = { Text("Mulai", fontSize = 11.sp) },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = MaterialTheme.colorScheme.primary,
                                selectedTextColor = MaterialTheme.colorScheme.primary,
                                indicatorColor = MaterialTheme.colorScheme.primaryContainer
                            )
                        )
                        NavigationBarItem(
                            selected = currentScreen == "LIBRARY",
                            onClick = { currentScreen = "LIBRARY" },
                            icon = { Icon(Icons.Default.LibraryAdd, contentDescription = "Library") },
                            label = { Text("Galeri", fontSize = 11.sp) },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = MaterialTheme.colorScheme.primary,
                                selectedTextColor = MaterialTheme.colorScheme.primary,
                                indicatorColor = MaterialTheme.colorScheme.primaryContainer
                            )
                        )
                        NavigationBarItem(
                            selected = currentScreen == "EDITOR",
                            onClick = { currentScreen = "EDITOR" },
                            icon = { Icon(Icons.Default.Brush, contentDescription = "Editor") },
                            label = { Text("Kustom", fontSize = 11.sp) },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = MaterialTheme.colorScheme.primary,
                                selectedTextColor = MaterialTheme.colorScheme.primary,
                                indicatorColor = MaterialTheme.colorScheme.primaryContainer
                            )
                        )
                        NavigationBarItem(
                            selected = currentScreen == "SETTINGS",
                            onClick = { currentScreen = "SETTINGS" },
                            icon = { Icon(Icons.Default.Settings, contentDescription = "Settings") },
                            label = { Text("Setelan", fontSize = 11.sp) },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = MaterialTheme.colorScheme.primary,
                                selectedTextColor = MaterialTheme.colorScheme.primary,
                                indicatorColor = MaterialTheme.colorScheme.primaryContainer
                            )
                        )
                    }
                }
            }
        ) { paddingValues ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(MaterialTheme.colorScheme.background)
                    .padding(paddingValues)
            ) {
                // Background futuristic gradients
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(
                                    MaterialTheme.colorScheme.primary.copy(alpha = 0.03f),
                                    Color.Transparent
                                )
                            )
                        )
                )

                AnimatedContent(
                    targetState = currentScreen,
                    transitionSpec = {
                        fadeIn(animationSpec = tween(220)) togetherWith fadeOut(animationSpec = tween(220))
                    },
                    label = "NavTransition"
                ) { target ->
                    when (target) {
                        "ONBOARDING" -> OnboardingScreen(
                            onComplete = {
                                prefs.edit().putBoolean("onboarding_complete", true).apply()
                                currentScreen = "HOME"
                            }
                        )
                        "HOME" -> HomeScreen(
                            viewModel = viewModel,
                            activeConfig = activeConfig,
                            isOverlayActive = isOverlayActive,
                            onNavigateToEditor = { currentScreen = "EDITOR" },
                            onNavigateToLibrary = { currentScreen = "LIBRARY" }
                        )
                        "LIBRARY" -> LibraryScreen(viewModel = viewModel)
                        "EDITOR" -> EditorScreen(viewModel = viewModel, activeConfig = activeConfig)
                        "SETTINGS" -> SettingsScreen(viewModel = viewModel, isOverlayActive = isOverlayActive)
                    }
                }
            }
        }
    }
}

// ----------------- SUB-SCREENS -----------------

// 1. ONBOARDING SCREEN
@Composable
fun OnboardingScreen(onComplete: () -> Unit) {
    val context = LocalContext.current
    var step by remember { mutableStateOf(1) }
    var hasOverlayPermission by remember { mutableStateOf(Settings.canDrawOverlays(context)) }

    // Periodic check for permission while on step 2
    LaunchedEffect(step) {
        if (step == 2) {
            while (true) {
                val current = Settings.canDrawOverlays(context)
                if (current != hasOverlayPermission) {
                    hasOverlayPermission = current
                }
                kotlinx.coroutines.delay(1000)
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp)
            .verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        // App header
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
            modifier = Modifier.padding(top = 16.dp)
        ) {
            Icon(
                imageVector = Icons.Default.GpsFixed,
                contentDescription = "Main logo icon",
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(32.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = "CROSSHAIR STUDIO",
                fontFamily = FontFamily.Monospace,
                fontWeight = FontWeight.Bold,
                fontSize = 18.sp,
                color = MaterialTheme.colorScheme.onBackground
            )
        }

        // Stepper Visuals
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 32.dp)
        ) {
            when (step) {
                1 -> {
                    IntroVisual()
                    Spacer(modifier = Modifier.height(24.dp))
                    Text(
                        text = "Tingkatkan Refleks Bidikan Anda",
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Crosshair kustom untuk game FPS, TPS, sandbox, atau survival tanpa lag, sangat stabil, dan hemat RAM/Baterai.",
                        fontSize = 14.sp,
                        textAlign = TextAlign.Center,
                        color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.7f)
                    )
                }
                2 -> {
                    PermissionVisual()
                    Spacer(modifier = Modifier.height(24.dp))
                    Text(
                        text = "Izin Tampil Di Atas Aplikasi Lain",
                        fontSize = 19.sp,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Agar crosshair dapat muncul di atas game, diperlukan izin sistem overlay window. Kami 100% offline-first dan aman.",
                        fontSize = 14.sp,
                        textAlign = TextAlign.Center,
                        color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.7f)
                    )
                    Spacer(modifier = Modifier.height(24.dp))

                    if (hasOverlayPermission) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .background(Color(0xFF00E676).copy(alpha = 0.15f))
                                .padding(horizontal = 16.dp, vertical = 8.dp)
                        ) {
                            Icon(Icons.Default.CheckCircle, contentDescription = "Status", tint = Color(0xFF00E676))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Izin Berhasil Diberikan!", color = Color(0xFF00E676), fontWeight = FontWeight.SemiBold)
                        }
                    } else {
                        Button(
                            onClick = {
                                val intent = Intent(
                                    Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                                    Uri.parse("package:${context.packageName}")
                                )
                                context.startActivity(intent)
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
                        ) {
                            Icon(Icons.Default.Security, contentDescription = "Kunci")
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Buka Setelan Izin Overlay")
                        }
                    }
                }
                3 -> {
                    LaunchVisual()
                    Spacer(modifier = Modifier.height(18.dp))
                    Text(
                        text = "Semua Siap, Gamer!",
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Setelan crosshair telah dipra-konfigurasi lengkap. Hubungkan profil kustom Anda secara real-time kapan saja langsung dari setelan.",
                        fontSize = 14.sp,
                        textAlign = TextAlign.Center,
                        color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.7f)
                    )
                }
            }
        }

        // Bottom Controls
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (step > 1) {
                TextButton(onClick = { step-- }) {
                    Text("Kembali", color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.5f))
                }
            } else {
                Spacer(modifier = Modifier.width(48.dp))
            }

            // Indicator dots
            Row {
                repeat(3) { i ->
                    Box(
                        modifier = Modifier
                            .padding(4.dp)
                            .size(if (step == i + 1) 12.dp else 8.dp)
                            .clip(CircleShape)
                            .background(
                                if (step == i + 1) MaterialTheme.colorScheme.primary
                                else MaterialTheme.colorScheme.onBackground.copy(alpha = 0.3f)
                            )
                    )
                }
            }

            if (step < 3) {
                Button(
                    onClick = {
                        if (step == 2 && !hasOverlayPermission) {
                            // Friendly reminder or allow fallback
                            step = 3
                        } else {
                            step++
                        }
                    }
                ) {
                    Text("Lanjut")
                }
            } else {
                Button(onClick = onComplete) {
                    Text("Mulai Studio")
                }
            }
        }
    }
}

@Composable
fun IntroVisual() {
    Box(
        modifier = Modifier
            .size(160.dp)
            .clip(RoundedCornerShape(24.dp))
            .background(MaterialTheme.colorScheme.surfaceVariant),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val center = Offset(size.width / 2f, size.height / 2f)
            // draw crosshair indicators
            drawCircle(Color(0xFF00FFCC).copy(alpha = 0.2f), radius = 48.dp.toPx())
            drawLine(Color(0xFF00FFCC), Offset(center.x - 24.dp.toPx(), center.y), Offset(center.x + 24.dp.toPx(), center.y), strokeWidth = 3.dp.toPx())
            drawLine(Color(0xFF00FFCC), Offset(center.x, center.y - 24.dp.toPx()), Offset(center.x, center.y + 24.dp.toPx()), strokeWidth = 3.dp.toPx())
            drawCircle(Color.White, radius = 4.dp.toPx())
        }
    }
}

@Composable
fun PermissionVisual() {
    Box(
        modifier = Modifier
            .size(160.dp)
            .clip(CircleShape)
            .background(MaterialTheme.colorScheme.surfaceVariant),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            Icons.Default.Security,
            contentDescription = "Shield Security icon",
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(64.dp)
        )
    }
}

@Composable
fun LaunchVisual() {
    Box(
        modifier = Modifier
            .size(160.dp)
            .clip(CircleShape)
            .background(
                Brush.radialGradient(
                    colors = listOf(Color(0xFF00FFCC).copy(alpha = 0.4f), Color.Transparent)
                )
            ),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            Icons.Default.SportsEsports,
            contentDescription = "Ready Game icon",
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(72.dp)
        )
    }
}


// 2. HOME SCREEN (Mulai/Stop and overview)
@Composable
fun HomeScreen(
    viewModel: MainViewModel,
    activeConfig: CrosshairConfig,
    isOverlayActive: Boolean,
    onNavigateToEditor: () -> Unit,
    onNavigateToLibrary: () -> Unit
) {
    val context = LocalContext.current
    var previewBackground by remember { mutableStateOf("Slate") } // Slate, Grid, Game

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
            .verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Upper Title Card
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = "Selamat Datang!",
                    fontSize = 14.sp,
                    color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.5f),
                    fontWeight = FontWeight.SemiBold
                )
                Text(
                    text = "Crosshair Studio",
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onBackground
                )
            }

            // Quick cloud sync shortcut badge status
            val lastSync by viewModel.cloudSyncTime.collectAsState()
            IconButton(
                onClick = { viewModel.syncWithCloud() },
                colors = IconButtonDefaults.iconButtonColors(contentColor = MaterialTheme.colorScheme.primary)
            ) {
                Icon(
                    imageVector = if (lastSync != null) Icons.Default.CloudQueue else Icons.Default.CloudOff,
                    contentDescription = "Fast Sync status shortcut"
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Large Premium Preview Box
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .height(260.dp),
            shape = RoundedCornerShape(24.dp),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surface
            )
        ) {
            Box(modifier = Modifier.fillMaxSize()) {
                // Render selected background style inside visual target zone
                when (previewBackground) {
                    "Grid" -> {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(Color(0xFF0B0C0E))
                        ) {
                            Canvas(modifier = Modifier.fillMaxSize()) {
                                val gridColor = Color(0x1A00FF9C)
                                val spacing = 20.dp.toPx()
                                // Vertical lines
                                var x = 0f
                                while (x < size.width) {
                                    drawLine(gridColor, Offset(x, 0f), Offset(x, size.height), strokeWidth = 0.5.dp.toPx())
                                    x += spacing
                                }
                                // Horizontal lines
                                var y = 0f
                                while (y < size.height) {
                                    drawLine(gridColor, Offset(0f, y), Offset(size.width, y), strokeWidth = 0.5.dp.toPx())
                                    y += spacing
                                }
                            }
                        }
                    }
                    "Game" -> {
                        // Drawing an elite simulated abstract game target scenario
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(
                                    Brush.linearGradient(
                                        colors = listOf(Color(0xFF1F242E), Color(0xFF0B0C0E))
                                    )
                                )
                        ) {
                            // Target canvas visuals
                            Canvas(modifier = Modifier.fillMaxSize()) {
                                // Abstract opponent polygon
                                val center = Offset(size.width / 2f, size.height / 2f)
                                drawCircle(Color.Red.copy(alpha = 0.25f), radius = 50.dp.toPx(), center = center)
                                drawCircle(Color.Yellow.copy(alpha = 0.15f), radius = 80.dp.toPx(), center = center)
                                drawCircle(Color.Black.copy(alpha = 0.4f), radius = 10.dp.toPx(), center = center)
                            }
                        }
                    }
                    else -> { // Slate/Standard Dark
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(Color(0xFF0B0C0E))
                        )
                    }
                }

                // Render Live active crosshair inside the center perfectly
                CrosshairDrawer(
                    config = activeConfig,
                    modifier = Modifier
                        .size(160.dp)
                        .align(Alignment.Center)
                )

                // Background preview sliders controllers
                Row(
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(12.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color.Black.copy(alpha = 0.6f))
                        .border(1.dp, Color.White.copy(alpha = 0.1f), RoundedCornerShape(12.dp))
                        .padding(3.dp)
                ) {
                    listOf("Slate", "Grid", "Game").forEach { bgName ->
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .background(if (previewBackground == bgName) MaterialTheme.colorScheme.primary else Color.Transparent)
                                .clickable { previewBackground = bgName }
                                .padding(horizontal = 12.dp, vertical = 6.dp)
                        ) {
                            Text(
                                text = bgName,
                                color = if (previewBackground == bgName) Color(0xFF0B0C0E) else Color.White,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }

                Text(
                    text = "LIVE PREVIEW • 120 FPS",
                    color = Color(0xFF00FF9C),
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(12.dp)
                        .clip(RoundedCornerShape(100.dp))
                        .background(Color.Black.copy(alpha = 0.4f))
                        .border(1.dp, Color.White.copy(alpha = 0.1f), RoundedCornerShape(100.dp))
                        .padding(horizontal = 10.dp, vertical = 4.dp),
                    fontFamily = FontFamily.Monospace
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Large Neon Start/Stop Button Controller
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 4.dp),
            shape = RoundedCornerShape(16.dp),
            border = BorderStroke(1.dp, if (isOverlayActive) Color(0xFFE53935).copy(alpha = 0.4f) else MaterialTheme.colorScheme.primary.copy(alpha = 0.4f)),
            colors = CardDefaults.cardColors(
                containerColor = if (isOverlayActive) MaterialTheme.colorScheme.surfaceVariant else MaterialTheme.colorScheme.primary
            )
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable {
                        if (isOverlayActive) {
                            viewModel.stopOverlay()
                        } else {
                            viewModel.startOverlay()
                        }
                    }
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .clip(CircleShape)
                            .background(if (isOverlayActive) Color(0xFFE53935) else Color(0xFF0B0C0E)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = if (isOverlayActive) Icons.Default.Stop else Icons.Default.PlayArrow,
                            contentDescription = "Launch trigger",
                            tint = Color.White,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(16.dp))
                    Column {
                        Text(
                            text = if (isOverlayActive) "Overlay Studio Aktif" else "Mulai Overlay",
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp,
                            color = if (isOverlayActive) MaterialTheme.colorScheme.onBackground else Color(0xFF0B0C0E)
                        )
                        Text(
                            text = if (isOverlayActive) "Sentuh bola di layar untuk atur cepat" else "Gunakan crosshair kustom di atas game",
                            fontSize = 12.sp,
                            color = if (isOverlayActive) MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f) else Color(0xFF0B0C0E).copy(alpha = 0.7f)
                        )
                    }
                }

                // Small pulsing indicator
                Box(
                    modifier = Modifier
                        .size(10.dp)
                        .clip(CircleShape)
                        .background(if (isOverlayActive) Color(0xFF00FF9C) else Color.Gray)
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Overview stats of custom specifications
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            StatInfoCard(
                title = "Preset Aktif",
                value = activeConfig.name,
                icon = Icons.Default.CheckCircle,
                modifier = Modifier.weight(1f)
            )
            StatInfoCard(
                title = "Skala / Opacity",
                value = "${(activeConfig.scale * 100).roundToInt()}%" + " / " + "${(activeConfig.layers.firstOrNull()?.opacity ?: 1.0f * 100).roundToInt()}%",
                icon = Icons.Default.FilterVintage,
                modifier = Modifier.weight(1f)
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Direct Navigation shortcuts Row
        Column(
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(
                text = "Pintasan Kreatif",
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.7f),
                modifier = Modifier.padding(bottom = 6.dp)
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Button(
                    onClick = onNavigateToLibrary,
                    modifier = Modifier.weight(1f),
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.surfaceVariant, contentColor = MaterialTheme.colorScheme.onBackground),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Icon(Icons.Default.GridOn, contentDescription = "Gallery", modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Jelajah Galeri", fontSize = 12.sp)
                }

                Button(
                    onClick = onNavigateToEditor,
                    modifier = Modifier.weight(1f),
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.surfaceVariant, contentColor = MaterialTheme.colorScheme.onBackground),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Icon(Icons.Default.Brush, contentDescription = "Editor tool", modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Kustom Crosshair", fontSize = 12.sp)
                }
            }
        }
    }
}

@Composable
fun StatInfoCard(
    title: String,
    value: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.6f)),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = title.uppercase(),
                    fontSize = 10.sp,
                    fontFamily = FontFamily.Monospace,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
                )
                Icon(imageVector = icon, contentDescription = null, modifier = Modifier.size(14.dp), tint = MaterialTheme.colorScheme.primary)
            }
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = value,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )
        }
    }
}


// 3. PRESETS GALLERY / LIBRARY SCREEN
@Composable
fun LibraryScreen(viewModel: MainViewModel) {
    val presets by viewModel.filteredPresets.collectAsState()
    val searchQuery by viewModel.searchQuery.collectAsState()
    val selectedCategory by viewModel.selectedCategory.collectAsState()

    val categories = listOf("All", "FPS", "Sniper", "Tactical", "Neon", "Streamer", "Competitive", "Minimal", "Military", "Custom")

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Text(
            text = "Koleksi Crosshair",
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onBackground
        )
        Text(
            text = "Pilih templatem gaming handal atau buat preset andalan Anda",
            fontSize = 12.sp,
            color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.5f)
        )

        Spacer(modifier = Modifier.height(12.dp))

        // Search bar
        OutlinedTextField(
            value = searchQuery,
            onValueChange = { viewModel.searchQuery.value = it },
            placeholder = { Text("Telusuri preset...", fontSize = 14.sp) },
            leadingIcon = { Icon(Icons.Default.Search, contentDescription = "Cari") },
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(10.dp),
            singleLine = true,
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = MaterialTheme.colorScheme.primary,
                unfocusedBorderColor = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.15f)
            )
        )

        Spacer(modifier = Modifier.height(10.dp))

        // Categories Pills Horizontal Selector Row
        LazyRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            items(categories) { cat ->
                val isSelected = selectedCategory == cat
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant)
                        .clickable { viewModel.selectedCategory.value = cat }
                        .padding(horizontal = 12.dp, vertical = 6.dp)
                ) {
                    Text(
                        text = cat,
                        color = if (isSelected) Color.Black else MaterialTheme.colorScheme.onBackground,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 12.sp
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // Grid contents display
        if (presets.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(Icons.Default.HourglassEmpty, contentDescription = "Empty", modifier = Modifier.size(52.dp), tint = Color.Gray)
                    Spacer(modifier = Modifier.height(10.dp))
                    Text("Preset Tidak Ditemukan", color = Color.Gray, fontSize = 14.sp)
                }
            }
        } else {
            LazyVerticalGrid(
                columns = GridCells.Fixed(2),
                modifier = Modifier.weight(1f),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(presets, key = { it.id }) { preset ->
                    PresetGridItem(
                        preset = preset,
                        onApply = { viewModel.selectPreset(preset.config) },
                        onFavorite = { viewModel.toggleFavorite(preset) },
                        onDelete = if (!preset.isDefault) { { viewModel.deletePreset(preset) } } else null,
                        onDuplicate = { viewModel.duplicatePreset(preset) }
                    )
                }
            }
        }
    }
}

@Composable
fun PresetGridItem(
    preset: PresetEntity,
    onApply: () -> Unit,
    onFavorite: () -> Unit,
    onDelete: (() -> Unit)?,
    onDuplicate: () -> Unit
) {
    var expandedMenu by remember { mutableStateOf(false) }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onApply() },
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.6f)),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(modifier = Modifier.padding(10.dp)) {
            // Live-drawn micro crosshair thumbnail
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(100.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(Color(0xFF0F1116)),
                contentAlignment = Alignment.Center
            ) {
                CrosshairDrawer(
                    config = preset.config,
                    modifier = Modifier.size(70.dp)
                )

                // Favorite option floating icon badge
                IconButton(
                    onClick = onFavorite,
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .size(32.dp)
                ) {
                    Icon(
                        imageVector = if (preset.isFavorite) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                        contentDescription = "Suka",
                        tint = if (preset.isFavorite) Color.Red else Color.Gray,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = preset.name,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1
                    )
                    Text(
                        text = preset.category,
                        fontSize = 11.sp,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
                    )
                }

                // Popup option menus triggers
                Box {
                    IconButton(
                        onClick = { expandedMenu = true },
                        modifier = Modifier.size(28.dp)
                    ) {
                        Icon(Icons.Default.MoreVert, contentDescription = "Menu", tint = Color.Gray, modifier = Modifier.size(16.dp))
                    }
                    DropdownMenu(
                        expanded = expandedMenu,
                        onDismissRequest = { expandedMenu = false }
                    ) {
                        DropdownMenuItem(
                            text = { Text("Pasang", fontSize = 13.sp) },
                            onClick = {
                                onApply()
                                expandedMenu = false
                            },
                            leadingIcon = { Icon(Icons.Default.Check, contentDescription = null, modifier = Modifier.size(16.dp)) }
                        )
                        DropdownMenuItem(
                            text = { Text("Duplikasi", fontSize = 13.sp) },
                            onClick = {
                                onDuplicate()
                                expandedMenu = false
                            },
                            leadingIcon = { Icon(Icons.Default.FileCopy, contentDescription = null, modifier = Modifier.size(16.dp)) }
                        )
                        if (onDelete != null) {
                            DropdownMenuItem(
                                text = { Text("Hapus", fontSize = 13.sp, color = Color.Red) },
                                onClick = {
                                    onDelete()
                                    expandedMenu = false
                                },
                                leadingIcon = { Icon(Icons.Default.Delete, contentDescription = null, modifier = Modifier.size(16.dp), tint = Color.Red) }
                            )
                        }
                    }
                }
            }
        }
    }
}


// 4. PARAMETER CUSTOM CUSTOMIZER EDITOR SCREEN (Multi-layer and shape controls)
@Composable
fun EditorScreen(
    viewModel: MainViewModel,
    activeConfig: CrosshairConfig
) {
    var selectedLayerIndex by remember { mutableStateOf(0) }
    
    // Ensure index resides in available ranges securely
    val safeLayerIndex = if (selectedLayerIndex in activeConfig.layers.indices) selectedLayerIndex else 0
    val activeLayer = activeConfig.layers.getOrNull(safeLayerIndex)

    var showSaveDialog by remember { mutableStateOf(false) }
    var presetNameInput by remember { mutableStateOf("") }
    var presetCategoryInput by remember { mutableStateOf("FPS") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        // Upper Editor Header with Action Triggers
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = "Editor Crosshair",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Text(
                    text = "Konfigurasi detail multi-layer kustom",
                    fontSize = 11.sp,
                    color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.5f)
                )
            }

            Button(
                onClick = {
                    presetNameInput = activeConfig.name
                    showSaveDialog = true
                },
                shape = RoundedCornerShape(10.dp)
            ) {
                Icon(Icons.Default.Save, contentDescription = "Simpan", modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Simpan", fontSize = 12.sp)
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Layers Tab Selector Row (Multi-layers)
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            LazyRow(
                modifier = Modifier.weight(1f),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                itemsIndexed(activeConfig.layers) { index, layer ->
                    val isSelected = index == safeLayerIndex
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant)
                            .border(
                                width = 1.dp,
                                color = if (layer.enabled) Color.Transparent else Color.Gray.copy(alpha = 0.5f),
                                shape = RoundedCornerShape(8.dp)
                            )
                            .clickable { selectedLayerIndex = index }
                            .padding(horizontal = 12.dp, vertical = 6.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = layer.name,
                                color = if (isSelected) Color.Black else MaterialTheme.colorScheme.onBackground,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold
                            )
                            if (!layer.enabled) {
                                Spacer(modifier = Modifier.width(4.dp))
                                Icon(Icons.Default.VisibilityOff, contentDescription = "Disabled", modifier = Modifier.size(12.dp), tint = Color.Gray)
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.width(6.dp))

            // Add layer CTA
            IconButton(
                onClick = {
                    viewModel.addLayer()
                    selectedLayerIndex = activeConfig.layers.size
                },
                colors = IconButtonDefaults.iconButtonColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    contentColor = MaterialTheme.colorScheme.onPrimaryContainer
                ),
                modifier = Modifier.size(32.dp)
            ) {
                Icon(Icons.Default.Add, contentDescription = "Tambah Layer", modifier = Modifier.size(16.dp))
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        if (activeLayer != null) {
            // Scrollable parameters section
            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Layer actions card
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.6f)),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(8.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Checkbox(
                                    checked = activeLayer.enabled,
                                    onCheckedChange = { viewModel.updateLayer(safeLayerIndex, activeLayer.copy(enabled = it)) }
                                )
                                Text("Aktifkan Layer", fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                            }

                            Row {
                                IconButton(
                                    onClick = {
                                        viewModel.updateLayer(safeLayerIndex, activeLayer.copy(locked = !activeLayer.locked))
                                    }
                                ) {
                                    Icon(
                                        imageVector = if (activeLayer.locked) Icons.Default.Lock else Icons.Default.LockOpen,
                                        contentDescription = "Lock",
                                        tint = if (activeLayer.locked) MaterialTheme.colorScheme.primary else Color.Gray,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }

                                if (activeConfig.layers.size > 1) {
                                    IconButton(
                                        onClick = {
                                            viewModel.removeLayer(safeLayerIndex)
                                            selectedLayerIndex = 0
                                        }
                                    ) {
                                        Icon(Icons.Default.Delete, contentDescription = "Delete", tint = Color.Red, modifier = Modifier.size(18.dp))
                                    }
                                }
                            }
                        }
                    }
                }

                if (!activeLayer.locked) {
                    // Shape selector
                    item {
                        ParameterGroupCard(title = "Bentuk & Simbol Utama") {
                            ShapeSelectionGrid(
                                selectedShape = activeLayer.shape,
                                onSelect = { viewModel.updateLayer(safeLayerIndex, activeLayer.copy(shape = it)) }
                            )
                        }
                    }

                    // Sizing Sliders parameters
                    item {
                        ParameterGroupCard(title = "Modulasi Ukuran & Jarak") {
                            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                PrecisionSlider(
                                    label = "Lebar (Width)",
                                    value = activeLayer.width,
                                    range = 0f..100f,
                                    onValueChange = { viewModel.updateLayer(safeLayerIndex, activeLayer.copy(width = it)) }
                                )

                                PrecisionSlider(
                                    label = "Tinggi (Height)",
                                    value = activeLayer.height,
                                    range = 0f..100f,
                                    onValueChange = { viewModel.updateLayer(safeLayerIndex, activeLayer.copy(height = it)) }
                                )

                                PrecisionSlider(
                                    label = "Celah Tengah (Center Gap)",
                                    value = activeLayer.gap,
                                    range = 0f..60f,
                                    onValueChange = { viewModel.updateLayer(safeLayerIndex, activeLayer.copy(gap = it)) }
                                )

                                PrecisionSlider(
                                    label = "Ketebalan Garis (Thickness)",
                                    value = activeLayer.thickness,
                                    range = 1f..25f,
                                    onValueChange = { viewModel.updateLayer(safeLayerIndex, activeLayer.copy(thickness = it)) }
                                )

                                PrecisionSlider(
                                    label = "Radius Lingkaran (Radius)",
                                    value = activeLayer.radius,
                                    range = 0f..80f,
                                    onValueChange = { viewModel.updateLayer(safeLayerIndex, activeLayer.copy(radius = it)) }
                                )

                                PrecisionSlider(
                                    label = "Rasio Skala Horisontal (Scale X)",
                                    value = activeLayer.scaleX,
                                    range = 0.5f..2.5f,
                                    onValueChange = { viewModel.updateLayer(safeLayerIndex, activeLayer.copy(scaleX = it)) }
                                )

                                PrecisionSlider(
                                    label = "Rasio Skala Vertikal (Scale Y)",
                                    value = activeLayer.scaleY,
                                    range = 0.5f..2.5f,
                                    onValueChange = { viewModel.updateLayer(safeLayerIndex, activeLayer.copy(scaleY = it)) }
                                )
                            }
                        }
                    }

                    // Colors setup
                    item {
                        ParameterGroupCard(title = "Sistem Warna & Efek") {
                            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                // color type solid, gradient, rainbow
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    listOf("Solid", "Gradient", "Rainbow").forEach { type ->
                                        val selected = activeLayer.colorType == type
                                        Box(
                                            modifier = Modifier
                                                .weight(1f)
                                                .clip(RoundedCornerShape(8.dp))
                                                .background(if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant)
                                                .clickable { viewModel.updateLayer(safeLayerIndex, activeLayer.copy(colorType = type)) }
                                                .padding(vertical = 6.dp),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text(
                                                type,
                                                color = if (selected) Color.Black else MaterialTheme.colorScheme.onBackground,
                                                fontSize = 12.sp,
                                                fontWeight = FontWeight.Bold
                                            )
                                        }
                                    }
                                }

                                // Color presets color grids
                                ColorGridSelector(
                                    selectedColorHex = activeLayer.primaryColor,
                                    onColorSelect = { viewModel.updateLayer(safeLayerIndex, activeLayer.copy(primaryColor = it)) }
                                )

                                if (activeLayer.colorType == "Gradient") {
                                    Text("Warna Sekunder (Gradasi)", fontSize = 11.sp, color = Color.Gray)
                                    ColorGridSelector(
                                        selectedColorHex = activeLayer.secondaryColor,
                                        onColorSelect = { viewModel.updateLayer(safeLayerIndex, activeLayer.copy(secondaryColor = it)) }
                                    )
                                }

                                PrecisionSlider(
                                    label = "Transparansi (Opacity)",
                                    value = activeLayer.opacity,
                                    range = 0.1f..1.0f,
                                    onValueChange = { viewModel.updateLayer(safeLayerIndex, activeLayer.copy(opacity = it)) }
                                )

                                PrecisionSlider(
                                    label = "Sudut Rotasi (Rotation Angle)",
                                    value = activeLayer.rotation,
                                    range = 0f..360f,
                                    onValueChange = { viewModel.updateLayer(safeLayerIndex, activeLayer.copy(rotation = it)) }
                                )
                            }
                        }
                    }

                    // Bloom Glow and Outline card
                    item {
                        ParameterGroupCard(title = "Efek Khusus & Pendeteksian") {
                            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text("Efek Neon Bloom / Glow", fontSize = 13.sp, fontWeight = FontWeight.Medium)
                                    Switch(
                                        checked = activeLayer.glowEnabled,
                                        onCheckedChange = { viewModel.updateLayer(safeLayerIndex, activeLayer.copy(glowEnabled = it)) }
                                    )
                                }

                                if (activeLayer.glowEnabled) {
                                    PrecisionSlider(
                                        label = "Radius Glow",
                                        value = activeLayer.glowRadius,
                                        range = 2f..25f,
                                        onValueChange = { viewModel.updateLayer(safeLayerIndex, activeLayer.copy(glowRadius = it)) }
                                    )
                                }

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text("Garis Tepi (Outline/Border)", fontSize = 13.sp, fontWeight = FontWeight.Medium)
                                    Switch(
                                        checked = activeLayer.outlineEnabled,
                                        onCheckedChange = { viewModel.updateLayer(safeLayerIndex, activeLayer.copy(outlineEnabled = it)) }
                                    )
                                }

                                if (activeLayer.outlineEnabled) {
                                    PrecisionSlider(
                                        label = "Lebar Garis Tepi",
                                        value = activeLayer.outlineThickness,
                                        range = 0.5f..4f,
                                        onValueChange = { viewModel.updateLayer(safeLayerIndex, activeLayer.copy(outlineThickness = it)) }
                                    )
                                }

                                // Breathing movements
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text("Animasi Denyut (Pulse)", fontSize = 13.sp, fontWeight = FontWeight.Medium)
                                    Row {
                                        listOf("None", "Breathing", "Pulse").forEach { style ->
                                            val currentStyle = activeLayer.pulseEffect == style
                                            Box(
                                                modifier = Modifier
                                                    .padding(horizontal = 4.dp)
                                                    .clip(RoundedCornerShape(6.dp))
                                                    .background(if (currentStyle) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant)
                                                    .clickable { viewModel.updateLayer(safeLayerIndex, activeLayer.copy(pulseEffect = style)) }
                                                    .padding(horizontal = 10.dp, vertical = 4.dp)
                                            ) {
                                                Text(style, color = if (currentStyle) Color.Black else MaterialTheme.colorScheme.onBackground, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                } else {
                    item {
                        Box(
                            modifier = Modifier.fillMaxWidth().padding(32.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Icon(Icons.Default.Lock, contentDescription = "Locked", modifier = Modifier.size(48.dp), tint = Color.Gray)
                                Spacer(modifier = Modifier.height(10.dp))
                                Text("Layer Ini Dikunci.", fontWeight = FontWeight.Bold, color = Color.Gray)
                                TextButton(onClick = { viewModel.updateLayer(safeLayerIndex, activeLayer.copy(locked = false)) }) {
                                    Text("Buka Kunci untuk Mengedit", color = MaterialTheme.colorScheme.primary)
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showSaveDialog) {
        AlertDialog(
            onDismissRequest = { showSaveDialog = false },
            title = { Text("Simpan ke Galeri") },
            text = {
                Column {
                    OutlinedTextField(
                        value = presetNameInput,
                        onValueChange = { presetNameInput = it },
                        label = { Text("Nama Preset") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Text("Kategori", fontSize = 12.sp, color = Color.Gray)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        listOf("FPS", "Sniper", "Tactical", "Neon", "Custom").forEach { cat ->
                            val isSelected = presetCategoryInput == cat
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant)
                                    .clickable { presetCategoryInput = cat }
                                    .padding(vertical = 6.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(cat, color = if (isSelected) Color.Black else MaterialTheme.colorScheme.onBackground, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (presetNameInput.isNotBlank()) {
                            viewModel.saveCurrentPreset(presetNameInput, presetCategoryInput)
                            showSaveDialog = false
                        }
                    }
                ) {
                    Text("OK")
                }
            },
            dismissButton = {
                TextButton(onClick = { showSaveDialog = false }) {
                    Text("Batal")
                }
            }
        )
    }
}

@Composable
fun ParameterGroupCard(
    title: String,
    content: @Composable () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.6f)),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Text(
                text = title,
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.padding(bottom = 12.dp),
                fontFamily = FontFamily.Monospace
            )
            content()
        }
    }
}

@Composable
fun ShapeSelectionGrid(
    selectedShape: String,
    onSelect: (String) -> Unit
) {
    val shapes = listOf("Plus", "Cross", "Dot", "Circle", "Hollow Circle", "T-Shape", "Chevron", "Diamond", "Square", "Triangle", "Sniper", "Tactical", "Minimal")
    
    LazyRow(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        items(shapes) { shape ->
            val isSelected = selectedShape == shape
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .background(if (isSelected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant)
                    .clickable { onSelect(shape) }
                    .padding(horizontal = 14.dp, vertical = 8.dp)
            ) {
                Text(
                    text = shape,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = if (isSelected) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onBackground
                )
            }
        }
    }
}

@Composable
fun ColorGridSelector(
    selectedColorHex: String,
    onColorSelect: (String) -> Unit
) {
    val presets = listOf(
        "#FF00FF00", // Green
        "#FFFF0000", // Red
        "#FF00FFFF", // Cyan
        "#FFFFFF00", // Yellow
        "#FFFFFFFF", // White
        "#FFFF00FF", // Purple/Pink
        "#FFFF6600", // Orange
        "#FF000000"  // Black
    )

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        presets.forEach { hex ->
            val isSelected = selectedColorHex.equals(hex, ignoreCase = true)
            Box(
                modifier = Modifier
                    .size(32.dp)
                    .clip(CircleShape)
                    .background(Color(android.graphics.Color.parseColor(hex)))
                    .border(
                        width = 2.dp,
                        color = if (isSelected) MaterialTheme.colorScheme.primary else Color.Transparent,
                        shape = CircleShape
                    )
                    .clickable { onColorSelect(hex) }
            )
        }
    }
}

@Composable
fun PrecisionSlider(
    label: String,
    value: Float,
    range: ClosedFloatingPointRange<Float>,
    onValueChange: (Float) -> Unit
) {
    Column {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(label, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f))
            Text(
                String.format(Locale.US, "%.1f", value),
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary,
                fontFamily = FontFamily.Monospace
            )
        }
        Slider(
            value = value,
            onValueChange = onValueChange,
            valueRange = range,
            colors = SliderDefaults.colors(
                thumbColor = MaterialTheme.colorScheme.primary,
                activeTrackColor = MaterialTheme.colorScheme.primary
            )
        )
    }
}

// 5. SETTINGS SCREEN UI
@Composable
fun SettingsScreen(viewModel: MainViewModel, isOverlayActive: Boolean) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val clipboardManager = LocalClipboardManager.current
    val currentTheme by viewModel.themeSelection.collectAsState()
    val activeConfig by viewModel.activeConfig.collectAsState()
    val showStatsHud by OverlayStateManager.showStatsHud.collectAsState()

    val cloudStateSyncing by viewModel.cloudSyncing.collectAsState()
    val cloudStateSyncTime by viewModel.cloudSyncTime.collectAsState()

    var customJsonInput by remember { mutableStateOf("") }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Text(
                text = "Setelan Studio",
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onBackground
            )
            Text(
                text = "Sesuaikan setelan aplikasi dan parameter debug",
                fontSize = 12.sp,
                color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.5f)
            )
        }

        // Section 1: Visual Theme
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.6f)),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        "Tema Aplikasi (Realtime)",
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                        color = MaterialTheme.colorScheme.primary,
                        fontFamily = FontFamily.Monospace
                    )
                    Spacer(modifier = Modifier.height(10.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        listOf("Dark", "Light", "Amoled").forEach { t ->
                            val selected = currentTheme == t
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant)
                                    .clickable { viewModel.setTheme(t) }
                                    .padding(vertical = 10.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = t,
                                    color = if (selected) Color.Black else MaterialTheme.colorScheme.onBackground,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
            }
        }

        // Section 2: General & Permissions Calibration states
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.6f)),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        "Setelan Kontrol Overlay",
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                        color = MaterialTheme.colorScheme.primary,
                        fontFamily = FontFamily.Monospace
                    )
                    Spacer(modifier = Modifier.height(10.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text("Akses Abaikan Sentuhan", fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                            Text("Sentuhan menembus crosshair ke dalam game", fontSize = 11.sp, color = Color.Gray)
                        }
                        Switch(
                            checked = activeConfig.ignoreTouches,
                            onCheckedChange = { viewModel.updateGlobalParams(activeConfig.scale, it, activeConfig.lockOverlay, activeConfig.offsetX, activeConfig.offsetY) }
                        )
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text("Kunci Posisi Overlay", fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                            Text("Mencegah pergeseran tak sengaja", fontSize = 11.sp, color = Color.Gray)
                        }
                        Switch(
                            checked = activeConfig.lockOverlay,
                            onCheckedChange = { viewModel.updateGlobalParams(activeConfig.scale, activeConfig.ignoreTouches, it, activeConfig.offsetX, activeConfig.offsetY) }
                        )
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text("Status Perangkat (HUD Stats)", fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                            Text("CPU, RAM, Suhu, Baterai, FPS, dan Uptime real-time", fontSize = 11.sp, color = Color.Gray)
                        }
                        Switch(
                            checked = showStatsHud,
                            onCheckedChange = { OverlayStateManager.setStatsHudVisible(it) }
                        )
                    }
                }
            }
        }

        // Section 3: Backup Profile & JSON Exporters
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.6f)),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        "Ekspor & Impor Cadangan",
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                        color = MaterialTheme.colorScheme.primary,
                        fontFamily = FontFamily.Monospace
                    )
                    Spacer(modifier = Modifier.height(10.dp))

                    Button(
                        onClick = {
                            val exported = viewModel.exportPresetToJson()
                            clipboardManager.setText(AnnotatedString(exported))
                            scope.launch {
                                viewModel.uiNotification.emit("JSON Berhasil Disalin ke Clipboard!")
                            }
                        },
                        modifier = Modifier.fillMaxWidth(),
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondaryContainer, contentColor = MaterialTheme.colorScheme.onSecondaryContainer)
                    ) {
                        Icon(Icons.Default.ContentCopy, contentDescription = "Salin")
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Salin JSON Preset Aktif")
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    OutlinedTextField(
                        value = customJsonInput,
                        onValueChange = { customJsonInput = it },
                        placeholder = { Text("Tempel JSON preset di sini...", fontSize = 13.sp) },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(10.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = MaterialTheme.colorScheme.primary,
                            unfocusedBorderColor = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.2f)
                        )
                    )

                    Spacer(modifier = Modifier.height(6.dp))

                    Button(
                        onClick = {
                            if (customJsonInput.isNotBlank()) {
                                val success = viewModel.importPresetFromJson(customJsonInput)
                                if (success) {
                                    customJsonInput = ""
                                } else {
                                    scope.launch {
                                        viewModel.uiNotification.emit("Gagal mengimpor: Struktur JSON salah!")
                                    }
                                }
                            }
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Default.Download, contentDescription = "Simpan")
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Terapkan JSON Preset")
                    }
                }
            }
        }

        // Section 4: Simulated Realtime Cloud synchronization
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.6f)),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                "Sinkronisasi Profil Cloud",
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp,
                                color = MaterialTheme.colorScheme.primary,
                                fontFamily = FontFamily.Monospace
                            )
                            Text(
                                "Cadangkan kustomisasi Anda secara aman",
                                fontSize = 11.sp,
                                color = Color.Gray
                            )
                        }

                        Icon(
                            imageVector = Icons.Default.CloudSync,
                            contentDescription = "Cloud Icon",
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Status: ${if (cloudStateSyncTime != null) "Tersambung" else "Belum Sinkron"}",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = if (cloudStateSyncTime != null) Color(0xFF00FFCC) else Color.Gray
                        )

                        if (cloudStateSyncTime != null) {
                            val date = Date(cloudStateSyncTime!!)
                            val sdf = SimpleDateFormat("HH:mm:ss dd-MM-yyyy", Locale.getDefault())
                            Text(
                                text = "Terakhir: ${sdf.format(date)}",
                                fontSize = 10.sp,
                                color = Color.LightGray
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    if (cloudStateSyncing) {
                        CircularProgressIndicator(
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(24.dp)
                        )
                    } else {
                        Button(
                            onClick = { viewModel.syncWithCloud() },
                            modifier = Modifier.fillMaxWidth(),
                            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primaryContainer, contentColor = MaterialTheme.colorScheme.onPrimaryContainer)
                        ) {
                            Icon(Icons.Default.CloudUpload, contentDescription = "Sync Cloud", modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Sinkronisasi Sekarang (Real-time)")
                        }
                    }
                }
            }
        }
    }
}
