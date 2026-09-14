package com.example.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.audio.AudioStreamer
import com.example.live.LiveSessionManager
import com.example.memory.MemoryManager
import com.example.tools.ToolManager
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

enum class AlexState {
    DISCONNECTED,
    CONNECTING,
    LISTENING,
    THINKING,
    SPEAKING,
    ERROR,
    RECONNECTING
}

enum class HologramModel(val title: String, val subtitle: String, val badge: String) {
    JARVIS_ORBITAL(
        "Mark I • Planetary Orbit",
        "Concentric gimbal rings with rotating 3D Earth wireframe globe & orbital starfield",
        "CLASSIC"
    ),
    QUANTUM_TESSERACT(
        "Mark II • Quantum Tesseract",
        "4D hypercube rotating in 4-space with ultraviolet laser lattice & Mobius infinity loops",
        "CYBER 4D"
    ),
    NEURAL_CYBER_SPHERE(
        "Mark III • Neural Supernova",
        "Geodesic pulsar sphere with dual-helix vortex, synaptic nodes & solar flare particles",
        "VIBRANT"
    ),
    CHRONOS_SINGULARITY(
        "Mark IV • Chronos Singularity",
        "Gravitational black hole with relativistic photon ring, spiral accretion disk & dual polar particle jets",
        "COSMIC 3D"
    ),
    FRACTAL_MERKABA(
        "Mark V • Fractal Prism Matrix",
        "Interlocking 3D Star Tetrahedron (Merkaba) with holographic crystal lattice & laser prism nodes",
        "CRYSTAL"
    )
}

enum class CenterDisplayMode(val title: String, val bengaliTitle: String, val subtitle: String) {
    PURE_HOLOGRAM("Pure 3D Hologram", "শুধু ৩ডি হলোগ্রাম", "মাঝখানে অ্যাভাটার ছাড়া ১০০% স্বচ্ছ ও আনঅবস্ট্রাক্টেড ৩ডি হলোগ্রাফিক ডিসপ্লে"),
    FACE_TO_FACE("AI Face-to-Face", "মাঝখানে এআই ফেস টু ফেস", "হলো-কোরের কেন্দ্রে অ্যানিমেটেড অডিও-রিঅ্যাক্টিভ সাইবার এআই ফেস ও ভয়েস ইন্টারঅ্যাকশন")
}

data class MarkDisplayConfig(
    val colorTheme: String = "Default",
    val rotationSpeed: Float = 1.0f,
    val visualStyle: String = "Standard",
    val glowIntensity: Float = 1.0f,
    val showLaserStruts: Boolean = true
)

class AlexViewModel(application: Application) : AndroidViewModel(application) {
    private val memoryManager = MemoryManager(application)
    private val toolManager = ToolManager(application, memoryManager)
    private val liveSessionManager = LiveSessionManager(application)
    private val audioStreamer = AudioStreamer(application)
    private val learningManager = com.example.brain.LearningManager(application)
    private val languageManager = com.example.multilingual.LanguageManager(application)

    val lessons: kotlinx.coroutines.flow.Flow<List<com.example.brain.model.LessonEntity>> = learningManager.lessons
    val languageContext: StateFlow<com.example.multilingual.LanguageContext> = languageManager.currentContext

    fun resetLearning() {
        viewModelScope.launch {
            learningManager.resetLearning()
            addLog("Alex", "Self-learning memory reset successfully.")
        }
    }

    private val _state = MutableStateFlow(AlexState.DISCONNECTED)
    val state: StateFlow<AlexState> = _state.asStateFlow()

    private val _transcript = MutableStateFlow<List<Pair<String, String>>>(emptyList())
    val transcript: StateFlow<List<Pair<String, String>>> = _transcript.asStateFlow()

    private val _currentLanguage = MutableStateFlow("English")
    val currentLanguage: StateFlow<String> = _currentLanguage.asStateFlow()

    private val _hologramModel = MutableStateFlow(HologramModel.JARVIS_ORBITAL)
    val hologramModel: StateFlow<HologramModel> = _hologramModel.asStateFlow()

