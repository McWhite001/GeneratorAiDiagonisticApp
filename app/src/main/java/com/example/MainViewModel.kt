package com.example

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AppDatabase
import com.example.data.FieldLog
import com.example.data.FieldLogDao
import com.example.data.api.Content
import com.example.data.api.GenerateContentRequest
import com.example.data.api.GenerationConfig
import com.example.data.api.Part
import com.example.data.api.RetrofitClient
import com.example.data.api.CatalogPart
import com.example.data.api.PartsOrderItem
import com.example.data.api.PartsCatalogRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

// --- Active Screens ---
enum class MechanicTab {
    DIAGNOSTICS,
    WIRING_SANDBOX,
    PARTS_RECOMMENDER,
    FAULT_CODES,
    MULTIMETER_LAB,
    FIELD_LOGS
}

// --- Wiring Terminal Models ---
data class TerminalPin(
    val name: String,
    val component: String,
    val label: String
)

data class ConnectionWire(
    val fromPin: TerminalPin,
    val toPin: TerminalPin,
    val colorHex: String
)

// --- Multimeter State ---
enum class MeterDial {
    OFF,
    OHMS,
    DC_VOLTAGE,
    AC_VOLTAGE
}

enum class ComponentToTest(val displayName: String, val pins: List<String>) {
    AVR("Automatic Voltage Regulator", listOf("F+", "F-", "Aux AC1", "Aux AC2", "Sensing L1", "Sensing N")),
    MPU("Magnetic Speed Pickup", listOf("Term A", "Term B", "Shield")),
    FUEL_SOLENOID("Fuel Cut-Off Solenoid", listOf("Power 12V", "Ground (GND)", "Hold Pin")),
    STATOR_COILS("Main Stator Windings", listOf("Line 1 (U)", "Line 2 (V)", "Line 3 (W)", "Neutral (N)"))
}

enum class ComponentCondition(val displayName: String) {
    HEALTHY("Factory Healthy"),
    SHORT_CIRCUIT ("Short-Circuited"),
    OPEN_CIRCUIT("Open-Circuited / Broken Wire"),
    DIRTY_METAL ("Fouled / High Resistance (MPU only)")
}

class MainViewModel(application: Application) : AndroidViewModel(application) {

    private val db = AppDatabase.getDatabase(application)
    private val fieldLogDao: FieldLogDao = db.fieldLogDao()

    // Screen navigation
    private val _activeTab = MutableStateFlow(MechanicTab.DIAGNOSTICS)
    val activeTab: StateFlow<MechanicTab> = _activeTab.asStateFlow()

    // 1. DIAGNOSTICS CO-PILOT STATE
    private val _generatorBrand = MutableStateFlow("Cummins")
    val generatorBrand: StateFlow<String> = _generatorBrand.asStateFlow()

    private val _generatorFuel = MutableStateFlow("Diesel")
    val generatorFuel: StateFlow<String> = _generatorFuel.asStateFlow()

    private val _symptomInput = MutableStateFlow("")
    val symptomInput: StateFlow<String> = _symptomInput.asStateFlow()

    private val _isDiagnosing = MutableStateFlow(false)
    val isDiagnosing: StateFlow<Boolean> = _isDiagnosing.asStateFlow()

    private val _diagnosticOutput = MutableStateFlow<String?>(null)
    val diagnosticOutput: StateFlow<String?> = _diagnosticOutput.asStateFlow()

    // 2. WIRING SANDBOX STATE
    val availablePins = listOf(
        TerminalPin("F+", "AVR", "Exciter Field +"),
        TerminalPin("F-", "AVR", "Exciter Field -"),
        TerminalPin("Aux A1", "Stator", "Aux Winding 1"),
        TerminalPin("Aux A2", "Stator", "Aux Winding 2"),
        TerminalPin("SIG +", "Speed Gov", "Governor Magnetic Pickup +"),
        TerminalPin("SIG -", "Speed Gov", "Governor Magnetic Pickup -"),
        TerminalPin("MPU A", "MPU Sensor", "Magnetic Pickup Pin A"),
        TerminalPin("MPU B", "MPU Sensor", "Magnetic Pickup Pin B"),
        TerminalPin("Solenoid S", "12V Start Solenoid", "Aviation Input"),
        TerminalPin("Battery +", "12V Starter Battery", "Battery Hot Line"),
        TerminalPin("Key Run", "Fuel Relay", "Ignition Signal")
    )

