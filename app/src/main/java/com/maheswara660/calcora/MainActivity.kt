package com.maheswara660.calcora

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.os.Bundle
import android.view.HapticFeedbackConstants
import android.view.SoundEffectConstants
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.maheswara660.calcora.calculator.Evaluator
import com.maheswara660.calcora.engine.CalcFormatter
import com.maheswara660.calcora.history.DBHelper
import com.maheswara660.calcora.history.HistoryData
import com.maheswara660.calcora.settings.Config
import com.maheswara660.calcora.ui.AboutScreen
import com.maheswara660.calcora.ui.components.*
import com.maheswara660.calcora.ui.theme.CalcoraTheme
import com.maheswara660.calcora.ui.theme.CustomAccents
import com.maheswara660.calcora.ui.theme.ThemeConfig

/**
 * Main entry point for the Calcora application.
 * Handles the activity lifecycle and sets up the root Compose theme and navigation.
 */
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            CalcoraTheme {
                CalculatorApp()
            }
        }
    }
}

/**
 * Root composable for application-wide navigation and state management.
 * Orchestrates the transitions between the calculator, history, settings, and about screens.
 */
@Composable
fun CalculatorApp() {
    var currentScreen by remember { mutableStateOf("calculator") }
    var isScientificMode by remember { mutableStateOf(false) }
    val context = LocalContext.current
    val dbHelper = remember { DBHelper(context) }

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background
    ) {
        when (currentScreen) {
            "calculator" -> CalculatorScreen(
                isScientific = isScientificMode,
                onToggleScientific = { isScientificMode = !isScientificMode },
                onNavigateToHistory = { currentScreen = "history" },
                onNavigateToSettings = { currentScreen = "settings" },
                onSaveToHistory = { expr, res -> dbHelper.insertData(expr, res) }
            )
            "history" -> HistoryScreen(
                dbHelper = dbHelper,
                onBack = { currentScreen = "calculator" }
            )
            "settings" -> SettingsScreen(
                onBack = { currentScreen = "calculator" },
                onNavigateToAbout = { currentScreen = "about" }
            )
            "about" -> AboutScreen(
                onBack = { currentScreen = "settings" }
            )
        }
    }
}

/**
 * The primary calculator interface supporting both standard and scientific layouts.
 * Manages expression entry, evaluation logic, and real-time display updates.
 */
