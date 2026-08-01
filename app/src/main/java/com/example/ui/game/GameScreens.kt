package com.example.ui.game

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.animation.*
import kotlinx.coroutines.delay
import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.GameScore
import com.example.data.model.PlayerProfile
import java.text.SimpleDateFormat
import java.util.*

// Vibrant custom color palettes for kids (Vibrant Palette theme)
val SoftIndigo = Color(0xFF6750A4)
val SoftCyan = Color(0xFFD0BCFF)
val SunsetOrange = Color(0xFF6750A4) // Main button and brand primary
val SunshineYellow = Color(0xFFFFF176)
val BubblegumPink = Color(0xFFFFD8E4)
val ForestGreen = Color(0xFF4CAF50)
val SkyBlue = Color(0xFFC2E7FF)
val LavenderPurple = Color(0xFFD8E2FF)

val LightPastelBg = Color(0xFFFEF7FF)
val CardBorderColor = Color(0xFFEADDFF)

@Composable
fun MainGameApp(viewModel: GameViewModel) {
    val currentScreen by viewModel.currentScreen.collectAsState()
    val playerProfile by viewModel.playerProfile.collectAsState()
    val allScores by viewModel.allScores.collectAsState()

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = LightPastelBg
    ) {
        Crossfade(targetState = currentScreen, label = "ScreenTransition") { screen ->
            when (screen) {
                is Screen.ProfileCreation -> ProfileCreationScreen(
                    currentProfile = playerProfile,
                    onCreate = { name, grade -> viewModel.createProfile(name, grade) }
                )
                is Screen.Dashboard -> DashboardScreen(
                    profile = playerProfile,
                    scores = allScores,
                    onNavigateToPlay = { viewModel.navigateTo(Screen.GameSelection) },
                    onEditProfile = { viewModel.navigateTo(Screen.ProfileCreation) },
                    onClearHistory = { viewModel.clearAllHistory() }
                )
                is Screen.GameSelection -> GameSelectionScreen(
                    profile = playerProfile,
                    onBack = { viewModel.navigateTo(Screen.Dashboard) },
                    onSelectPattern = {
                        viewModel.startPatternMatcher()
                        viewModel.navigateTo(Screen.PatternMatcherGame)
                    },
                    onSelectLogic = {
                        viewModel.startLogicQuest()
                        viewModel.navigateTo(Screen.LogicQuestGame)
                    },
                    onSelectPair = {
                        viewModel.startPairPop()
                        viewModel.navigateTo(Screen.PairPopGame)
                    },
                    onSelectAlphabet = {
                        viewModel.navigateTo(Screen.AlphabetQuestGame)
                    },
                    onSelectNumber = {
                        viewModel.navigateTo(Screen.NumberQuestGame)
                    },
                    onSelectPoem = {
                        viewModel.navigateTo(Screen.PoemGame)
                    }
                )
                is Screen.PatternMatcherGame -> PatternMatcherScreen(
                    viewModel = viewModel,
                    onBack = { viewModel.navigateTo(Screen.GameSelection) }
                )
                is Screen.LogicQuestGame -> LogicQuestScreen(
                    viewModel = viewModel,
                    onBack = { viewModel.navigateTo(Screen.GameSelection) }
                )
                is Screen.PairPopGame -> PairPopScreen(
                    viewModel = viewModel,
                    onBack = { viewModel.navigateTo(Screen.GameSelection) }
                )
                is Screen.AlphabetQuestGame -> AlphabetQuestScreen(
                    viewModel = viewModel,
                    onBack = { viewModel.navigateTo(Screen.GameSelection) }
                )
                is Screen.NumberQuestGame -> NumberQuestScreen(
                    viewModel = viewModel,
                    onBack = { viewModel.navigateTo(Screen.GameSelection) }
                )
                is Screen.PoemGame -> PoemScreen(
                    viewModel = viewModel,
                    onBack = { viewModel.navigateTo(Screen.GameSelection) }
                )
            }
        }
    }
}

// ==========================================
// 1. Profile Creation / Editing Screen
// ==========================================
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileCreationScreen(
    currentProfile: PlayerProfile?,
    onCreate: (String, Int) -> Unit
) {
    var name by remember { mutableStateOf(currentProfile?.name ?: "") }
    var selectedGrade by remember { mutableStateOf(currentProfile?.grade ?: 1) }

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = { 
                    Text(
                        if (currentProfile == null) "Welcome to Mind Games!" else "Edit Profile",
                        fontWeight = FontWeight.Bold,
                        color = SoftIndigo
                    )
                },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                    containerColor = Color.Transparent
                )
            )
        },
        containerColor = LightPastelBg
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .drawBehind {
                    // Draw playful soft decorative background bubbles
                    drawCircle(
                        color = SoftIndigo.copy(alpha = 0.05f),
                        radius = 200f,
                        center = Offset(100f, 150f)
                    )
                    drawCircle(
                        color = SunsetOrange.copy(alpha = 0.05f),
                        radius = 280f,
                        center = Offset(size.width - 150f, size.height - 200f)
                    )
                }
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(24.dp)
                    .align(Alignment.Center),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(24.dp)
            ) {
                // Interactive Emoji Avatar Picker placeholder
                Box(
                    modifier = Modifier
                        .size(100.dp)
                        .background(
                            Brush.linearGradient(listOf(SoftIndigo, SoftCyan)),
                            shape = CircleShape
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Text("🧠", fontSize = 52.sp)
                }

                Text(
                    text = "Let's learn and play!",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Medium,
                    color = Color.DarkGray
                )

                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("What is your name?") },
                    placeholder = { Text("E.g., Super Star") },
                    singleLine = true,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("username_input"),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = SoftIndigo,
                        unfocusedBorderColor = CardBorderColor
                    )
                )

                Text(
                    text = "Select your Class / Grade:",
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp,
                    color = SoftIndigo,
                    modifier = Modifier.fillMaxWidth()
                )

                // High quality row selector for Grade Class 1 to 5
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    (1..5).forEach { gradeNum ->
                        val isSelected = selectedGrade == gradeNum
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(56.dp)
                                .shadow(if (isSelected) 4.dp else 1.dp, RoundedCornerShape(16.dp))
                                .background(
                                    if (isSelected) SoftIndigo else Color.White,
                                    RoundedCornerShape(16.dp)
                                )
                                .border(
                                    width = 2.dp,
                                    color = if (isSelected) SoftIndigo else CardBorderColor,
                                    shape = RoundedCornerShape(16.dp)
                                )
                                .clickable { selectedGrade = gradeNum }
                                .testTag("grade_btn_$gradeNum"),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "Class\n$gradeNum",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (isSelected) Color.White else Color.DarkGray,
                                textAlign = TextAlign.Center,
                                lineHeight = 16.sp
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                Button(
                    onClick = { onCreate(name, selectedGrade) },
                    shape = RoundedCornerShape(24.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = SunsetOrange),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp)
                        .testTag("submit_button"),
                    elevation = ButtonDefaults.buttonElevation(defaultElevation = 6.dp)
                ) {
                    Text(
                        if (currentProfile == null) "Let's Go! 🚀" else "Save Changes ✅",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                }
            }
        }
    }
}