    private val _wires = MutableStateFlow<List<ConnectionWire>>(emptyList())
    val wires: StateFlow<List<ConnectionWire>> = _wires.asStateFlow()

    private val _selectedFromPin = MutableStateFlow<TerminalPin?>(null)
    val selectedFromPin: StateFlow<TerminalPin?> = _selectedFromPin.asStateFlow()

    private val _isWiringAnalyzing = MutableStateFlow(false)
    val isWiringAnalyzing: StateFlow<Boolean> = _isWiringAnalyzing.asStateFlow()

    private val _wiringAnalysisResult = MutableStateFlow<String?>(null)
    val wiringAnalysisResult: StateFlow<String?> = _wiringAnalysisResult.asStateFlow()

    // 2B. PARTS RECOMMENDER & CATALOG STATE
    private val _partsSearchQuery = MutableStateFlow("")
    val partsSearchQuery: StateFlow<String> = _partsSearchQuery.asStateFlow()

    private val _partsBrandFilter = MutableStateFlow("All")
    val partsBrandFilter: StateFlow<String> = _partsBrandFilter.asStateFlow()

    private val _partsFaultInput = MutableStateFlow("faulty carburetor")
    val partsFaultInput: StateFlow<String> = _partsFaultInput.asStateFlow()

    private val _partsRecommendationBrand = MutableStateFlow("Cummins")
    val partsRecommendationBrand: StateFlow<String> = _partsRecommendationBrand.asStateFlow()

    private val _isRecommendingParts = MutableStateFlow(false)
    val isRecommendingParts: StateFlow<Boolean> = _isRecommendingParts.asStateFlow()

    private val _partsRecommendationResult = MutableStateFlow<String?>(null)
    val partsRecommendationResult: StateFlow<String?> = _partsRecommendationResult.asStateFlow()

    private val _draftOrderParts = MutableStateFlow<List<PartsOrderItem>>(emptyList())
    val draftOrderParts: StateFlow<List<PartsOrderItem>> = _draftOrderParts.asStateFlow()

    // 3. FAULT CODE DIRECTORY STATE
    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    // 4. MULTIMETER LABORATORY STATE
    private val _selectedTestComponent = MutableStateFlow(ComponentToTest.AVR)
    val selectedTestComponent: StateFlow<ComponentToTest> = _selectedTestComponent.asStateFlow()

    private val _testCondition = MutableStateFlow(ComponentCondition.HEALTHY)
    val testCondition: StateFlow<ComponentCondition> = _testCondition.asStateFlow()

    private val _selectedProbeRedPin = MutableStateFlow("")
    val selectedProbeRedPin: StateFlow<String> = _selectedProbeRedPin.asStateFlow()

    private val _selectedProbeBlackPin = MutableStateFlow("")
    val selectedProbeBlackPin: StateFlow<String> = _selectedProbeBlackPin.asStateFlow()

    private val _meterDial = MutableStateFlow(MeterDial.OFF)
    val meterDial: StateFlow<MeterDial> = _meterDial.asStateFlow()

    private val _multimeterMeasurement = MutableStateFlow("0.00")
    val multimeterMeasurement: StateFlow<String> = _multimeterMeasurement.asStateFlow()

    private val _multimeterUnit = MutableStateFlow("")
    val multimeterUnit: StateFlow<String> = _multimeterUnit.asStateFlow()

    // 5. LOCAL FIELD JOURNALS
    private val _fieldLogs = MutableStateFlow<List<FieldLog>>(emptyList())
    val fieldLogs: StateFlow<List<FieldLog>> = _fieldLogs.asStateFlow()

    init {
        // Automatically monitor standard database state flow
        viewModelScope.launch {
            fieldLogDao.getAllLogsFlow().collect { logs ->
                _fieldLogs.value = logs
            }
        }
        // Load default values for probes
        resetMultimeterProbes()
    }

    fun selectTab(tab: MechanicTab) {
        _activeTab.value = tab
    }

    // --- State setters ---
    fun setGeneratorBrand(brand: String) { _generatorBrand.value = brand }
    fun setGeneratorFuel(fuel: String) { _generatorFuel.value = fuel }
    fun setSymptomInput(symptom: String) { _symptomInput.value = symptom }
    fun setSearchQuery(query: String) { _searchQuery.value = query }

