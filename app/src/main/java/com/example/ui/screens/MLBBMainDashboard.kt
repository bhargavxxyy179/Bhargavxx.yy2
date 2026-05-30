package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.layout.ContentScale
import androidx.compose.foundation.Image
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.database.DraftHistoryItem
import com.example.data.model.Hero
import com.example.data.model.HeroRoster
import com.example.ui.theme.*
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MLBBMainDashboard(
    viewModel: com.example.ui.viewmodel.MLBBViewModel,
    modifier: Modifier = Modifier
) {
    val currentTab by viewModel.currentTab.collectAsStateWithLifecycle()
    val viewingHeroDetail by viewModel.viewingHeroDetail.collectAsStateWithLifecycle()

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        brush = Brush.verticalGradient(
                            colors = listOf(
                                Color(0xFF030712),
                                MaterialTheme.colorScheme.background
                            )
                        )
                    )
                    .padding(top = 12.dp, start = 16.dp, end = 16.dp, bottom = 8.dp)
            ) {
                // Main Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Image(
                            painter = painterResource(id = com.example.R.drawable.app_logo_icon),
                            contentDescription = "App Logo",
                            modifier = Modifier
                                .size(34.dp)
                                .clip(RoundedCornerShape(6.dp))
                                .border(1.5.dp, GoldPrimary, RoundedCornerShape(6.dp))
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = "MLBB COMPANION AI",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary,
                            fontFamily = FontFamily.SansSerif,
                            letterSpacing = 1.5.sp
                        )
                    }

                    Card(
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.4f)),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text(
                            text = "MYTHIC STAGE",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Black,
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                            letterSpacing = 1.sp
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // custom styled Scrollable Tabs
                TabRow(
                    selectedTabIndex = currentTab,
                    containerColor = Color.Transparent,
                    contentColor = MaterialTheme.colorScheme.primary,
                    indicator = { tabPositions ->
                        Box(
                            modifier = Modifier
                                .tabIndicatorOffset(tabPositions[currentTab])
                                .height(2.dp)
                                .background(
                                    brush = Brush.horizontalGradient(
                                        colors = listOf(
                                            MaterialTheme.colorScheme.primary,
                                            MaterialTheme.colorScheme.secondary
                                        )
                                    )
                                )
                        )
                    },
                    divider = {}
                ) {
                    Tab(
                        selected = currentTab == 0,
                        onClick = { viewModel.setTab(0) },
                        modifier = Modifier.testTag("tab_coach_ai"),
                        text = {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Default.Send,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp),
                                    tint = if (currentTab == 0) MaterialTheme.colorScheme.primary else DimText
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    "COACH AI",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (currentTab == 0) MaterialTheme.colorScheme.primary else DimText
                                )
                            }
                        }
                    )
                    Tab(
                        selected = currentTab == 1,
                        onClick = { viewModel.setTab(1) },
                        modifier = Modifier.testTag("tab_draft_lab"),
                        text = {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Default.Settings,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp),
                                    tint = if (currentTab == 1) MaterialTheme.colorScheme.secondary else DimText
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    "DRAFT LAB",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (currentTab == 1) MaterialTheme.colorScheme.secondary else DimText
                                )
                            }
                        }
                    )
                    Tab(
                        selected = currentTab == 2,
                        onClick = { viewModel.setTab(2) },
                        modifier = Modifier.testTag("tab_heroes"),
                        text = {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Default.Search,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp),
                                    tint = if (currentTab == 2) MaterialTheme.colorScheme.primary else DimText
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    "HEROES",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (currentTab == 2) MaterialTheme.colorScheme.primary else DimText
                                )
                            }
                        }
                    )
                }
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            when (currentTab) {
                0 -> CoachAIScreen(viewModel)
                1 -> DraftLabScreen(viewModel)
                2 -> HeroArchiveScreen(viewModel)
            }

            // Expanded/floating Hero Detail View
            if (viewingHeroDetail != null) {
                HeroDetailScreen(
                    hero = viewingHeroDetail!!,
                    onClose = { viewModel.viewHeroDetail(null) },
                    viewModel = viewModel
                )
            }
        }
    }
}

// ==================== TAB 1: COACH AI CHAT ====================

