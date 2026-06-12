package com.example

import java.util.Locale
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.TextStyle
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.FieldLog
import com.example.ui.theme.MyApplicationTheme
import com.example.ui.theme.SafetyYellowPrimary

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MyApplicationTheme {
                Scaffold(
                    modifier = Modifier
                        .fillMaxSize()
                        .testTag("main_scaffold")
                ) { innerPadding ->
                    MainScreen(
                        modifier = Modifier.padding(innerPadding)
                    )
                }
            }
        }
    }
}

// Data class representing common fault records
data class FaultCodeItem(
    val code: String,
    val source: String,
    val title: String,
    val description: String,
    val checkpoints: List<String>
)

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun MainScreen(
    modifier: Modifier = Modifier,
    viewModel: MainViewModel = viewModel()
) {
    val activeTab by viewModel.activeTab.collectAsState()
    val clipboardManager = LocalClipboardManager.current
    val context = LocalContext.current

    // Background decoration with subtle technical grid overlay
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .drawBehind {
                val gridSpacing = 40.dp.toPx()
                val gridColor = Color(0xFF1E2830).copy(alpha = 0.45f)
                val strokeWidth = 1.dp.toPx()
                // Vertical lines
                var x = 0f
                while (x < size.width) {
                    drawLine(gridColor, Offset(x, 0f), Offset(x, size.height), strokeWidth)
                    x += gridSpacing
                }
                // Horizontal lines
                var y = 0f
                while (y < size.height) {
                    drawLine(gridColor, Offset(0f, y), Offset(size.width, y), strokeWidth)
                    y += gridSpacing
                }
            }
    ) {
        // --- 1. APPS HEADER BAR ---
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(8.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.95f)),
            elevation = CardDefaults.cardElevation(defaultElevation = 6.dp),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.25f))
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Animated flashing system state beacon and badge
                Box(
                    modifier = Modifier
                        .size(46.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.15f)),
                    contentAlignment = Alignment.Center
                ) {
                    val infiniteTransition = rememberInfiniteTransition(label = "beacon_anim")
                    val pulseAlpha by infiniteTransition.animateFloat(
                        initialValue = 0.4f,
                        targetValue = 1.0f,
                        animationSpec = infiniteRepeatable(
                            animation = tween(1200, easing = FastOutSlowInEasing),
                            repeatMode = RepeatMode.Reverse
                        ),
                        label = "beacon_pulse"
                    )
                    
                    Icon(
                        imageVector = Icons.Filled.Handyman,
                        contentDescription = "Engineering Tool",
                        tint = MaterialTheme.colorScheme.primary.copy(alpha = pulseAlpha),
                        modifier = Modifier.size(24.dp)
                    )
                }

                Spacer(modifier = Modifier.width(12.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = "GENERATOR MECHANIC AI",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Black,
                            letterSpacing = 1.sp,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(4.dp))
                                .background(Color(0xFF2E7D32))
                                .padding(horizontal = 4.dp, vertical = 2.dp)
                        ) {
                            Text(
                                text = "SATELLITE ACTIVE",
                                fontSize = 8.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                        }
                    }
                    Text(
                        text = "Real-Time Diagnostic co-Pilot & Schematics Guidance",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.65f)
                    )
                }
            }

            // Quick Generator Live Instrument Data Telemetry Simulation Panel
            Divider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.15f))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color(0xFF0D1013))
                    .padding(vertical = 4.dp, horizontal = 12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                TelemetryIndicator(label = "SYS FREQ", value = "50.2 Hz", ok = true)
                TelemetryIndicator(label = "GEN SPEED", value = "1506 RPM", ok = true)
                TelemetryIndicator(label = "LINE VOLTS", value = "401.4 V AC", ok = true)
                TelemetryIndicator(label = "OIL PRESS", value = "4.2 BAR", ok = true)
            }
        }

        // --- 2. WORKSPACE TAB SELECTION BAR ---
        ScrollableTabRow(
            selectedTabIndex = activeTab.ordinal,
            containerColor = Color.Transparent,
            contentColor = MaterialTheme.colorScheme.primary,
            edgePadding = 8.dp,
            divider = {},
            indicator = { tabPositions ->
                TabRowDefaults.Indicator(
                    modifier = Modifier.tabIndicatorOffset(tabPositions[activeTab.ordinal]),
                    height = 3.dp,
                    color = MaterialTheme.colorScheme.primary
                )
            }
        ) {
            MechanicTab.values().forEach { tab ->
                val selected = activeTab == tab
                Tab(
                    selected = selected,
                    onClick = { viewModel.selectTab(tab) },
                    text = {
                        Text(
                            text = when (tab) {
                                MechanicTab.DIAGNOSTICS -> "🔧 Diagnostic AI"
                                MechanicTab.WIRING_SANDBOX -> "🔌 Wiring Sandbox"
                                MechanicTab.PARTS_RECOMMENDER -> "📦 Parts Finder"
                                MechanicTab.FAULT_CODES -> "📋 Fault Codes"
                                MechanicTab.MULTIMETER_LAB -> "⚡ Multimeter Lab"
                                MechanicTab.FIELD_LOGS -> "📓 Service Ledger"
                            },
                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal,
                            fontSize = 12.sp
                        )
                    },
                    modifier = Modifier.testTag("tab_${tab.name.lowercase()}")
                )
            }
        }

        Spacer(modifier = Modifier.height(6.dp))

        // --- 3. CURRENT WORKSPACE CONTENT ---
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .padding(horizontal = 8.dp)
        ) {
            when (activeTab) {
                MechanicTab.DIAGNOSTICS -> DiagnosticWorkspace(viewModel, clipboardManager, context)
                MechanicTab.WIRING_SANDBOX -> WiringSandboxWorkspace(viewModel)
                MechanicTab.PARTS_RECOMMENDER -> PartsRecommenderWorkspace(viewModel, clipboardManager, context)
                MechanicTab.FAULT_CODES -> FaultCodesWorkspace(viewModel)
                MechanicTab.MULTIMETER_LAB -> MultimeterLabWorkspace(viewModel)
                MechanicTab.FIELD_LOGS -> FieldLogsWorkspace(viewModel)
            }
        }
    }
}

// --- SUBCOMPONENT: Telemetry simulator indicator ---
@Composable
fun TelemetryIndicator(label: String, value: String, ok: Boolean) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier = Modifier
                .size(6.dp)
                .clip(RoundedCornerShape(3.dp))
                .background(if (ok) Color(0xFF4CAF50) else Color(0xFFF44336))
        )
        Spacer(modifier = Modifier.width(4.dp))
        Text(
            text = "$label: ",
            fontSize = 9.sp,
            fontWeight = FontWeight.Medium,
            color = Color.Gray,
            fontFamily = FontFamily.Monospace
        )
        Text(
            text = value,
            fontSize = 9.sp,
            fontWeight = FontWeight.Bold,
            color = if (ok) SafetyYellowPrimary else Color.White,
            fontFamily = FontFamily.Monospace
        )
    }
}