    fun setPartsSearchQuery(query: String) { _partsSearchQuery.value = query }
    fun setPartsBrandFilter(brand: String) { _partsBrandFilter.value = brand }
    fun setPartsFaultInput(fault: String) { _partsFaultInput.value = fault }
    fun setPartsRecommendationBrand(brand: String) { _partsRecommendationBrand.value = brand }

    // --- Multimeter Setters & Physics Engine ---
    fun setSelectedTestComponent(comp: ComponentToTest) {
        _selectedTestComponent.value = comp
        resetMultimeterProbes()
        calculateMultimeterReading()
    }
    fun setTestCondition(cond: ComponentCondition) {
        _testCondition.value = cond
        calculateMultimeterReading()
    }
    fun setProbeRed(pin: String) {
        _selectedProbeRedPin.value = pin
        calculateMultimeterReading()
    }
    fun setProbeBlack(pin: String) {
        _selectedProbeBlackPin.value = pin
        calculateMultimeterReading()
    }
    fun setMeterDial(dial: MeterDial) {
        _meterDial.value = dial
        calculateMultimeterReading()
    }

    private fun resetMultimeterProbes() {
        val pins = _selectedTestComponent.value.pins
        _selectedProbeRedPin.value = pins.getOrNull(0) ?: ""
        _selectedProbeBlackPin.value = pins.getOrNull(1) ?: ""
    }