@Composable
fun CoachAIScreen(viewModel: com.example.ui.viewmodel.MLBBViewModel) {
    val chatHistory by viewModel.chatHistory.collectAsStateWithLifecycle()
    val isCoachLoading by viewModel.isCoachLoading.collectAsStateWithLifecycle()
    val coroutineScope = rememberCoroutineScope()
    val listState = rememberLazyListState()

    var inputText by remember { mutableStateOf("") }
    val focusManager = LocalFocusManager.current
    val keyboardController = LocalSoftwareKeyboardController.current

    // Auto scroll to bottom when new chats are added
    LaunchedEffect(chatHistory.size, isCoachLoading) {
        if (chatHistory.isNotEmpty()) {
            listState.animateScrollToItem(chatHistory.size - 1)
        }
    }

    val quickStarters = listOf(
        "🛡️ Core meta recommendations",
        "⚔️ How do I counter Fanny?",
        "🌟 Support meta in rank push",
        "📦 Best build setup for Martis",
        "🔥 Explain gold lane rotations"
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(8.dp)
    ) {
        // Chat Transcript
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
        ) {
            LazyColumn(
                state = listState,
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(bottom = 12.dp)
            ) {
                items(chatHistory) { chat ->
                    val isUser = chat.first
                    val msg = chat.second

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp),
                        horizontalArrangement = if (isUser) Arrangement.End else Arrangement.Start
                    ) {
                        Card(
                            modifier = Modifier
                                .fillMaxWidth(0.85f)
                                .testTag(if (isUser) "user_chat_bubble" else "coach_chat_bubble"),
                            colors = CardDefaults.cardColors(
                                containerColor = if (isUser) DarkSurface else Color(0xFF1E2548)
                            ),
                            border = BorderStroke(
                                1.dp,
                                if (isUser) CyanSecondary.copy(alpha = 0.5f) else GoldPrimary.copy(alpha = 0.5f)
                            ),
                            shape = RoundedCornerShape(
                                topStart = 12.dp,
                                topEnd = 12.dp,
                                bottomStart = if (isUser) 12.dp else 0.dp,
                                bottomEnd = if (isUser) 0.dp else 12.dp
                            )
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Text(
                                    text = if (isUser) "ALLIED CHALLENGER" else "TACTICAL AI COACH",
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Black,
                                    color = if (isUser) CyanSecondary else GoldPrimary,
                                    letterSpacing = 0.8.sp
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                MarkdownText(text = msg)
                            }
                        }
                    }
                }

                if (isCoachLoading) {
                    item {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp),
                            horizontalArrangement = Arrangement.Start
                        ) {
                            Card(
                                colors = CardDefaults.cardColors(containerColor = Color(0xFF1E2548)),
                                border = BorderStroke(1.dp, GoldPrimary.copy(alpha = 0.3f)),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Row(
                                    modifier = Modifier.padding(16.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    CircularProgressIndicator(
                                        modifier = Modifier.size(16.dp),
                                        strokeWidth = 2.dp,
                                        color = GoldPrimary
                                    )
                                    Spacer(modifier = Modifier.width(10.dp))
                                    Text(
                                        "Analyzing meta tactics...",
                                        fontSize = 12.sp,
                                        color = DimText,
                                        fontStyle = androidx.compose.ui.text.font.FontStyle.Italic
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Quick search clean floating overlay if the chat gets too long or button to clear
            if (chatHistory.size > 1) {
                IconButton(
                    onClick = { viewModel.clearCoachChat() },
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(8.dp)
                        .size(36.dp)
                        .background(Color.Black.copy(alpha = 0.6f), RoundedCornerShape(18.dp))
                ) {
                    Icon(
                        imageVector = Icons.Default.Refresh,
                        contentDescription = "Clear Chat",
                        tint = CrimsonTertiary,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
        }

        // Quick Starters Row
        LazyRow(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 6.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(quickStarters) { text ->
                InputChip(
                    selected = false,
                    onClick = {
                        viewModel.sendCoachMessage(text.substring(2)) // remove emoji and send
                    },
                    label = { Text(text, fontSize = 11.sp, color = LightText, fontWeight = FontWeight.Bold) },
                    colors = InputChipDefaults.inputChipColors(
                        containerColor = DarkSurface,
                        labelColor = LightText
                    ),
                    border = BorderStroke(1.dp, Color(0xFF2D3748))
                )
            }
        }

        // Text input bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(DarkSurface, RoundedCornerShape(12.dp))
                .border(BorderStroke(1.dp, Color(0xFF2D3748)), RoundedCornerShape(12.dp))
                .padding(horizontal = 12.dp, vertical = 2.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            TextField(
                value = inputText,
                onValueChange = { inputText = it },
                placeholder = { Text("Ask Coach AI about tactics, bans, counters...", color = DimText, fontSize = 13.sp) },
                modifier = Modifier
                    .weight(1f)
                    .testTag("coach_input_field"),
                colors = TextFieldDefaults.colors(
                    focusedContainerColor = Color.Transparent,
                    unfocusedContainerColor = Color.Transparent,
                    disabledContainerColor = Color.Transparent,
                    focusedIndicatorColor = Color.Transparent,
                    unfocusedIndicatorColor = Color.Transparent,
                    focusedTextColor = LightText,
                    unfocusedTextColor = LightText
                ),
                maxLines = 3,
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
                keyboardActions = KeyboardActions(
                    onSend = {
                        if (inputText.isNotBlank() && !isCoachLoading) {
                            viewModel.sendCoachMessage(inputText)
                            inputText = ""
                            keyboardController?.hide()
                            focusManager.clearFocus()
                        }
                    }
                )
            )

            IconButton(
                onClick = {
                    if (inputText.isNotBlank() && !isCoachLoading) {
                        viewModel.sendCoachMessage(inputText)
                        inputText = ""
                        keyboardController?.hide()
                        focusManager.clearFocus()
                    }
                },
                modifier = Modifier.testTag("coach_send_button"),
                enabled = inputText.isNotBlank() && !isCoachLoading
            ) {
                Icon(
                    imageVector = Icons.Default.Send,
                    contentDescription = "Send",
                    tint = if (inputText.isNotBlank()) CyanSecondary else DimText
                )
            }
        }
    }
}

// ==================== TAB 2: DRAFT STRATEGY LAB ====================

@Composable
fun DraftLabScreen(viewModel: com.example.ui.viewmodel.MLBBViewModel) {
    val selectedAllies by viewModel.selectedAllies.collectAsStateWithLifecycle()
    val selectedEnemies by viewModel.selectedEnemies.collectAsStateWithLifecycle()
    val draftAnalysis by viewModel.draftAnalysis.collectAsStateWithLifecycle()
    val isDraftLoading by viewModel.isDraftLoading.collectAsStateWithLifecycle()
    val savedDrafts by viewModel.savedDrafts.collectAsStateWithLifecycle()

    var showPickerModal by remember { mutableStateOf(false) }
    var pickForAllyTeam by remember { mutableStateOf(true) } // true = picker adds to allies, false = enemies

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(8.dp),
        contentPadding = PaddingValues(bottom = 24.dp)
    ) {
        // Team Board Header
        item {
            Text(
                text = "DRAFT & SYNERGY SIMULATOR",
                fontSize = 11.sp,
                fontWeight = FontWeight.Black,
                color = CyanSecondary,
                letterSpacing = 1.2.sp,
                modifier = Modifier.padding(vertical = 4.dp)
            )
            Text(
                "Build Allied and Enemy compositions to forecast counter strategies, ban options, and items dynamic setup.",
                fontSize = 12.sp,
                color = DimText,
                modifier = Modifier.padding(bottom = 12.dp)
            )
        }

        // Selected allies and enemies display
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                // Allies Card Column
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        "🔷 ALLIED POWER",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = CyanSecondary,
                        modifier = Modifier.padding(bottom = 4.dp)
                    )
                    Card(
                        colors = CardDefaults.cardColors(containerColor = DarkSurface),
                        border = BorderStroke(1.dp, CyanSecondary.copy(alpha = 0.3f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(8.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            repeat(5) { index ->
                                val hero = selectedAllies.getOrNull(index)
                                if (hero != null) {
                                    SelectedHeroRow(hero = hero) {
                                        viewModel.toggleAllySelection(hero)
                                    }
                                } else {
                                    EmptyHeroSlot(label = "Pick Ally ${index + 1}") {
                                        pickForAllyTeam = true
                                        showPickerModal = true
                                    }
                                }
                            }
                        }
                    }
                }

                // Enemies Card Column
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        "🔺 ENEMY TEAM",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = CrimsonTertiary,
                        modifier = Modifier.padding(bottom = 4.dp)
                    )
                    Card(
                        colors = CardDefaults.cardColors(containerColor = DarkSurface),
                        border = BorderStroke(1.dp, CrimsonTertiary.copy(alpha = 0.3f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(8.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            repeat(5) { index ->
                                val hero = selectedEnemies.getOrNull(index)
                                if (hero != null) {
                                    SelectedHeroRow(hero = hero) {
                                        viewModel.toggleEnemySelection(hero)
                                    }
                                } else {
                                    EmptyHeroSlot(label = "Pick Enemy ${index + 1}") {
                                        pickForAllyTeam = false
                                        showPickerModal = true
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // Actions Bar
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Clear Selections
                OutlinedButton(
                    onClick = { viewModel.resetDraft() },
                    modifier = Modifier.weight(0.4f),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = CrimsonTertiary),
                    border = BorderStroke(1.dp, CrimsonTertiary.copy(alpha = 0.5f)),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text("RESET", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }

                // Analyze button
                Button(
                    onClick = { viewModel.analyzeDraft() },
                    modifier = Modifier
                        .weight(0.6f)
                        .testTag("analyze_draft_button"),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = GoldPrimary,
                        contentColor = DarkBackground
                    ),
                    shape = RoundedCornerShape(8.dp),
                    enabled = selectedAllies.isNotEmpty() || selectedEnemies.isNotEmpty()
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(imageVector = Icons.Default.PlayArrow, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("ANALYZE DRAFT", fontSize = 12.sp, fontWeight = FontWeight.Black)
                    }
                }
            }
        }

        // Analysis Loading or Response Screen
        if (isDraftLoading) {
            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 8.dp),
                    colors = CardDefaults.cardColors(containerColor = DarkSurface),
                    border = BorderStroke(1.dp, GoldPrimary.copy(alpha = 0.3f))
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        CircularProgressIndicator(color = GoldPrimary, modifier = Modifier.size(36.dp))
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            "CRUNCHING CHAMPION METRICS...",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = GoldPrimary
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            "Simulating counters, laning phase matchups, and drafting optimal lane paths.",
                            fontSize = 12.sp,
                            color = DimText,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
        } else if (draftAnalysis != null) {
            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 8.dp)
                        .testTag("analysis_result_card"),
                    colors = CardDefaults.cardColors(containerColor = DarkSurface),
                    border = BorderStroke(1.dp, GoldPrimary.copy(alpha = 0.6f)),
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                "TACTICAL MATCH REPORT",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Black,
                                color = GoldPrimary,
                                letterSpacing = 1.sp
                            )

                            Button(
                                onClick = { viewModel.saveDraftResult() },
                                modifier = Modifier.testTag("save_report_button"),
                                colors = ButtonDefaults.buttonColors(containerColor = CyanSecondary, contentColor = DarkBackground),
                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 2.dp),
                                shape = RoundedCornerShape(4.dp)
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(imageVector = Icons.Default.Check, contentDescription = null, modifier = Modifier.size(10.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("SAVE REPORT", fontSize = 10.sp, fontWeight = FontWeight.Black)
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        MarkdownText(text = draftAnalysis!!)
                    }
                }
            }
        }

        // DB Historical Records Block
        item {
            Spacer(modifier = Modifier.height(16.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Default.Favorite,
                    contentDescription = null,
                    tint = GoldPrimary,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "SAVED TACTICAL REPORTS (${savedDrafts.size})",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = LightText,
                    letterSpacing = 0.5.sp
                )
            }
        }

        if (savedDrafts.isEmpty()) {
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = DarkSurface.copy(alpha = 0.5f)),
                    border = BorderStroke(1.dp, Color(0xFF2D3748))
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(24.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            "No saved draft reports in database yet.\nConduct a match-up analysis above and click 'SAVE REPORT' to store them locally.",
                            fontSize = 12.sp,
                            color = DimText,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
        } else {
            items(savedDrafts, key = { it.id }) { item ->
                SavedReportItem(item = item, onDelete = { viewModel.deleteDraft(item) })
            }
        }
    }

    // Modal Sheet Overlay for Select Hero Picker
    if (showPickerModal) {
        AlertDialog(
            onDismissRequest = { showPickerModal = false },
            containerColor = DarkBackground,
            title = {
                Text(
                    text = if (pickForAllyTeam) "CHOOSE ALLIED HERO" else "CHOOSE ENEMY HERO",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Black,
                    color = if (pickForAllyTeam) CyanSecondary else CrimsonTertiary
                )
            },
            text = {
                var searchPattern by remember { mutableStateOf("") }
                val heroesFiltered = HeroRoster.HEROES.filter {
                    it.name.lowercase().contains(searchPattern.lowercase().trim())
                }

                Column(modifier = Modifier.fillMaxWidth().height(350.dp)) {
                    OutlinedTextField(
                        value = searchPattern,
                        onValueChange = { searchPattern = it },
                        placeholder = { Text("Search Hero Name...", fontSize = 12.sp, color = DimText) },
                        modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = if (pickForAllyTeam) CyanSecondary else CrimsonTertiary,
                            unfocusedBorderColor = Color(0xFF2D3748)
                        ),
                        singleLine = true
                    )

                    LazyVerticalGrid(
                        columns = GridCells.Fixed(2),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        items(heroesFiltered) { hero ->
                            val isSelected = if (pickForAllyTeam) selectedAllies.contains(hero) else selectedEnemies.contains(hero)
                            Card(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        if (pickForAllyTeam) {
                                            viewModel.toggleAllySelection(hero)
                                        } else {
                                            viewModel.toggleEnemySelection(hero)
                                        }
                                        showPickerModal = false
                                    },
                                colors = CardDefaults.cardColors(
                                    containerColor = if (isSelected) {
                                        if (pickForAllyTeam) CyanSecondary.copy(alpha = 0.2f) else CrimsonTertiary.copy(alpha = 0.2f)
                                    } else DarkSurface
                                ),
                                border = BorderStroke(
                                    1.dp,
                                    if (isSelected) {
                                        if (pickForAllyTeam) CyanSecondary else CrimsonTertiary
                                    } else Color(0xFF2D3748)
                                )
                            ) {
                                Row(
                                    modifier = Modifier.padding(8.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    HeroAvatar(hero = hero, size = 28.dp)
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Column {
                                        Text(
                                            text = hero.name,
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = LightText,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            text = hero.role,
                                            fontSize = 9.sp,
                                            color = DimText,
                                            maxLines = 1
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showPickerModal = false }) {
                    Text("CLOSE", fontWeight = FontWeight.Bold, color = LightText)
                }
            }
        )
    }
}

@Composable
fun SelectedHeroRow(hero: Hero, onRemove: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = DarkElevatedSurface),
        border = BorderStroke(1.dp, Color(0xFF2D3748))
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            HeroAvatar(hero = hero, size = 32.dp)
            Spacer(modifier = Modifier.width(8.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = hero.name,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = LightText,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = hero.role,
                    fontSize = 9.sp,
                    color = DimText,
                    maxLines = 1
                )
            }
            IconButton(
                onClick = onRemove,
                modifier = Modifier.size(24.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Close,
                    contentDescription = "Remove",
                    tint = CrimsonTertiary,
                    modifier = Modifier.size(14.dp)
                )
            }
        }
    }
}

@Composable
fun EmptyHeroSlot(label: String, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(38.dp)
            .background(Color.Black.copy(alpha = 0.3f), RoundedCornerShape(4.dp))
            .border(
                BorderStroke(1.dp, Color(0xFF2D3748)),
                RoundedCornerShape(4.dp)
            )
            .clickable { onClick() },
        contentAlignment = Alignment.Center
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                imageVector = Icons.Default.Add,
                contentDescription = null,
                tint = DimText,
                modifier = Modifier.size(12.dp)
            )
            Spacer(modifier = Modifier.width(4.dp))
            Text(
                text = label,
                fontSize = 10.sp,
                color = DimText,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
fun SavedReportItem(
    item: DraftHistoryItem,
    onDelete: () -> Unit
) {
    var isExpanded by remember { mutableStateOf(false) }
    val formattedTime = remember(item.timestamp) {
        val date = Date(item.timestamp)
        SimpleDateFormat("MMM dd, yyyy - HH:mm", Locale.getDefault()).format(date)
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        colors = CardDefaults.cardColors(containerColor = DarkSurface),
        border = BorderStroke(1.dp, Color(0xFF2D3748))
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Report #${item.id} - $formattedTime",
                        fontSize = 10.sp,
                        color = GoldPrimary,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "🔷 Allies: ${item.allies}",
                        fontSize = 11.sp,
                        color = LightText,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "🔺 Enemies: ${item.enemies}",
                        fontSize = 11.sp,
                        color = LightText,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(
                        onClick = { isExpanded = !isExpanded },
                        modifier = Modifier.size(28.dp)
                    ) {
                        Icon(
                            imageVector = if (isExpanded) Icons.Default.KeyboardArrowUp else Icons.Default.KeyboardArrowDown,
                            contentDescription = null,
                            tint = LightText
                        )
                    }

                    IconButton(
                        onClick = onDelete,
                        modifier = Modifier.size(28.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Delete,
                            contentDescription = "Delete",
                            tint = CrimsonTertiary
                        )
                    }
                }
            }

            AnimatedVisibility(visible = isExpanded) {
                Column(modifier = Modifier.padding(top = 8.dp)) {
                    Divider(color = Color(0xFF2D3748), modifier = Modifier.padding(vertical = 4.dp))
                    MarkdownText(text = item.analysisResult)
                }
            }
        }
    }
}

// ==================== TAB 3: HERO ARCHIVE ====================

@Composable
fun HeroArchiveScreen(viewModel: com.example.ui.viewmodel.MLBBViewModel) {
    val searchQuery by viewModel.searchQuery.collectAsStateWithLifecycle()
    val selectedRoleFilter by viewModel.selectedRoleFilter.collectAsStateWithLifecycle()
    val keyboardController = LocalSoftwareKeyboardController.current

    val roles = listOf("All", "Tank", "Fighter", "Assassin", "Mage", "Marksman", "Support")

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(8.dp)
    ) {
        // Search Box
        OutlinedTextField(
            value = searchQuery,
            onValueChange = { viewModel.setSearchQuery(it) },
            placeholder = { Text("Filter Heroes (e.g. Chou, Marksman)", color = DimText, fontSize = 13.sp) },
            leadingIcon = { Icon(imageVector = Icons.Default.Search, contentDescription = null, tint = LightText) },
            trailingIcon = {
                if (searchQuery.isNotEmpty()) {
                    IconButton(onClick = { viewModel.setSearchQuery("") }) {
                        Icon(imageVector = Icons.Default.Clear, contentDescription = null, tint = CrimsonTertiary)
                    }
                }
            },
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 8.dp)
                .testTag("hero_search_field"),
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = DarkSurface,
                unfocusedContainerColor = DarkSurface,
                focusedBorderColor = GoldPrimary,
                unfocusedBorderColor = Color(0xFF2D3748),
                focusedTextColor = LightText,
                unfocusedTextColor = LightText
            ),
            singleLine = true,
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
            keyboardActions = KeyboardActions(onSearch = { keyboardController?.hide() })
        )

        // Filters scroll row
        LazyRow(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 6.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(roles) { role ->
                val isSelected = selectedRoleFilter == role
                FilterChip(
                    selected = isSelected,
                    onClick = { viewModel.setRoleFilter(role) },
                    label = { Text(role, fontSize = 11.sp, fontWeight = FontWeight.Bold) },
                    colors = FilterChipDefaults.filterChipColors(
                        containerColor = DarkSurface,
                        labelColor = DimText,
                        selectedContainerColor = GoldPrimary,
                        selectedLabelColor = DarkBackground
                    ),
                    border = BorderStroke(1.dp, if (isSelected) GoldPrimary else Color(0xFF2D3748))
                )
            }
        }

        // Grid contents list
        val filtered = viewModel.filteredHeroes
        if (filtered.isEmpty()) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "No champions matching \"$searchQuery\" or filter in current roster.",
                    fontSize = 12.sp,
                    color = DimText,
                    textAlign = TextAlign.Center
                )
            }
        } else {
            LazyVerticalGrid(
                columns = GridCells.Fixed(2),
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                contentPadding = PaddingValues(bottom = 16.dp)
            ) {
                items(filtered, key = { it.name }) { hero ->
                    HeroGridCard(hero = hero) {
                        viewModel.viewHeroDetail(hero)
                    }
                }
            }
        }
    }
}