@Composable
fun CalculatorScreen(
    isScientific: Boolean,
    onToggleScientific: () -> Unit,
    onNavigateToHistory: () -> Unit,
    onNavigateToSettings: () -> Unit,
    onSaveToHistory: (String, String) -> Unit
) {
    var expression by remember { mutableStateOf("") }
    var result by remember { mutableStateOf("") }
    var previousCalculation by remember { mutableStateOf("") }
    var isInverse by remember { mutableStateOf(false) }
    val view = LocalView.current
    val context = LocalContext.current

    CalcoraInvertedScreen(
        topBar = {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Calcora",
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.padding(start = 12.dp)
                )
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = onNavigateToHistory) {
                        Icon(Icons.Rounded.History, contentDescription = "History", tint = MaterialTheme.colorScheme.onSurface)
                    }
                    IconButton(onClick = onToggleScientific) {
                        Icon(
                            imageVector = if (isScientific) Icons.Rounded.Calculate else Icons.Rounded.Science,
                            contentDescription = "Toggle Mode",
                            tint = MaterialTheme.colorScheme.onSurface
                        )
                    }
                    IconButton(onClick = onNavigateToSettings) {
                        Icon(Icons.Rounded.Dashboard, contentDescription = "Settings", tint = MaterialTheme.colorScheme.onSurface)
                    }
                }
            }
        },
        displayContent = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .padding(bottom = 12.dp),
                verticalArrangement = Arrangement.Bottom,
                horizontalAlignment = Alignment.End
            ) {
                if (previousCalculation.isNotEmpty()) {
                    Text(
                        text = previousCalculation,
                        fontSize = 32.sp,
                        modifier = Modifier.fillMaxWidth(),
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f),
                        textAlign = TextAlign.End,
                        maxLines = 1
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                }
                Text(
                    text = CalcFormatter.formatExpression(expression),
                    fontSize = if (isScientific) 64.sp else 80.sp,
                    modifier = Modifier.fillMaxWidth(),
                    color = MaterialTheme.colorScheme.onSurface,
                    textAlign = TextAlign.End,
                    lineHeight = if (isScientific) 72.sp else 90.sp
                )
                if (result.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = result,
                        fontSize = if (isScientific) 80.sp else 110.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.fillMaxWidth(),
                        color = MaterialTheme.colorScheme.primary,
                        textAlign = TextAlign.End,
                        lineHeight = if (isScientific) 90.sp else 120.sp
                    )
                }
            }
        },
        keypadContent = {
            val normalButtons = listOf(
                listOf("C", "(", ")", "/"),
                listOf("7", "8", "9", "*"),
                listOf("4", "5", "6", "-"),
                listOf("1", "2", "3", "+"),
                listOf("0", ".", "AC", "=")
            )

            val scientificButtons = listOf(
                listOf("sin", "cos", "tan", "sqrt", "log"),
                listOf("sinh", "cosh", "tanh", "ln", "abs"),
                listOf("π", "e", "^", "!", "inv"),
                listOf("7", "8", "9", "(", ")"),
                listOf("4", "5", "6", "*", "/"),
                listOf("1", "2", "3", "+", "-"),
                listOf("C", "0", ".", "AC", "=")
            )

            val activeButtons = if (isScientific) scientificButtons else normalButtons

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                activeButtons.forEach { row ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        row.forEach { btn ->
                            val buttonText = when (btn) {
                                "sin" -> if (isInverse) "sin⁻¹" else "sin"
                                "cos" -> if (isInverse) "cos⁻¹" else "cos"
                                "tan" -> if (isInverse) "tan⁻¹" else "tan"
                                else -> btn
                            }
                            CalcoraButton(
                                text = buttonText,
                                onClick = {
                                    if (Config.enableButtonSounds) {
                                        val audioManager = context.getSystemService(Context.AUDIO_SERVICE) as android.media.AudioManager
                                        audioManager.playSoundEffect(android.media.AudioManager.FX_KEYPRESS_STANDARD)
                                    }
                                    when (btn) {
                                        "C" -> if (expression.isNotEmpty()) expression = expression.dropLast(1)
                                        "AC" -> {
                                            previousCalculation = if (expression.isNotEmpty() && result.isNotEmpty()) "$expression = $result" else ""
                                            expression = ""
                                            result = ""
                                        }
                                        "=" -> {
                                            val finalRes = Evaluator.evaluate(expression)
                                            if (finalRes.isNotEmpty() && finalRes != "Error") {
                                                onSaveToHistory(expression, finalRes)
                                                previousCalculation = "$expression ="
                                                expression = finalRes
                                                result = ""
                                            }
                                        }
                                        "inv" -> isInverse = !isInverse
                                        "sin", "cos", "tan" -> {
                                            val func = if (isInverse) "${btn}⁻¹(" else "$btn("
                                            expression += func
                                        }
                                        "ln", "log", "sinh", "cosh", "tanh", "abs" -> expression += "$btn("
                                        "sqrt" -> expression += "√("
                                        else -> expression += btn
                                    }
                                },
                                modifier = Modifier.weight(1f),
                                fontSize = if (isScientific) 16.sp else 24.sp,
                                contentPadding = if (isScientific) PaddingValues(vertical = 12.dp) else PaddingValues(vertical = 22.dp),
                                containerColor = when (btn) {
                                    "=", "/", "*", "-", "+" -> MaterialTheme.colorScheme.primary
                                    "C", "AC" -> MaterialTheme.colorScheme.errorContainer
                                    "sin", "cos", "tan", "sqrt", "ln", "log", "π", "e", "^", "!", "sinh", "cosh", "tanh", "abs", "inv" -> MaterialTheme.colorScheme.secondaryContainer
                                    else -> MaterialTheme.colorScheme.surfaceContainerHigh
                                },
                                contentColor = when (btn) {
                                    "=", "/", "*", "-", "+" -> MaterialTheme.colorScheme.onPrimary
                                    "C", "AC" -> MaterialTheme.colorScheme.onErrorContainer
                                    else -> MaterialTheme.colorScheme.onSurface
                                }
                            )
                        }
                    }
                }
            }
        }
    )
}

/**
 * Screen displaying the history of past calculations.
 * Allows users to review, copy, and clear calculation logs.
 */