    private fun calculateMultimeterReading() {
        val dial = _meterDial.value
        val component = _selectedTestComponent.value
        val condition = _testCondition.value
        val pRed = _selectedProbeRedPin.value
        val pBlack = _selectedProbeBlackPin.value

        if (dial == MeterDial.OFF) {
            _multimeterMeasurement.value = "0.00"
            _multimeterUnit.value = ""
            return
        }

        if (pRed.isEmpty() || pBlack.isEmpty() || pRed == pBlack) {
            _multimeterMeasurement.value = "---"
            _multimeterUnit.value = "Open Link"
            return
        }

        when (component) {
            ComponentToTest.AVR -> {
                when (dial) {
                    MeterDial.OHMS -> {
                        if ((pRed == "F+" && pBlack == "F-") || (pRed == "F-" && pBlack == "F+")) {
                            when (condition) {
                                ComponentCondition.HEALTHY -> { _multimeterMeasurement.value = "24.6"; _multimeterUnit.value = "Ω" }
                                ComponentCondition.SHORT_CIRCUIT -> { _multimeterMeasurement.value = "0.15"; _multimeterUnit.value = "Ω (SHORT)" }
                                ComponentCondition.OPEN_CIRCUIT -> { _multimeterMeasurement.value = "O.L"; _multimeterUnit.value = "MΩ (OPEN)" }
                                else -> { _multimeterMeasurement.value = "24.6"; _multimeterUnit.value = "Ω" }
                            }
                        } else {
                            // auxiliary or sensing coils measurements
                            _multimeterMeasurement.value = "1.8"; _multimeterUnit.value = "Ω"
                        }
                    }
                    MeterDial.DC_VOLTAGE -> {
                        // AVR excitation outputs DC voltage during running. 
                        // Under static cranking, there is a low residual voltage
                        if ((pRed == "F+" && pBlack == "F-") || (pRed == "F-" && pBlack == "F+")) {
                            when (condition) {
                                ComponentCondition.HEALTHY -> { _multimeterMeasurement.value = "18.4"; _multimeterUnit.value = "V DC" }
                                ComponentCondition.SHORT_CIRCUIT -> { _multimeterMeasurement.value = "0.02"; _multimeterUnit.value = "V DC" }
                                ComponentCondition.OPEN_CIRCUIT -> { _multimeterMeasurement.value = "0.00"; _multimeterUnit.value = "V DC" }
                                else -> { _multimeterMeasurement.value = "18.4"; _multimeterUnit.value = "V DC" }
                            }
                        } else {
                            _multimeterMeasurement.value = "0.00"; _multimeterUnit.value = "V DC"
                        }
                    }
                    MeterDial.AC_VOLTAGE -> {
                        // Aux AC power supply to AVR sensing
                        if (pRed.contains("Aux") && pBlack.contains("Aux")) {
                            when (condition) {
                                ComponentCondition.HEALTHY -> { _multimeterMeasurement.value = "120.4"; _multimeterUnit.value = "V AC" }
                                ComponentCondition.SHORT_CIRCUIT -> { _multimeterMeasurement.value = "1.2"; _multimeterUnit.value = "V AC" }
                                ComponentCondition.OPEN_CIRCUIT -> { _multimeterMeasurement.value = "0.0"; _multimeterUnit.value = "V AC" }
                                else -> { _multimeterMeasurement.value = "120.4"; _multimeterUnit.value = "V AC" }
                            }
                        } else if (pRed.contains("Sensing") || pBlack.contains("Sensing")) {
                            _multimeterMeasurement.value = "230.1"; _multimeterUnit.value = "V AC"
                        } else {
                            _multimeterMeasurement.value = "0.0"; _multimeterUnit.value = "V AC"
                        }
                    }
                    else -> {}
                }
            }
            ComponentToTest.MPU -> {
                // Magnetic Pickup reports frequency speed pulse AC Voltage and low resistance loop
                when (dial) {
                    MeterDial.OHMS -> {
                        if (pRed.contains("Term") && pBlack.contains("Term")) {
                            when (condition) {
                                ComponentCondition.HEALTHY -> { _multimeterMeasurement.value = "180.5"; _multimeterUnit.value = "Ω" }
                                ComponentCondition.SHORT_CIRCUIT -> { _multimeterMeasurement.value = "0.8"; _multimeterUnit.value = "Ω" }
                                ComponentCondition.OPEN_CIRCUIT -> { _multimeterMeasurement.value = "O.L"; _multimeterUnit.value = "MΩ" }
                                ComponentCondition.DIRTY_METAL -> { _multimeterMeasurement.value = "450.0"; _multimeterUnit.value = "Ω (DIRTY)" }
                            }
                        } else {
                            _multimeterMeasurement.value = "O.L"; _multimeterUnit.value = "MΩ (Shield isolated)"
                        }
                    }
                    MeterDial.DC_VOLTAGE -> {
                        _multimeterMeasurement.value = "0.00"; _multimeterUnit.value = "V DC"
                    }
                    MeterDial.AC_VOLTAGE -> {
                        // dynamic output during cranking/running
                        if (pRed.contains("Term") && pBlack.contains("Term")) {
                            when (condition) {
                                ComponentCondition.HEALTHY -> { _multimeterMeasurement.value = "4.25"; _multimeterUnit.value = "V AC" }
                                ComponentCondition.SHORT_CIRCUIT -> { _multimeterMeasurement.value = "0.05"; _multimeterUnit.value = "V AC" }
                                ComponentCondition.OPEN_CIRCUIT -> { _multimeterMeasurement.value = "0.00"; _multimeterUnit.value = "V AC" }
                                ComponentCondition.DIRTY_METAL -> { _multimeterMeasurement.value = "0.95"; _multimeterUnit.value = "V AC (WEAK)" }
                            }
                        } else {
                            _multimeterMeasurement.value = "0.00"; _multimeterUnit.value = "V AC"
                        }
                    }
                    else -> {}
                }
            }
            ComponentToTest.FUEL_SOLENOID -> {
                // Solenoid coils (pull-in and hold-in coils)
                when (dial) {
                    MeterDial.OHMS -> {
                        if (pRed.contains("Power") && pBlack.contains("Ground")) {
                            when (condition) {
                                ComponentCondition.HEALTHY -> { _multimeterMeasurement.value = "0.45"; _multimeterUnit.value = "Ω" }
                                ComponentCondition.SHORT_CIRCUIT -> { _multimeterMeasurement.value = "0.01"; _multimeterUnit.value = "Ω" }
                                ComponentCondition.OPEN_CIRCUIT -> { _multimeterMeasurement.value = "O.L"; _multimeterUnit.value = "MΩ" }
                                else -> { _multimeterMeasurement.value = "0.45"; _multimeterUnit.value = "Ω" }
                            }
                        } else if (pRed.contains("Hold") && pBlack.contains("Ground")) {
                            _multimeterMeasurement.value = "14.8"; _multimeterUnit.value = "Ω"
                        } else {
                            _multimeterMeasurement.value = "O.L"; _multimeterUnit.value = "MΩ"
                        }
                    }
                    MeterDial.DC_VOLTAGE -> {
                        if (pRed.contains("Power") && pBlack.contains("Ground")) {
                            when (condition) {
                                ComponentCondition.HEALTHY -> { _multimeterMeasurement.value = "12.56"; _multimeterUnit.value = "V DC" }
                                ComponentCondition.OPEN_CIRCUIT -> { _multimeterMeasurement.value = "0.01"; _multimeterUnit.value = "V DC" }
                                else -> { _multimeterMeasurement.value = "12.56"; _multimeterUnit.value = "V DC" }
                            }
                        } else {
                            _multimeterMeasurement.value = "0.00"; _multimeterUnit.value = "V DC"
                        }
                    }
                    MeterDial.AC_VOLTAGE -> {
                        _multimeterMeasurement.value = "0.00"; _multimeterUnit.value = "V AC"
                    }
                    else -> {}
                }
            }
            ComponentToTest.STATOR_COILS -> {
                // Huge alternator low impedance windings and Line-to-Line voltages
                when (dial) {
                    MeterDial.OHMS -> {
                        if (pRed.contains("Line") || pBlack.contains("Line")) {
                            when (condition) {
                                ComponentCondition.HEALTHY -> { _multimeterMeasurement.value = "0.32"; _multimeterUnit.value = "Ω" }
                                ComponentCondition.SHORT_CIRCUIT -> { _multimeterMeasurement.value = "0.01"; _multimeterUnit.value = "Ω (SHORT)" }
                                ComponentCondition.OPEN_CIRCUIT -> { _multimeterMeasurement.value = "O.L"; _multimeterUnit.value = "MΩ (OPEN)" }
                                else -> { _multimeterMeasurement.value = "0.32"; _multimeterUnit.value = "Ω" }
                            }
                        } else {
                            _multimeterMeasurement.value = "0.12"; _multimeterUnit.value = "Ω"
                        }
                    }
                    MeterDial.DC_VOLTAGE -> {
                        _multimeterMeasurement.value = "0.00"; _multimeterUnit.value = "V DC"
                    }
                    MeterDial.AC_VOLTAGE -> {
                        val isLine12 = (pRed.contains("1") && pBlack.contains("2")) || (pRed.contains("2") && pBlack.contains("1"))
                        val isLine23 = (pRed.contains("2") && pBlack.contains("3")) || (pRed.contains("3") && pBlack.contains("2"))
                        val isLine13 = (pRed.contains("1") && pBlack.contains("3")) || (pRed.contains("3") && pBlack.contains("1"))
                        
                        val isLineToNeutral = pRed.contains("Neutral") || pBlack.contains("Neutral")

                        if (isLine12 || isLine23 || isLine13) {
                            when (condition) {
                                ComponentCondition.HEALTHY -> { _multimeterMeasurement.value = "400.2"; _multimeterUnit.value = "V AC" }
                                ComponentCondition.SHORT_CIRCUIT -> { _multimeterMeasurement.value = "18.5"; _multimeterUnit.value = "V AC" }
                                ComponentCondition.OPEN_CIRCUIT -> { _multimeterMeasurement.value = "0.0"; _multimeterUnit.value = "V AC" }
                                else -> { _multimeterMeasurement.value = "400.2"; _multimeterUnit.value = "V AC" }
                            }
                        } else if (isLineToNeutral) {
                            when (condition) {
                                ComponentCondition.HEALTHY -> { _multimeterMeasurement.value = "231.0"; _multimeterUnit.value = "V AC" }
                                ComponentCondition.SHORT_CIRCUIT -> { _multimeterMeasurement.value = "9.2"; _multimeterUnit.value = "V AC" }
                                ComponentCondition.OPEN_CIRCUIT -> { _multimeterMeasurement.value = "0.0"; _multimeterUnit.value = "V AC" }
                                else -> { _multimeterMeasurement.value = "231.0"; _multimeterUnit.value = "V AC" }
                            }
                        } else {
                            _multimeterMeasurement.value = "0.0"; _multimeterUnit.value = "V AC"
                        }
                    }
                    else -> {}
                }
            }
        }
    }

