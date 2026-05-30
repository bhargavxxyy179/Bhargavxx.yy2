package com.example.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.api.GeminiApiHelper
import com.example.data.database.AppDatabase
import com.example.data.database.DraftHistoryItem
import com.example.data.database.DraftHistoryRepository
import com.example.data.model.Hero
import com.example.data.model.HeroRoster
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class MLBBViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: DraftHistoryRepository

    init {
        val database = AppDatabase.getDatabase(application)
        repository = DraftHistoryRepository(database.draftHistoryDao())
    }

    // --- Tab Selection ---
    private val _currentTab = MutableStateFlow(0) // 0 = Coach AI, 1 = Draft Lab, 2 = Encyclopedia
    val currentTab: StateFlow<Int> = _currentTab.asStateFlow()

    fun setTab(index: Int) {
        _currentTab.value = index
    }

    // --- Coach AI States ---
    private val _chatHistory = MutableStateFlow<List<Pair<Boolean, String>>>(
        listOf(
            false to "Greetings, Challenger! ⚔️\n\nI am your MLBB Tactical Coach AI. Ask me about dynamic item builds, meta counters, tactical rotatios, skill guides, or custom laning strategies!"
        )
    )
    val chatHistory: StateFlow<List<Pair<Boolean, String>>> = _chatHistory.asStateFlow()

    private val _isCoachLoading = MutableStateFlow(false)
    val isCoachLoading: StateFlow<Boolean> = _isCoachLoading.asStateFlow()

    fun sendCoachMessage(messageText: String) {
        if (messageText.isBlank()) return
        val currentHistory = _chatHistory.value.toMutableList()
        currentHistory.add(true to messageText)
        _chatHistory.value = currentHistory

        _isCoachLoading.value = true

        viewModelScope.launch {
            val systemInstruction = """
                You are a highly analytical, top-tier professional challenger coach for the mobile game Mobile Legends: Bang Bang (MLBB). 
                Provide high-rank tactical advice, counters, build suggestions, combos, and lane advice. 
                Keep your recommendations highly structured, concise, objective, and visual (using symbols/bullets).
                Focus strictly on real MLBB strategies, lanes (Exp, Gold, Roam, Mid, Jungle), emblems, and battle spells.
            """.trimIndent()

            val result = GeminiApiHelper.generateContent(messageText, systemInstruction)
            val updatedHistory = _chatHistory.value.toMutableList()
            updatedHistory.add(false to result)
            _chatHistory.value = updatedHistory
            _isCoachLoading.value = false
        }
    }

    fun clearCoachChat() {
        _chatHistory.value = listOf(
            false to "Greetings, Challenger! ⚔️\n\nI am your MLBB Tactical Coach AI. Ask me about dynamic item builds, meta counters, tactical rotatios, skill guides, or custom laning strategies!"
        )
    }

    // --- Draft Lab States ---
    private val _selectedAllies = MutableStateFlow<List<Hero>>(emptyList())
    val selectedAllies: StateFlow<List<Hero>> = _selectedAllies.asStateFlow()

    private val _selectedEnemies = MutableStateFlow<List<Hero>>(emptyList())
    val selectedEnemies: StateFlow<List<Hero>> = _selectedEnemies.asStateFlow()

    private val _draftAnalysis = MutableStateFlow<String?>(null)
    val draftAnalysis: StateFlow<String?> = _draftAnalysis.asStateFlow()

    private val _isDraftLoading = MutableStateFlow(false)
    val isDraftLoading: StateFlow<Boolean> = _isDraftLoading.asStateFlow()

    val savedDrafts: StateFlow<List<DraftHistoryItem>> = repository.allHistory.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    fun toggleAllySelection(hero: Hero) {
        val currentList = _selectedAllies.value.toMutableList()
        if (currentList.contains(hero)) {
            currentList.remove(hero)
        } else {
            if (currentList.size < 5) {
                currentList.add(hero)
                // Ensure double pick prevention: a hero cannot be in both teams
                _selectedEnemies.value = _selectedEnemies.value.filter { it.name != hero.name }
            }
        }
        _selectedAllies.value = currentList
    }

    fun toggleEnemySelection(hero: Hero) {
        val currentList = _selectedEnemies.value.toMutableList()
        if (currentList.contains(hero)) {
            currentList.remove(hero)
        } else {
            if (currentList.size < 5) {
                currentList.add(hero)
                // Ensure double pick prevention
                _selectedAllies.value = _selectedAllies.value.filter { it.name != hero.name }
            }
        }
        _selectedEnemies.value = currentList
    }

    fun resetDraft() {
        _selectedAllies.value = emptyList()
        _selectedEnemies.value = emptyList()
        _draftAnalysis.value = null
    }

    fun analyzeDraft() {
        val allies = _selectedAllies.value
        val enemies = _selectedEnemies.value
        if (allies.isEmpty() && enemies.isEmpty()) return

        _isDraftLoading.value = true
        _draftAnalysis.value = null

        val alliesString = allies.joinToString(", ") { "${it.name} (${it.role})" }
        val enemiesString = enemies.joinToString(", ") { "${it.name} (${it.role})" }

        val prompt = """
            Draft Matchup Analysis Challenge!
            ALLIES COMPOSITION: $alliesString
            ENEMIES COMPOSITION: $enemiesString

            Act as an elite MLBB Esports Analyst. Analyze this draft match-up under these headers:
            
            🛡️ 1. DRAFT SYNERGY STATUS: Tell us our strengths, lane match-up scores (e.g. allied gold lane vs enemy gold lane), and overall rating out of 10.
            
            ⚔️ 2. COUNTER DYNAMICS: Identify which enemy threats are countered by our picks, and who we must watch out for.
            
            🌟 3. SUGGESTED MATCH COMPOSITION BAN/PICKS: Tell us 3 best hero picks to round out the draft or perfect the lane counters, and 2 ideal targets to ban.
            
            🔥 4. BATTLE SPELLS, EMBLEMS & ITEMIZATION TIPS: Quick best loadout triggers for the selected heroes.
            
            Keep your advice clean, highly structured, engaging, and professional. Use markdown formatting.
        """.trimIndent()

        viewModelScope.launch {
            val result = GeminiApiHelper.generateContent(prompt, "You are a professional MLBB team draft analyst.")
            _draftAnalysis.value = result
            _isDraftLoading.value = false
        }
    }

    fun saveDraftResult() {
        val result = _draftAnalysis.value ?: return
        val alliesStr = _selectedAllies.value.joinToString(", ") { it.name }
        val enemiesStr = _selectedEnemies.value.joinToString(", ") { it.name }

        viewModelScope.launch {
            repository.insert(
                DraftHistoryItem(
                    allies = if (alliesStr.isEmpty()) "None Selected" else alliesStr,
                    enemies = if (enemiesStr.isEmpty()) "None Selected" else enemiesStr,
                    analysisResult = result
                )
            )
        }
    }

    fun deleteDraft(item: DraftHistoryItem) {
        viewModelScope.launch {
            repository.delete(item)
        }
    }

    // --- Hero Encyclopedia States ---
    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _selectedRoleFilter = MutableStateFlow("All")
    val selectedRoleFilter: StateFlow<String> = _selectedRoleFilter.asStateFlow()

    private val _viewingHeroDetail = MutableStateFlow<Hero?>(null)
    val viewingHeroDetail: StateFlow<Hero?> = _viewingHeroDetail.asStateFlow()

    private val _heroAITips = MutableStateFlow<String?>(null)
    val heroAITips: StateFlow<String?> = _heroAITips.asStateFlow()

    private val _isHeroAILoading = MutableStateFlow(false)
    val isHeroAILoading: StateFlow<Boolean> = _isHeroAILoading.asStateFlow()

    fun setSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun setRoleFilter(role: String) {
        _selectedRoleFilter.value = role
    }

    fun viewHeroDetail(hero: Hero?) {
        _viewingHeroDetail.value = hero
        _heroAITips.value = null // Reset tips
    }

    fun generateProAITips(hero: Hero) {
        _isHeroAILoading.value = true
        _heroAITips.value = null

        val prompt = """
            Act as the #1 Global rank player for ${hero.name}.
            Write a detailed, extremely precise pro micro/macro guide for ${hero.name} containing:
            
            💥 1. PRO COMBO SEQUENCE - The absolute best skill sequences (e.g., Skill 2 -> Basic Attack -> Skill 1 -> Ultimate) with precise frame explanations or cancel parameters.
            
            🛤️ 2. ROTATION & DECISION CHRONOLOGY - What to focus on exactly in the:
               - Early Game (Minutes 0 - 5)
               - Mid Game (Minutes 5 - 12)
               - Late Game (Lord fights)
            
            📦 3. ULTIMATE BUILDS & VARIATIONS - Best items list and specific emblem sub-talents to run.
            
            Keep the content punchy, expert-tier, formatted beautifully in clean markdown layout list points.
        """.trimIndent()

        viewModelScope.launch {
            val result = GeminiApiHelper.generateContent(prompt, "You are a top-10 Global player in MLBB.")
            _heroAITips.value = result
            _isHeroAILoading.value = false
        }
    }

    val filteredHeroes: List<Hero>
        get() {
            val query = _searchQuery.value.trim().lowercase()
            val role = _selectedRoleFilter.value
            return HeroRoster.HEROES.filter { hero ->
                val matchesQuery = hero.name.lowercase().contains(query) || hero.role.lowercase().contains(query)
                val matchesRole = role == "All" || hero.role == role || hero.role.contains(role)
                matchesQuery && matchesRole
            }
        }
}