// ==========================================
// 2. Dashboard Screen
// ==========================================
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DashboardScreen(
    profile: PlayerProfile?,
    scores: List<GameScore>,
    onNavigateToPlay: () -> Unit,
    onEditProfile: () -> Unit,
    onClearHistory: () -> Unit
) {
    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = { 
                    Text(
                        "My Dashboard",
                        fontWeight = FontWeight.Bold,
                        color = SoftIndigo
                    )
                },
                actions = {
                    IconButton(onClick = onEditProfile, modifier = Modifier.testTag("edit_profile_btn")) {
                        Icon(Icons.Default.Edit, contentDescription = "Edit Profile", tint = SoftIndigo)
                    }
                },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                    containerColor = LightPastelBg
                )
            )
        },
        containerColor = LightPastelBg
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Player Card
            profile?.let { p ->
                item {
                    PlayerProfileCard(p)
                }
                
                // Badges Section
                item {
                    BadgesCard(p.xp)
                }
            }

            // High scores chart
            if (scores.isNotEmpty()) {
                item {
                    AnalyticsScoresCard(scores)
                }
            }

            // History Header
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        "Recent Game Scores",
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp,
                        color = Color.DarkGray
                    )
                    if (scores.isNotEmpty()) {
                        Text(
                            "Clear All",
                            color = SunsetOrange,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier
                                .clickable { onClearHistory() }
                                .padding(8.dp)
                        )
                    }
                }
            }

            // Scores list
            if (scores.isEmpty()) {
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(120.dp)
                            .border(1.dp, CardBorderColor, RoundedCornerShape(16.dp))
                            .background(Color.White, RoundedCornerShape(16.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("🎮 No games played yet!", color = Color.Gray, fontSize = 16.sp)
                            Text("Tap play below to start earning points!", color = Color.Gray, fontSize = 13.sp)
                        }
                    }
                }
            } else {
                items(scores.take(5)) { score ->
                    ScoreItemRow(score)
                }
            }

            // Spacing for Bottom Play FAB
            item {
                Spacer(modifier = Modifier.height(80.dp))
            }
        }

        // Beautiful centered Play Floating Action Button
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            contentAlignment = Alignment.BottomCenter
        ) {
            ExtendedFloatingActionButton(
                onClick = onNavigateToPlay,
                containerColor = SunsetOrange,
                contentColor = Color.White,
                shape = RoundedCornerShape(30.dp),
                elevation = FloatingActionButtonDefaults.elevation(8.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(60.dp)
                    .testTag("play_fab")
            ) {
                Icon(Icons.Default.PlayArrow, contentDescription = "Play Games", modifier = Modifier.size(32.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text("START LEARNING & PLAYING!", fontSize = 16.sp, fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
fun PlayerProfileCard(p: PlayerProfile) {
    // Beautiful gradient card with XP bar
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .shadow(4.dp, RoundedCornerShape(24.dp))
            .background(
                Brush.linearGradient(listOf(SoftIndigo, SoftCyan)),
                RoundedCornerShape(24.dp)
            )
            .padding(20.dp)
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(64.dp)
                        .background(Color.White.copy(alpha = 0.2f), CircleShape)
                        .border(2.dp, Color.White, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = when (p.grade) {
                            1 -> "🦁"
                            2 -> "🐱"
                            3 -> "🦊"
                            4 -> "🐼"
                            else -> "🐨"
                        },
                        fontSize = 32.sp
                    )
                }
                
                Column {
                    Text(
                        p.name,
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                    Text(
                        "Class ${p.grade} Student",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Medium,
                        color = Color.White.copy(alpha = 0.8f)
                    )
                }

                Spacer(modifier = Modifier.weight(1f))

                // Level Badge
                Box(
                    modifier = Modifier
                        .size(54.dp)
                        .background(SunshineYellow, CircleShape)
                        .border(2.dp, SunsetOrange, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("LVL", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = SunsetOrange)
                        Text("${p.level}", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = SunsetOrange)
                    }
                }
            }

            // XP Progress Bar
            val xpTarget = p.level * 150
            val xpProgress = (p.xp % 150).toFloat() / 150f
            
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("Brain Points: ${p.xp} XP", color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                    Text("Next Level at ${p.level * 150} XP", color = Color.White.copy(alpha = 0.8f), fontSize = 12.sp)
                }

                LinearProgressIndicator(
                    progress = { xpProgress },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(12.dp)
                        .clip(RoundedCornerShape(6.dp)),
                    color = SunshineYellow,
                    trackColor = Color.White.copy(alpha = 0.25f)
                )
            }
        }
    }
}

@Composable
fun BadgesCard(xp: Int) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = BorderStroke(1.dp, CardBorderColor)
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text("My Awesome Badges 🏆", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Color.DarkGray)
            
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceAround
            ) {
                BadgeItem(
                    emoji = "🎖️",
                    title = "Spark",
                    unlocked = xp >= 50,
                    tint = SoftIndigo
                )
                BadgeItem(
                    emoji = "🧠",
                    title = "Memory Pro",
                    unlocked = xp >= 150,
                    tint = SunsetOrange
                )
                BadgeItem(
                    emoji = "⚡",
                    title = "Logic Hero",
                    unlocked = xp >= 350,
                    tint = LavenderPurple
                )
                BadgeItem(
                    emoji = "👑",
                    title = "Grandmaster",
                    unlocked = xp >= 600,
                    tint = SunshineYellow
                )
            }
        }
    }
}

@Composable
fun BadgeItem(emoji: String, title: String, unlocked: Boolean, tint: Color) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Box(
            modifier = Modifier
                .size(54.dp)
                .background(
                    if (unlocked) tint.copy(alpha = 0.15f) else Color.LightGray.copy(alpha = 0.2f),
                    CircleShape
                )
                .border(
                    width = 2.dp,
                    color = if (unlocked) tint else Color.LightGray,
                    shape = CircleShape
                ),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = if (unlocked) emoji else "🔒",
                fontSize = 24.sp
            )
        }
        Text(
            title,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            color = if (unlocked) Color.DarkGray else Color.LightGray
        )
    }
}