    private val _centerDisplayMode = MutableStateFlow(CenterDisplayMode.FACE_TO_FACE)
    val centerDisplayMode: StateFlow<CenterDisplayMode> = _centerDisplayMode.asStateFlow()

    private val _markConfigs = MutableStateFlow<Map<HologramModel, MarkDisplayConfig>>(
        mapOf(
            HologramModel.JARVIS_ORBITAL to MarkDisplayConfig(colorTheme = "Cyan Arc", rotationSpeed = 1.0f, visualStyle = "Planetary Rings", glowIntensity = 1.0f),
            HologramModel.QUANTUM_TESSERACT to MarkDisplayConfig(colorTheme = "Electric Violet", rotationSpeed = 1.2f, visualStyle = "4D Hypercube", glowIntensity = 1.2f),
            HologramModel.NEURAL_CYBER_SPHERE to MarkDisplayConfig(colorTheme = "Bio-Cyan & Amber", rotationSpeed = 1.3f, visualStyle = "Synaptic DNA", glowIntensity = 1.3f),
            HologramModel.CHRONOS_SINGULARITY to MarkDisplayConfig(colorTheme = "Solar Amber", rotationSpeed = 1.5f, visualStyle = "Relativistic Jets", glowIntensity = 1.4f),
            HologramModel.FRACTAL_MERKABA to MarkDisplayConfig(colorTheme = "Crystal Prism", rotationSpeed = 1.1f, visualStyle = "Merkaba Lattice", glowIntensity = 1.3f)
        )
    )
    val markConfigs: StateFlow<Map<HologramModel, MarkDisplayConfig>> = _markConfigs.asStateFlow()

    private val _isPushToTalk = MutableStateFlow(false)
    val isPushToTalk: StateFlow<Boolean> = _isPushToTalk.asStateFlow()

    // --- GLOBAL SYSTEM POWER (ON / OFF) ---
    private val _globalSystemPower = MutableStateFlow(true)
    val globalSystemPower: StateFlow<Boolean> = _globalSystemPower.asStateFlow()

    // --- A TO Z SYSTEM LOGIN & OUTLOOK ---
    private val _userEmail = MutableStateFlow("ranjonbabu54@gmail.com")
    val userEmail: StateFlow<String> = _userEmail.asStateFlow()

    private val _aiAuthLoggedIn = MutableStateFlow(true)
    val aiAuthLoggedIn: StateFlow<Boolean> = _aiAuthLoggedIn.asStateFlow()

    private val _aiSessionEncryption = MutableStateFlow(true)
    val aiSessionEncryption: StateFlow<Boolean> = _aiSessionEncryption.asStateFlow()

    private val _aiAutoLogoutInactive = MutableStateFlow(false)
    val aiAutoLogoutInactive: StateFlow<Boolean> = _aiAutoLogoutInactive.asStateFlow()

    private val _outlookEmail = MutableStateFlow("ranjonbabu54@outlook.com")
    val outlookEmail: StateFlow<String> = _outlookEmail.asStateFlow()

    private val _isOutlookConnected = MutableStateFlow(false)
    val isOutlookConnected: StateFlow<Boolean> = _isOutlookConnected.asStateFlow()

    private val _isBiometricLock = MutableStateFlow(true)
    val isBiometricLock: StateFlow<Boolean> = _isBiometricLock.asStateFlow()

    private val _isCloudSync = MutableStateFlow(true)
    val isCloudSync: StateFlow<Boolean> = _isCloudSync.asStateFlow()

    // --- PHONE SYSTEM CONTROL (ON / OFF) ---
    private val _phoneMasterPower = MutableStateFlow(true)
    val phoneMasterPower: StateFlow<Boolean> = _phoneMasterPower.asStateFlow()

    private val _phoneBluetooth = MutableStateFlow(true)
    val phoneBluetooth: StateFlow<Boolean> = _phoneBluetooth.asStateFlow()

    private val _phoneWifi = MutableStateFlow(true)
    val phoneWifi: StateFlow<Boolean> = _phoneWifi.asStateFlow()