    // --- 1. Real-time Gemini Diagnostic Guidance ---
    fun runDiagnosticAssessment() {
        val brand = _generatorBrand.value
        val fuel = _generatorFuel.value
        val symptom = _symptomInput.value

        if (symptom.isBlank()) {
            _diagnosticOutput.value = "⚠️ Please state the symptoms or technical problem to begin."
            return
        }

        _isDiagnosing.value = true
        _diagnosticOutput.value = "🔧 System Analyzing... Contacting Generator Diagnostic Co-Pilot...\nChecking fuel delivery line, AVR excitation feedback parameters, and governor link sensors..."

        viewModelScope.launch {
            val systemIns = "You are a professional industrial electrician, mechanical engineer, and certified diesel generator technician of 20 years experience. Your scope of work is providing highly precise diagnostics, step-by-step diagnostic safety check-lists, wire measurements, and fault explanations. Do not recommend hiring a mechanic; assume the user is a technician looking for advanced field support. Structure with clear bullet points, bullet names, and values where applicable."
            
            val prompt = """
                Generator Brand/Model/Rating: $brand
                Fuel Type: $fuel
                State of Engine / Core Symptoms: $symptom

                Review this specific setup and provide the field technician with:
                1. OVERVIEW: Likely primary causes (differential diagnosis).
                2. SERVICE PROCEDURES: Step-by-step inspections to perform.
                3. MEASUREMENTS: Crucial multimeter checks (pins, target voltages/resistances) to run on AVR, solenoid, or governor.
                4. SAFETY PRECAUTIONS: Essential field hazard flags (anti-backfeed, fuel isolate, heat warning).
            """.trimIndent()

            try {
                val apiKey = BuildConfig.GEMINI_API_KEY
                val request = GenerateContentRequest(
                    contents = listOf(Content(parts = listOf(Part(text = prompt)))),
                    systemInstruction = Content(parts = listOf(Part(text = systemIns))),
                    generationConfig = GenerationConfig(temperature = 0.2f)
                )

                val response = RetrofitClient.service.generateContent(apiKey, request)
                val responseText = response.candidates?.firstOrNull()?.content?.parts?.firstOrNull()?.text
                
                if (responseText != null) {
                    _diagnosticOutput.value = responseText
                } else {
                    _diagnosticOutput.value = "Error: Did not receive diagnostic insights. Verify your API Key."
                }
            } catch (e: Exception) {
                _diagnosticOutput.value = "Field Guide Offline: ${e.localizedMessage ?: "No response from satellite diagnostic engine."}\n\n[RECOMMENDED FALLBACK CHECKS]:\n- Verify battery terminal voltage is above 12.4V DC.\n- Inspect the emergency stop lock circuit relay.\n- Check fuel line priming solenoid fuses."
            } finally {
                _isDiagnosing.value = false
            }
        }
    }