// Custom bar chart using Compose Canvas for analytics/scores
@Composable
fun AnalyticsScoresCard(scores: List<GameScore>) {
    val recentScores = scores.take(5).reversed()
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = BorderStroke(1.dp, CardBorderColor)
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text("My Progress Chart 📈", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Color.DarkGray)
            
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(150.dp)
                    .padding(vertical = 8.dp)
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val maxScore = (recentScores.maxOfOrNull { it.score } ?: 100).coerceAtLeast(100)
                    val stepX = size.width / (recentScores.size + 1)
                    val chartHeight = size.height * 0.7f
                    
                    // Draw bottom axis line
                    drawLine(
                        color = CardBorderColor,
                        start = Offset(0f, size.height - 30f),
                        end = Offset(size.width, size.height - 30f),
                        strokeWidth = 2.dp.toPx()
                    )
                    
                    recentScores.forEachIndexed { idx, s ->
                        val x = stepX * (idx + 1)
                        val barHeight = (s.score.toFloat() / maxScore.toFloat()) * chartHeight
                        val topY = size.height - 30f - barHeight
                        
                        val color = when (s.gameMode) {
                            "PATTERN" -> SoftIndigo
                            "LOGIC" -> SunsetOrange
                            "ALPHABET" -> ForestGreen
                            "NUMBER" -> SunshineYellow
                            "POEM" -> LavenderPurple
                            else -> SkyBlue
                        }
                        
                        // Draw bar with rounded corners
                        drawRoundRect(
                            color = color,
                            topLeft = Offset(x - 25f, topY),
                            size = Size(50f, barHeight),
                            cornerRadius = CornerRadius(10f, 10f)
                        )
                        
                        // Draw score text on top of the bar
                        // Note: Using a simple draw line/circle for indicators, or standard layout for labels
                    }
                }
                
                // Draw labels Overlay
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .align(Alignment.BottomCenter)
                        .padding(horizontal = 10.dp),
                    horizontalArrangement = Arrangement.SpaceAround
                ) {
                    recentScores.forEach { s ->
                        Text(
                            text = when (s.gameMode) {
                                "PATTERN" -> "Pattern"
                                "LOGIC" -> "Logic"
                                "ALPHABET" -> "Letters"
                                "NUMBER" -> "Numbers"
                                "POEM" -> "Poem"
                                else -> "Pairs"
                            },
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.Gray,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.width(60.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun ScoreItemRow(score: GameScore) {
    val date = SimpleDateFormat("MMM d, h:mm a", Locale.getDefault()).format(Date(score.timestamp))
    
    val (modeTitle, emoji, color) = when (score.gameMode) {
        "PATTERN" -> Triple("Pattern Matcher", "🎨", SoftIndigo)
        "LOGIC" -> Triple("Logic Quest", "⚡", SunsetOrange)
        "ALPHABET" -> Triple("Alphabet Quest", "🔤", ForestGreen)
        "NUMBER" -> Triple("Number Quest", "🔢", SunshineYellow)
        "POEM" -> Triple("Poem Reciter", "📖", LavenderPurple)
        else -> Triple("Pair Pop", "🧸", SkyBlue)
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .shadow(1.dp, RoundedCornerShape(16.dp))
            .background(Color.White, RoundedCornerShape(16.dp))
            .border(1.dp, CardBorderColor, RoundedCornerShape(16.dp))
            .padding(14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Box(
            modifier = Modifier
                .size(44.dp)
                .background(color.copy(alpha = 0.1f), CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Text(emoji, fontSize = 20.sp)
        }

        Column(modifier = Modifier.weight(1f)) {
            Text(modeTitle, fontWeight = FontWeight.Bold, fontSize = 15.sp, color = Color.DarkGray)
            Text(date, fontSize = 11.sp, color = Color.LightGray)
        }

        Column(horizontalAlignment = Alignment.End) {
            Text("+${score.score} XP", fontWeight = FontWeight.ExtraBold, fontSize = 16.sp, color = color)
            Text("Lvl ${score.levelReached}", fontSize = 11.sp, color = Color.Gray)
        }
    }
}

// ==========================================
// 3. Game Selection Screen
// ==========================================
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GameSelectionScreen(
    profile: PlayerProfile?,
    onBack: () -> Unit,
    onSelectPattern: () -> Unit,
    onSelectLogic: () -> Unit,
    onSelectPair: () -> Unit,
    onSelectAlphabet: () -> Unit,
    onSelectNumber: () -> Unit,
    onSelectPoem: () -> Unit
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Choose a Game 🎮", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("back_btn")) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = LightPastelBg)
            )
        },
        containerColor = LightPastelBg
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(bottom = 32.dp, start = 20.dp, end = 20.dp, top = 20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                "Hey ${profile?.name ?: "Champion"}, what do you want to train today?",
                fontSize = 16.sp,
                fontWeight = FontWeight.Medium,
                color = Color.DarkGray,
                textAlign = TextAlign.Center
            )

            GameSelectionCard(
                title = "Pattern Matcher",
                description = "Watch the colored tiles light up and copy the pattern!",
                emoji = "🎨",
                color = SoftIndigo,
                tag = "pattern_card",
                onClick = onSelectPattern
            )

            GameSelectionCard(
                title = "Logic Quest",
                description = "Solve fun questions and patterns under the clock!",
                emoji = "⚡",
                color = SunsetOrange,
                tag = "logic_card",
                onClick = onSelectLogic
            )

            GameSelectionCard(
                title = "Pair Pop",
                description = "Flip and match pairs of colorful toys and animals!",
                emoji = "🧸",
                color = SkyBlue,
                tag = "pair_card",
                onClick = onSelectPair
            )

            GameSelectionCard(
                title = "Alphabet Quest",
                description = "Find and tap alphabet letters from A to Z in order with bouncing bubbles!",
                emoji = "🔤",
                color = ForestGreen,
                tag = "alphabet_card",
                onClick = onSelectAlphabet
            )

            GameSelectionCard(
                title = "Number Quest",
                description = "Count and tap numbers from 1 to 100 in an exciting sequential pop game!",
                emoji = "🔢",
                color = SunshineYellow,
                tag = "number_card",
                onClick = onSelectNumber
            )

            GameSelectionCard(
                title = "Poem Reciter",
                description = "Follow along classic poems with animated, bouncing words and twinkling stars!",
                emoji = "📖",
                color = LavenderPurple,
                tag = "poem_card",
                onClick = onSelectPoem
            )
        }
    }
}

@Composable
fun GameSelectionCard(
    title: String,
    description: String,
    emoji: String,
    color: Color,
    tag: String,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .shadow(4.dp, RoundedCornerShape(24.dp))
            .background(Color.White, RoundedCornerShape(24.dp))
            .border(2.dp, color.copy(alpha = 0.3f), RoundedCornerShape(24.dp))
            .clickable { onClick() }
            .testTag(tag)
            .padding(18.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(64.dp)
                    .background(color.copy(alpha = 0.1f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Text(emoji, fontSize = 32.sp)
            }

            Column(modifier = Modifier.weight(1f)) {
                Text(title, fontWeight = FontWeight.ExtraBold, fontSize = 18.sp, color = color)
                Text(description, fontSize = 13.sp, color = Color.Gray, lineHeight = 16.sp)
            }

            Icon(
                Icons.Default.PlayArrow,
                contentDescription = "Start",
                tint = color,
                modifier = Modifier.size(28.dp)
            )
        }
    }
}

data class PatternTileStyle(
    val bgDormant: Color,
    val bgActive: Color,
    val borderActive: Color,
    val iconEmoji: String,
    val textDarkColor: Color
)

val patternStyles = listOf(
    // Row 1 (from Vibrant Palette Theme)
    PatternTileStyle(Color(0xFFFFD8E4), Color(0xFFF2B8B5), Color(0xFFB3261E), "⭐", Color(0xFF31111D)),
    PatternTileStyle(Color(0xFFC2E7FF), Color(0xFF7FCFFF), Color(0xFF004A77), "❤️", Color(0xFF001D35)),
    PatternTileStyle(Color(0xFFD8E2FF), Color(0xFFB1C5FF), Color(0xFF002D6F), "🔺", Color(0xFF00163E)),
    PatternTileStyle(Color(0xFFE6FFAD), Color(0xFFC1F800), Color(0xFF3A5000), "🟩", Color(0xFF1A2000)),
    // Row 2 (More matching colors)
    PatternTileStyle(Color(0xFFFFE0B2), Color(0xFFFFB74D), Color(0xFFE65100), "🌙", Color(0xFF4E342E)),
    PatternTileStyle(Color(0xFFE1BEE7), Color(0xFFBA68C8), Color(0xFF4A148C), "🌸", Color(0xFF311B92)),
    PatternTileStyle(Color(0xFFC8E6C9), Color(0xFF81C784), Color(0xFF1B5E20), "🍀", Color(0xFF1B5E20)),
    PatternTileStyle(Color(0xFFFFF9C4), Color(0xFFFFF176), Color(0xFFF57F17), "☀️", Color(0xFF4E342E)),
    // Row 3
    PatternTileStyle(Color(0xFFD1C4E9), Color(0xFF9575CD), Color(0xFF311B92), "💎", Color(0xFF1A237E)),
    PatternTileStyle(Color(0xFFFFCCBC), Color(0xFFFF8A65), Color(0xFFD84315), "🎈", Color(0xFFBF360C)),
    PatternTileStyle(Color(0xFFB2DFDB), Color(0xFF4DB6AC), Color(0xFF004D40), "🔔", Color(0xFF004D40)),
    PatternTileStyle(Color(0xFFCFD8DC), Color(0xFF90A4AE), Color(0xFF37474F), "🎁", Color(0xFF263238)),
    // Row 4
    PatternTileStyle(Color(0xFFF0F4C3), Color(0xFFDCE775), Color(0xFF827717), "⚡", Color(0xFF33691E)),
    PatternTileStyle(Color(0xFFF5F5F5), Color(0xFFE0E0E0), Color(0xFF424242), "🔑", Color(0xFF212121)),
    PatternTileStyle(Color(0xFFFFCDD2), Color(0xFFE57373), Color(0xFFB71C1C), "🧩", Color(0xFF5D4037)),
    PatternTileStyle(Color(0xFFB2EBF2), Color(0xFF4DD0E1), Color(0xFF006064), "🌀", Color(0xFF006064))
)

// ==========================================
// 4. Game 1 Screen: Pattern Matcher
// ==========================================
@Composable
fun PatternMatcherScreen(
    viewModel: GameViewModel,
    onBack: () -> Unit
) {
    val state by viewModel.patternState.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(LightPastelBg)
            .safeDrawingPadding()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Top Game Header
        GameHeaderRow(
            title = "Pattern Matcher",
            score = state.score,
            lives = state.lives,
            onBack = onBack
        )

        when (state.gameState) {
            "INTRO" -> {
                GameIntroLayout(
                    emoji = "🎨",
                    title = "Pattern Matcher!",
                    rules = "A sequence of tiles will light up. Memorize them, and tap them in the exact same order!",
                    btnText = "Start Sequence 🚀",
                    onStart = { viewModel.startPatternGamePlaying() }
                )
            }
            "MEMORIZING", "PLAYING", "SUCCESS" -> {
                Text(
                    text = if (state.gameState == "MEMORIZING") "👀 Watch the Pattern!" else "👉 Your Turn to Copy!",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = if (state.gameState == "MEMORIZING") SunsetOrange else SoftIndigo,
                    textAlign = TextAlign.Center
                )

                Text(
                    "Round: ${state.round}",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.Gray
                )

                Spacer(modifier = Modifier.height(16.dp))

                // Play Grid (2x2, 3x3, 4x4)
                val columns = when (state.gridCount) {
                    4 -> 2
                    9 -> 3
                    else -> 4
                }

                LazyVerticalGrid(
                    columns = GridCells.Fixed(columns),
                    modifier = Modifier
                        .fillMaxWidth(0.9f)
                        .aspectRatio(1f)
                        .shadow(4.dp, RoundedCornerShape(24.dp))
                        .background(Color.White, RoundedCornerShape(24.dp))
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(state.gridCount) { index ->
                        val isHighlighted = state.highlightedTileIndex == index
                        val style = patternStyles[index % patternStyles.size]

                        val scale by animateFloatAsState(
                            targetValue = if (isHighlighted) 1.15f else 1.0f,
                            animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
                            label = "TileScale"
                        )

                        Box(
                            modifier = Modifier
                                .aspectRatio(1f)
                                .scale(scale)
                                .shadow(if (isHighlighted) 8.dp else 2.dp, RoundedCornerShape(18.dp))
                                .background(
                                    if (isHighlighted) style.bgActive else style.bgDormant,
                                    RoundedCornerShape(18.dp)
                                )
                                .border(
                                    width = 3.dp,
                                    color = if (isHighlighted) style.borderActive else Color.Transparent,
                                    shape = RoundedCornerShape(18.dp)
                                )
                                .clickable {
                                    if (!state.isShowingSequence) {
                                        viewModel.onPatternTileClicked(index)
                                    }
                                }
                                .testTag("pattern_tile_$index"),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = style.iconEmoji,
                                fontSize = if (state.gridCount <= 4) 44.sp else if (state.gridCount <= 9) 32.sp else 24.sp,
                                color = style.textDarkColor
                            )
                        }
                    }
                }
            }
            "GAMEOVER" -> {
                GameOverLayout(
                    score = state.score,
                    emoji = "🎨",
                    message = "Oops! You ran out of lives.",
                    onRetry = { viewModel.startPatternMatcher() }
                )
            }
        }
    }
}