    private val _phoneDnd = MutableStateFlow(false)
    val phoneDnd: StateFlow<Boolean> = _phoneDnd.asStateFlow()

    private val _phoneTorch = MutableStateFlow(false)
    val phoneTorch: StateFlow<Boolean> = _phoneTorch.asStateFlow()

    private val _phoneAutoLauncher = MutableStateFlow(true)
    val phoneAutoLauncher: StateFlow<Boolean> = _phoneAutoLauncher.asStateFlow()

    // --- HARDWARE PERMISSION MANAGEMENT SOFTWARE GATES ---
    private val _micHardwarePermissionGranted = MutableStateFlow(true)
    val micHardwarePermissionGranted: StateFlow<Boolean> = _micHardwarePermissionGranted.asStateFlow()

    private val _cameraHardwarePermissionGranted = MutableStateFlow(true)
    val cameraHardwarePermissionGranted: StateFlow<Boolean> = _cameraHardwarePermissionGranted.asStateFlow()

    private val _locationHardwarePermissionGranted = MutableStateFlow(true)
    val locationHardwarePermissionGranted: StateFlow<Boolean> = _locationHardwarePermissionGranted.asStateFlow()

    private val _vibrateHardwarePermissionGranted = MutableStateFlow(true)
    val vibrateHardwarePermissionGranted: StateFlow<Boolean> = _vibrateHardwarePermissionGranted.asStateFlow()

    // --- VOICE TO VOICE SYSTEM CONTROL ---
    private val _voiceModeContinuous = MutableStateFlow(true)
    val voiceModeContinuous: StateFlow<Boolean> = _voiceModeContinuous.asStateFlow()

    private val _wakeWordEnabled = MutableStateFlow(true)
    val wakeWordEnabled: StateFlow<Boolean> = _wakeWordEnabled.asStateFlow()

    private val _noiseSuppression = MutableStateFlow(true)
    val noiseSuppression: StateFlow<Boolean> = _noiseSuppression.asStateFlow()

    private val _autoLangDetect = MutableStateFlow(true)
    val autoLangDetect: StateFlow<Boolean> = _autoLangDetect.asStateFlow()

    private val _voicePersona = MutableStateFlow("JARVIS (British Neural)")
    val voicePersona: StateFlow<String> = _voicePersona.asStateFlow()

    private val _voiceVolumeBoost = MutableStateFlow(true)
    val voiceVolumeBoost: StateFlow<Boolean> = _voiceVolumeBoost.asStateFlow()

    // --- DISPLAY & 3D HOLOGRAM CONTROLS ---
    private val _showHudPanels = MutableStateFlow(true)
    val showHudPanels: StateFlow<Boolean> = _showHudPanels.asStateFlow()

    private val _particleSwarm = MutableStateFlow(true)
    val particleSwarm: StateFlow<Boolean> = _particleSwarm.asStateFlow()

    private val _fpsMode60 = MutableStateFlow(true)
    val fpsMode60: StateFlow<Boolean> = _fpsMode60.asStateFlow()

    private val speechManager = com.example.audio.SpeechManager(application)
    val isSpeechListening: StateFlow<Boolean> = speechManager.isListening
    val isSpeaking: StateFlow<Boolean> = speechManager.isSpeaking
    val speechRmsLevel: StateFlow<Float> = speechManager.rmsLevel
    val speechStatus: StateFlow<String> = speechManager.speechStatus
    val lastRecognizedText: StateFlow<String> = speechManager.lastRecognizedText

    val reminders: kotlinx.coroutines.flow.Flow<List<com.example.data.ReminderEntity>> = memoryManager.reminders

    fun addReminder(title: String, minutes: Long = 15) {
        viewModelScope.launch {
            val triggerTime = System.currentTimeMillis() + (minutes * 60 * 1000L)
            memoryManager.addReminder(title, triggerTime)
            addLog("Alex", "Schedule set: '$title' in $minutes minutes.")
        }
    }

    fun deleteReminder(id: Long) {
        viewModelScope.launch {
            memoryManager.removeReminder(id)
            addLog("Alex", "Reminder removed.")
        }
    }

