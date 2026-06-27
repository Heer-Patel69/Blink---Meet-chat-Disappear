package com.example.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.*
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.util.UUID

sealed class Screen {
    object Onboarding : Screen()
    object Landing : Screen()
    object Discovery : Screen()
    object Friends : Screen()
    object ManageConnections : Screen()
    object DiscoverNodes : Screen()
    object EphemeralProfile : Screen()
    object VoiceChat : Screen()
    object DesignCollectiveChat : Screen()
    object PrivateChatLuna : Screen()
    object ScanCode : Screen()
}

class BlinkViewModel(private val repository: BlinkRepository) : ViewModel() {

    // Current Navigation Screen
    private val _currentScreen = MutableStateFlow<Screen>(Screen.Onboarding)
    val currentScreen: StateFlow<Screen> = _currentScreen.asStateFlow()

    // Navigation Back Stack
    private val backStack = mutableListOf<Screen>()

    // Search and Filters
    val connectionsSearchQuery = MutableStateFlow("")
    val discoverySearchQuery = MutableStateFlow("")
    val selectedNodeCategory = MutableStateFlow("All Nodes")

    // Active voice frequency state
    private val _isVoiceFreqJoined = MutableStateFlow(false)
    val isVoiceFreqJoined: StateFlow<Boolean> = _isVoiceFreqJoined.asStateFlow()

    private val _isMuted = MutableStateFlow(true)
    val isMuted: StateFlow<Boolean> = _isMuted.asStateFlow()

    // Self-regenerating 4-digit Blink Code countdown
    private val _blinkCodeTimer = MutableStateFlow("14:59")
    val blinkCodeTimer: StateFlow<String> = _blinkCodeTimer.asStateFlow()

    private val _currentBlinkCode = MutableStateFlow("4829")
    val currentBlinkCode: StateFlow<String> = _currentBlinkCode.asStateFlow()

    // Active countdown jobs for self-destruct messages
    private val activeDestructJobs = mutableMapOf<Int, Job>()