// --- 1. DIAGNOSTICS CO-PILOT WORKSPACE ---
@Composable
fun DiagnosticWorkspace(
    viewModel: MainViewModel,
    clipboardManager: androidx.compose.ui.platform.ClipboardManager,
    context: android.content.Context
) {
    val brand by viewModel.generatorBrand.collectAsState()
    val fuel by viewModel.generatorFuel.collectAsState()
    val symptoms by viewModel.symptomInput.collectAsState()
    val outputs by viewModel.diagnosticOutput.collectAsState()
    val isDiagnosing by viewModel.isDiagnosing.collectAsState()

    var showLogSaveDialog by remember { mutableStateOf(false) }
    var serviceActionTaken by remember { mutableStateOf("") }
    var logTitle by remember { mutableStateOf("") }

    val brands = listOf("Cummins", "Caterpillar", "Generac", "Honda Portable", "SDMO / Kohler", "Perkins / Wilson", "Volvo Penta")
    val fuels = listOf("Diesel", "Natural Gas", "Petrol / Gasoline", "Propane LPG")

    val quickSymptoms = listOf(
        "Engine cranks but fails to ignite/start",
        "Engine hunts / surges constantly, unstable frequency",
        "Volt meter reads 0V AC (Loss of AVR residual magnetic flux)",
        "Under-voltage trip during high motor-start load",
        "Black smoke out of exhaust (incorrect fuel air induction)"
    )

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("diagnostic_workspace")
            .padding(bottom = 12.dp)
    ) {
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.2f)),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Text(
                        text = "Generator Configuration",
                        fontWeight = FontWeight.Bold,
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.padding(bottom = 8.dp)
                    )

                    // Brand Dropdow / selection
                    Text("Select Manufacturer Engine Brand:", fontSize = 11.sp, color = Color.Gray)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState())
                            .padding(vertical = 4.dp),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        brands.forEach { item ->
                            val isSelected = brand == item
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline.copy(alpha = 0.1f))
                                    .border(1.dp, if (isSelected) MaterialTheme.colorScheme.primary else Color.Gray.copy(alpha = 0.3f), RoundedCornerShape(8.dp))
                                    .clickable { viewModel.setGeneratorBrand(item) }
                                    .padding(horizontal = 12.dp, vertical = 6.dp)
                            ) {
                                Text(
                                    text = item,
                                    fontSize = 11.sp,
                                    color = if (isSelected) Color.Black else MaterialTheme.colorScheme.onSurface,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    // Fuel selection
                    Text("Fuel / Prime Mover Type:", fontSize = 11.sp, color = Color.Gray)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        fuels.forEach { item ->
                            val isSelected = fuel == item
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline.copy(alpha = 0.1f))
                                    .border(1.dp, if (isSelected) MaterialTheme.colorScheme.primary else Color.Gray.copy(alpha = 0.3f), RoundedCornerShape(8.dp))
                                    .clickable { viewModel.setGeneratorFuel(item) }
                                    .padding(vertical = 6.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = item,
                                    fontSize = 10.sp,
                                    color = if (isSelected) Color.Black else MaterialTheme.colorScheme.onSurface,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                                )
                            }
                        }
                    }
                }
            }
        }

        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.2f)),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Text(
                        text = "Identify Engine & Electrical Symptoms",
                        fontWeight = FontWeight.Bold,
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = "Detail exactly what occurs, or click a quick pre-diagnose issue below:",
                        fontSize = 11.sp,
                        color = Color.Gray
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    TextField(
                        value = symptoms,
                        onValueChange = { viewModel.setSymptomInput(it) },
                        placeholder = { Text("E.g. Cummins diesel starts, but AVR over-excites causing high voltage shutdown...", fontSize = 12.sp) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(100.dp)
                            .testTag("symptom_text_field"),
                        textStyle = TextStyle(fontSize = 12.sp),
                        colors = TextFieldDefaults.colors(
                            focusedContainerColor = Color(0xFF0F1215),
                            unfocusedContainerColor = Color(0xFF0F1215)
                        )
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    // Common problem shortcut clicks
                    Text("FIELD INSIGHT SYMPTOM PRESETS:", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary.copy(alpha = 0.8f))
                    Column(
                        modifier = Modifier.padding(vertical = 4.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        quickSymptoms.forEach { item ->
                            val isSelected = symptoms == item
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(if (isSelected) MaterialTheme.colorScheme.primary.copy(alpha = 0.08f) else Color.Transparent)
                                    .border(1.dp, if (isSelected) MaterialTheme.colorScheme.primary.copy(alpha = 0.4f) else Color.Gray.copy(alpha = 0.15f), RoundedCornerShape(6.dp))
                                    .clickable { viewModel.setSymptomInput(item) }
                                    .padding(8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Warning,
                                    contentDescription = "Symptom",
                                    tint = if (isSelected) MaterialTheme.colorScheme.primary else Color.Gray,
                                    modifier = Modifier.size(14.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = item,
                                    fontSize = 11.sp,
                                    color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.8f)
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Button(
                        onClick = { viewModel.runDiagnosticAssessment() },
                        enabled = !isDiagnosing,
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("run_diagnose_button"),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        if (isDiagnosing) {
                            CircularProgressIndicator(modifier = Modifier.size(24.dp), color = Color.Black)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("ENGINE DIAGNOZING...", color = Color.Black, fontWeight = FontWeight.Bold)
                        } else {
                            Icon(Icons.Filled.Bolt, contentDescription = "Zap", tint = Color.Black)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("RUN DIAGNOSTIC ASSESSMENT", color = Color.Black, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }

        outputs?.let { report ->
            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 6.dp)
                        .testTag("diagnostic_report_card"),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFF0F1317)),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.4f))
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Filled.Info, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "DIAGNOSTIC GUIDANCE REPORT",
                                    fontWeight = FontWeight.Black,
                                    style = MaterialTheme.typography.titleSmall,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }

                            Row {
                                IconButton(onClick = {
                                    clipboardManager.setText(AnnotatedString(report))
                                }) {
                                    Icon(Icons.Filled.ContentCopy, contentDescription = "Copy Report", tint = Color.LightGray)
                                }
                                IconButton(onClick = {
                                    logTitle = "$brand Service call: ${symptoms.take(20)}..."
                                    serviceActionTaken = "Completed electrical AVR & relay diagnosis."
                                    showLogSaveDialog = true
                                }) {
                                    Icon(Icons.Filled.Save, contentDescription = "Save to Ledger", tint = MaterialTheme.colorScheme.primary)
                                }
                            }
                        }

                        Divider(color = MaterialTheme.colorScheme.primary.copy(alpha = 0.15f), modifier = Modifier.padding(vertical = 8.dp))

                        Text(
                            text = report,
                            fontSize = 12.sp,
                            fontFamily = FontFamily.Monospace,
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.95f),
                            lineHeight = 18.sp,
                            modifier = Modifier.padding(vertical = 4.dp)
                        )
                    }
                }
            }
        }
    }

    if (showLogSaveDialog) {
        AlertDialog(
            onDismissRequest = { showLogSaveDialog = false },
            title = { Text("Log Service to Ledger", fontWeight = FontWeight.Bold) },
            text = {
                Column {
                    Text("Add details of this call to your secure field log history:", fontSize = 12.sp)
                    Spacer(modifier = Modifier.height(10.dp))
                    OutlinedTextField(
                        value = logTitle,
                        onValueChange = { logTitle = it },
                        label = { Text("Log Title / Name") },
                        modifier = Modifier.fillMaxWidth(),
                        textStyle = TextStyle(fontSize = 12.sp)
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(
                        value = serviceActionTaken,
                        onValueChange = { serviceActionTaken = it },
                        label = { Text("Physical Rectification / Actions Taken") },
                        modifier = Modifier.fillMaxWidth(),
                        textStyle = TextStyle(fontSize = 12.sp)
                    )
                }
            },
            confirmButton = {
                Button(onClick = {
                    viewModel.saveFieldServiceLog(
                        title = logTitle,
                        model = brand,
                        type = fuel,
                        action = serviceActionTaken,
                        notes = outputs ?: ""
                    )
                    showLogSaveDialog = false
                }) {
                    Text("SAVE TO LEDGER")
                }
            },
            dismissButton = {
                TextButton(onClick = { showLogSaveDialog = false }) {
                    Text("CANCEL")
                }
            }
        )
    }
}