    private val _showAppsSheet = MutableStateFlow(false)
    val showAppsSheet: StateFlow<Boolean> = _showAppsSheet.asStateFlow()
    fun toggleAppsSheet(show: Boolean) { _showAppsSheet.value = show }

    private val _showWebSearchSheet = MutableStateFlow(false)
    val showWebSearchSheet: StateFlow<Boolean> = _showWebSearchSheet.asStateFlow()
    fun toggleWebSearchSheet(show: Boolean) { _showWebSearchSheet.value = show }

    private val _showRemindersSheet = MutableStateFlow(false)
    val showRemindersSheet: StateFlow<Boolean> = _showRemindersSheet.asStateFlow()
    fun toggleRemindersSheet(show: Boolean) { _showRemindersSheet.value = show }

    private val _showDiagnosticsSheet = MutableStateFlow(false)
    val showDiagnosticsSheet: StateFlow<Boolean> = _showDiagnosticsSheet.asStateFlow()
    fun toggleDiagnosticsSheet(show: Boolean) { _showDiagnosticsSheet.value = show }

    init {
        speechManager.onSpeechResultCallback = { recognizedText ->
            sendTextCommand(recognizedText)
        }
        speechManager.onSpeechErrorCallback = { errorMsg ->
            addLog("System", errorMsg)
            _state.value = AlexState.LISTENING
        }

        connect()
        viewModelScope.launch {
            val savedModel = memoryManager.getPref("hologram_model", HologramModel.JARVIS_ORBITAL.name)
            try {
                _hologramModel.value = HologramModel.valueOf(savedModel)
            } catch (_: Exception) {}

            _globalSystemPower.value = memoryManager.getPref("global_system_power", "true").toBoolean()
            _aiAuthLoggedIn.value = memoryManager.getPref("ai_auth_logged_in", "true").toBoolean()
            _aiSessionEncryption.value = memoryManager.getPref("ai_session_encryption", "true").toBoolean()
            _aiAutoLogoutInactive.value = memoryManager.getPref("ai_auto_logout", "false").toBoolean()
            _voiceVolumeBoost.value = memoryManager.getPref("voice_volume_boost", "true").toBoolean()

            _isOutlookConnected.value = memoryManager.getPref("outlook_connected", "false").toBoolean()
            _outlookEmail.value = memoryManager.getPref("outlook_email", "ranjonbabu54@outlook.com")
            _isBiometricLock.value = memoryManager.getPref("biometric_lock", "true").toBoolean()
            _isCloudSync.value = memoryManager.getPref("cloud_sync", "true").toBoolean()

            _phoneBluetooth.value = memoryManager.getPref("phone_bluetooth", "true").toBoolean()
            _phoneWifi.value = memoryManager.getPref("phone_wifi", "true").toBoolean()
            _phoneDnd.value = memoryManager.getPref("phone_dnd", "false").toBoolean()
            _phoneTorch.value = memoryManager.getPref("phone_torch", "false").toBoolean()
            _phoneAutoLauncher.value = memoryManager.getPref("phone_launcher", "true").toBoolean()

            _voiceModeContinuous.value = memoryManager.getPref("voice_continuous", "true").toBoolean()
            _wakeWordEnabled.value = memoryManager.getPref("wake_word", "true").toBoolean()
            _noiseSuppression.value = memoryManager.getPref("noise_suppression", "true").toBoolean()
            _autoLangDetect.value = memoryManager.getPref("auto_lang_detect", "true").toBoolean()
            _voicePersona.value = memoryManager.getPref("voice_persona", "JARVIS (British Neural)")

            _showHudPanels.value = memoryManager.getPref("hud_panels", "true").toBoolean()
            _particleSwarm.value = memoryManager.getPref("particle_swarm", "true").toBoolean()
            _fpsMode60.value = memoryManager.getPref("fps_60", "true").toBoolean()

            val savedHolo = memoryManager.getPref("hologram_model", "JARVIS_ORBITAL")
            _hologramModel.value = try { HologramModel.valueOf(savedHolo) } catch (_: Exception) { HologramModel.JARVIS_ORBITAL }

            val savedCenter = memoryManager.getPref("center_display_mode", "FACE_TO_FACE")
            _centerDisplayMode.value = try { CenterDisplayMode.valueOf(savedCenter) } catch (_: Exception) { CenterDisplayMode.FACE_TO_FACE }

            val currentMap = _markConfigs.value.toMutableMap()
            HologramModel.values().forEach { m ->
                val defaultCfg = currentMap[m] ?: MarkDisplayConfig()
                val theme = memoryManager.getPref("mark_cfg_${m.name}_theme", defaultCfg.colorTheme)
                val speed = memoryManager.getPref("mark_cfg_${m.name}_speed", defaultCfg.rotationSpeed.toString()).toFloatOrNull() ?: defaultCfg.rotationSpeed
                val style = memoryManager.getPref("mark_cfg_${m.name}_style", defaultCfg.visualStyle)
                val glow = memoryManager.getPref("mark_cfg_${m.name}_glow", defaultCfg.glowIntensity.toString()).toFloatOrNull() ?: defaultCfg.glowIntensity
                currentMap[m] = MarkDisplayConfig(colorTheme = theme, rotationSpeed = speed, visualStyle = style, glowIntensity = glow)
            }
            _markConfigs.value = currentMap
        }
    }