// ==========================================
// 5. Game 2 Screen: Logic Quest
// ==========================================
@Composable
fun LogicQuestScreen(
    viewModel: GameViewModel,
    onBack: () -> Unit
) {
    val state by viewModel.logicState.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(LightPastelBg)
            .safeDrawingPadding()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        GameHeaderRow(
            title = "Logic Quest",
            score = state.score,
            lives = state.lives,
            onBack = onBack
        )

        when (state.gameState) {
            "INTRO" -> {
                GameIntroLayout(
                    emoji = "⚡",
                    title = "Logic Quest!",
                    rules = "Read the pattern or puzzle and pick the correct answer before the time runs out!",
                    btnText = "Start Game 🚀",
                    onStart = { viewModel.startLogicGamePlaying() }
                )
            }
            "PLAYING", "FEEDBACK_CORRECT", "FEEDBACK_WRONG" -> {
                val currentQuestion = state.questions.getOrNull(state.currentQuestionIndex)
                
                currentQuestion?.let { q ->
                    // Progress Bar
                    LinearProgressIndicator(
                        progress = { state.timeLeftSec / 15f },
                        color = if (state.timeLeftSec > 5f) ForestGreen else SunsetOrange,
                        trackColor = Color.LightGray.copy(alpha = 0.3f),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(8.dp)
                            .clip(RoundedCornerShape(4.dp))
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    // Question Card
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f),
                        shape = RoundedCornerShape(24.dp),
                        colors = CardDefaults.cardColors(containerColor = Color.White),
                        border = BorderStroke(1.dp, CardBorderColor)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(20.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.SpaceBetween
                        ) {
                            // Category Badge
                            Box(
                                modifier = Modifier
                                    .background(SoftIndigo.copy(alpha = 0.1f), RoundedCornerShape(12.dp))
                                    .padding(horizontal = 12.dp, vertical = 6.dp)
                            ) {
                                Text(q.category, color = SoftIndigo, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                            }

                            // Optional Emoji Representation
                            if (q.emojiRepresentation.isNotBlank()) {
                                Text(
                                    q.emojiRepresentation,
                                    fontSize = 28.sp,
                                    lineHeight = 36.sp,
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier.padding(12.dp)
                                )
                            }

                            // Question Text
                            Text(
                                q.text,
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.DarkGray,
                                textAlign = TextAlign.Center
                            )

                            // Multiple Choice Options
                            Column(
                                modifier = Modifier.fillMaxWidth(),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                q.options.forEach { option ->
                                    val isSelected = state.selectedOption == option
                                    val isCurrentCorrect = option == q.correctAnswer
                                    
                                    val btnColor = when {
                                        state.gameState == "FEEDBACK_CORRECT" && isCurrentCorrect -> ForestGreen
                                        state.gameState == "FEEDBACK_WRONG" && isCurrentCorrect -> ForestGreen
                                        state.gameState == "FEEDBACK_WRONG" && isSelected -> SunsetOrange
                                        isSelected -> SoftIndigo
                                        else -> Color.White
                                    }

                                    val textColor = if (isSelected || (state.gameState.startsWith("FEEDBACK") && isCurrentCorrect)) Color.White else Color.DarkGray

                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(52.dp)
                                            .shadow(2.dp, RoundedCornerShape(16.dp))
                                            .background(btnColor, RoundedCornerShape(16.dp))
                                            .border(1.5.dp, if (isSelected) btnColor else CardBorderColor, RoundedCornerShape(16.dp))
                                            .clickable {
                                                if (state.gameState == "PLAYING") {
                                                    viewModel.submitLogicAnswer(option)
                                                }
                                            }
                                            .testTag("option_$option"),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(option, fontSize = 16.sp, fontWeight = FontWeight.Bold, color = textColor)
                                    }
                                }
                            }
                        }
                    }

                    // Feed back message overlay
                    AnimatedVisibility(
                        visible = state.feedbackMessage.isNotBlank(),
                        enter = slideInVertically { it } + fadeIn(),
                        exit = slideOutVertically { it } + fadeOut()
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(
                                    if (state.gameState == "FEEDBACK_CORRECT") ForestGreen.copy(alpha = 0.15f) else SunsetOrange.copy(alpha = 0.15f),
                                    RoundedCornerShape(16.dp)
                                )
                                .padding(12.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                state.feedbackMessage,
                                color = if (state.gameState == "FEEDBACK_CORRECT") ForestGreen else SunsetOrange,
                                fontWeight = FontWeight.Bold,
                                fontSize = 16.sp
                            )
                        }
                    }
                }
            }
            "GAMEOVER" -> {
                GameOverLayout(
                    score = state.score,
                    emoji = "⚡",
                    message = state.feedbackMessage,
                    onRetry = { viewModel.startLogicQuest() }
                )
            }
            "FINISHED" -> {
                GameFinishedLayout(
                    score = state.score,
                    emoji = "🏆",
                    message = "Congratulations! You completed all the Logic Quests!",
                    onHome = { viewModel.navigateTo(Screen.Dashboard) }
                )
            }
        }
    }
}