    // Room Database Flows
    val userProfile: StateFlow<UserProfile> = repository.userProfile
        .filterNotNull()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = UserProfile()
        )

    val allConnections: StateFlow<List<FriendConnection>> = repository.allConnections
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    val allNodes: StateFlow<List<BlinkNode>> = repository.allNodes
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    val designCollectiveMessages: StateFlow<List<ChatMessage>> = repository.getMessagesForChat("group_design")
        .onEach { list ->
            // For any self-destructing messages, start active timers
            list.forEach { msg ->
                if (msg.selfDestructSeconds != null && msg.timeLeftSeconds != null && msg.timeLeftSeconds > 0) {
                    startMessageDestructTimer(msg)
                }
            }
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    val lunaMessages: StateFlow<List<ChatMessage>> = repository.getMessagesForChat("private_luna")
        .onEach { list ->
            // For any self-destructing messages, start active timers
            list.forEach { msg ->
                if (msg.selfDestructSeconds != null && msg.timeLeftSeconds != null && msg.timeLeftSeconds > 0) {
                    startMessageDestructTimer(msg)
                }
            }
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    init {
        viewModelScope.launch {
            repository.prepopulateDatabaseIfEmpty()
            val current = repository.userProfile.firstOrNull()
            if (current == null || current.name == "Alex Chen") {
                val adjectives = listOf(
                    "Stealth", "Silent", "Quantum", "Shadow", "Glitch", "Cipher", 
                    "Ghost", "Static", "Zenith", "Nebula", "Vortex", "Vector", 
                    "Astral", "Echo", "Cosmic", "Phantom", "Krypton", "Obsidian"
                )
                val nouns = listOf(
                    "Panther", "Raven", "Dolphin", "Echo", "Whisper", "Wave", 
                    "Shadow", "Falcon", "Cobra", "Phaser", "Nomad", "Rider", 
                    "Tracker", "Pioneer", "Seer", "Spectre", "Ranger", "Saber"
                )
                val avatarUrls = listOf(
                    "https://images.unsplash.com/photo-1618005182384-a83a8bd57fbe?w=150",
                    "https://images.unsplash.com/photo-1579783900882-c0d3dad7b119?w=150",
                    "https://images.unsplash.com/photo-1614850523459-c2f4c699c52e?w=150",
                    "https://images.unsplash.com/photo-1618005198143-d3667c34b163?w=150",
                    "https://images.unsplash.com/photo-1541701494587-cb58502866ab?w=150",
                    "https://images.unsplash.com/photo-1550684848-fac1c5b4e853?w=150"
                )
                val randAdj = adjectives.random()
                val randNoun = nouns.random()
                val randomName = "$randAdj $randNoun"
                val randomUsername = "@${randAdj.lowercase()}_${randNoun.lowercase()}_${(100..999).random()}"
                val randomAvatar = avatarUrls.random()
                val randomBlinkCode = (1000..9999).random().toString()
                
                val p = current ?: UserProfile()
                repository.saveUserProfile(
                    p.copy(
                        name = randomName,
                        username = randomUsername,
                        avatarUrl = randomAvatar,
                        blinkCode = randomBlinkCode
                    )
                )
            }
            startBlinkCodeRegenerationTimer()
        }
    }

    fun generateRandomIdentity() {
        viewModelScope.launch {
            val adjectives = listOf(
                "Stealth", "Silent", "Quantum", "Shadow", "Glitch", "Cipher", 
                "Ghost", "Static", "Zenith", "Nebula", "Vortex", "Vector", 
                "Astral", "Echo", "Cosmic", "Phantom", "Krypton", "Obsidian"
            )
            val nouns = listOf(
                "Panther", "Raven", "Dolphin", "Echo", "Whisper", "Wave", 
                "Shadow", "Falcon", "Cobra", "Phaser", "Nomad", "Rider", 
                "Tracker", "Pioneer", "Seer", "Spectre", "Ranger", "Saber"
            )
            val avatarUrls = listOf(
                "https://images.unsplash.com/photo-1618005182384-a83a8bd57fbe?w=150",
                "https://images.unsplash.com/photo-1579783900882-c0d3dad7b119?w=150",
                "https://images.unsplash.com/photo-1614850523459-c2f4c699c52e?w=150",
                "https://images.unsplash.com/photo-1618005198143-d3667c34b163?w=150",
                "https://images.unsplash.com/photo-1541701494587-cb58502866ab?w=150",
                "https://images.unsplash.com/photo-1550684848-fac1c5b4e853?w=150"
            )

            val randAdj = adjectives.random()
            val randNoun = nouns.random()
            val randomName = "$randAdj $randNoun"
            val randomUsername = "@${randAdj.lowercase()}_${randNoun.lowercase()}_${(100..999).random()}"
            val randomAvatar = avatarUrls.random()
            val randomBlinkCode = (1000..9999).random().toString()

            val currentProfile = userProfile.value
            repository.saveUserProfile(
                currentProfile.copy(
                    name = randomName,
                    username = randomUsername,
                    avatarUrl = randomAvatar,
                    blinkCode = randomBlinkCode
                )
            )
        }
    }

    // Navigation Methods
    fun navigateTo(screen: Screen) {
        if (_currentScreen.value != screen) {
            backStack.add(_currentScreen.value)
            _currentScreen.value = screen
        }
    }

    fun navigateBack() {
        if (backStack.isNotEmpty()) {
            _currentScreen.value = backStack.removeAt(backStack.size - 1)
        } else {
            _currentScreen.value = Screen.Onboarding
        }
    }

    // Accept / Decline Requests
    fun acceptRequest(connectionId: Int) {
        viewModelScope.launch {
            repository.acceptFriendRequest(connectionId)
        }
    }

    fun declineRequest(connectionId: Int) {
        viewModelScope.launch {
            repository.declineFriendRequest(connectionId)
        }
    }

    // Quick Add
    fun addQuickAddFriend(connection: FriendConnection) {
        viewModelScope.launch {
            repository.addQuickAddFriend(connection)
        }
    }

    // Node interactions
    fun toggleNodeJoined(nodeId: Int, isJoined: Boolean) {
        viewModelScope.launch {
            repository.toggleNodeJoined(nodeId, isJoined)
            if (isJoined) {
                unlockBadge("Node Pioneer")
            }
        }
    }

    // Profile Settings
    fun toggleInvisibleMode(isInvisible: Boolean) {
        viewModelScope.launch {
            repository.toggleInvisibleMode(isInvisible)
            if (isInvisible) {
                unlockBadge("Stealth Operator")
            }
        }
    }

    fun saveAutoVanish(hours: Int, selfDestruct: Boolean, screenshotLockdown: Boolean) {
        viewModelScope.launch {
            repository.saveAutoVanishSettings(hours, selfDestruct, screenshotLockdown)
            unlockBadge("Vanish Master")
        }
    }

    fun updateAvatar(newUrl: String) {
        viewModelScope.launch {
            val currentProfile = userProfile.value
            repository.saveUserProfile(currentProfile.copy(avatarUrl = newUrl))
            unlockBadge("Stylist")
        }
    }

    fun unlockBadge(badgeName: String) {
        viewModelScope.launch {
            val currentProfile = userProfile.value
            val badgesList = currentProfile.unlockedBadges.split(",").map { it.trim() }.toMutableList()
            if (!badgesList.contains(badgeName)) {
                badgesList.add(badgeName)
                val updatedBadges = badgesList.filter { it.isNotBlank() }.joinToString(",")
                repository.saveUserProfile(currentProfile.copy(unlockedBadges = updatedBadges))
            }
        }
    }

    fun scanBlinkCode(code: String, onResult: (Boolean, String) -> Unit) {
        if (code.length != 4 || !code.all { it.isDigit() }) {
            onResult(false, "Invalid Blink Code. Must be exactly 4 digits.")
            return
        }
        viewModelScope.launch {
            val connections = repository.allConnections.firstOrNull() ?: emptyList()
            val names = listOf("Luna Stark", "Kaelen Voss", "Zephyr Vance", "Aero Flynn", "Nova Croft", "Iris Thorne")
            val usernames = listOf("@luna_s", "@kaelen_v", "@zephyr_v", "@aero_f", "@nova_c", "@iris_t")
            
            val index = (code.toIntOrNull() ?: 0) % names.size
            val matchedName = names[index]
            val matchedUsername = usernames[index]
            
            val existing = connections.find { it.username == matchedUsername }
            if (existing != null) {
                if (existing.isPending || existing.isQuickAdd) {
                    repository.addQuickAddFriend(existing)
                    unlockBadge("Blink Explorer")
                    onResult(true, "Successfully connected with $matchedName ($matchedUsername)!")
                } else {
                    onResult(true, "You are already connected with $matchedName ($matchedUsername)!")
                }
            } else {
                val newConnection = FriendConnection(
                    name = matchedName,
                    username = matchedUsername,
                    status = "Pulse Active",
                    isPending = false,
                    isQuickAdd = false,
                    relationshipInfo = "Added via Blink Code"
                )
                repository.addFriendDirectly(newConnection)
                unlockBadge("Blink Explorer")
                onResult(true, "Successfully connected with $matchedName ($matchedUsername)!")
            }
        }
    }

    // Voice Chat Controls
    fun toggleVoiceFreqJoin() {
        _isVoiceFreqJoined.value = !_isVoiceFreqJoined.value
        if (_isVoiceFreqJoined.value) {
            unlockBadge("Frequency Wave")
        }
    }

    fun toggleMute() {
        _isMuted.value = !_isMuted.value
    }

    // Send Message
    fun sendMessage(chatId: String, text: String, isWhisperMode: Boolean = false, customSelfDestructSec: Int? = null) {
        if (text.isBlank()) return
        viewModelScope.launch {
            val selfDestructSec = if (customSelfDestructSec != null) {
                customSelfDestructSec
            } else if (isWhisperMode) {
                60
            } else {
                null
            }
            repository.sendChatMessage(
                chatId = chatId,
                senderName = "Me",
                text = text,
                selfDestructSec = selfDestructSec
            )
        }
    }

    // Regeneration logic for Blink Code
    private fun startBlinkCodeRegenerationTimer() {
        viewModelScope.launch {
            var totalSeconds = 900 // 15 minutes
            while (true) {
                val mins = totalSeconds / 60
                val secs = totalSeconds % 60
                _blinkCodeTimer.value = String.format("%02d:%02d", mins, secs)
                delay(1000)
                totalSeconds--
                if (totalSeconds < 0) {
                    totalSeconds = 900
                    // Regenerate random 4-digit code
                    val newCode = (1000..9999).random().toString()
                    _currentBlinkCode.value = newCode
                    val currentProfile = userProfile.value
                    repository.saveUserProfile(currentProfile.copy(blinkCode = newCode))
                }
            }
        }
    }

    // Dynamic timer countdown for self-destructing Whisper messages
    private fun startMessageDestructTimer(message: ChatMessage) {
        if (activeDestructJobs.containsKey(message.id)) return

        val job = viewModelScope.launch {
            var secondsLeft = message.timeLeftSeconds ?: 60
            while (secondsLeft > 0) {
                delay(1000)
                secondsLeft--
                repository.updateMessageTimeLeft(message.id, secondsLeft)
            }
            activeDestructJobs.remove(message.id)
        }
        activeDestructJobs[message.id] = job
    }

    override fun onCleared() {
        super.onCleared()
        activeDestructJobs.values.forEach { it.cancel() }
        activeDestructJobs.clear()
    }
}

class BlinkViewModelFactory(private val repository: BlinkRepository) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(BlinkViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return BlinkViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