    // --- 2. Wiring Sandbox Functions ---
    fun selectFromPin(pin: TerminalPin?) {
        _selectedFromPin.value = pin
    }

    fun connectPins(toPin: TerminalPin) {
        val from = _selectedFromPin.value ?: return
        if (from == toPin) return

        // Check if connection already exists
        val exists = _wires.value.any { 
            (it.fromPin == from && it.toPin == toPin) || (it.fromPin == toPin && it.toPin == from) 
        }

        if (!exists) {
            val colors = listOf("#E53935", "#1E88E5", "#FDD835", "#43A047", "#8E24AA", "#FB8C00")
            // pick color based on index
            val color = colors[_wires.value.size % colors.size]
            val newWire = ConnectionWire(from, toPin, color)
            _wires.value = _wires.value + newWire
        }
        _selectedFromPin.value = null
    }

    fun clearWiring() {
        _wires.value = emptyList()
        _selectedFromPin.value = null
        _wiringAnalysisResult.value = null
    }

    fun analyzeWiringSandboxAI() {
        val currentWires = _wires.value
        if (currentWires.isEmpty()) {
            _wiringAnalysisResult.value = "⚠️ Sandbox empty! Connect visual terminal nodes above with wire links to analyze schematic integrity."
            return
        }

        _isWiringAnalyzing.value = true
        _wiringAnalysisResult.value = "🔮 Analyzing wire diagram schema against safety and operating code parameters..."

        viewModelScope.launch {
            val wireDescriptions = currentWires.mapIndexed { idx, wire ->
                "Wire ${idx+1}: Connecting [${wire.fromPin.component} - ${wire.fromPin.name}] terminal directly to [${wire.toPin.component} - ${wire.toPin.name}] terminal (${wire.toPin.label})"
            }.joinToString("\n")

            val systemIns = "You are a master industrial wiring designer and electrical engineer. Look at the proposed user's terminal hookups in the generator system and flag short-circuits, missing linkages, battery-to-ground risks, excitation faults, or governor control mismatch inputs. Report safety, functional warnings, and write a summary paragraph."

            val prompt = """
                Here is the current wire blueprint mapped on the terminal board:
                $wireDescriptions

                Analyze this hookup map and output:
                1. DIAGRAM STATUS: (SUCCESS / SERIOUS SHORT HAZARD / INOPERABLE EXCITER / MISWIRED ACCORDING TO ELECTRICAL CODE)
                2. DETAIL: What happens when the cranking keyswitch is rotated and why.
                3. ELECTRICAL PIN FIXES: Specify exactly which pins must connect to where for valid AVR, battery, magnetic pickup sensor, or governor excitation functions.
            """.trimIndent()

            try {
                val apiKey = BuildConfig.GEMINI_API_KEY
                val request = GenerateContentRequest(
                    contents = listOf(Content(parts = listOf(Part(text = prompt)))),
                    systemInstruction = Content(parts = listOf(Part(text = systemIns))),
                    generationConfig = GenerationConfig(temperature = 0.3f)
                )

                val response = RetrofitClient.service.generateContent(apiKey, request)
                val responseText = response.candidates?.firstOrNull()?.content?.parts?.firstOrNull()?.text
                
                if (responseText != null) {
                    _wiringAnalysisResult.value = responseText
                } else {
                    _wiringAnalysisResult.value = "Unresolved schematics. Double-check your wire connections or verify internet link/satellite key."
                }
            } catch (e: Exception) {
                _wiringAnalysisResult.value = "Static Electrical Analysis Offline:\nConnection count: ${currentWires.size}.\nGeneric safety check: ensure DC starter positive never hooks to Ground or AVR auxiliary coils without proper circuit breaking transformers!"
            } finally {
                _isWiringAnalyzing.value = false
            }
        }
    }