@Composable
fun HeroGridCard(hero: Hero, onClick: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .testTag("hero_card_${hero.name}"),
        colors = CardDefaults.cardColors(containerColor = DarkSurface),
        border = BorderStroke(1.dp, Color(0xFF2D3748)),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            HeroAvatar(hero = hero, size = 36.dp)
            Spacer(modifier = Modifier.width(10.dp))
            Column(modifier = Modifier.weight(1f)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = hero.name,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = LightText,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f, fill = false)
                    )

                    Spacer(modifier = Modifier.width(4.dp))

                    // Micro role badge
                    Box(
                        modifier = Modifier
                            .background(
                                color = when (hero.role) {
                                    "Tank" -> Color(0xFF3182CE)
                                    "Fighter" -> Color(0xFFDD6B20)
                                    "Assassin" -> Color(0xFFE53E3E)
                                    "Mage" -> Color(0xFF805AD5)
                                    "Marksman" -> Color(0xFFECC94B)
                                    else -> Color(0xFF319795) // Support
                                }.copy(alpha = 0.2f),
                                shape = RoundedCornerShape(3.dp)
                            )
                            .padding(horizontal = 4.dp, vertical = 2.dp)
                    ) {
                        Text(
                            text = hero.role.take(3).uppercase(),
                            fontSize = 8.sp,
                            fontWeight = FontWeight.Black,
                            color = when (hero.role) {
                                "Tank" -> Color(0xFF63B3ED)
                                "Fighter" -> Color(0xFFF6AD55)
                                "Assassin" -> Color(0xFFFC8181)
                                "Mage" -> Color(0xFFB794F4)
                                "Marksman" -> Color(0xFFF6E05E)
                                else -> Color(0xFF4FD1C5)
                            }
                        )
                    }
                }

                Spacer(modifier = Modifier.height(2.dp))

                Text(
                    text = "Spell: ${hero.recommendedSpell}",
                    fontSize = 10.sp,
                    color = DimText,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "Emblem: ${hero.recommendedEmblem}",
                    fontSize = 10.sp,
                    color = DimText,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

// ==================== FLOATING OVERLAY: HERO DETAIL SHEET ====================

@Composable
fun HeroDetailScreen(
    hero: Hero,
    onClose: () -> Unit,
    viewModel: com.example.ui.viewmodel.MLBBViewModel
) {
    val heroAITips by viewModel.heroAITips.collectAsStateWithLifecycle()
    val isHeroAILoading by viewModel.isHeroAILoading.collectAsStateWithLifecycle()

    // Overlay background backdrop
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.7f))
            .clickable { onClose() },
        contentAlignment = Alignment.BottomCenter
    ) {
        // Core detailed card box
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight(0.85f)
                .clickable(enabled = false) {} // block bubbling
                .testTag("hero_detail_sheet"),
            colors = CardDefaults.cardColors(containerColor = DarkBackground),
            border = BorderStroke(1.dp, GoldPrimary.copy(alpha = 0.5f)),
            shape = RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                // Header details
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                        HeroAvatar(hero = hero, size = 52.dp)
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text(
                                text = hero.name,
                                fontSize = 20.sp,
                                fontWeight = FontWeight.Black,
                                color = GoldPrimary
                            )
                            Text(
                                text = "${hero.role} Roster Rank Specialist",
                                fontSize = 12.sp,
                                color = CyanSecondary,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    IconButton(
                        onClick = onClose,
                        modifier = Modifier
                            .size(32.dp)
                            .background(DarkSurface, RoundedCornerShape(16.dp))
                    ) {
                        Icon(imageVector = Icons.Default.Close, contentDescription = "Close", tint = LightText)
                    }
                }

                Divider(color = Color(0xFF2D3748), modifier = Modifier.padding(vertical = 12.dp))

                LazyColumn(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    item {
                        Text(
                            text = "TACTICAL DESCRIPTION",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Black,
                            color = GoldPrimary,
                            letterSpacing = 1.sp
                        )
                        Text(
                            text = hero.shortIntro,
                            fontSize = 12.sp,
                            color = LightText
                        )
                    }

                    item {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            // Recommended Spell Info Card
                            Card(
                                modifier = Modifier.weight(1f),
                                colors = CardDefaults.cardColors(containerColor = DarkSurface),
                                border = BorderStroke(1.dp, Color(0xFF283149))
                            ) {
                                Column(modifier = Modifier.padding(10.dp)) {
                                    Text("RECOMMENDED SPELL", fontSize = 8.sp, fontWeight = FontWeight.Bold, color = DimText)
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(hero.recommendedSpell, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = LightText)
                                }
                            }

                            // Recommended Emblem Info Card
                            Card(
                                modifier = Modifier.weight(1f),
                                colors = CardDefaults.cardColors(containerColor = DarkSurface),
                                border = BorderStroke(1.dp, Color(0xFF283149))
                            ) {
                                Column(modifier = Modifier.padding(10.dp)) {
                                    Text("OPTIMAL EMBLEM", fontSize = 8.sp, fontWeight = FontWeight.Bold, color = DimText)
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(hero.recommendedEmblem, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = LightText)
                                }
                            }
                        }
                    }

                    item {
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            colors = CardDefaults.cardColors(containerColor = DarkSurface),
                            border = BorderStroke(1.dp, Color(0xFF283149))
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Text(
                                    "MATCH-UP COUNTER MATRIX",
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Black,
                                    color = GoldPrimary,
                                    letterSpacing = 0.5.sp,
                                    modifier = Modifier.padding(bottom = 6.dp)
                                )
                                Text(
                                    text = "⚔️ Best counters against:\n${hero.counters}",
                                    fontSize = 12.sp,
                                    color = LightText
                                )
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = "🛡️ Heavy Countered by:\n${hero.counteredBy}",
                                    fontSize = 12.sp,
                                    color = CrimsonTertiary
                                )
                            }
                        }
                    }

                    // dynamic interactive custom AI guide trigger
                    item {
                        Divider(color = Color(0xFF2D3748), modifier = Modifier.padding(vertical = 4.dp))

                        if (heroAITips == null && !isHeroAILoading) {
                            Button(
                                onClick = { viewModel.generateProAITips(hero) },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("generate_combos_button"),
                                colors = ButtonDefaults.buttonColors(containerColor = GoldPrimary, contentColor = DarkBackground),
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(imageVector = Icons.Default.Star, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("GENERATE PRO AI COMBO TIPS IN CO-OP", fontSize = 12.sp, fontWeight = FontWeight.Black)
                                }
                            }
                        }
                    }

                    if (isHeroAILoading) {
                        item {
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                colors = CardDefaults.cardColors(containerColor = DarkSurface),
                                border = BorderStroke(1.dp, GoldPrimary.copy(alpha = 0.3f))
                            ) {
                                Row(
                                    modifier = Modifier.padding(16.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.Center
                                ) {
                                    CircularProgressIndicator(modifier = Modifier.size(18.dp), color = GoldPrimary)
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Text("Simulating global pro setups...", fontSize = 12.sp, color = DimText)
                                }
                            }
                        }
                    } else if (heroAITips != null) {
                        item {
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                colors = CardDefaults.cardColors(containerColor = Color(0xFF0F1626)),
                                border = BorderStroke(1.dp, GoldPrimary)
                            ) {
                                Column(modifier = Modifier.padding(12.dp)) {
                                    Text(
                                        "GLOBAL #1 META TRANSCRIPT",
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Black,
                                        color = GoldPrimary,
                                        letterSpacing = 1.sp
                                    )
                                    Spacer(modifier = Modifier.height(8.dp))
                                    MarkdownText(text = heroAITips!!)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

// ==================== CUSTOM STATIC MARKDOWN TEXT RENDERER ====================

@Composable
fun MarkdownText(text: String, modifier: Modifier = Modifier) {
    val lines = text.split("\n")
    Column(modifier = modifier.fillMaxWidth()) {
        lines.forEach { line ->
            val trimmed = line.trim()
            when {
                trimmed.startsWith("###") -> {
                    Text(
                        text = trimmed.removePrefix("###").trim(),
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = CyanSecondary,
                        modifier = Modifier.padding(top = 8.dp, bottom = 4.dp)
                    )
                }
                trimmed.startsWith("##") -> {
                    Text(
                        text = trimmed.removePrefix("##").trim(),
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Black,
                        color = GoldPrimary,
                        modifier = Modifier.padding(top = 10.dp, bottom = 6.dp)
                    )
                }
                trimmed.startsWith("#") -> {
                    Text(
                        text = trimmed.removePrefix("#").trim(),
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Black,
                        color = GoldPrimary,
                        modifier = Modifier.padding(top = 12.dp, bottom = 8.dp)
                    )
                }
                trimmed.startsWith("-") || trimmed.startsWith("*") -> {
                    val bulletText = if (trimmed.startsWith("-")) trimmed.removePrefix("-").trim() else trimmed.removePrefix("*").trim()
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 2.dp)
                    ) {
                        Text(
                            text = "•",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = GoldPrimary,
                            modifier = Modifier.padding(end = 6.dp)
                        )
                        Text(
                            text = bulletText,
                            fontSize = 12.sp,
                            color = LightText,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
                trimmed.isEmpty() -> {
                    Spacer(modifier = Modifier.height(6.dp))
                }
                else -> {
                    Text(
                        text = line,
                        fontSize = 12.sp,
                        color = LightText,
                        lineHeight = 18.sp,
                        modifier = Modifier.padding(vertical = 2.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun HeroAvatar(
    hero: Hero,
    modifier: Modifier = Modifier,
    size: androidx.compose.ui.unit.Dp = 40.dp
) {
    if (hero.name.equals("Gusion", ignoreCase = true)) {
        Box(
            modifier = modifier
                .size(size)
                .clip(RoundedCornerShape(8.dp))
                .border(1.5.dp, GoldPrimary, RoundedCornerShape(8.dp))
        ) {
            Image(
                painter = painterResource(id = com.example.R.drawable.logo_gusion),
                contentDescription = "Gusion Logo",
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop
            )
        }
    } else {
        val roleColor = when (hero.role) {
            "Tank" -> Color(0xFF3182CE)
            "Fighter" -> Color(0xFFDD6B20)
            "Assassin" -> Color(0xFFE53E3E)
            "Mage" -> Color(0xFF805AD5)
            "Marksman" -> Color(0xFFECC94B)
            else -> Color(0xFF319795) // Support
        }
        val roleLighterColor = when (hero.role) {
            "Tank" -> Color(0xFF63B3ED)
            "Fighter" -> Color(0xFFF6AD55)
            "Assassin" -> Color(0xFFFC8181)
            "Mage" -> Color(0xFFB794F4)
            "Marksman" -> Color(0xFFF6E05E)
            else -> Color(0xFF4FD1C5)
        }

        val initials = if (hero.name.length >= 2) hero.name.take(2).uppercase() else hero.name.take(1).uppercase()

        Box(
            modifier = modifier
                .size(size)
                .clip(RoundedCornerShape(8.dp))
                .background(
                    brush = Brush.verticalGradient(
                        colors = listOf(roleColor.copy(alpha = 0.5f), Color(0xFF0F172A))
                    )
                )
                .border(
                    width = 1.dp,
                    brush = Brush.horizontalGradient(
                        colors = listOf(roleLighterColor, roleColor)
                    ),
                    shape = RoundedCornerShape(8.dp)
                ),
            contentAlignment = Alignment.Center
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.radialGradient(
                            colors = listOf(Color.White.copy(alpha = 0.15f), Color.Transparent),
                            radius = 40f
                        )
                    )
            )

            Text(
                text = initials,
                fontSize = (size.value * 0.38f).sp,
                fontWeight = FontWeight.Black,
                color = roleLighterColor,
                fontFamily = FontFamily.Monospace,
                letterSpacing = 0.5.sp
            )
        }
    }
}