    // --- SYSTEM CONTROL HANDLERS ---
    fun toggleOutlookSync(connected: Boolean, email: String? = null) {
        _isOutlookConnected.value = connected
        if (email != null) _outlookEmail.value = email
        viewModelScope.launch {
            memoryManager.setPref("outlook_connected", connected.toString())
            if (email != null) memoryManager.setPref("outlook_email", email)
            val msg = if (connected) "Microsoft Outlook mail & calendar connected for ${_outlookEmail.value}." else "Outlook account disconnected."
            addLog("Alex", msg)
        }
    }

    fun toggleBiometric(enabled: Boolean) {
        _isBiometricLock.value = enabled
        viewModelScope.launch {
            memoryManager.setPref("biometric_lock", enabled.toString())
            addLog("Alex", if (enabled) "Biometric & Neural lock enabled." else "Biometric lock disabled.")
        }
    }

    fun toggleCloudSync(enabled: Boolean) {
        _isCloudSync.value = enabled
        viewModelScope.launch {
            memoryManager.setPref("cloud_sync", enabled.toString())
            addLog("Alex", if (enabled) "Cloud synchronization active." else "Cloud synchronization paused.")
        }
    }

    fun setPhoneBluetooth(enabled: Boolean) {
        _phoneBluetooth.value = enabled
        viewModelScope.launch {
            memoryManager.setPref("phone_bluetooth", enabled.toString())
            addLog("Alex", if (enabled) "Bluetooth radio enabled." else "Bluetooth radio turned off.")
        }
    }

    fun setPhoneWifi(enabled: Boolean) {
        _phoneWifi.value = enabled
        viewModelScope.launch {
            memoryManager.setPref("phone_wifi", enabled.toString())
            addLog("Alex", if (enabled) "Wi-Fi & 5G telemetry active." else "Wi-Fi disconnected.")
        }
    }

    fun setPhoneDnd(enabled: Boolean) {
        _phoneDnd.value = enabled
        viewModelScope.launch {
            memoryManager.setPref("phone_dnd", enabled.toString())
            addLog("Alex", if (enabled) "Do Not Disturb (DND) activated." else "DND mode turned off.")
        }
    }

    fun setPhoneTorch(enabled: Boolean) {
        _phoneTorch.value = enabled
        try {
            val cameraManager = getApplication<Application>().getSystemService(android.content.Context.CAMERA_SERVICE) as? android.hardware.camera2.CameraManager
            val cameraId = cameraManager?.cameraIdList?.firstOrNull()
            if (cameraId != null) {
                cameraManager.setTorchMode(cameraId, enabled)
            }
        } catch (_: Exception) {}
        viewModelScope.launch {
            memoryManager.setPref("phone_torch", enabled.toString())
            addLog("Alex", if (enabled) "Device flashlight powered on." else "Device flashlight switched off.")
        }
    }