// ==========================================
// 6. Game 3 Screen: Pair Pop
// ==========================================
@Composable
fun PairPopScreen(
    viewModel: GameViewModel,
    onBack: () -> Unit
) {
    val state by viewModel.pairState.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(LightPastelBg)
            .safeDrawingPadding()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        GameHeaderRow(
            title = "Pair Pop",
            score = state.score,
            lives = state.lives,
            onBack = onBack
        )

        when (state.gameState) {
            "INTRO" -> {
                GameIntroLayout(
                    emoji = "🧸",
                    title = "Pair Pop!",
                    rules = "Flip cards over and find matching pairs of emojis before the time runs out!",
                    btnText = "Start Flipping 🚀",
                    onStart = { viewModel.startPairGamePlaying() }
                )
            }
            "PLAYING" -> {
                // Progress Bar for Timer
                LinearProgressIndicator(
                    progress = { state.timeLeftSec / 45f },
                    color = if (state.timeLeftSec > 15f) ForestGreen else SunsetOrange,
                    trackColor = Color.LightGray.copy(alpha = 0.3f),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(8.dp)
                        .clip(RoundedCornerShape(4.dp))
                )

                Text(
                    "Timer: ${state.timeLeftSec.toInt()}s | Matches: ${state.matchedPairs}/${state.totalPairs}",
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.Gray
                )

                // Playing Grid of Cards
                LazyVerticalGrid(
                    columns = GridCells.Fixed(if (state.totalPairs == 3) 2 else 4),
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                        .padding(12.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(state.cards.size) { index ->
                        val card = state.cards[index]
                        
                        // 3D flip animation rotation
                        val rotation by animateFloatAsState(
                            targetValue = if (card.isFlipped || card.isMatched) 180f else 0f,
                            animationSpec = tween(durationMillis = 400),
                            label = "CardRotation"
                        )

                        Box(
                            modifier = Modifier
                                .aspectRatio(1f)
                                .shadow(2.dp, RoundedCornerShape(16.dp))
                                .graphicsLayer {
                                    rotationY = rotation
                                    cameraDistance = 8 * density
                                }
                                .background(
                                    if (card.isMatched) ForestGreen.copy(alpha = 0.2f)
                                    else if (card.isFlipped) Color.White
                                    else SkyBlue,
                                    RoundedCornerShape(16.dp)
                                )
                                .border(
                                    width = 2.dp,
                                    color = if (card.isMatched) ForestGreen else if (card.isFlipped) SkyBlue else Color.White,
                                    shape = RoundedCornerShape(16.dp)
                                )
                                .clickable {
                                    viewModel.onCardClicked(index)
                                }
                                .testTag("card_$index"),
                            contentAlignment = Alignment.Center
                        ) {
                            if (rotation > 90f) {
                                Text(
                                    card.emoji,
                                    fontSize = 32.sp,
                                    modifier = Modifier.graphicsLayer { rotationY = 180f } // flip emoji back so it reads properly
                                )
                            } else {
                                Text(
                                    "❓",
                                    fontSize = 24.sp,
                                    color = Color.White
                                )
                            }
                        }
                    }
                }
            }
            "GAMEOVER" -> {
                GameOverLayout(
                    score = state.score,
                    emoji = "🧸",
                    message = "Oops! Game Over! Let's try again.",
                    onRetry = { viewModel.startPairPop() }
                )
            }
            "FINISHED" -> {
                GameFinishedLayout(
                    score = state.score,
                    emoji = "🥳",
                    message = "Incredible Job! You matched all pairs!",
                    onHome = { viewModel.navigateTo(Screen.Dashboard) }
                )
            }
        }
    }
}

// ==========================================
// Common Subcomponents
// ==========================================
@Composable
fun GameHeaderRow(
    title: String,
    score: Int,
    lives: Int,
    onBack: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(44.dp)
                .background(SoftCyan, RoundedCornerShape(12.dp))
                .clickable { onBack() }
                .testTag("back_btn"),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                Icons.AutoMirrored.Filled.ArrowBack,
                contentDescription = "Back",
                tint = Color(0xFF381E72),
                modifier = Modifier.size(24.dp)
            )
        }

        Text(
            title,
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold,
            color = Color.DarkGray
        )

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Lives Hearts
            Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                repeat(3) { idx ->
                    val isDead = idx >= lives
                    Text(
                        if (isDead) "🖤" else "❤️",
                        fontSize = 16.sp,
                        color = if (isDead) Color.LightGray else Color.Unspecified
                    )
                }
            }

            // Score badge
            Box(
                modifier = Modifier
                    .background(SunshineYellow, RoundedCornerShape(12.dp))
                    .border(1.dp, SunsetOrange, RoundedCornerShape(12.dp))
                    .padding(horizontal = 10.dp, vertical = 4.dp)
            ) {
                Text(
                    "$score XP",
                    fontWeight = FontWeight.Black,
                    fontSize = 13.sp,
                    color = SunsetOrange
                )
            }
        }
    }
}

@Composable
fun GameIntroLayout(
    emoji: String,
    title: String,
    rules: String,
    btnText: String,
    onStart: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Card(
            modifier = Modifier
                .fillMaxWidth(0.9f)
                .shadow(6.dp, RoundedCornerShape(24.dp)),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            shape = RoundedCornerShape(24.dp)
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Text(emoji, fontSize = 64.sp)
                Text(title, fontSize = 24.sp, fontWeight = FontWeight.Black, color = SoftIndigo)
                Text(
                    rules,
                    fontSize = 15.sp,
                    color = Color.Gray,
                    textAlign = TextAlign.Center,
                    lineHeight = 20.sp
                )

                Button(
                    onClick = onStart,
                    shape = RoundedCornerShape(20.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = SunsetOrange),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .testTag("start_game_btn")
                ) {
                    Text(btnText, fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Color.White)
                }
            }
        }
    }
}

@Composable
fun GameOverLayout(
    score: Int,
    emoji: String,
    message: String,
    onRetry: () -> Unit
) {
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Card(
            modifier = Modifier
                .fillMaxWidth(0.9f)
                .shadow(6.dp, RoundedCornerShape(24.dp)),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            shape = RoundedCornerShape(24.dp)
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Text("😢", fontSize = 64.sp)
                Text("Game Over!", fontSize = 24.sp, fontWeight = FontWeight.Black, color = SunsetOrange)
                Text(message, fontSize = 15.sp, color = Color.Gray, textAlign = TextAlign.Center)

                // High score info
                Box(
                    modifier = Modifier
                        .background(SunshineYellow.copy(alpha = 0.3f), RoundedCornerShape(12.dp))
                        .padding(horizontal = 16.dp, vertical = 8.dp)
                ) {
                    Text("Final Score: $score XP", fontWeight = FontWeight.Bold, color = SunsetOrange, fontSize = 16.sp)
                }

                Button(
                    onClick = onRetry,
                    shape = RoundedCornerShape(20.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = SoftIndigo),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .testTag("retry_btn")
                ) {
                    Text("Play Again 🔄", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Color.White)
                }
            }
        }
    }
}

@Composable
fun GameFinishedLayout(
    score: Int,
    emoji: String,
    message: String,
    onHome: () -> Unit
) {
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Card(
            modifier = Modifier
                .fillMaxWidth(0.9f)
                .shadow(6.dp, RoundedCornerShape(24.dp)),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            shape = RoundedCornerShape(24.dp)
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Text(emoji, fontSize = 64.sp)
                Text("Incredible!", fontSize = 24.sp, fontWeight = FontWeight.Black, color = ForestGreen)
                Text(message, fontSize = 15.sp, color = Color.Gray, textAlign = TextAlign.Center)

                Box(
                    modifier = Modifier
                        .background(SunshineYellow.copy(alpha = 0.3f), RoundedCornerShape(12.dp))
                        .padding(horizontal = 16.dp, vertical = 8.dp)
                ) {
                    Text("Total XP Earned: $score XP", fontWeight = FontWeight.Bold, color = ForestGreen, fontSize = 16.sp)
                }

                Button(
                    onClick = onHome,
                    shape = RoundedCornerShape(20.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = ForestGreen),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .testTag("home_btn")
                ) {
                    Text("Return to Dashboard 🏠", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Color.White)
                }
            }
        }
    }
}