// --- 2. WIRING DIAGRAM SANDBOX WORKSPACE ---
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun WiringSandboxWorkspace(viewModel: MainViewModel) {
    val wires by viewModel.wires.collectAsState()
    val selectedFrom by viewModel.selectedFromPin.collectAsState()
    val isAnalyzing by viewModel.isWiringAnalyzing.collectAsState()
    val analysisResult by viewModel.wiringAnalysisResult.collectAsState()

    var showPresetDialog by remember { mutableStateOf(false) }
    var selectedPresetTitle by remember { mutableStateOf("") }
    var selectedPresetContent by remember { mutableStateOf("") }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("wiring_workspace")
            .padding(bottom = 12.dp)
    ) {
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.2f)),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Text(
                        text = "Interactive Terminal Block Sandbox",
                        fontWeight = FontWeight.Bold,
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = "Simulate terminal strip wiring mapping. Click a source node, then click a target node to connect physical jumper lines.",
                        fontSize = 11.sp,
                        color = Color.Gray
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    // Grid or Scroll List of Node Terminal strip
                    Text("AVAILABLE BOARD TERMINAL STRIPS:", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = Color.Gray)
                    
                    Spacer(modifier = Modifier.height(6.dp))

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(8.dp))
                            .background(Color(0xFF0F1215))
                            .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(8.dp))
                            .padding(10.dp)
                    ) {
                        // Drawing schematic wiring connection preview on internal sandbox Canvas
                        Canvas(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(50.dp)
                                .align(Alignment.Center)
                        ) {
                            // Draws custom connection circuit wire pathways between simulated visual terminal rows
                            wires.forEachIndexed { i, wire ->
                                val startX = 20f + (i * 35f) % size.width
                                val connectionPath = androidx.compose.ui.graphics.Path().apply {
                                    moveTo(startX, 0f)
                                    cubicTo(startX, size.height/2, startX + 50f, size.height/2, startX + 25f, size.height)
                                }
                                drawPath(
                                    path = connectionPath,
                                    color = Color(android.graphics.Color.parseColor(wire.colorHex)),
                                    style = androidx.compose.ui.graphics.drawscope.Stroke(
                                        width = 3.dp.toPx(),
                                        pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 5f), 0f)
                                    )
                                )
                            }
                        }

                        // Terminal node buttons
                        FlowRow(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.Center,
                            maxItemsInEachRow = 3
                        ) {
                            viewModel.availablePins.forEach { pin ->
                                val isSelectedSource = selectedFrom == pin
                                val isLinked = wires.any { it.fromPin == pin || it.toPin == pin }

                                Box(
                                    modifier = Modifier
                                        .padding(4.dp)
                                        .clip(RoundedCornerShape(6.dp))
                                        .background(
                                            if (isSelectedSource) Color(0xFF1B5E20)
                                            else if (isLinked) Color(0xFF1E262E)
                                            else Color(0xFF263238)
                                        )
                                        .border(
                                            width = 1.2.dp,
                                            color = if (isSelectedSource) SafetyYellowPrimary else Color.Transparent,
                                            shape = RoundedCornerShape(6.dp)
                                        )
                                        .clickable {
                                            if (selectedFrom == null) {
                                                viewModel.selectFromPin(pin)
                                            } else {
                                                viewModel.connectPins(pin)
                                            }
                                        }
                                        .padding(horizontal = 10.dp, vertical = 8.dp)
                                ) {
                                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                        Text(
                                            text = pin.name,
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = if (isSelectedSource) Color.White else MaterialTheme.colorScheme.primary
                                        )
                                        Text(
                                            text = pin.component,
                                            fontSize = 8.sp,
                                            color = Color.LightGray
                                        )
                                    }
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    selectedFrom?.let { source ->
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(6.dp))
                                .background(Color(0xFF33691E).copy(alpha = 0.2f))
                                .border(1.dp, Color(0xFF689F38), RoundedCornerShape(6.dp))
                                .padding(8.dp)
                        ) {
                            Text(
                                text = "👉 SOURCE SELECTOR CURRENT: [${source.component} - ${source.name}]. Now click another terminal to bridge connection.",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF8BC34A)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    // Listed wires
                    if (wires.isNotEmpty()) {
                        Text("ACTIVE TERMINAL LINKS MAPPED (${wires.size}):", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = Color.Gray)
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            wires.forEach { wire ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 2.dp)
                                        .background(Color(0xFF15191C), RoundedCornerShape(4.dp))
                                        .padding(horizontal = 8.dp, vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(8.dp)
                                            .clip(RoundedCornerShape(4.dp))
                                            .background(Color(android.graphics.Color.parseColor(wire.colorHex)))
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = "${wire.fromPin.component}.${wire.fromPin.name} ───► ${wire.toPin.component}.${wire.toPin.name}",
                                        fontSize = 11.sp,
                                        fontFamily = FontFamily.Monospace,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedButton(
                            onClick = { viewModel.clearWiring() },
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(8.dp),
                            border = BorderStroke(1.dp, Color.Gray.copy(alpha = 0.5f))
                        ) {
                            Icon(Icons.Filled.Delete, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("CLEAR BOARD")
                        }

                        Button(
                            onClick = { viewModel.analyzeWiringSandboxAI() },
                            enabled = !isAnalyzing,
                            modifier = Modifier.weight(1.5f),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            if (isAnalyzing) {
                                CircularProgressIndicator(modifier = Modifier.size(18.dp), color = Color.Black)
                            } else {
                                Icon(Icons.Filled.Cable, contentDescription = null, modifier = Modifier.size(16.dp), tint = Color.Black)
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("VERIFY SCHEMATIC WIRES WITH AI", color = Color.Black, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        }

        analysisResult?.let { result ->
            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFF0C1014)),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.4f))
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Filled.Info, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "PRE-FLIGHT SCHEMATICS RESULTS",
                                fontWeight = FontWeight.Black,
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                        Divider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.2f), modifier = Modifier.padding(vertical = 6.dp))
                        Text(
                            text = result,
                            fontSize = 11.sp,
                            fontFamily = FontFamily.Monospace,
                            color = MaterialTheme.colorScheme.onSurface,
                            lineHeight = 16.sp
                        )
                    }
                }
            }
        }

        // Standard Manual REFERENCE sheets section
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.15f)),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.35f))
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Text(
                        text = "📖 Factory Wiring Manual Quick-Look",
                        fontWeight = FontWeight.Bold,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text("Select generator wiring standard diagrams below for instant schematics reference:", fontSize = 11.sp, color = Color.Gray)

                    Spacer(modifier = Modifier.height(8.dp))

                    val presets = listOf(
                        "SX460 AVR Terminal Hookup" to """
                            SX460 ALTERNATOR AVR TERMINALS:
                            - F1, F2: Connects directly to exciter magnetic stator winding loop. (F1 is +, F2 is -). Measured static coil loop should be 18 to 35 Ohms resistance.
                            - 7, 8: AVR power input terminal, connects to auxiliary stator winding inside core coils providing 100-140V AC.
                            - Q, R: Voltage adjustment trim potentiometer link line (connect external 10k ohm pot to adjust remotely).
                            - 1, 2: AC detection sensing inputs, wired to main output Phase line U/L1 and neutral N (detects real running voltage for excitation adjustment feedback).
                        """.trimIndent(),
                        "12V Starting Ignition Harness" to """
                            CRANKING STARTER HARNESS SCHEMATIC:
                            - Solenoid Terminal 'S' (Start/Aviation relay): Hooks to 12V key switch start pin. Draws high current (25A) to pull in clutch pinions.
                            - Battery + (Thick copper link): Direct to starter permanent heavy copper post.
                            - Battery - (Ground cable): Must connect to engine block casting with clean, unpainted steel interface.
                            - Key Switch 'Run' pin: Direct to 12V fuel cut-off solenoid hold-in coil and oil-pressure trip relief relays.
                        """.trimIndent(),
                        "Automatic Transfer Switch (ATS) Interlock" to """
                            ATS DUAL-POWER INTERLOCK CONNECTIONS:
                            - Grid sensing phase (L1, L2, L3): Wired to ATS sensing terminal block A (Triggers auto-start remote line if grid voltage falls below 180V).
                            - Gen auto-start remote pins (Volt-free dry contact relay): Connect to Generator Deep-Sea (DSE) controller terminals 3 and 4. Closes relay to command remote core boot & crank cycle.
                            - Power Contactors (MC1, MC2): Interlocked mechanically and electrically to prevent lethal output backfeed into grid!
                        """.trimIndent()
                    )

                    presets.forEach { preset ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 2.dp)
                                .clip(RoundedCornerShape(6.dp))
                                .background(Color(0xFF263238).copy(alpha = 0.4f))
                                .clickable {
                                    selectedPresetTitle = preset.first
                                    selectedPresetContent = preset.second
                                    showPresetDialog = true
                                }
                                .padding(10.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(preset.first, fontSize = 11.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                            Icon(Icons.Filled.Info, contentDescription = "Detail", modifier = Modifier.size(16.dp), tint = Color.LightGray)
                        }
                    }
                }
            }
        }
    }

    if (showPresetDialog) {
        AlertDialog(
            onDismissRequest = { showPresetDialog = false },
            title = { Text(selectedPresetTitle, fontWeight = FontWeight.Black) },
            text = {
                Text(
                    text = selectedPresetContent,
                    fontFamily = FontFamily.Monospace,
                    fontSize = 11.sp,
                    lineHeight = 16.sp
                )
            },
            confirmButton = {
                Button(onClick = { showPresetDialog = false }) {
                    Text("CLOSE MANUAL REVIEW")
                }
            }
        )
    }
}