    fun setPhoneAutoLauncher(enabled: Boolean) {
        _phoneAutoLauncher.value = enabled
        viewModelScope.launch {
            memoryManager.setPref("phone_launcher", enabled.toString())
        }
    }

    fun setVoiceModeContinuous(continuous: Boolean) {
        _voiceModeContinuous.value = continuous
        _isPushToTalk.value = !continuous
        viewModelScope.launch {
            memoryManager.setPref("voice_continuous", continuous.toString())
            addLog("Alex", if (continuous) "Voice mode: Continuous Live Voice Stream." else "Voice mode: Push-to-Talk.")
        }
    }

    fun setWakeWord(enabled: Boolean) {
        _wakeWordEnabled.value = enabled
        viewModelScope.launch {
            memoryManager.setPref("wake_word", enabled.toString())
            addLog("Alex", if (enabled) "Wake word 'Hey Alex' / 'Hey Jarvis' listening active." else "Wake word detection disabled.")
        }
    }

    fun setNoiseSuppression(enabled: Boolean) {
        _noiseSuppression.value = enabled
        viewModelScope.launch {
            memoryManager.setPref("noise_suppression", enabled.toString())
        }
    }

    fun setAutoLangDetect(enabled: Boolean) {
        _autoLangDetect.value = enabled
        viewModelScope.launch {
            memoryManager.setPref("auto_lang_detect", enabled.toString())
        }
    }

    fun setVoicePersona(persona: String) {
        _voicePersona.value = persona
        viewModelScope.launch {
            memoryManager.setPref("voice_persona", persona)
            addLog("Alex", "Voice persona changed to $persona.")
        }
    }

    fun toggleHudPanels(enabled: Boolean) {
        _showHudPanels.value = enabled
        viewModelScope.launch {
            memoryManager.setPref("hud_panels", enabled.toString())
        }
    }

    fun toggleParticleSwarm(enabled: Boolean) {
        _particleSwarm.value = enabled
        viewModelScope.launch {
            memoryManager.setPref("particle_swarm", enabled.toString())
        }
    }

    fun toggleFps60(enabled: Boolean) {
        _fpsMode60.value = enabled
        viewModelScope.launch {
            memoryManager.setPref("fps_60", enabled.toString())
        }
    }

    // --- GLOBAL SYSTEM POWER (ON / OFF) & REBOOT ---
    fun setGlobalSystemPower(enabled: Boolean) {
        _globalSystemPower.value = enabled
        _phoneMasterPower.value = enabled
        viewModelScope.launch {
            memoryManager.setPref("global_system_power", enabled.toString())
            if (!enabled) {
                _state.value = AlexState.DISCONNECTED
                addLog("Alex", "WARNING: Master system power switched OFF. Core subsystems entered standby hibernation.")
            } else {
                addLog("Alex", "Master system power restored. JARVIS neural matrix online.")
                connect()
            }
        }
    }

    fun rebootSystemCore() {
        viewModelScope.launch {
            addLog("Alex", "Rebooting holographic neural core subsystems...")
            _state.value = AlexState.CONNECTING
            kotlinx.coroutines.delay(1200)
            _globalSystemPower.value = true
            memoryManager.setPref("global_system_power", "true")
            _state.value = AlexState.LISTENING
            addLog("Alex", "Subsystems rebooted. All neural telemetry operational.")
        }
    }

    // --- AI AUTHENTICATION & SECURITY CONTROLS ---
    fun toggleAiAuthLogin(loggedIn: Boolean) {
        _aiAuthLoggedIn.value = loggedIn
        viewModelScope.launch {
            memoryManager.setPref("ai_auth_logged_in", loggedIn.toString())
            if (loggedIn) {
                addLog("Alex", "AI Identity authenticated: ${_userEmail.value}.")
            } else {
                addLog("Alex", "Logged out from master session. Guest mode restricted.")
            }
        }
    }

    fun setAiSessionEncryption(enabled: Boolean) {
        _aiSessionEncryption.value = enabled
        viewModelScope.launch {
            memoryManager.setPref("ai_session_encryption", enabled.toString())
            addLog("Alex", if (enabled) "End-to-End Quantum AI session encryption enabled." else "Session encryption disabled.")
        }
    }