// ==========================================
// 7. Alphabet Quest (A to Z) with Animated Style
// ==========================================
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AlphabetQuestScreen(
    viewModel: GameViewModel,
    onBack: () -> Unit
) {
    var gameState by remember { mutableStateOf("INTRO") } // "INTRO", "PLAYING", "FINISHED"
    var currentTargetChar by remember { mutableStateOf('A') }
    var score by remember { mutableStateOf(0) }
    var bubbleLetters by remember { mutableStateOf(emptyList<Char>()) }
    
    // Function to generate the random letter bubbles containing the correct target
    fun regenerateBubbles(target: Char) {
        val list = mutableListOf(target)
        val alphabet = ('A'..'Z').toList()
        while (list.size < 8) {
            val randomChar = alphabet.random()
            if (!list.contains(randomChar)) {
                list.add(randomChar)
            }
        }
        bubbleLetters = list.shuffled()
    }

    LaunchedEffect(currentTargetChar) {
        regenerateBubbles(currentTargetChar)
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Alphabet Quest 🔤", fontWeight = FontWeight.Bold, color = SoftIndigo) },
                navigationIcon = {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("back_btn")) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = LightPastelBg)
            )
        },
        containerColor = LightPastelBg
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            when (gameState) {
                "INTRO" -> {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        // Floating title letters
                        val infiniteTransition = rememberInfiniteTransition(label = "title_bounce")
                        val bounceY by infiniteTransition.animateFloat(
                            initialValue = -15f,
                            targetValue = 15f,
                            animationSpec = infiniteRepeatable(
                                animation = tween(1200, easing = LinearEasing),
                                repeatMode = RepeatMode.Reverse
                            ),
                            label = "y"
                        )

                        Text(
                            "🔤",
                            fontSize = 80.sp,
                            modifier = Modifier.graphicsLayer { translationY = bounceY }
                        )

                        Spacer(modifier = Modifier.height(16.dp))

                        Text(
                            text = "Alphabet Quest",
                            fontSize = 32.sp,
                            fontWeight = FontWeight.Black,
                            color = SoftIndigo,
                            textAlign = TextAlign.Center
                        )

                        Spacer(modifier = Modifier.height(12.dp))

                        Text(
                            text = "Find and tap the letters from A to Z in order! Keep an eye on the bouncing bubbles!",
                            fontSize = 16.sp,
                            color = Color.Gray,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(horizontal = 16.dp)
                        )

                        Spacer(modifier = Modifier.height(32.dp))

                        Button(
                            onClick = {
                                currentTargetChar = 'A'
                                score = 0
                                gameState = "PLAYING"
                            },
                            shape = RoundedCornerShape(24.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = SunsetOrange),
                            modifier = Modifier
                                .fillMaxWidth(0.8f)
                                .height(56.dp)
                                .testTag("start_alphabet_btn"),
                            elevation = ButtonDefaults.buttonElevation(defaultElevation = 6.dp)
                        ) {
                            Text("PLAY NOW 🚀", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Color.White)
                        }
                    }
                }
                "PLAYING" -> {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        // Top Progress info
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .shadow(2.dp, RoundedCornerShape(16.dp)),
                            colors = CardDefaults.cardColors(containerColor = Color.White),
                            shape = RoundedCornerShape(16.dp)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(16.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text("TARGET LETTER", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color.Gray)
                                    val infiniteTransition = rememberInfiniteTransition(label = "target_scale")
                                    val scaleVal by infiniteTransition.animateFloat(
                                        initialValue = 1.0f,
                                        targetValue = 1.25f,
                                        animationSpec = infiniteRepeatable(
                                            animation = tween(600, easing = FastOutSlowInEasing),
                                            repeatMode = RepeatMode.Reverse
                                        ),
                                        label = "scale"
                                    )
                                    Text(
                                        text = "$currentTargetChar",
                                        fontSize = 36.sp,
                                        fontWeight = FontWeight.Black,
                                        color = ForestGreen,
                                        modifier = Modifier.graphicsLayer {
                                            scaleX = scaleVal
                                            scaleY = scaleVal
                                        }
                                    )
                                }
                                Column(horizontalAlignment = Alignment.End) {
                                    Text("SCORE", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color.Gray)
                                    Text("$score XP", fontSize = 24.sp, fontWeight = FontWeight.ExtraBold, color = SoftIndigo)
                                }
                            }
                        }

                        // Progress slider / timeline
                        val progress = (currentTargetChar - 'A') / 25f
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 8.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            LinearProgressIndicator(
                                progress = { progress },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(10.dp)
                                    .clip(RoundedCornerShape(5.dp)),
                                color = ForestGreen,
                                trackColor = CardBorderColor
                            )
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text("A", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color.Gray)
                                Text("Progress: ${((progress * 100).toInt())}%", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = ForestGreen)
                                Text("Z", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color.Gray)
                            }
                        }

                        // Bubbles Area
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .weight(1f)
                                .padding(vertical = 16.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            LazyVerticalGrid(
                                columns = GridCells.Fixed(2),
                                verticalArrangement = Arrangement.spacedBy(16.dp),
                                horizontalArrangement = Arrangement.spacedBy(16.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                items(bubbleLetters.size) { index ->
                                    val letter = bubbleLetters[index]
                                    val isCorrect = letter == currentTargetChar
                                    
                                    // Bouncing animation unique to each bubble slot
                                    val infiniteTransition = rememberInfiniteTransition(label = "bubble_$index")
                                    val delayMillis = index * 150
                                    val bounceOffset by infiniteTransition.animateFloat(
                                        initialValue = -10f,
                                        targetValue = 10f,
                                        animationSpec = infiniteRepeatable(
                                            animation = tween(1000 + (index * 100), delayMillis = delayMillis, easing = FastOutLinearInEasing),
                                            repeatMode = RepeatMode.Reverse
                                        ),
                                        label = "bounce"
                                    )

                                    // Bubble color
                                    val bubbleColors = listOf(SkyBlue, BubblegumPink, SunshineYellow, LavenderPurple)
                                    val bubbleColor = bubbleColors[index % bubbleColors.size]

                                    Box(
                                        modifier = Modifier
                                            .aspectRatio(1.3f)
                                            .graphicsLayer { translationY = bounceOffset }
                                            .shadow(4.dp, RoundedCornerShape(24.dp))
                                            .background(bubbleColor, RoundedCornerShape(24.dp))
                                            .border(
                                                width = 3.dp,
                                                color = if (isCorrect) ForestGreen else Color.Transparent,
                                                shape = RoundedCornerShape(24.dp)
                                            )
                                            .clickable {
                                                if (isCorrect) {
                                                    score += 15
                                                    if (currentTargetChar == 'Z') {
                                                        gameState = "FINISHED"
                                                        viewModel.saveAlphabetScore(score, 26)
                                                    } else {
                                                        currentTargetChar = (currentTargetChar.code + 1).toChar()
                                                    }
                                                } else {
                                                    // Incorrect penalty (deduct a tiny bit)
                                                    score = (score - 5).coerceAtLeast(0)
                                                }
                                            }
                                            .testTag("alphabet_bubble_$letter"),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = "$letter",
                                            fontSize = 44.sp,
                                            fontWeight = FontWeight.Black,
                                            color = Color(0xFF1D1B20)
                                        )
                                    }
                                }
                            }
                        }

                        // Bottom helper text
                        Text(
                            text = "Find and tap the bubble letter '$currentTargetChar'!",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = Color.Gray,
                            modifier = Modifier.padding(bottom = 12.dp)
                        )
                    }
                }
                "FINISHED" -> {
                    GameFinishedLayout(
                        score = score,
                        emoji = "👑",
                        message = "You mastered the alphabet from A to Z! Your brain is growing faster than ever!",
                        onHome = { viewModel.navigateTo(Screen.Dashboard) }
                    )
                }
            }
        }
    }
}