    // --- 2C. PARTS RECOMMENDATION & LOGISTICS ENGINE ---
    fun addPartToDraft(part: CatalogPart, qty: Int = 1) {
        val currentList = _draftOrderParts.value.toMutableList()
        val index = currentList.indexOfFirst { it.part.partNumber == part.partNumber }
        if (index != -1) {
            val existing = currentList[index]
            currentList[index] = PartsOrderItem(existing.part, existing.quantity + qty)
        } else {
            currentList.add(PartsOrderItem(part, qty))
        }
        _draftOrderParts.value = currentList
    }

    fun addCustomPartToDraft(number: String, name: String, brand: String, price: Double, qty: Int) {
        val customPart = CatalogPart(
            partNumber = number.ifBlank { "PROP-${(1000..9999).random()}" },
            name = name.ifBlank { "Custom Replacement Adapter" },
            brand = brand.ifBlank { "Generic" },
            category = "Custom",
            description = "Field specified part ordered via AI Parts Co-pilot.",
            price = if (price <= 0.0) 15.0 else price,
            typicalQty = qty,
            standardFaultRelation = "custom replacement"
        )
        addPartToDraft(customPart, qty)
    }

    fun updateDraftPartQty(part: CatalogPart, change: Int) {
        val currentList = _draftOrderParts.value.toMutableList()
        val index = currentList.indexOfFirst { it.part.partNumber == part.partNumber }
        if (index != -1) {
            val existing = currentList[index]
            val newQty = existing.quantity + change
            if (newQty <= 0) {
                currentList.removeAt(index)
            } else {
                currentList[index] = PartsOrderItem(existing.part, newQty)
            }
            _draftOrderParts.value = currentList
        }
    }

    fun removePartFromDraft(part: CatalogPart) {
        val currentList = _draftOrderParts.value.toMutableList()
        val index = currentList.indexOfFirst { it.part.partNumber == part.partNumber }
        if (index != -1) {
            currentList.removeAt(index)
            _draftOrderParts.value = currentList
        }
    }