// --- 3. FAULT CODE DIRECTORY WORKSPACE ---
@Composable
fun FaultCodesWorkspace(viewModel: MainViewModel) {
    val searchQuery by viewModel.searchQuery.collectAsState()

    val database = listOf(
        FaultCodeItem(
            "Fault Code 143",
            "Cummins PowerStart",
            "Low Oil Pressure Warning Pre-Alarm",
            "Engine lube oil pressure fell below critical warning line (usually below 2.0 BAR or 29 PSI under high running temperature). System triggers diagnostic alarm.",
            listOf(
                "Measure oil physical level on engine dipstick first.",
                "Verify oil switch terminal connection is snug.",
                "Replace oil filter - clogged elements trigger relief bypass bypass restrictions.",
                "Using manual gauge, verify if actual hydraulic pressure in gallery aligns with simulator values."
            )
        ),
        FaultCodeItem(
            "Fault Code 234",
            "Deep Sea (DSE)",
            "Engine Overspeed Shutdown Emergency Trip",
            "Rotational mechanical speed exceeded top limit ceiling parameters (typically above 1800 RPM on 60Hz units, or 2150 RPM dynamic trip). Engine immediately shuts down to protect rod and block.",
            listOf(
                "Verify governor control linkages move easily and are not stuck or bound.",
                "Measure Magnetic Pickup Sensor AC Voltage output during cranking (V AC across sensor terminals should be 3-15V AC).",
                "Ensure MPU sensor spacing to flywheel teeth is 3/4 turn back from tight contact.",
                "Check governor actuator response driver voltages."
            )
        ),
        FaultCodeItem(
            "Fault Code 359",
            "Deep Sea (DSE)",
            "Fail to Start Engine (No Rotate or Ignition Detected)",
            "Engine completed its configured start attempts (typically 3 cranks) but the speed sensor or oil pressure rise did not register engine firing. Core remains cold.",
            listOf(
                "Verify fuel level is sufficient and fuel valve is open.",
                "Check battery cranking drops - if below 8V during cranking, starter cannot turn engine fast enough.",
                "Bleed trapped air pockets from fuel delivery hoses.",
                "Check the fuel run solenoid power wire and fuses."
            )
        ),
        FaultCodeItem(
            "Fault Code 401",
            "Woodward / DSE",
            "Under Frequency Dynamic Low Hz Alarm",
            "Generator AC running frequency fell below safe working margin (below 45Hz on 50Hz grids or 55Hz on 60Hz grids) indicating engine load speed decay or governor lockup.",
            listOf(
                "Check engine fuel filters for fuel restrictive wax/clogs.",
                "Verify fuel throttle linkage return springs are pulling correctly.",
                "Check engine air filter intake restriction indicators.",
                "Check the turbocharger wastegate and bypass valves."
            )
        ),
        FaultCodeItem(
            "Fault Code F01",
            "Honda / Portable",
            "Overload Switch / AVR Winding Overheat",
            "Integrated AC circuit breaker tripped due to excessive appliance current draw, or AVR alternator temp was triggered due to restricted fan flow cooling air.",
            listOf(
                "Unplug power plugs representing high loads.",
                "Press the external thermal protector breaker button push-pin reset.",
                "Check generator mechanical outlet cooling duct channels.",
                "Verify electrical continuous insulation resistance."
            )
        )
    )

    val filteredList = database.filter {
        it.code.contains(searchQuery, ignoreCase = true) ||
        it.title.contains(searchQuery, ignoreCase = true) ||
        it.source.contains(searchQuery, ignoreCase = true) ||
        it.description.contains(searchQuery, ignoreCase = true)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .testTag("fault_codes_workspace")
    ) {
        OutlinedTextField(
            value = searchQuery,
            onValueChange = { viewModel.setSearchQuery(it) },
            placeholder = { Text("Search codes, e.g. 143, DSE, start, overspeed...", fontSize = 12.sp) },
            leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null, modifier = Modifier.size(18.dp)) },
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 4.dp),
            textStyle = TextStyle(fontSize = 12.sp)
        )

        Spacer(modifier = Modifier.height(6.dp))

        if (filteredList.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "No fault standard codes matching query found in local tech dictionary.",
                    fontSize = 12.sp,
                    color = Color.Gray,
                    textAlign = TextAlign.Center
                )
            }
        } else {
            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(filteredList) { item ->
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.25f)),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(4.dp))
                                        .background(Color(0xFFFFB300))
                                        .padding(horizontal = 6.dp, vertical = 3.dp)
                                ) {
                                    Text(
                                        text = item.code,
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Black,
                                        color = Color.Black
                                    )
                                }

                                Text(
                                    text = "Controller: ${item.source}",
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }

                            Spacer(modifier = Modifier.height(6.dp))

                            Text(
                                text = item.title,
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )

                            Spacer(modifier = Modifier.height(4.dp))

                            Text(
                                text = item.description,
                                fontSize = 11.sp,
                                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.75f)
                            )

                            Divider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.15f), modifier = Modifier.padding(vertical = 8.dp))

                            Text(
                                text = "🔧 CRITICAL DIAGNOSTIC CHROME CHECKLIST:",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Black,
                                color = MaterialTheme.colorScheme.primary
                            )

                            Column(modifier = Modifier.padding(vertical = 4.dp)) {
                                item.checkpoints.forEachIndexed { index, checkpoint ->
                                    Row(modifier = Modifier.padding(vertical = 2.dp)) {
                                        Text(
                                            text = "${index + 1}. ",
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                        Text(
                                            text = checkpoint,
                                            fontSize = 10.sp,
                                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.9f)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}


// --- 4. MULTIMETER LABORATORY WORKSPACE ---
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun MultimeterLabWorkspace(viewModel: MainViewModel) {
    val compToTest by viewModel.selectedTestComponent.collectAsState()
    val condition by viewModel.testCondition.collectAsState()
    val probeRed by viewModel.selectedProbeRedPin.collectAsState()
    val probeBlack by viewModel.selectedProbeBlackPin.collectAsState()
    val dial by viewModel.meterDial.collectAsState()
    val resultReading by viewModel.multimeterMeasurement.collectAsState()
    val unitReading by viewModel.multimeterUnit.collectAsState()

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("multimeter_workspace")
            .padding(bottom = 12.dp)
    ) {
        // MULTIMETER DISPLAY PANEL
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFF1E2429)),
                border = BorderStroke(2.dp, Color(0xFF37474F))
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "FLUKE SIMULA-GRID 87V",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Black,
                        color = Color.White,
                        fontFamily = FontFamily.Monospace,
                        modifier = Modifier.align(Alignment.Start)
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    // LCD Display Card
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(4.dp))
                            .background(Color(0xFFA5D6A7))
                            .border(1.dp, Color(0xFF1B5E20)),
                        colors = CardDefaults.cardColors(containerColor = Color(0xFFA5D6A7))
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = "AUTO RANGE - MEASURE LAB",
                                fontSize = 8.sp,
                                color = Color.DarkGray,
                                fontFamily = FontFamily.Monospace
                            )

                            Spacer(modifier = Modifier.height(10.dp))

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.Bottom
                            ) {
                                Text(
                                    text = resultReading,
                                    fontSize = 32.sp,
                                    fontFamily = FontFamily.Monospace,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.Black
                                )

                                Text(
                                    text = unitReading,
                                    fontSize = 14.sp,
                                    fontFamily = FontFamily.Monospace,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.Black,
                                    modifier = Modifier.padding(bottom = 6.dp)
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    // Red and Black probe indicator lights
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceAround
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(modifier = Modifier.size(8.dp).clip(RoundedCornerShape(4.dp)).background(Color.Red))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Red Probe Input: ", fontSize = 10.sp, color = Color.Gray)
                            Text(probeRed, fontSize = 10.sp, fontWeight = FontWeight.Bold, color = Color.White)
                        }

                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(modifier = Modifier.size(8.dp).clip(RoundedCornerShape(4.dp)).background(Color.Black))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Black Probe Input: ", fontSize = 10.sp, color = Color.Gray)
                            Text(probeBlack, fontSize = 10.sp, fontWeight = FontWeight.Bold, color = Color.White)
                        }
                    }
                }
            }
        }

        // PHYSICAL COMPONENT PICKER & STATE CONFIG
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.2f))
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Text(
                        text = "1. Select Component under Test & Simulated Physical State",
                        fontWeight = FontWeight.Bold,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.primary
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    Text("Component Selection:", fontSize = 11.sp, color = Color.Gray)
                    FlowRow(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 2.dp),
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        ComponentToTest.values().forEach { comp ->
                            val isSel = compToTest == comp
                            Box(
                                modifier = Modifier
                                    .padding(vertical = 2.dp)
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(if (isSel) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline.copy(alpha = 0.1f))
                                    .border(1.dp, if (isSel) MaterialTheme.colorScheme.primary else Color.Gray.copy(alpha = 0.25f), RoundedCornerShape(6.dp))
                                    .clickable { viewModel.setSelectedTestComponent(comp) }
                                    .padding(horizontal = 8.dp, vertical = 6.dp)
                            ) {
                                Text(
                                    text = comp.displayName,
                                    fontSize = 11.sp,
                                    color = if (isSel) Color.Black else MaterialTheme.colorScheme.onSurface,
                                    fontWeight = if (isSel) FontWeight.Bold else FontWeight.Normal
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    Text("Winding/Internal Physical State:", fontSize = 11.sp, color = Color.Gray)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 2.dp),
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        ComponentCondition.values().forEach { cond ->
                            // Dirty state only valid for MPU sensor
                            if (cond == ComponentCondition.DIRTY_METAL && compToTest != ComponentToTest.MPU) {
                                return@forEach
                            }
                            val isSel = condition == cond
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                        .clip(RoundedCornerShape(6.dp))
                                        .background(if (isSel) MaterialTheme.colorScheme.primary.copy(alpha = 0.15f) else Color.Transparent)
                                        .border(1.dp, if (isSel) MaterialTheme.colorScheme.primary else Color.Gray.copy(alpha = 0.15f), RoundedCornerShape(6.dp))
                                        .clickable { viewModel.setTestCondition(cond) }
                                        .padding(vertical = 6.dp),
                                    contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = cond.displayName,
                                    fontSize = 9.sp,
                                    color = if (isSel) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
                                    fontWeight = if (isSel) FontWeight.Bold else FontWeight.Normal
                                )
                            }
                        }
                    }
                }
            }
        }

        // METER PROBE ASSIGNMENT & ROTARY DIAL
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.2f))
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Text(
                        text = "2. Place Multimeter Probes on Pins",
                        fontWeight = FontWeight.Bold,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.primary
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        // Red Probe Selection dropdown
                        Column(modifier = Modifier.weight(1f)) {
                            Text("🔴 RED (+) Connect:", fontSize = 11.sp, color = Color.Gray)
                            Spacer(modifier = Modifier.height(4.dp))
                            Column {
                                compToTest.pins.forEach { pin ->
                                    val isCurrent = probeRed == pin
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(vertical = 2.dp)
                                            .clip(RoundedCornerShape(4.dp))
                                            .background(if (isCurrent) Color(0xFFC62828).copy(alpha = 0.2f) else Color(0xFF0F1215))
                                            .border(1.dp, if (isCurrent) Color(0xFFD32F2F) else Color.Transparent, RoundedCornerShape(4.dp))
                                            .clickable { viewModel.setProbeRed(pin) }
                                            .padding(8.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Box(modifier = Modifier.size(6.dp).clip(RoundedCornerShape(3.dp)).background(Color.Red))
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(pin, fontSize = 11.sp)
                                    }
                                }
                            }
                        }

                        // Black Probe Selection dropdown
                        Column(modifier = Modifier.weight(1f)) {
                            Text("⚫ BLACK (-) Connect:", fontSize = 11.sp, color = Color.Gray)
                            Spacer(modifier = Modifier.height(4.dp))
                            Column {
                                compToTest.pins.forEach { pin ->
                                    val isCurrent = probeBlack == pin
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(vertical = 2.dp)
                                            .clip(RoundedCornerShape(4.dp))
                                            .background(if (isCurrent) Color(0xFF212121) else Color(0xFF0F1215))
                                            .border(1.dp, if (isCurrent) Color.White else Color.Transparent, RoundedCornerShape(4.dp))
                                            .clickable { viewModel.setProbeBlack(pin) }
                                            .padding(8.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Box(modifier = Modifier.size(6.dp).clip(RoundedCornerShape(3.dp)).background(Color.Black))
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(pin, fontSize = 11.sp)
                                    }
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    Text("3. Rotate Multimeter Rotary Dial Setting:", fontSize = 11.sp, color = Color.Gray)
                    Spacer(modifier = Modifier.height(4.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        MeterDial.values().forEach { option ->
                            val isSel = dial == option
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(if (isSel) MaterialTheme.colorScheme.primary else Color(0xFF263238).copy(alpha = 0.3f))
                                    .border(1.dp, if (isSel) MaterialTheme.colorScheme.primary else Color.Gray.copy(alpha = 0.15f), RoundedCornerShape(6.dp))
                                    .clickable { viewModel.setMeterDial(option) }
                                    .padding(vertical = 10.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = option.name,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isSel) Color.Black else Color.White
                                )
                            }
                        }
                    }
                }
            }
        }

        // TECH NOTES FIELD ADVICE ON COMPONENT
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFF0C1014)),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.15f))
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Text(
                        text = "📋 Field Test Bench reference notes:",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = when (compToTest) {
                            ComponentToTest.AVR -> "SX460 excitation circuits are extremely sensitive. Testing Ohms validates magnetic winding loop integrity. Under active crank, F+ and F- must produce at least 12-24V DC to kick alternator fields."
                            ComponentToTest.MPU -> "The magnetic pickup must measure between 150 and 220 Ohms across Term A/B. Dirty flywheel debris (fouling condition) leads to extreme AC voltage decay under running speed cycles, causing false overspeed alarms."
                            ComponentToTest.FUEL_SOLENOID -> "Power terminal requires 12.5V transient pull-in current. If high voltage is present but starter fails to click soleneoid open, check pull coil continuity (it has very low resistance < 1 ohm)."
                            ComponentToTest.STATOR_COILS -> "Always measure stator windings Line-to-Line (Line U to V) and Line-to-Neutral (Line U to N). Resistance must be extremely low (usually < 1 ohm) and uniform. Dissimilar resistance confirms burnt wind insulation."
                        },
                        fontSize = 10.sp,
                        color = Color.LightGray
                    )
                }
            }
        }
    }
}