// ==========================================
// 8. Number Quest (1 to 100) with Animated Style
// ==========================================
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NumberQuestScreen(
    viewModel: GameViewModel,
    onBack: () -> Unit
) {
    var gameState by remember { mutableStateOf("INTRO") } // "INTRO", "PLAYING", "GAMEOVER", "FINISHED"
    var currentTargetNum by remember { mutableStateOf(1) }
    var score by remember { mutableStateOf(0) }
    var gridNumbers by remember { mutableStateOf(emptyList<Int>()) }
    var timeLeftSec by remember { mutableStateOf(60f) }

    // Generates a pool of 9 numbers centered around the target to make search quick and engaging!
    fun regenerateGrid(target: Int) {
        val list = mutableListOf(target)
        val remaining = (1..100).filter { it != target }
        // Select 8 random numbers near the target to keep it educational yet interesting
        val rangeMin = (target - 15).coerceAtLeast(1)
        val rangeMax = (target + 15).coerceAtMost(100)
        val nearbyNumbers = remaining.filter { it in rangeMin..rangeMax }
        val finalSelection = if (nearbyNumbers.size >= 8) {
            nearbyNumbers.shuffled().take(8)
        } else {
            remaining.shuffled().take(8)
        }
        list.addAll(finalSelection)
        gridNumbers = list.shuffled()
    }

    LaunchedEffect(currentTargetNum) {
        regenerateGrid(currentTargetNum)
    }

    LaunchedEffect(gameState) {
        if (gameState == "PLAYING") {
            timeLeftSec = 60f
            while (timeLeftSec > 0f && gameState == "PLAYING") {
                delay(100)
                timeLeftSec -= 0.1f
            }
            if (timeLeftSec <= 0f && gameState == "PLAYING") {
                gameState = "GAMEOVER"
                viewModel.saveNumberScore(score, currentTargetNum)
            }
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Number Quest 🔢", fontWeight = FontWeight.Bold, color = SoftIndigo) },
                navigationIcon = {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("back_btn")) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = LightPastelBg)
            )
        },
        containerColor = LightPastelBg
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            when (gameState) {
                "INTRO" -> {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        val infiniteTransition = rememberInfiniteTransition(label = "number_bounce")
                        val bounceY by infiniteTransition.animateFloat(
                            initialValue = -15f,
                            targetValue = 15f,
                            animationSpec = infiniteRepeatable(
                                animation = tween(1200, easing = LinearEasing),
                                repeatMode = RepeatMode.Reverse
                            ),
                            label = "y"
                        )

                        Text(
                            "🔢",
                            fontSize = 80.sp,
                            modifier = Modifier.graphicsLayer { translationY = bounceY }
                        )

                        Spacer(modifier = Modifier.height(16.dp))

                        Text(
                            text = "Number Quest 1-100",
                            fontSize = 32.sp,
                            fontWeight = FontWeight.Black,
                            color = SoftIndigo,
                            textAlign = TextAlign.Center
                        )

                        Spacer(modifier = Modifier.height(12.dp))

                        Text(
                            text = "Tap numbers in sequential order from 1 to 100! Tap as fast as you can before the bubble pops!",
                            fontSize = 16.sp,
                            color = Color.Gray,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(horizontal = 16.dp)
                        )

                        Spacer(modifier = Modifier.height(32.dp))

                        Button(
                            onClick = {
                                currentTargetNum = 1
                                score = 0
                                gameState = "PLAYING"
                            },
                            shape = RoundedCornerShape(24.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = SunsetOrange),
                            modifier = Modifier
                                .fillMaxWidth(0.8f)
                                .height(56.dp)
                                .testTag("start_number_btn"),
                            elevation = ButtonDefaults.buttonElevation(defaultElevation = 6.dp)
                        ) {
                            Text("START THE CLOCK! ⏱️", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Color.White)
                        }
                    }
                }
                "PLAYING" -> {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        // Timer & Score Card
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .shadow(2.dp, RoundedCornerShape(16.dp)),
                            colors = CardDefaults.cardColors(containerColor = Color.White),
                            shape = RoundedCornerShape(16.dp)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(16.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text("FIND NUMBER", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color.Gray)
                                    val infiniteTransition = rememberInfiniteTransition(label = "number_pulse")
                                    val pulseVal by infiniteTransition.animateFloat(
                                        initialValue = 1.0f,
                                        targetValue = 1.2f,
                                        animationSpec = infiniteRepeatable(
                                            animation = tween(500, easing = LinearEasing),
                                            repeatMode = RepeatMode.Reverse
                                        ),
                                        label = "scale"
                                    )
                                    Text(
                                        text = "$currentTargetNum",
                                        fontSize = 36.sp,
                                        fontWeight = FontWeight.Black,
                                        color = SunsetOrange,
                                        modifier = Modifier.graphicsLayer {
                                            scaleX = pulseVal
                                            scaleY = pulseVal
                                        }
                                    )
                                }
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text("TIME LEFT", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color.Gray)
                                    Text(
                                        text = String.format(Locale.getDefault(), "%.1fs", timeLeftSec),
                                        fontSize = 28.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = if (timeLeftSec < 10f) Color.Red else SoftIndigo
                                    )
                                }
                                Column(horizontalAlignment = Alignment.End) {
                                    Text("SCORE", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color.Gray)
                                    Text("$score XP", fontSize = 24.sp, fontWeight = FontWeight.ExtraBold, color = ForestGreen)
                                }
                            }
                        }

                        // Progress to 100
                        val progress = currentTargetNum / 100f
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            LinearProgressIndicator(
                                progress = { progress },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(10.dp)
                                    .clip(RoundedCornerShape(5.dp)),
                                color = SunsetOrange,
                                trackColor = CardBorderColor
                            )
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text("1", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color.Gray)
                                Text("Progress: $currentTargetNum / 100", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = SunsetOrange)
                                Text("100", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color.Gray)
                            }
                        }

                        // Scrolling floating bubbles area
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .weight(1f)
                                .padding(vertical = 12.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            LazyVerticalGrid(
                                columns = GridCells.Fixed(3),
                                verticalArrangement = Arrangement.spacedBy(12.dp),
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                items(gridNumbers.size) { index ->
                                    val num = gridNumbers[index]
                                    val isCorrect = num == currentTargetNum

                                    // Rotate & bounce animation
                                    val infiniteTransition = rememberInfiniteTransition(label = "num_bubble_$index")
                                    val rotateVal by infiniteTransition.animateFloat(
                                        initialValue = -5f,
                                        targetValue = 5f,
                                        animationSpec = infiniteRepeatable(
                                            animation = tween(1400, delayMillis = index * 100, easing = LinearEasing),
                                            repeatMode = RepeatMode.Reverse
                                        ),
                                        label = "rotation"
                                    )
                                    val scaleVal by infiniteTransition.animateFloat(
                                        initialValue = 0.95f,
                                        targetValue = 1.05f,
                                        animationSpec = infiniteRepeatable(
                                            animation = tween(1200, delayMillis = index * 80, easing = FastOutSlowInEasing),
                                            repeatMode = RepeatMode.Reverse
                                        ),
                                        label = "scale"
                                    )

                                    Box(
                                        modifier = Modifier
                                            .aspectRatio(1f)
                                            .graphicsLayer {
                                                rotationZ = rotateVal
                                                scaleX = scaleVal
                                                scaleY = scaleVal
                                            }
                                            .shadow(4.dp, CircleShape)
                                            .background(
                                                color = if (isCorrect) SunshineYellow else SkyBlue.copy(alpha = 0.85f),
                                                shape = CircleShape
                                            )
                                            .border(
                                                width = 3.dp,
                                                color = if (isCorrect) SunsetOrange else Color.Transparent,
                                                shape = CircleShape
                                            )
                                            .clickable {
                                                if (isCorrect) {
                                                    score += 10
                                                    timeLeftSec = (timeLeftSec + 0.8f).coerceAtMost(60f) // tiny time bonus
                                                    if (currentTargetNum == 100) {
                                                        gameState = "FINISHED"
                                                        viewModel.saveNumberScore(score, 100)
                                                    } else {
                                                        currentTargetNum++
                                                    }
                                                } else {
                                                    // penalty
                                                    timeLeftSec = (timeLeftSec - 2f).coerceAtLeast(0f)
                                                }
                                            }
                                            .testTag("number_bubble_$num"),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = "$num",
                                            fontSize = 28.sp,
                                            fontWeight = FontWeight.Black,
                                            color = if (isCorrect) SunsetOrange else Color(0xFF1D1B20)
                                        )
                                    }
                                }
                            }
                        }

                        Text(
                            text = "Find and tap number $currentTargetNum!",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.Gray,
                            modifier = Modifier.padding(bottom = 8.dp)
                        )
                    }
                }
                "GAMEOVER" -> {
                    GameOverLayout(
                        score = score,
                        emoji = "⏳",
                        message = "Time ran out! But you tapped all the way to $currentTargetNum!",
                        onRetry = {
                            currentTargetNum = 1
                            score = 0
                            gameState = "PLAYING"
                        }
                    )
                }
                "FINISHED" -> {
                    GameFinishedLayout(
                        score = score,
                        emoji = "🎓",
                        message = "Spectacular! You popped every number from 1 to 100 sequentially! You've got extreme memory and focus!",
                        onHome = { viewModel.navigateTo(Screen.Dashboard) }
                    )
                }
            }
        }
    }
}