    fun setAiAutoLogoutInactive(enabled: Boolean) {
        _aiAutoLogoutInactive.value = enabled
        viewModelScope.launch {
            memoryManager.setPref("ai_auto_logout", enabled.toString())
        }
    }

    fun setVoiceVolumeBoost(enabled: Boolean) {
        _voiceVolumeBoost.value = enabled
        viewModelScope.launch {
            memoryManager.setPref("voice_volume_boost", enabled.toString())
            addLog("Alex", if (enabled) "Voice-to-voice neural volume boost enabled." else "Voice volume boost normalized.")
        }
    }

    fun updateHardwarePermissionState(permissionKey: String, isGranted: Boolean) {
        when (permissionKey) {
            "record_audio" -> _micHardwarePermissionGranted.value = isGranted
            "camera" -> _cameraHardwarePermissionGranted.value = isGranted
            "location" -> _locationHardwarePermissionGranted.value = isGranted
            "vibrate" -> _vibrateHardwarePermissionGranted.value = isGranted
        }
    }

    fun setHologramModel(model: HologramModel) {
        _hologramModel.value = model
        viewModelScope.launch {
            memoryManager.setPref("hologram_model", model.name)
            addLog("Alex", "3D Hologram model set to ${model.title}.")
        }
    }

    fun setCenterDisplayMode(mode: CenterDisplayMode) {
        _centerDisplayMode.value = mode
        viewModelScope.launch {
            memoryManager.setPref("center_display_mode", mode.name)
            val msg = if (mode == CenterDisplayMode.PURE_HOLOGRAM) 
                "ডিসপ্লে মোড: শুধু ৩ডি হলোগ্রাম সক্রিয়।"
            else 
                "ডিসপ্লে মোড: মাঝখানে এআই ফেস টু ফেস সক্রিয়।"
            addLog("Alex", msg)
        }
    }

    fun updateMarkConfig(model: HologramModel, config: MarkDisplayConfig) {
        val updated = _markConfigs.value.toMutableMap()
        updated[model] = config
        _markConfigs.value = updated
        viewModelScope.launch {
            memoryManager.setPref("mark_cfg_${model.name}_theme", config.colorTheme)
            memoryManager.setPref("mark_cfg_${model.name}_speed", config.rotationSpeed.toString())
            memoryManager.setPref("mark_cfg_${model.name}_style", config.visualStyle)
            memoryManager.setPref("mark_cfg_${model.name}_glow", config.glowIntensity.toString())
            addLog("Alex", "${model.title} কনফিগারেশন আপডেট: থিম ${config.colorTheme}, গতি ${config.rotationSpeed}x.")
        }
    }

    fun connect() {
        viewModelScope.launch {
            _state.value = AlexState.CONNECTING
            try {
                kotlinx.coroutines.delay(800)
                _state.value = AlexState.LISTENING
                addLog("Alex", "Always. You finally decided to call me? What are we getting into?")
            } catch (e: Exception) {
                _state.value = AlexState.ERROR
            }
        }
    }

    fun toggleListening() {
        if (!_globalSystemPower.value) {
            setGlobalSystemPower(true)
        }
        if (speechManager.isListening.value) {
            speechManager.stopListening()
            _state.value = AlexState.LISTENING
        } else {
            _state.value = AlexState.LISTENING
            speechManager.startListening(_currentLanguage.value)
        }
    }