    fun clearDraftOrders() {
        _draftOrderParts.value = emptyList()
    }

    fun runPartsRecommendation() {
        val brand = _partsRecommendationBrand.value
        val fault = _partsFaultInput.value

        if (fault.isBlank()) {
            _partsRecommendationResult.value = "⚠️ Please state the engine fault or specify a part context."
            return
        }

        _isRecommendingParts.value = true
        _partsRecommendationResult.value = "📦 AI Parts Logistics Engine searching parts database...\nAccessing OEM matching database, cross-referencing $brand specifications for '$fault'..."

        viewModelScope.launch {
            val systemIns = "You are a professional industrial parts catalog coordinator and master generator storekeeping manager of 20 years experience. Your scope of work is providing highly precise expert replacement part recommendations, OEM/aftermarket part numbers, standard market estimated pricing, direct replacement quantities, and expert parts replacement safety guidance based on the user's generator engine model brand and identified fault. Structure with a beautiful, clear bulleted list of recommended parts (including part names, part numbers, required quantities, and prices) followed by 2-3 specific technician installation tips."
            
            val prompt = """
                Generator Manufacturer Brand: $brand
                Identified Engine/Electrical Fault: $fault

                Review this specific setup and provide:
                1. RECOMMENDED REPLACEMENT PARTS: Suggest specific exact parts that must be ordered. For each part, specify:
                   - Part Name
                   - Exact/Compatible OEM Part Number (e.g. Cummins LF16015 or Generac 0G8442AA format)
                   - Required Quantity to order (based on engine size or typical replacements, e.g. 6 spark plugs for 6-cylinder)
                   - Estimated Cost per unit (USD)
                2. TECHNICAL DIAGNOSIS: Why these specific components fail under this fault condition.
                3. SERVICE CO-PILOT TIPS: Safe storage, gasket seals, and torque handling tips during installation.
            """.trimIndent()

            try {
                val apiKey = BuildConfig.GEMINI_API_KEY
                val request = GenerateContentRequest(
                    contents = listOf(Content(parts = listOf(Part(text = prompt)))),
                    systemInstruction = Content(parts = listOf(Part(text = systemIns))),
                    generationConfig = GenerationConfig(temperature = 0.25f)
                )

                val response = RetrofitClient.service.generateContent(apiKey, request)
                val responseText = response.candidates?.firstOrNull()?.content?.parts?.firstOrNull()?.text
                
                if (responseText != null) {
                    _partsRecommendationResult.value = responseText
                } else {
                    _partsRecommendationResult.value = "Error: Did not receive parts lookup response. Verify API connectivity."
                }
            } catch (e: Exception) {
                _partsRecommendationResult.value = "Offline Catalog Search: ${e.localizedMessage ?: "No connection to database satellites."}\n\n[RECOMMENDED OEM OFF-LINE PARTS]:\n- Check oil filter gasket integrity.\n- Verify fuel solenoid fuses (typically 10A glass type).\n- Consult the local printed manufacturer parts manual."
            } finally {
                _isRecommendingParts.value = false
            }
        }
    }

    // --- 5. FIELD LOG OPERATIONS (ROOM) ---
    fun saveFieldServiceLog(title: String, model: String, type: String, action: String, notes: String) {
        viewModelScope.launch {
            val newLog = FieldLog(
                title = title.ifBlank { "Unscheduled Gen Service" },
                generatorModel = model.ifBlank { "Generic Genset" },
                generatorType = type,
                symptoms = _symptomInput.value.ifBlank { "Routine inspection" },
                resolvedAction = action.ifBlank { "Inspected and verified clearances" },
                diagnosticNotes = notes.ifBlank { "Self-guided diagnostics run." }
            )
            fieldLogDao.insertLog(newLog)
        }
    }

    fun deleteFieldServiceLog(log: FieldLog) {
        viewModelScope.launch {
            fieldLogDao.deleteLog(log)
        }
    }
    
    fun deleteFieldServiceLogById(logId: Int) {
        viewModelScope.launch {
            fieldLogDao.deleteLogById(logId)
        }
    }

    fun getFormattedDate(timeMillis: Long): String {
        return try {
            val sdf = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault())
            sdf.format(Date(timeMillis))
        } catch (e: Exception) {
            "Unknown date"
        }
    }
}