// ==========================================
// 9. Poem Sing-Along with Animated Style
// ==========================================
data class PoemData(val title: String, val emoji: String, val lines: List<String>)

val POEMS = listOf(
    PoemData(
        title = "Twinkle Twinkle",
        emoji = "⭐",
        lines = listOf(
            "Twinkle, twinkle, little star,",
            "How I wonder what you are!",
            "Up above the world so high,",
            "Like a diamond in the sky.",
            "When the blazing sun is gone,",
            "When he nothing shines upon,",
            "Then you show your little light,",
            "Twinkle, twinkle, all the night."
        )
    ),
    PoemData(
        title = "The Mind Song",
        emoji = "🧠",
        lines = listOf(
            "I have a brain, yes I do,",
            "It loves to learn and think with you!",
            "I solve a quest, I match a tile,",
            "And train my mind with a happy smile.",
            "Logic puzzles, patterns bright,",
            "Spark my neurons day and night.",
            "Growing smarter, grade by grade,",
            "Watch the future we have made!"
        )
    ),
    PoemData(
        title = "Counting Rhyme",
        emoji = "🔢",
        lines = listOf(
            "One, two, buckle my shoe;",
            "Three, four, knock at the door;",
            "Five, six, pick up sticks;",
            "Seven, eight, lay them straight;",
            "Nine, ten, a big fat hen;",
            "Eleven, twelve, dig and delve;",
            "Counting up to one hundred fast,",
            "Learning numbers that will last!"
        )
    )
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PoemScreen(
    viewModel: GameViewModel,
    onBack: () -> Unit
) {
    var selectedPoemIdx by remember { mutableStateOf(0) }
    val poem = POEMS[selectedPoemIdx]

    var isPlaying by remember { mutableStateOf(false) }
    var currentLineIdx by remember { mutableStateOf(-1) }
    var scoreSaved by remember { mutableStateOf(false) }

    // Coroutine to play/highlight each line of the poem sequentially
    LaunchedEffect(isPlaying) {
        if (isPlaying) {
            currentLineIdx = 0
            while (isPlaying && currentLineIdx < poem.lines.size) {
                delay(2500) // 2.5 seconds per line for reading along
                if (isPlaying) {
                    currentLineIdx++
                }
            }
            isPlaying = false
            currentLineIdx = -1
            if (!scoreSaved) {
                viewModel.savePoemScore(50, selectedPoemIdx + 1)
                scoreSaved = true
            }
        } else {
            currentLineIdx = -1
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Poem Sing-Along 📖", fontWeight = FontWeight.Bold, color = SoftIndigo) },
                navigationIcon = {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("back_btn")) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = LightPastelBg)
            )
        },
        containerColor = LightPastelBg
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // Interactive visual canvas/twinkle stars header
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(130.dp)
                    .clip(RoundedCornerShape(24.dp))
                    .background(Brush.linearGradient(listOf(SoftIndigo, LavenderPurple))),
                contentAlignment = Alignment.Center
            ) {
                // Background Twinkling decoration
                val infiniteTransition = rememberInfiniteTransition(label = "stars")
                val starScale by infiniteTransition.animateFloat(
                    initialValue = 0.6f,
                    targetValue = 1.3f,
                    animationSpec = infiniteRepeatable(
                        animation = tween(1000, easing = LinearEasing),
                        repeatMode = RepeatMode.Reverse
                    ),
                    label = "scale"
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        "⭐",
                        fontSize = 32.sp,
                        modifier = Modifier.graphicsLayer {
                            scaleX = starScale
                            scaleY = starScale
                        }
                    )
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = poem.title,
                            fontSize = 22.sp,
                            fontWeight = FontWeight.Black,
                            color = Color.White
                        )
                        Text(
                            text = "Karaoke Sing-Along Mode ${poem.emoji}",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium,
                            color = Color.White.copy(alpha = 0.8f)
                        )
                    }
                    Text(
                        "✨",
                        fontSize = 28.sp,
                        modifier = Modifier.graphicsLayer {
                            scaleX = if (isPlaying) starScale else 1f
                            scaleY = if (isPlaying) starScale else 1f
                        }
                    )
                }
            }

            // Poem Lines Content with animated highlight and a bounding bouncing indicator
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .padding(vertical = 12.dp)
                    .shadow(4.dp, RoundedCornerShape(20.dp)),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                shape = RoundedCornerShape(20.dp)
            ) {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    items(poem.lines.size) { index ->
                        val line = poem.lines[index]
                        val isActive = index == currentLineIdx

                        // Karaoke text size and color transitions
                        val scale by animateFloatAsState(
                            targetValue = if (isActive) 1.12f else 1.0f,
                            animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
                            label = "line_scale"
                        )
                        val textColor = if (isActive) SunsetOrange else Color.DarkGray

                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(
                                    if (isActive) SunshineYellow.copy(alpha = 0.25f) else Color.Transparent
                                )
                                .border(
                                    width = 1.dp,
                                    color = if (isActive) CardBorderColor else Color.Transparent,
                                    shape = RoundedCornerShape(12.dp)
                                )
                                .clickable {
                                    currentLineIdx = index
                                    isPlaying = true
                                }
                                .padding(horizontal = 12.dp, vertical = 8.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.Center
                            ) {
                                if (isActive) {
                                    val infiniteTransition = rememberInfiniteTransition(label = "bouncing_ball")
                                    val ballOffset by infiniteTransition.animateFloat(
                                        initialValue = -5f,
                                        targetValue = 5f,
                                        animationSpec = infiniteRepeatable(
                                            animation = tween(400, easing = LinearEasing),
                                            repeatMode = RepeatMode.Reverse
                                        ),
                                        label = "offset"
                                    )
                                    Text(
                                        "🟡",
                                        fontSize = 14.sp,
                                        modifier = Modifier
                                            .padding(end = 6.dp)
                                            .graphicsLayer { translationY = ballOffset }
                                    )
                                }
                                Text(
                                    text = line,
                                    fontSize = 16.sp,
                                    fontWeight = if (isActive) FontWeight.ExtraBold else FontWeight.Normal,
                                    color = textColor,
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier.graphicsLayer {
                                        scaleX = scale
                                        scaleY = scale
                                    }
                                )
                            }
                        }
                    }
                }
            }

            // Interactive soundboard of educational play emojis
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp),
                horizontalArrangement = Arrangement.SpaceAround
            ) {
                listOf("🐱", "🦁", "🚀", "⭐️", "🔔").forEachIndexed { idx, emoji ->
                    var isTapped by remember { mutableStateOf(false) }
                    val scale by animateFloatAsState(
                        targetValue = if (isTapped) 1.5f else 1.0f,
                        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
                        finishedListener = { isTapped = false },
                        label = "soundboard"
                    )
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .graphicsLayer {
                                scaleX = scale
                                scaleY = scale
                            }
                            .shadow(2.dp, CircleShape)
                            .background(SkyBlue, CircleShape)
                            .clickable { isTapped = true },
                        contentAlignment = Alignment.Center
                    ) {
                        Text(emoji, fontSize = 22.sp)
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Control Buttons
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Left: Switch Poem Button
                Button(
                    onClick = {
                        selectedPoemIdx = (selectedPoemIdx + 1) % POEMS.size
                        isPlaying = false
                        currentLineIdx = -1
                        scoreSaved = false
                    },
                    shape = RoundedCornerShape(18.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = SoftIndigo),
                    modifier = Modifier
                        .weight(1f)
                        .height(52.dp)
                ) {
                    Text("Next Poem 🔄", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = Color.White)
                }

                // Right: Play/Pause Karaoke
                Button(
                    onClick = {
                        isPlaying = !isPlaying
                    },
                    shape = RoundedCornerShape(18.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (isPlaying) Color.LightGray else ForestGreen
                    ),
                    modifier = Modifier
                        .weight(1.2f)
                        .height(52.dp)
                        .testTag("play_poem_btn")
                ) {
                    val label = if (isPlaying) "Pause ⏸️" else "Sing Along! ▶️"
                    Text(label, fontSize = 15.sp, fontWeight = FontWeight.ExtraBold, color = Color.White)
                }
            }
        }
    }
}