@Composable
fun HistoryScreen(
    dbHelper: DBHelper,
    onBack: () -> Unit
) {
    var showOptions by remember { mutableStateOf(false) }
    val context = LocalContext.current
    var historyItems by remember { mutableStateOf(dbHelper.selectAllOrderByDate()) }

    BackHandler(onBack = onBack)

    CalcoraScreen(
        topBar = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onBack) {
                    Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back", tint = MaterialTheme.colorScheme.onSurface)
                }
                Text("History", fontSize = 24.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
            }
        }
    ) { paddingValues ->
        Box(modifier = Modifier.fillMaxSize()) {
            if (historyItems.isEmpty()) {
                Column(
                    modifier = Modifier.fillMaxSize(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.History,
                        contentDescription = null,
                        modifier = Modifier.size(80.dp),
                        tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.3f)
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        text = "No history yet",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(top = paddingValues.calculateTopPadding(), bottom = 100.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    itemsIndexed(historyItems) { _, item ->
                        HistoryItem(item) {
                            val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                            val clip = ClipData.newPlainText("Calculation Result", item.result)
                            clipboard.setPrimaryClip(clip)
                            Toast.makeText(context, "Result copied to clipboard", Toast.LENGTH_SHORT).show()
                        }
                    }
                }
            }

            FloatingActionButton(
                onClick = { showOptions = true },
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(bottom = 32.dp),
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary
            ) {
                Icon(Icons.Rounded.Delete, contentDescription = "Clear History")
            }
        }
    }

    if (showOptions) {
        @OptIn(ExperimentalMaterial3Api::class)
        CalcoraBottomSheet(
            onDismissRequest = { showOptions = false },
            title = "Clear History"
        ) {
            Column(modifier = Modifier.padding(horizontal = 16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "Are you sure you want to clear all history data? This action cannot be undone.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(horizontal = 8.dp)
                )
                Row(
                    modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    OutlinedButton(
                        onClick = { showOptions = false },
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("Cancel")
                    }
                    Button(
                        onClick = {
                            dbHelper.clearTable()
                            historyItems = emptyList()
                            showOptions = false
                        },
                        modifier = Modifier.weight(1f),
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                    ) {
                        Text("Clear All")
                    }
                }
            }
        }
    }
}

/**
 * Application settings interface for customizing theme, accent colors, and sounds.
 */
@Composable
fun SettingsScreen(
    onBack: () -> Unit,
    onNavigateToAbout: () -> Unit
) {
    var showThemeSheet by remember { mutableStateOf(false) }
    var showAccentSheet by remember { mutableStateOf(false) }

    BackHandler(onBack = onBack)

    CalcoraScreen(
        topBar = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onBack) {
                    Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back", tint = MaterialTheme.colorScheme.onSurface)
                }
                Text("Settings", fontSize = 24.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
            }
        }
    ) { paddingValues ->
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(top = paddingValues.calculateTopPadding(), bottom = 32.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            item {
                Text("Appearance", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary, modifier = Modifier.padding(start = 16.dp, top = 8.dp, bottom = 8.dp))
            }
            item {
                CalcoraSegmentedListItem(
                    onClick = { showThemeSheet = true },
                    isFirstItem = true,
                    isLastItem = false,
                    leadingContent = { Icon(Icons.Rounded.Palette, contentDescription = null) },
                    content = { Column {
                        Text("Theme Mode")
                        Text(Config.theme.name.lowercase().capitalize(), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f))
                    }}
                )
            }
            item {
                CalcoraSegmentedListItem(
                    onClick = { showAccentSheet = true },
                    isFirstItem = false,
                    isLastItem = true,
                    leadingContent = { Icon(Icons.Rounded.Brush, contentDescription = null) },
                    content = { Column {
                        Text("Accent Color")
                        Text(if (Config.accentColorIndex == -1) "Material You" else CustomAccents.getOrNull(Config.accentColorIndex)?.name ?: "Custom", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f))
                    }}
                )
            }
            item {
                Text("General", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary, modifier = Modifier.padding(start = 16.dp, top = 24.dp, bottom = 8.dp))
            }
            item {
                CalcoraSegmentedListItem(
                    onClick = { Config.enableButtonSounds = !Config.enableButtonSounds },
                    isFirstItem = true,
                    isLastItem = true,
                    leadingContent = { Icon(Icons.AutoMirrored.Rounded.VolumeUp, contentDescription = null) },
                    trailingContent = { CalcoraSwitch(checked = Config.enableButtonSounds, onCheckedChange = { Config.enableButtonSounds = it }) },
                    content = { Column(modifier = Modifier.weight(1f)) {
                        Text("Button Sounds")
                        Text("Audible feedback on press", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f))
                    }}
                )
            }
            item {
                Text("Information", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary, modifier = Modifier.padding(start = 16.dp, top = 24.dp, bottom = 8.dp))
            }
            item {
                CalcoraSegmentedListItem(
                    onClick = onNavigateToAbout,
                    isFirstItem = true,
                    isLastItem = true,
                    leadingContent = { Icon(Icons.Rounded.Info, contentDescription = null) },
                    content = { Column {
                        Text("About")
                        Text("Version, licenses and developer", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f))
                    }}
                )
            }
        }
    }

    if (showThemeSheet) {
        ThemeSelectionSheet(onDismiss = { showThemeSheet = false })
    }

    if (showAccentSheet) {
        AccentSelectionSheet(onDismiss = { showAccentSheet = false })
    }
}