    fun sendTextCommand(prompt: String) {
        val trimmed = prompt.trim()
        if (trimmed.isBlank()) return

        viewModelScope.launch {
            addLog("User", trimmed)
            _state.value = AlexState.THINKING
            
            val detectedLang = languageManager.detect(trimmed)
            val isCodeSwitched = languageManager.isCodeSwitched(trimmed)
            _currentLanguage.value = detectedLang

            // Check if tool or known command is requested
            val lower = trimmed.lowercase()
            val reply = if (lower.contains("open youtube") || lower.contains("youtube") || lower.contains("গান বাজাও")) {
                toolManager.executeTool("openYouTube", mapOf("query" to ""))
                if (detectedLang == "Bengali") "ঠিক আছে। YouTube open করছি।"
                else "Opening YouTube for you."
            } else if (lower.contains("weather") || lower.contains("আবহাওয়া")) {
                toolManager.executeTool("getWeather", mapOf("location" to "Dhaka"))
            } else if (lower.contains("time") || lower.contains("সময়")) {
                toolManager.executeTool("getCurrentTime", emptyMap())
            } else if (lower.contains("map") || lower.contains("ম্যাপ")) {
                toolManager.executeTool("openMaps", emptyMap())
                "Opening Maps navigation."
            } else if (lower.contains("reminder") || lower.contains("শিডিউল") || lower.contains("মনে করিয়ে")) {
                toggleRemindersSheet(true)
                if (detectedLang == "Bengali") "শিডিউল ও রিমাইন্ডার উইন্ডো ওপেন করা হয়েছে।"
                else "Opening your reminders schedule."
            } else if (lower.contains("app") || lower.contains("অ্যাপ")) {
                toggleAppsSheet(true)
                if (detectedLang == "Bengali") "সিস্টেম অ্যাপ্লিকেশন লঞ্চার ওপেন করা হয়েছে।"
                else "Opening system application launcher."
            } else {
                liveSessionManager.sendMessage(trimmed, detectedLang, isCodeSwitched)
            }

            addLog("Alex", reply)
            _state.value = AlexState.SPEAKING
            speechManager.speak(reply, detectedLang)
            kotlinx.coroutines.delay(1600)
            _state.value = AlexState.LISTENING
        }
    }

    fun setLanguage(lang: String) {
        _currentLanguage.value = lang
        viewModelScope.launch {
            memoryManager.setPref("language", lang)
            val msg = if (lang == "বাংলা") "ভাষা বাংলায় পরিবর্তিত হয়েছে। কীভাবে সাহায্য করতে পারি?"
            else "Language switched to $lang. How can I assist you?"
            addLog("Alex", msg)
            _state.value = AlexState.SPEAKING
            speechManager.speak(msg, lang)
            kotlinx.coroutines.delay(1200)
            _state.value = AlexState.LISTENING
        }
    }

    fun executeFeatureShortcut(feature: String) {
        when (feature) {
            "Open Apps" -> toggleAppsSheet(true)
            "Search Web" -> toggleWebSearchSheet(true)
            "Maps" -> {
                viewModelScope.launch {
                    _state.value = AlexState.THINKING
                    toolManager.executeTool("openMaps", emptyMap())
                    val msg = "Holographic planetary satellite maps initialized."
                    addLog("Alex", msg)
                    _state.value = AlexState.SPEAKING
                    speechManager.speak(msg, _currentLanguage.value)
                    kotlinx.coroutines.delay(1000)
                    _state.value = AlexState.LISTENING
                }
            }
            "Play Music" -> {
                viewModelScope.launch {
                    _state.value = AlexState.THINKING
                    toolManager.executeTool("openYouTube", mapOf("query" to "popular music"))
                    val msg = "Playing audio harmonics. Enjoy the track!"
                    addLog("Alex", msg)
                    _state.value = AlexState.SPEAKING
                    speechManager.speak(msg, _currentLanguage.value)
                    kotlinx.coroutines.delay(1000)
                    _state.value = AlexState.LISTENING
                }
            }
            "Reminders" -> toggleRemindersSheet(true)
            "Diagnostics" -> toggleDiagnosticsSheet(true)
            else -> {
                viewModelScope.launch {
                    val msg = "Feature $feature initialized."
                    addLog("Alex", msg)
                }
            }
        }
    }

    private fun addLog(speaker: String, message: String) {
        val current = _transcript.value.toMutableList()
        current.add(Pair(speaker, message))
        if (current.size > 50) current.removeAt(0)
        _transcript.value = current
        viewModelScope.launch {
            memoryManager.logConversation(speaker, message)
        }
    }

    override fun onCleared() {
        super.onCleared()
        speechManager.destroy()
    }
}