// --- 5. FIELD LOGS LEDGER WORKSPACE (ROOM DB) ---
@Composable
fun FieldLogsWorkspace(viewModel: MainViewModel) {
    val logs by viewModel.fieldLogs.collectAsState()

    var showAddLogDialog by remember { mutableStateOf(false) }

    var logTitle by remember { mutableStateOf("") }
    var generatorModel by remember { mutableStateOf("") }
    var generatorType by remember { mutableStateOf("Diesel") }
    var actionTaken by remember { mutableStateOf("") }
    var generalNotes by remember { mutableStateOf("") }

    val generatorTypes = listOf("Diesel", "Natural Gas", "Gasoline / Petrol")

    Column(
        modifier = Modifier
            .fillMaxSize()
            .testTag("ledger_workspace")
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Field Service History Logs",
                fontWeight = FontWeight.Bold,
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.primary
            )

            Button(
                onClick = {
                    logTitle = ""
                    generatorModel = ""
                    generatorType = "Diesel"
                    actionTaken = ""
                    generalNotes = ""
                    showAddLogDialog = true
                },
                shape = RoundedCornerShape(6.dp),
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
            ) {
                Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(16.dp), tint = Color.Black)
                Spacer(modifier = Modifier.width(4.dp))
                Text("ADD CALL", color = Color.Black, fontSize = 11.sp, fontWeight = FontWeight.Bold)
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        if (logs.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(
                        imageVector = Icons.Filled.Book,
                        contentDescription = null,
                        modifier = Modifier.size(48.dp),
                        tint = Color.Gray
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "Secure local field service journal is currently empty.\nDiagnose an engine or add a call manually to log resolutions.",
                        fontSize = 11.sp,
                        color = Color.Gray,
                        textAlign = TextAlign.Center
                    )
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(logs) { log ->
                    var isExpanded by remember { mutableStateOf(false) }

                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { isExpanded = !isExpanded },
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.2f)),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = log.title,
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                    Text(
                                        text = "Model: ${log.generatorModel} (${log.generatorType})",
                                        fontSize = 11.sp,
                                        color = Color.LightGray
                                    )
                                }

                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(
                                        text = viewModel.getFormattedDate(log.timestamp),
                                        fontSize = 10.sp,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = Color.Gray
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    IconButton(
                                        onClick = { viewModel.deleteFieldServiceLog(log) },
                                        modifier = Modifier.size(24.dp)
                                    ) {
                                        Icon(Icons.Filled.Delete, contentDescription = "Delete", tint = Color.Gray, modifier = Modifier.size(16.dp))
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(6.dp))

                            Text(
                                text = "🔧 Action Taken: ${log.resolvedAction}",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.85f)
                            )

                            if (isExpanded) {
                                Divider(modifier = Modifier.padding(vertical = 8.dp), color = MaterialTheme.colorScheme.outline.copy(alpha = 0.2f))
                                Text(
                                    text = "🔎 DETAILED GUIDANCE NOTES SAVED:\n",
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Black,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                Text(
                                    text = log.diagnosticNotes,
                                    fontSize = 11.sp,
                                    fontFamily = FontFamily.Monospace,
                                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.95f),
                                    lineHeight = 16.sp
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    if (showAddLogDialog) {
        AlertDialog(
            onDismissRequest = { showAddLogDialog = false },
            title = { Text("Log New Call Manually", fontWeight = FontWeight.Black) },
            text = {
                Column(
                    modifier = Modifier
                        .verticalScroll(rememberScrollState())
                        .fillMaxWidth()
                ) {
                    OutlinedTextField(
                        value = logTitle,
                        onValueChange = { logTitle = it },
                        label = { Text("Service Title") },
                        modifier = Modifier.fillMaxWidth(),
                        textStyle = TextStyle(fontSize = 11.sp)
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    OutlinedTextField(
                        value = generatorModel,
                        onValueChange = { generatorModel = it },
                        label = { Text("Engine / Generator Model") },
                        modifier = Modifier.fillMaxWidth(),
                        textStyle = TextStyle(fontSize = 11.sp)
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    
                    Text("Fuel Core Type:", fontSize = 11.sp, color = Color.Gray)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        generatorTypes.forEach { type ->
                            val isSel = generatorType == type
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(if (isSel) MaterialTheme.colorScheme.primary else Color(0xFF263238).copy(alpha = 0.2f))
                                    .clickable { generatorType = type }
                                    .padding(vertical = 6.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(type, fontSize = 9.sp, fontWeight = FontWeight.Bold, color = if (isSel) Color.Black else Color.White)
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(
                        value = actionTaken,
                        onValueChange = { actionTaken = it },
                        label = { Text("Action taken / Parts Replaced") },
                        modifier = Modifier.fillMaxWidth(),
                        textStyle = TextStyle(fontSize = 11.sp)
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    OutlinedTextField(
                        value = generalNotes,
                        onValueChange = { generalNotes = it },
                        label = { Text("Diagnostic notes & wiring checks") },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(100.dp),
                        textStyle = TextStyle(fontSize = 11.sp)
                    )
                }
            },
            confirmButton = {
                Button(onClick = {
                    viewModel.saveFieldServiceLog(
                        title = logTitle,
                        model = generatorModel,
                        type = generatorType,
                        action = actionTaken,
                        notes = generalNotes
                    )
                    showAddLogDialog = false
                }) {
                    Text("ADD TO RECORD")
                }
            },
            dismissButton = {
                TextButton(onClick = { showAddLogDialog = false }) {
                    Text("DISCARD")
                }
            }
        )
    }
}


// --- 2C. SPARE PARTS RECOMMENDER & LOGISTICS WORKSPACE ---
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun PartsRecommenderWorkspace(
    viewModel: MainViewModel,
    clipboardManager: androidx.compose.ui.platform.ClipboardManager,
    context: android.content.Context
) {
    val searchPartsQuery by viewModel.partsSearchQuery.collectAsState()
    val brandFilter by viewModel.partsBrandFilter.collectAsState()
    val faultInput by viewModel.partsFaultInput.collectAsState()
    val recommendationBrand by viewModel.partsRecommendationBrand.collectAsState()
    val isRecommending by viewModel.isRecommendingParts.collectAsState()
    val recommendationResult by viewModel.partsRecommendationResult.collectAsState()
    val draftOrders by viewModel.draftOrderParts.collectAsState()

    var showCustomPartDialog by remember { mutableStateOf(false) }
    var customPartNumber by remember { mutableStateOf("") }
    var customPartName by remember { mutableStateOf("") }
    var customPartBrand by remember { mutableStateOf("") }
    var customPartPrice by remember { mutableStateOf("") }
    var customPartQty by remember { mutableStateOf(1) }

    var showSaveEstimateLogDialog by remember { mutableStateOf(false) }
    var serviceActionTaken by remember { mutableStateOf("") }
    var logTitle by remember { mutableStateOf("") }

    val brands = listOf("Cummins", "Caterpillar", "Generac", "Honda Portable", "SDMO / Kohler", "Perkins / Wilson", "Volvo Penta")
    val displayFilters = listOf("All") + brands

    val commonFaultPresets = listOf(
        "faulty carburetor",
        "worn-out spark plug",
        "blown AVR voltage regulator",
        "clogged engine oil filter",
        "cracked valve cover gasket",
        "faulty starter solenoid",
        "failed diesel fuel lift pump"
    )

    // Compute catalog matches in real time (simulated Parts Catalog API query)
    val catalogMatches = remember(searchPartsQuery, brandFilter) {
        com.example.data.api.PartsCatalogRepository.items.filter { part ->
            val matchesBrand = brandFilter == "All" || part.brand.lowercase() == brandFilter.lowercase()
            val matchesQuery = searchPartsQuery.isBlank() || 
                    part.name.lowercase().contains(searchPartsQuery.lowercase()) ||
                    part.partNumber.lowercase().contains(searchPartsQuery.lowercase()) ||
                    part.category.lowercase().contains(searchPartsQuery.lowercase()) ||
                    part.description.lowercase().contains(searchPartsQuery.lowercase()) ||
                    part.standardFaultRelation.lowercase().contains(searchPartsQuery.lowercase())
            matchesBrand && matchesQuery
        }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("parts_recommender_workspace")
            .padding(bottom = 12.dp)
    ) {
        // --- 1. INTRO & SCOPE SUMMARY ---
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.15f)),
                colors = CardDefaults.cardColors(containerColor = Color(0xFF0F1215))
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.15f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Filled.ShoppingBag,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(
                            text = "AI PARTS RECOMMENDER & LOGISTICS",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Black,
                            color = MaterialTheme.colorScheme.primary,
                            letterSpacing = 0.5.sp
                        )
                        Text(
                            text = "Identify engine faults or search our parts catalog API to generate instant OEM spare parts lists and estimate requisitions.",
                            fontSize = 11.sp,
                            color = Color.LightGray
                        )
                    }
                }
            }
        }

        // --- 2. CONFIGURATION / MODEL AND FAULT IDENTIFIER CARD ---
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.2f)),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Text(
                        text = "1. Define Engine Brand & Fault",
                        fontWeight = FontWeight.Bold,
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.padding(bottom = 6.dp)
                    )

                    Text("Generator Manufacturer Brand:", fontSize = 11.sp, color = Color.Gray)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState())
                            .padding(vertical = 4.dp),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        brands.forEach { item ->
                            val isSelected = recommendationBrand == item
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline.copy(alpha = 0.08f))
                                    .border(1.dp, if (isSelected) MaterialTheme.colorScheme.primary else Color.Gray.copy(alpha = 0.3f), RoundedCornerShape(8.dp))
                                    .clickable { viewModel.setPartsRecommendationBrand(item) }
                                    .padding(horizontal = 12.dp, vertical = 6.dp)
                            ) {
                                Text(
                                    text = item,
                                    fontSize = 11.sp,
                                    color = if (isSelected) Color.Black else MaterialTheme.colorScheme.onSurface,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    Text("Engine / Electrical Fault Description:", fontSize = 11.sp, color = Color.Gray)
                    Spacer(modifier = Modifier.height(4.dp))
                    OutlinedTextField(
                        value = faultInput,
                        onValueChange = { viewModel.setPartsFaultInput(it) },
                        placeholder = { Text("E.g. faulty carburetor causing unstable hunt speed or worn-out spark plug causing cylinder misfire...") },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(56.dp)
                            .testTag("parts_fault_text_field"),
                        textStyle = TextStyle(fontSize = 12.sp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = MaterialTheme.colorScheme.onSurface,
                            unfocusedTextColor = MaterialTheme.colorScheme.onSurface,
                            focusedContainerColor = Color(0xFF0F1215),
                            unfocusedContainerColor = Color(0xFF0F1215)
                        )
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    // Preset Quick Chips
                    Text("COMMON ENGINE FAULT PRESETS:", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary.copy(alpha = 0.8f))
                    FlowRow(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp),
                        horizontalArrangement = Arrangement.spacedBy(5.dp),
                        verticalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        commonFaultPresets.forEach { preset ->
                            val isSelected = faultInput.lowercase().trim() == preset.lowercase().trim()
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(if (isSelected) MaterialTheme.colorScheme.primary.copy(alpha = 0.12f) else Color.Transparent)
                                    .border(1.dp, if (isSelected) MaterialTheme.colorScheme.primary else Color.Gray.copy(alpha = 0.2f), RoundedCornerShape(6.dp))
                                    .clickable { viewModel.setPartsFaultInput(preset) }
                                    .padding(horizontal = 8.dp, vertical = 4.dp)
                            ) {
                                Text(
                                    text = preset,
                                    fontSize = 10.sp,
                                    color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.75f),
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    Button(
                        onClick = { viewModel.runPartsRecommendation() },
                        enabled = !isRecommending,
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(44.dp)
                            .testTag("get_parts_button"),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        if (isRecommending) {
                            CircularProgressIndicator(modifier = Modifier.size(20.dp), color = Color.Black)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("QUERYING PARTS TELEMETRY...", color = Color.Black, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                        } else {
                            Icon(Icons.Filled.Build, contentDescription = null, tint = Color.Black)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("GET AI PARTS RECOMMENDATION", color = Color.Black, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                        }
                    }
                }
            }
        }

        // --- 3. AI PARTS ADVISORY REPORT CARD DISPLAY ---
        recommendationResult?.let { report ->
            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 6.dp)
                        .testTag("parts_recommendation_report_card"),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFF0F1317)),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.4f))
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Filled.Info, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "AI PARTS LOGISTICS RECOMMENDATION",
                                    fontWeight = FontWeight.Black,
                                    style = MaterialTheme.typography.titleSmall,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }

                            Row {
                                IconButton(onClick = {
                                    clipboardManager.setText(AnnotatedString(report))
                                }) {
                                    Icon(Icons.Filled.ContentCopy, contentDescription = "Copy Parts Recommendation", tint = Color.LightGray)
                                }
                                IconButton(onClick = {
                                    logTitle = "$recommendationBrand Parts Requisition"
                                    serviceActionTaken = "Ordered parts for $recommendationBrand based on $faultInput."
                                    showSaveEstimateLogDialog = true
                                }) {
                                    Icon(Icons.Filled.Save, contentDescription = "Save to Ledger", tint = MaterialTheme.colorScheme.primary)
                                }
                            }
                        }

                        Divider(color = MaterialTheme.colorScheme.primary.copy(alpha = 0.15f), modifier = Modifier.padding(vertical = 8.dp))

                        Text(
                            text = report,
                            fontSize = 12.sp,
                            fontFamily = FontFamily.Monospace,
                            color = Color(0xFFE2E8F0),
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(Color(0xFF0C0E11))
                                .padding(12.dp)
                                .border(1.dp, Color.Gray.copy(alpha = 0.1f), RoundedCornerShape(4.dp))
                        )

                        Spacer(modifier = Modifier.height(10.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "💡 Tip: Scroll catalog API below to draft/add real items.",
                                style = MaterialTheme.typography.bodySmall,
                                color = Color.Gray,
                                fontSize = 11.sp
                            )

                            Button(
                                onClick = { showCustomPartDialog = true },
                                colors = ButtonDefaults.buttonColors(containerColor = Color.DarkGray),
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                                shape = RoundedCornerShape(6.dp),
                                modifier = Modifier.height(30.dp)
                            ) {
                                Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(12.dp), tint = Color.White)
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Add Custom Parts Recommended by AI", fontSize = 10.sp, color = Color.White)
                            }
                        }
                    }
                }
            }
        }

        // --- 4. INTERACTIVE PARTS CATALOG API EXPLORER SECTION ---
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 6.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.2f)),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Text(
                        text = "2. Catalog API Directory & Explorer",
                        fontWeight = FontWeight.Bold,
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.padding(bottom = 4.dp)
                    )
                    Text(
                        text = "Real-time search across manufacturer certified spare parts.",
                        fontSize = 11.sp,
                        color = Color.Gray,
                        modifier = Modifier.padding(bottom = 10.dp)
                    )

                    // Brand Filter Selector
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState())
                            .padding(vertical = 2.dp),
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        displayFilters.forEach { brand ->
                            val isSelected = brandFilter == brand
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(if (isSelected) MaterialTheme.colorScheme.primary else Color.Gray.copy(alpha = 0.1f))
                                    .clickable { viewModel.setPartsBrandFilter(brand) }
                                    .padding(horizontal = 10.dp, vertical = 4.dp)
                            ) {
                                Text(
                                    text = brand,
                                    fontSize = 10.sp,
                                    color = if (isSelected) Color.Black else Color.White,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    // API Search Bar
                    OutlinedTextField(
                        value = searchPartsQuery,
                        onValueChange = { viewModel.setPartsSearchQuery(it) },
                        placeholder = { Text("Filter catalog (e.g. spark plug, carburetor, gasket, AVR)...", fontSize = 11.sp) },
                        leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null, modifier = Modifier.size(16.dp), tint = Color.Gray) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("catalog_search_bar"),
                        textStyle = TextStyle(fontSize = 11.sp),
                        trailingIcon = {
                            if (searchPartsQuery.isNotEmpty()) {
                                IconButton(onClick = { viewModel.setPartsSearchQuery("") }) {
                                    Icon(Icons.Filled.Delete, contentDescription = "Clear", modifier = Modifier.size(16.dp), tint = Color.LightGray)
                                }
                            }
                        },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = MaterialTheme.colorScheme.onSurface,
                            unfocusedTextColor = MaterialTheme.colorScheme.onSurface,
                            focusedContainerColor = Color(0xFF0F1215),
                            unfocusedContainerColor = Color(0xFF0F1215)
                        )
                    )
                }
            }
        }

        // --- Render matched Parts from Catalog API ---
        if (catalogMatches.isEmpty()) {
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 12.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(Icons.Filled.Search, contentDescription = null, modifier = Modifier.size(36.dp), tint = Color.DarkGray)
                        Spacer(modifier = Modifier.height(6.dp))
                        Text("No matching parts found inside catalog API database.", color = Color.Gray, fontSize = 11.sp, textAlign = TextAlign.Center)
                    }
                }
            }
        } else {
            items(catalogMatches) { part ->
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp, horizontal = 2.dp)
                        .testTag("part_card_${part.partNumber}"),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFF13171B)),
                    border = BorderStroke(1.dp, Color.Gray.copy(alpha = 0.15f))
                ) {
                    Column(modifier = Modifier.padding(10.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.Top
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(4.dp))
                                            .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.15f))
                                            .padding(horizontal = 4.dp, vertical = 2.dp)
                                    ) {
                                        Text(part.brand.uppercase(), fontSize = 8.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                                    }
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = part.category,
                                        fontSize = 9.sp,
                                        color = Color.Gray,
                                        fontWeight = FontWeight.Medium
                                    )
                                }
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = part.name,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 12.sp,
                                    color = Color.White
                                )
                                Text(
                                    text = "Part No: OEM #${part.partNumber}",
                                    fontSize = 10.sp,
                                    fontFamily = FontFamily.Monospace,
                                    color = Color.LightGray,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }

                            Text(
                                text = "$${String.format(Locale.getDefault(), "%.2f", part.price)}",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Black,
                                color = SafetyYellowPrimary
                            )
                        }

                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = part.description,
                            fontSize = 11.sp,
                            color = Color.Gray
                        )

                        Spacer(modifier = Modifier.height(6.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Filled.Build, contentDescription = null, modifier = Modifier.size(12.dp), tint = Color.Gray)
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = "Tested for: ${part.standardFaultRelation}",
                                    fontSize = 9.sp,
                                    color = Color.Gray,
                                    maxLines = 1,
                                    modifier = Modifier.widthIn(max = 200.dp)
                                )
                            }

                            // Add to estimate button
                            Button(
                                onClick = { viewModel.addPartToDraft(part, part.typicalQty) },
                                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                                shape = RoundedCornerShape(6.dp),
                                modifier = Modifier.height(26.dp)
                            ) {
                                Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(10.dp), tint = Color.Black)
                                Spacer(modifier = Modifier.width(2.dp))
                                Text("Add to Estimate (Qty ${part.typicalQty})", fontSize = 10.sp, color = Color.Black, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        }

        // --- 5. REQUISITION ESTIMATE BASKET SHEET ---
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 10.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.15f)),
                colors = CardDefaults.cardColors(containerColor = Color(0xFF0F1215))
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Filled.ShoppingBag, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "3. Draft Parts Requisition Estimate",
                                fontWeight = FontWeight.Black,
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }

                        if (draftOrders.isNotEmpty()) {
                            TextButton(
                                onClick = { viewModel.clearDraftOrders() },
                                contentPadding = PaddingValues(horizontal = 6.dp, vertical = 2.dp)
                            ) {
                                Icon(Icons.Filled.Delete, contentDescription = null, modifier = Modifier.size(12.dp), tint = Color.Red)
                                Spacer(modifier = Modifier.width(2.dp))
                                Text("Clear Draft", color = Color.Red, fontSize = 10.sp)
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Estimate summary. Add matches above or input custom parts from the AI advice notes.",
                        fontSize = 11.sp,
                        color = Color.Gray,
                        modifier = Modifier.padding(bottom = 8.dp)
                    )

                    if (draftOrders.isEmpty()) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(Color(0xFF0B0E11))
                                .padding(vertical = 24.dp)
                                .border(1.dp, Color.Gray.copy(alpha = 0.05f), RoundedCornerShape(6.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Icon(Icons.Filled.ShoppingBag, contentDescription = null, modifier = Modifier.size(24.dp), tint = Color.DarkGray)
                                Spacer(modifier = Modifier.height(4.dp))
                                Text("No items inside parts requisition draft yet.", color = Color.Gray, fontSize = 10.sp)
                                TextButton(onClick = { showCustomPartDialog = true }) {
                                    Text("+ CLICK TO MANUALLY ADD CUSTOM PART", fontSize = 10.sp, color = MaterialTheme.colorScheme.primary)
                                }
                            }
                        }
                    } else {
                        // Display draft line items
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            draftOrders.forEach { item ->
                                val priceTimesQty = item.part.price * item.quantity
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .background(Color(0xFF13171B))
                                        .padding(8.dp)
                                        .border(1.dp, Color.Gray.copy(alpha = 0.1f), RoundedCornerShape(4.dp)),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = item.part.name,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 11.sp,
                                            color = Color.White
                                        )
                                        Text(
                                            text = "Part No: OEM #${item.part.partNumber} (${item.part.brand})",
                                            fontSize = 9.sp,
                                            fontFamily = FontFamily.Monospace,
                                            color = Color.LightGray
                                        )
                                        Text(
                                            text = "$${String.format(Locale.getDefault(), "%.2f", item.part.price)} each",
                                            fontSize = 9.sp,
                                            color = Color.Gray
                                        )
                                    }

                                    // Stepper quantity selector
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        modifier = Modifier.padding(horizontal = 6.dp)
                                    ) {
                                        IconButton(
                                            onClick = { viewModel.updateDraftPartQty(item.part, -1) },
                                            modifier = Modifier.size(22.dp)
                                        ) {
                                            Icon(Icons.Filled.Remove, contentDescription = "Minus", tint = Color.LightGray, modifier = Modifier.size(12.dp))
                                        }

                                        Text(
                                            text = "${item.quantity}",
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = Color.White,
                                            modifier = Modifier.padding(horizontal = 6.dp)
                                        )

                                        IconButton(
                                            onClick = { viewModel.addPartToDraft(item.part, 1) },
                                            modifier = Modifier.size(22.dp)
                                        ) {
                                            Icon(Icons.Filled.Add, contentDescription = "Plus", tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(12.dp))
                                        }
                                    }

                                    Spacer(modifier = Modifier.width(4.dp))

                                    // Action remove item completely
                                    IconButton(
                                        onClick = { viewModel.removePartFromDraft(item.part) },
                                        modifier = Modifier.size(24.dp)
                                    ) {
                                        Icon(Icons.Filled.Delete, contentDescription = "Delete", tint = Color.Red.copy(alpha = 0.8f), modifier = Modifier.size(14.dp))
                                    }

                                    Spacer(modifier = Modifier.width(6.dp))

                                    // Price breakdown
                                    Text(
                                        text = "$${String.format(Locale.getDefault(), "%.2f", priceTimesQty)}",
                                        fontSize = 11.sp,
                                        fontFamily = FontFamily.Monospace,
                                        fontWeight = FontWeight.Bold,
                                        color = SafetyYellowPrimary
                                    )
                                }
                            }

                            Divider(color = Color.Gray.copy(alpha = 0.15f), modifier = Modifier.padding(vertical = 4.dp))

                            // Sum Calculations
                            val totalQty = draftOrders.sumOf { it.quantity }
                            val totalPrice = draftOrders.sumOf { it.part.price * it.quantity }

                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 2.dp),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text("Total Ordered Units:", fontSize = 11.sp, color = Color.Gray)
                                Text("$totalQty pieces", fontSize = 11.sp, fontWeight = FontWeight.SemiBold, color = Color.White)
                            }

                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 2.dp),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text("ESTIMATED GRAND TOTAL REQUISITION:", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                                Text(
                                    text = "$${String.format(Locale.getDefault(), "%.2f", totalPrice)} USD",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontFamily = FontFamily.Monospace,
                                    fontWeight = FontWeight.Black,
                                    color = SafetyYellowPrimary
                                )
                            }

                            Spacer(modifier = Modifier.height(10.dp))

                            // Order Operations Row
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                // 1. Copy Estimate Requisition
                                Button(
                                    onClick = {
                                        val estimateStr = draftOrders.joinToString("\n") { 
                                            "OEM #${it.part.partNumber} - ${it.part.name} (Brand: ${it.part.brand}, Category: ${it.part.category}) | Qty: ${it.quantity} | Total: $${String.format(Locale.getDefault(), "%.2f", it.part.price * it.quantity)}"
                                        } + "\n\nEstimated Grand Total: $${String.format(Locale.getDefault(), "%.2f", totalPrice)} USD"
                                        clipboardManager.setText(AnnotatedString(estimateStr))
                                    },
                                    colors = ButtonDefaults.buttonColors(containerColor = Color.DarkGray),
                                    modifier = Modifier.weight(1f),
                                    shape = RoundedCornerShape(6.dp),
                                    contentPadding = PaddingValues(8.dp)
                                ) {
                                    Icon(Icons.Filled.ContentCopy, contentDescription = null, modifier = Modifier.size(14.dp), tint = Color.White)
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("COPY PARTS LIST", fontSize = 11.sp, color = Color.White)
                                }

                                // 2. Add custom manually button
                                Button(
                                    onClick = { showCustomPartDialog = true },
                                    colors = ButtonDefaults.buttonColors(containerColor = Color.DarkGray),
                                    modifier = Modifier.weight(1.2f),
                                    shape = RoundedCornerShape(6.dp),
                                    contentPadding = PaddingValues(8.dp)
                                ) {
                                    Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(14.dp), tint = Color.White)
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("ADD SPECIAL PART", fontSize = 11.sp, color = Color.White)
                                }

                                // 3. Save Estimate log direct to ledger DB
                                Button(
                                    onClick = {
                                        val orderDesc = draftOrders.joinToString("; ") { "${it.part.name} (#${it.part.partNumber}) x${it.quantity}" }
                                        logTitle = "$recommendationBrand Spare Parts Order Estimate"
                                        serviceActionTaken = "Compiled parts procurement sheet: $orderDesc."
                                        showSaveEstimateLogDialog = true
                                    },
                                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                                    modifier = Modifier.weight(1.3f),
                                    shape = RoundedCornerShape(6.dp),
                                    contentPadding = PaddingValues(8.dp)
                                ) {
                                    Icon(Icons.Filled.Save, contentDescription = null, modifier = Modifier.size(14.dp), tint = Color.Black)
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("SAVE TO LEDGER", fontSize = 11.sp, color = Color.Black, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    // --- DIALOG: Add Custom Part ---
    if (showCustomPartDialog) {
        AlertDialog(
            onDismissRequest = { showCustomPartDialog = false },
            title = {
                Text(
                    "Add Custom Sparsed Part",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = customPartNumber,
                        onValueChange = { customPartNumber = it },
                        label = { Text("OEM Part Number") },
                        placeholder = { Text("E.g. Cummins 0167-1120 or generic part number") },
                        modifier = Modifier.fillMaxWidth(),
                        textStyle = TextStyle(fontSize = 12.sp)
                    )

                    OutlinedTextField(
                        value = customPartName,
                        onValueChange = { customPartName = it },
                        label = { Text("Description / Name") },
                        placeholder = { Text("E.g. Heavy Duty Gas Mixer Gasket") },
                        modifier = Modifier.fillMaxWidth(),
                        textStyle = TextStyle(fontSize = 12.sp)
                    )

                    OutlinedTextField(
                        value = customPartBrand,
                        onValueChange = { customPartBrand = it },
                        label = { Text("Manufacturer Brand") },
                        placeholder = { Text("E.g. Cummins, Caterpillar, Generac") },
                        modifier = Modifier.fillMaxWidth(),
                        textStyle = TextStyle(fontSize = 12.sp)
                    )

                    OutlinedTextField(
                        value = customPartPrice,
                        onValueChange = { customPartPrice = it },
                        label = { Text("Unit Price ($)") },
                        placeholder = { Text("E.g. 45.00") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.fillMaxWidth(),
                        textStyle = TextStyle(fontSize = 12.sp)
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Default Order Quantity:", fontSize = 12.sp, color = Color.Gray)
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            IconButton(onClick = { if (customPartQty > 1) customPartQty-- }) {
                                Icon(Icons.Filled.Remove, contentDescription = "Minus", tint = Color.White)
                            }
                            Text("$customPartQty", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = Color.White)
                            IconButton(onClick = { customPartQty++ }) {
                                Icon(Icons.Filled.Add, contentDescription = "Plus", tint = MaterialTheme.colorScheme.primary)
                            }
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val parsedPrice = customPartPrice.toDoubleOrNull() ?: 15.00
                        viewModel.addCustomPartToDraft(
                            number = customPartNumber,
                            name = customPartName,
                            brand = customPartBrand,
                            price = parsedPrice,
                            qty = customPartQty
                        )
                        // Reset Dialog
                        customPartNumber = ""
                        customPartName = ""
                        customPartBrand = ""
                        customPartPrice = ""
                        customPartQty = 1
                        showCustomPartDialog = false
                    }
                ) {
                    Text("ADD TO REQUISITION")
                }
            },
            dismissButton = {
                TextButton(onClick = { showCustomPartDialog = false }) {
                    Text("CANCEL")
                }
            }
        )
    }

    // --- DIALOG: Save Estimate Requisition directly to database ledger ---
    if (showSaveEstimateLogDialog) {
        var logBrandInput by remember { mutableStateOf(recommendationBrand) }
        var logTypeInput by remember { mutableStateOf("Standby System") }
        var generalNotesInput by remember { mutableStateOf("") }

        val requisitionSummary = remember(draftOrders, recommendationResult) {
            val itemsDetails = draftOrders.joinToString("\n") {
                "- OEM #${it.part.partNumber} ${it.part.name} (Qty ${it.quantity}) @ $${it.part.price} each"
            }
            val totalPrice = draftOrders.sumOf { it.part.price * it.quantity }
            "REQUISITION SUMMARY:\n$itemsDetails\n\nTotal requisition cost: $${String.format(Locale.getDefault(), "%.2f", totalPrice)} USD\n\nAI RECOMMENDATION NOTES:\n" + (recommendationResult ?: "None detailed")
        }

        LaunchedEffect(requisitionSummary) {
            generalNotesInput = requisitionSummary
        }

        AlertDialog(
            onDismissRequest = { showSaveEstimateLogDialog = false },
            title = {
                Text(
                    "Register Parts Estimate to Ledger",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
            },
            text = {
                Column(
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.verticalScroll(rememberScrollState())
                ) {
                    OutlinedTextField(
                        value = logTitle,
                        onValueChange = { logTitle = it },
                        label = { Text("Log Heading / Job Name") },
                        modifier = Modifier.fillMaxWidth(),
                        textStyle = TextStyle(fontSize = 12.sp)
                    )

                    OutlinedTextField(
                        value = logBrandInput,
                        onValueChange = { logBrandInput = it },
                        label = { Text("Generator Model Reference") },
                        modifier = Modifier.fillMaxWidth(),
                        textStyle = TextStyle(fontSize = 12.sp)
                    )

                    OutlinedTextField(
                        value = logTypeInput,
                        onValueChange = { logTypeInput = it },
                        label = { Text("Standby Fuel / Mounting Class") },
                        modifier = Modifier.fillMaxWidth(),
                        textStyle = TextStyle(fontSize = 12.sp)
                    )

                    OutlinedTextField(
                        value = serviceActionTaken,
                        onValueChange = { serviceActionTaken = it },
                        label = { Text("Corrective Logistics Action Taken") },
                        modifier = Modifier.fillMaxWidth(),
                        textStyle = TextStyle(fontSize = 12.sp)
                    )

                    OutlinedTextField(
                        value = generalNotesInput,
                        onValueChange = { generalNotesInput = it },
                        label = { Text("Estimate & Requisition Description Notes") },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(130.dp),
                        textStyle = TextStyle(fontSize = 10.sp)
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.saveFieldServiceLog(
                            title = logTitle,
                            model = logBrandInput,
                            type = logTypeInput,
                            action = serviceActionTaken,
                            notes = generalNotesInput
                        )
                        showSaveEstimateLogDialog = false
                    }
                ) {
                    Text("SAVE TO DATABASE DB")
                }
            },
            dismissButton = {
                TextButton(onClick = { showSaveEstimateLogDialog = false }) {
                    Text("DISCARD")
                }
            }
        )
    }
}