/**
 * Individual history record component.
 */
@Composable
fun HistoryItem(item: HistoryData, onClick: () -> Unit) {
    Surface(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.7f)
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = item.expression,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = item.result,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
            }
            Icon(
                imageVector = Icons.Rounded.ContentCopy,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f),
                modifier = Modifier.size(20.dp)
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ThemeSelectionSheet(onDismiss: () -> Unit) {
    var tempTheme by remember { mutableStateOf(Config.theme) }
    CalcoraBottomSheet(onDismissRequest = onDismiss, title = "Select Theme") {
        Column(modifier = Modifier.padding(horizontal = 16.dp)) {
            Column(modifier = Modifier.weight(1f, fill = false), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                ThemeConfig.entries.forEachIndexed { index, config ->
                    CalcoraSegmentedListItem(
                        onClick = { tempTheme = config },
                        isFirstItem = index == 0,
                        isLastItem = index == ThemeConfig.entries.size - 1,
                        leadingContent = { RadioButton(selected = tempTheme == config, onClick = null) },
                        content = { Text(config.name.lowercase().capitalize()) }
                    )
                }
            }
            Spacer(modifier = Modifier.height(16.dp))
            Row(
                modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedButton(onClick = onDismiss, modifier = Modifier.weight(1f)) { Text("Cancel") }
                Button(onClick = { Config.theme = tempTheme; onDismiss() }, modifier = Modifier.weight(1f)) { Text("Apply") }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AccentSelectionSheet(onDismiss: () -> Unit) {
    var tempIndex by remember { mutableIntStateOf(Config.accentColorIndex) }
    CalcoraBottomSheet(onDismissRequest = onDismiss, title = "Select Accent") {
        Column(modifier = Modifier.padding(horizontal = 16.dp)) {
            LazyColumn(modifier = Modifier.weight(1f, fill = false), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                item {
                    CalcoraSegmentedListItem(
                        onClick = { tempIndex = -1 },
                        isFirstItem = true,
                        isLastItem = false,
                        leadingContent = { RadioButton(selected = tempIndex == -1, onClick = null) },
                        content = { Text("Material You (Dynamic)") }
                    )
                }
                itemsIndexed(CustomAccents) { index, accent ->
                    CalcoraSegmentedListItem(
                        onClick = { tempIndex = index },
                        isFirstItem = false,
                        isLastItem = index == CustomAccents.lastIndex,
                        leadingContent = {
                            Box(modifier = Modifier.size(24.dp).clip(CircleShape).background(accent.primary), contentAlignment = Alignment.Center) {
                                if (tempIndex == index) Icon(Icons.Rounded.Check, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                            }
                        },
                        content = { Text(accent.name) }
                    )
                }
            }
            Spacer(modifier = Modifier.height(16.dp))
            Row(
                modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedButton(onClick = onDismiss, modifier = Modifier.weight(1f)) { Text("Cancel") }
                Button(onClick = { Config.accentColorIndex = tempIndex; onDismiss() }, modifier = Modifier.weight(1f)) { Text("Apply") }
            }
        }
    }
}

fun String.capitalize() = this.lowercase().replaceFirstChar { it.uppercase() }