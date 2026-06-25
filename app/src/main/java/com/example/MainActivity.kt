package com.example

import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.HhmData
import com.example.data.LessonTopic
import com.example.data.ProgressEntity
import com.example.data.SuggestedSolution
import com.example.ui.theme.MyApplicationTheme
import com.example.ui.theme.*
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.text.SpanStyle
import com.example.viewmodel.HospitalManagementViewModel
import com.example.viewmodel.Screen
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.roundToInt

class MainActivity : ComponentActivity() {
    private val viewModel: HospitalManagementViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MyApplicationTheme {
                Scaffold(
                    modifier = Modifier.fillMaxSize(),
                    bottomBar = {
                        val currentScreen by viewModel.currentScreen.collectAsStateWithLifecycle()
                        HhmBottomBar(
                            currentScreen = currentScreen,
                            onNavigate = { viewModel.navigateTo(it) }
                        )
                    }
                ) { innerPadding ->
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding)
                    ) {
                        AppNavigation(viewModel = viewModel)
                    }
                }
            }
        }
    }
}

@Composable
fun HhmBottomBar(
    currentScreen: Screen,
    onNavigate: (Screen) -> Unit
) {
    NavigationBar(
        tonalElevation = 8.dp,
        modifier = Modifier.testTag("bottom_nav")
    ) {
        NavigationBarItem(
            selected = currentScreen == Screen.Dashboard || currentScreen == Screen.LessonRoom,
            onClick = { onNavigate(Screen.Dashboard) },
            icon = { Icon(Icons.Default.Home, contentDescription = "Classroom") },
            label = { Text("Classroom", style = MaterialTheme.typography.labelMedium) },
            modifier = Modifier.testTag("nav_classroom")
        )
        NavigationBarItem(
            selected = currentScreen == Screen.KpiCalculator,
            onClick = { onNavigate(Screen.KpiCalculator) },
            icon = { Icon(Icons.Default.Menu, contentDescription = "KPI Lab") },
            label = { Text("KPI Lab", style = MaterialTheme.typography.labelMedium) },
            modifier = Modifier.testTag("nav_kpi_lab")
        )
        NavigationBarItem(
            selected = currentScreen == Screen.HistoryRoom,
            onClick = { onNavigate(Screen.HistoryRoom) },
            icon = { Icon(Icons.Default.Person, contentDescription = "Transcript") },
            label = { Text("Transcript", style = MaterialTheme.typography.labelMedium) },
            modifier = Modifier.testTag("nav_transcript")
        )
    }
}

@Composable
fun AppNavigation(viewModel: HospitalManagementViewModel) {
    val currentScreen by viewModel.currentScreen.collectAsStateWithLifecycle()

    AnimatedVisibility(
        visible = currentScreen == Screen.Dashboard,
        enter = fadeIn() + slideInVertically(initialOffsetY = { 30 }),
        exit = fadeOut() + slideOutVertically(targetOffsetY = { -30 })
    ) {
        ClassroomDashboard(viewModel = viewModel)
    }

    AnimatedVisibility(
        visible = currentScreen == Screen.LessonRoom,
        enter = fadeIn() + slideInVertically(initialOffsetY = { 30 }),
        exit = fadeOut() + slideOutVertically(targetOffsetY = { -30 })
    ) {
        LessonRoom(viewModel = viewModel)
    }

    AnimatedVisibility(
        visible = currentScreen == Screen.KpiCalculator,
        enter = fadeIn() + slideInVertically(initialOffsetY = { 30 }),
        exit = fadeOut() + slideOutVertically(targetOffsetY = { -30 })
    ) {
        KpiCalculatorRoom()
    }

    AnimatedVisibility(
        visible = currentScreen == Screen.HistoryRoom,
        enter = fadeIn() + slideInVertically(initialOffsetY = { 30 }),
        exit = fadeOut() + slideOutVertically(targetOffsetY = { -30 })
    ) {
        HistoryRoom(viewModel = viewModel)
    }
}

// Helper to resolve custom icons safely
@Composable
fun getIconForName(name: String): ImageVector {
    return when (name) {
        "local_hospital" -> Icons.Default.Home
        "verified_user" -> Icons.Default.CheckCircle
        "monetization_on" -> Icons.Default.Star
        "shopping_cart" -> Icons.Default.PlayArrow
        "delete_sweep" -> Icons.Default.Delete
        "gavel" -> Icons.Default.Info
        "menu_book" -> Icons.Default.Info
        "psychology" -> Icons.Default.Person
        else -> Icons.Default.Star
    }
}

@Composable
fun BentoModuleCard(
    module: LessonTopic,
    isCompleted: Boolean,
    score: Float?,
    containerColor: Color,
    contentColor: Color,
    badgeText: String? = null,
    badgeColor: Color = Color.Transparent,
    badgeTextColor: Color = Color.Unspecified,
    border: BorderStroke? = null,
    isCentered: Boolean = false,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .testTag("module_card_${module.id}")
            .clip(RoundedCornerShape(28.dp))
            .clickable { onClick() },
        shape = RoundedCornerShape(28.dp),
        colors = CardDefaults.cardColors(containerColor = containerColor),
        border = border,
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(20.dp),
            verticalArrangement = if (isCentered) Arrangement.Center else Arrangement.SpaceBetween
        ) {
            if (isCentered) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center,
                    modifier = Modifier.fillMaxWidth().align(Alignment.CenterHorizontally)
                ) {
                    Icon(
                        imageVector = getIconForName(module.iconName),
                        contentDescription = module.title,
                        tint = contentColor,
                        modifier = Modifier.size(36.dp)
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = module.category,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = contentColor,
                        textAlign = TextAlign.Center
                    )
                    if (isCompleted) {
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "Grade: ${score ?: 0f}/10",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = contentColor.copy(alpha = 0.8f)
                        )
                    }
                }
            } else {
                Column {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = getIconForName(module.iconName),
                            contentDescription = module.title,
                            tint = contentColor,
                            modifier = Modifier.size(32.dp)
                        )
                        if (badgeText != null) {
                            Box(
                                modifier = Modifier
                                    .background(badgeColor, RoundedCornerShape(100.dp))
                                    .padding(horizontal = 10.dp, vertical = 4.dp)
                            ) {
                                Text(
                                    text = badgeText,
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = badgeTextColor
                                )
                            }
                        } else if (isCompleted) {
                            Box(
                                modifier = Modifier
                                    .background(contentColor.copy(alpha = 0.15f), RoundedCornerShape(100.dp))
                                    .padding(horizontal = 10.dp, vertical = 4.dp)
                            ) {
                                Text(
                                    text = "${score ?: 0f}/10",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = contentColor
                                )
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(24.dp))
                    Text(
                        text = module.category,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = contentColor
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = module.title,
                        style = MaterialTheme.typography.bodyMedium,
                        color = contentColor.copy(alpha = 0.8f),
                        lineHeight = 18.sp
                    )
                    if (isCompleted) {
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "✓ Completed Masterclass",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.SemiBold,
                            color = contentColor
                        )
                    }
                }
            }
        }
    }
}

// --- SCREEN 1: CLASSROOM DASHBOARD ---
@Composable
fun ClassroomDashboard(viewModel: HospitalManagementViewModel) {
    val customInput by viewModel.customTopicInput.collectAsStateWithLifecycle()
    val isLoading by viewModel.isLoading.collectAsStateWithLifecycle()
    val errorMsg by viewModel.errorMessage.collectAsStateWithLifecycle()
    val history by viewModel.progressHistory.collectAsStateWithLifecycle()
    val context = LocalContext.current

    // Observe error message and show Toast
    LaunchedEffect(errorMsg) {
        errorMsg?.let {
            Toast.makeText(context, it, Toast.LENGTH_LONG).show()
            viewModel.dismissError()
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        // Bento Style Header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                // H Logo Box
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(BentoPrimary),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "H",
                        fontWeight = FontWeight.Bold,
                        fontSize = 20.sp,
                        color = Color.White
                    )
                }
                Column {
                    Text(
                        text = "HHM Master",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = BentoTextLight
                    )
                    Text(
                        text = "ELITE PROFESSOR AI",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = BentoTextLight.copy(alpha = 0.6f)
                    )
                }
            }
            // Right Avatar
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(BentoPrimaryContainer),
                contentAlignment = Alignment.Center
            ) {
                Text(text = "👨‍⚕️", fontSize = 22.sp)
            }
        }

        // Subtitle slogan: "Which module shall we master today?"
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp)
        ) {
            val subtitle = buildAnnotatedString {
                append("Which module shall we ")
                withStyle(style = SpanStyle(color = BentoPrimary, fontWeight = FontWeight.Medium)) {
                    append("master")
                }
                append(" today?")
            }

            Text(
                text = subtitle,
                fontSize = 28.sp,
                fontWeight = FontWeight.Light,
                lineHeight = 34.sp,
                color = BentoTextLight
            )
        }

        // Main body containing Greetings, Custom Generator, and Module Bento Grid
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            contentPadding = PaddingValues(bottom = 24.dp, top = 8.dp)
        ) {
            // Greetings / Professor's desk integrated as a bento card or box
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(28.dp),
                    colors = CardDefaults.cardColors(containerColor = BentoSurfaceVariant)
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(CircleShape)
                                .background(BentoPrimary.copy(alpha = 0.1f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Text("💡", fontSize = 18.sp)
                        }
                        Column {
                            Text(
                                text = "Prof. Adrian says:",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = BentoPrimary
                            )
                            Text(
                                text = "Select a module below to master hospital floor operations, or input a custom topic you want to master.",
                                style = MaterialTheme.typography.bodySmall,
                                color = BentoTextLight.copy(alpha = 0.8f),
                                lineHeight = 16.sp
                            )
                        }
                    }
                }
            }

            // Section 1: Custom AI Lesson Generator
            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("custom_generator_card"),
                    shape = RoundedCornerShape(28.dp),
                    elevation = CardDefaults.cardElevation(2.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(
                        modifier = Modifier.padding(20.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Icon(Icons.Default.Star, contentDescription = "AI", tint = BentoPrimary)
                            Text(
                                text = "Request Custom HHM Topic",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = BentoPrimary
                            )
                        }
                        Text(
                            text = "Type any healthcare management problem (e.g. 'Operating Room Overcrowding', 'Nursing Shortage Retention') to launch a customized case study.",
                            style = MaterialTheme.typography.bodySmall,
                            color = BentoTextLight.copy(alpha = 0.7f)
                        )
                        OutlinedTextField(
                            value = customInput,
                            onValueChange = { viewModel.setCustomTopicInput(it) },
                            placeholder = { Text("e.g., ICU Physician Burnout Operations") },
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("custom_topic_input"),
                            shape = RoundedCornerShape(12.dp),
                            singleLine = true,
                            trailingIcon = {
                                if (isLoading) {
                                    CircularProgressIndicator(modifier = Modifier.size(24.dp), strokeWidth = 2.dp)
                                } else {
                                    IconButton(
                                        onClick = { viewModel.generateCustomLesson() },
                                        modifier = Modifier.testTag("generate_button")
                                    ) {
                                        Icon(Icons.Default.PlayArrow, contentDescription = "Generate", tint = BentoPrimary)
                                    }
                                }
                            }
                        )
                        Button(
                            onClick = { viewModel.generateCustomLesson() },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("generate_custom_button"),
                            shape = RoundedCornerShape(12.dp),
                            enabled = !isLoading
                        ) {
                            Text("Launch AI-Guided Masterclass", fontWeight = FontWeight.SemiBold)
                        }
                    }
                }
            }

            // Section 2: Core Academic Modules Title
            item {
                Text(
                    text = "Core Hospital Operations",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = BentoTextLight,
                    modifier = Modifier.padding(top = 8.dp)
                )
            }

            // Bento Grid Module 1 (Clinical Operations) - Full width
            item {
                val module1 = HhmData.modules[0]
                val m1Completed = history.any { it.topicName == module1.title && it.completed }
                val m1Score = history.firstOrNull { it.topicName == module1.title }?.score

                BentoModuleCard(
                    module = module1,
                    isCompleted = m1Completed,
                    score = m1Score,
                    containerColor = BentoBlueCard,
                    contentColor = BentoOnBlueCard,
                    badgeText = "CORE MODULE",
                    badgeColor = Color.White.copy(alpha = 0.5f),
                    badgeTextColor = BentoOnBlueCard,
                    onClick = { viewModel.selectPresetTopic(module1) },
                    modifier = Modifier.fillMaxWidth().height(160.dp)
                )
            }

            // Bento Grid Modules 2 & 3 - Side-by-side (Half width each)
            item {
                val module2 = HhmData.modules[1]
                val m2Completed = history.any { it.topicName == module2.title && it.completed }
                val m2Score = history.firstOrNull { it.topicName == module2.title }?.score

                val module3 = HhmData.modules[2]
                val m3Completed = history.any { it.topicName == module3.title && it.completed }
                val m3Score = history.firstOrNull { it.topicName == module3.title }?.score

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    BentoModuleCard(
                        module = module2,
                        isCompleted = m2Completed,
                        score = m2Score,
                        containerColor = BentoPurpleCard,
                        contentColor = BentoOnPurpleCard,
                        onClick = { viewModel.selectPresetTopic(module2) },
                        modifier = Modifier.weight(1f).height(175.dp)
                    )

                    BentoModuleCard(
                        module = module3,
                        isCompleted = m3Completed,
                        score = m3Score,
                        containerColor = BentoPinkCard,
                        contentColor = BentoOnPinkCard,
                        onClick = { viewModel.selectPresetTopic(module3) },
                        modifier = Modifier.weight(1f).height(175.dp)
                    )
                }
            }

            // Bento Grid Modules 4 & 5 - Side-by-side (Half width each)
            item {
                val module4 = HhmData.modules[3]
                val m4Completed = history.any { it.topicName == module4.title && it.completed }
                val m4Score = history.firstOrNull { it.topicName == module4.title }?.score

                val module5 = HhmData.modules[4]
                val m5Completed = history.any { it.topicName == module5.title && it.completed }
                val m5Score = history.firstOrNull { it.topicName == module5.title }?.score

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    BentoModuleCard(
                        module = module4,
                        isCompleted = m4Completed,
                        score = m4Score,
                        containerColor = Color.Transparent,
                        contentColor = BentoTextLight.copy(alpha = 0.8f),
                        border = BorderStroke(2.dp, BentoOutline),
                        isCentered = true,
                        onClick = { viewModel.selectPresetTopic(module4) },
                        modifier = Modifier.weight(1f).height(150.dp)
                    )

                    BentoModuleCard(
                        module = module5,
                        isCompleted = m5Completed,
                        score = m5Score,
                        containerColor = BentoDarkCard,
                        contentColor = BentoOnDarkCard,
                        isCentered = true,
                        onClick = { viewModel.selectPresetTopic(module5) },
                        modifier = Modifier.weight(1f).height(150.dp)
                    )
                }
            }

            // Bento Grid Module 6 (Medical Laws & Ethics) - Full width
            item {
                val module6 = HhmData.modules[5]
                val m6Completed = history.any { it.topicName == module6.title && it.completed }
                val m6Score = history.firstOrNull { it.topicName == module6.title }?.score

                BentoModuleCard(
                    module = module6,
                    isCompleted = m6Completed,
                    score = m6Score,
                    containerColor = BentoPrimaryContainer,
                    contentColor = BentoOnPrimaryContainer,
                    badgeText = "ETHICS & LAWS",
                    badgeColor = BentoPrimary.copy(alpha = 0.15f),
                    badgeTextColor = BentoOnPrimaryContainer,
                    onClick = { viewModel.selectPresetTopic(module6) },
                    modifier = Modifier.fillMaxWidth().height(160.dp)
                )
            }
        }
    }
}


// --- SCREEN 2: ACTIVE LESSON ROOM ---
@Composable
fun LessonRoom(viewModel: HospitalManagementViewModel) {
    val lesson by viewModel.activeLesson.collectAsStateWithLifecycle()
    val userAns by viewModel.userResponseText.collectAsStateWithLifecycle()
    val feedback by viewModel.feedbackText.collectAsStateWithLifecycle()
    val score by viewModel.activeScore.collectAsStateWithLifecycle()
    val isLoading by viewModel.isLoading.collectAsStateWithLifecycle()
    val selectedOpt by viewModel.selectedOption.collectAsStateWithLifecycle()

    if (lesson == null) return

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        // App bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 16.dp, bottom = 8.dp, start = 8.dp, end = 16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = { viewModel.navigateTo(Screen.Dashboard) },
                modifier = Modifier.testTag("back_button")
            ) {
                Icon(Icons.Default.ArrowBack, contentDescription = "Back")
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = lesson!!.category.uppercase(),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = lesson!!.title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp)
        ) {
            // STEP 1: CONCEPT IN SIMPLE WORDS
            LessonStepCard(
                stepNum = 1,
                title = "CONCEPT IN SIMPLE WORDS",
                content = lesson!!.concept,
                borderColor = MaterialTheme.colorScheme.secondary.copy(alpha = 0.4f),
                emoji = "💡"
            )

            Spacer(modifier = Modifier.height(12.dp))

            // STEP 2: OPERATIONAL REALITY
            LessonStepCard(
                stepNum = 2,
                title = "OPERATIONAL REALITY",
                content = lesson!!.operationalReality,
                borderColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.4f),
                emoji = "🏢"
            )

            Spacer(modifier = Modifier.height(12.dp))

            // STEP 3: MANAGEMENT KPI
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.tertiary.copy(alpha = 0.4f))
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(24.dp)
                                .background(MaterialTheme.colorScheme.tertiary, RoundedCornerShape(4.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            Text("3", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold, color = Color.White)
                        }
                        Text(
                            text = "MANAGEMENT KPI & FORMULAS",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.tertiary
                        )
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = lesson!!.kpi,
                        style = MaterialTheme.typography.bodyLarge,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(
                                color = MaterialTheme.colorScheme.tertiary.copy(alpha = 0.06f),
                                shape = RoundedCornerShape(8.dp)
                            )
                            .padding(12.dp)
                    ) {
                        Text(
                            text = lesson!!.kpiFormula,
                            fontFamily = FontFamily.Monospace,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // STEP 4: "WHAT IF" SCENARIO DILEMMA
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.08f)
                ),
                border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(24.dp)
                                .background(MaterialTheme.colorScheme.primary, RoundedCornerShape(4.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            Text("4", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold, color = Color.White)
                        }
                        Text(
                            text = "THE \"WHAT IF\" SCENARIO",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Spacer(modifier = Modifier.weight(1f))
                        Text("🚨 CASE STUDY", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = lesson!!.whatIfScenario,
                        style = MaterialTheme.typography.bodyLarge,
                        fontWeight = FontWeight.Medium,
                        lineHeight = 22.sp,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "As a Hospital Manager, how would you handle this?",
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // INTERACTIVE RESPONSE PANEL
            Text(
                text = "Formulate Your Administrative Response",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onBackground
            )
            Spacer(modifier = Modifier.height(8.dp))

            // Submitting Choice Options A, B, C if preset lesson
            if (lesson!!.suggestedSolutions.isNotEmpty()) {
                Text(
                    text = "Select an operational action plan option, or write your own custom response below:",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.7f),
                    modifier = Modifier.padding(bottom = 8.dp)
                )

                lesson!!.suggestedSolutions.forEach { solution ->
                    val isSelected = selectedOpt == solution.option
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp)
                            .clickable { viewModel.selectSuggestedOption(solution) }
                            .testTag("option_card_${solution.option}"),
                        shape = RoundedCornerShape(8.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = if (isSelected) MaterialTheme.colorScheme.primary.copy(alpha = 0.12f)
                            else MaterialTheme.colorScheme.surface
                        ),
                        border = BorderStroke(
                            width = 1.dp,
                            color = if (isSelected) MaterialTheme.colorScheme.primary
                            else MaterialTheme.colorScheme.outline.copy(alpha = 0.3f)
                        )
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(24.dp)
                                    .clip(CircleShape)
                                    .background(
                                        if (isSelected) MaterialTheme.colorScheme.primary
                                        else MaterialTheme.colorScheme.outline.copy(alpha = 0.2f)
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = solution.option,
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurface
                                )
                            }
                            Text(
                                text = solution.text,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))
            }

            // Write Custom Action Plan
            OutlinedTextField(
                value = userAns,
                onValueChange = { viewModel.setUserResponse(it) },
                placeholder = { Text("Draft your custom medical operations directive here... Use HHM terms for extra points!") },
                label = { Text("Custom Operational Action Plan") },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(130.dp)
                    .testTag("response_text_field"),
                shape = RoundedCornerShape(10.dp),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Text)
            )

            Spacer(modifier = Modifier.height(12.dp))

            Button(
                onClick = { viewModel.submitCustomResponse() },
                enabled = userAns.isNotBlank() && !isLoading,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("submit_response_button"),
                shape = RoundedCornerShape(10.dp)
            ) {
                if (isLoading) {
                    CircularProgressIndicator(color = Color.White, modifier = Modifier.size(24.dp))
                } else {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Check, contentDescription = "Submit")
                        Text("Submit Directive for Grading", fontWeight = FontWeight.Bold)
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // PROFESSOR'S EVALUATION CRITIQUE
            AnimatedVisibility(visible = feedback != null) {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 32.dp)
                        .testTag("critique_card"),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(2.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.6f))
                ) {
                    Column(modifier = Modifier.padding(18.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            // Circular gauge showing Score
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier
                                    .size(64.dp)
                                    .clip(CircleShape)
                                    .background(
                                        brush = Brush.radialGradient(
                                            colors = listOf(
                                                MaterialTheme.colorScheme.primary.copy(alpha = 0.2f),
                                                MaterialTheme.colorScheme.primary.copy(alpha = 0.05f)
                                            )
                                        )
                                    )
                            ) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text(
                                        text = "${score ?: 0.0f}",
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                    Text(
                                        text = "GRADE",
                                        style = MaterialTheme.typography.labelSmall,
                                        fontSize = 8.sp,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                }
                            }

                            Column {
                                Text(
                                    text = "Professor's Assessment Feedback",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = if ((score ?: 0f) >= 8.5) "✅ Operational Champion"
                                    else if ((score ?: 0f) >= 6.0) "⚠️ Compliance Warning"
                                    else "❌ High-Risk Operational Failure",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = if ((score ?: 0f) >= 8.5) MaterialTheme.colorScheme.primary
                                    else if ((score ?: 0f) >= 6.0) MaterialTheme.colorScheme.tertiary
                                    else MaterialTheme.colorScheme.error
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(14.dp))
                        HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.2f))
                        Spacer(modifier = Modifier.height(14.dp))

                        // Score progress line
                        LinearProgressIndicator(
                            progress = (score ?: 0.0f) / 10f,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(8.dp)
                                .clip(RoundedCornerShape(4.dp)),
                            color = if ((score ?: 0f) >= 8.5) MaterialTheme.colorScheme.primary
                            else if ((score ?: 0f) >= 6.0) MaterialTheme.colorScheme.tertiary
                            else MaterialTheme.colorScheme.error,
                            trackColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.15f)
                        )

                        Spacer(modifier = Modifier.height(14.dp))

                        Text(
                            text = feedback ?: "",
                            style = MaterialTheme.typography.bodyMedium,
                            lineHeight = 22.sp,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun LessonStepCard(
    stepNum: Int,
    title: String,
    content: String,
    borderColor: Color,
    emoji: String
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, borderColor)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(24.dp)
                        .background(MaterialTheme.colorScheme.secondary, RoundedCornerShape(4.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "$stepNum",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                }
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.secondary
                )
                Spacer(modifier = Modifier.weight(1f))
                Text(emoji, fontSize = 16.sp)
            }
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = content,
                style = MaterialTheme.typography.bodyMedium,
                lineHeight = 20.sp,
                color = MaterialTheme.colorScheme.onSurface
            )
        }
    }
}


// --- SCREEN 3: KPI CALCULATOR ROOM ---
@Composable
fun KpiCalculatorRoom() {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(16.dp)
            .verticalScroll(rememberScrollState())
    ) {
        Text(
            text = "📊 Professor's HHM KPI Lab",
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary
        )
        Text(
            text = "Model real-world scenario equations to evaluate operational quality, bed blockages, and accounts receivable risks.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.7f),
            modifier = Modifier.padding(bottom = 16.dp)
        )

        // KPI 1: Bed Occupancy Rate (BOR)
        var occupiedBeds by remember { mutableStateOf(85f) }
        var availableBeds by remember { mutableStateOf(100f) }
        val bor = if (availableBeds > 0) (occupiedBeds / availableBeds) * 100 else 0f

        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 8.dp)
                .testTag("bor_calculator_card"),
            shape = RoundedCornerShape(12.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = "1. Bed Occupancy Rate (BOR) Calculator",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.secondary
                )
                Spacer(modifier = Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                    Text("Occupied Beds: ${occupiedBeds.roundToInt()}", style = MaterialTheme.typography.bodyMedium)
                    Text("Total Capacity: ${availableBeds.roundToInt()}", style = MaterialTheme.typography.bodyMedium)
                }
                Slider(
                    value = occupiedBeds,
                    onValueChange = { occupiedBeds = it.coerceAtMost(availableBeds) },
                    valueRange = 0f..200f,
                    modifier = Modifier.testTag("bor_occupied_slider")
                )
                Slider(
                    value = availableBeds,
                    onValueChange = { 
                        availableBeds = it.coerceAtLeast(10f)
                        if (occupiedBeds > availableBeds) occupiedBeds = availableBeds
                    },
                    valueRange = 10f..200f,
                    modifier = Modifier.testTag("bor_capacity_slider")
                )

                Spacer(modifier = Modifier.height(8.dp))
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            color = MaterialTheme.colorScheme.secondary.copy(alpha = 0.08f),
                            shape = RoundedCornerShape(8.dp)
                        )
                        .padding(12.dp)
                ) {
                    Column {
                        Text(
                            text = "BOR = ${String.format(Locale.getDefault(), "%.1f", bor)}%",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.secondary
                        )
                        Text(
                            text = if (bor >= 90f) "🔴 EXTREME BED SHORTAGE! High Emergency Boarding Wait. Severe Risk of Nurse Burnout."
                            else if (bor >= 80f) "💚 OPTIMAL ZONE (80-89%). Maximum revenue efficiency with safe emergency buffering."
                            else if (bor >= 65f) "🟡 SUB-OPTIMAL UTILIZATION. Underutilized inpatient beds. Squeeze in electives."
                            else "🔴 REVENUE LEAKAGE! Excessive empty beds. Urgent need to boost OPD admissions.",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = if (bor in 80f..89.9f) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error,
                            modifier = Modifier.padding(top = 4.dp)
                        )
                    }
                }
            }
        }

        // KPI 2: Average Length of Stay (ALOS)
        var inpatientDays by remember { mutableStateOf(450f) }
        var discharges by remember { mutableStateOf(100f) }
        val alos = if (discharges > 0) inpatientDays / discharges else 0f

        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 8.dp)
                .testTag("alos_calculator_card"),
            shape = RoundedCornerShape(12.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = "2. Average Length of Stay (ALOS) Calculator",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
                Spacer(modifier = Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                    Text("Total Inpatient Days: ${inpatientDays.roundToInt()}", style = MaterialTheme.typography.bodyMedium)
                    Text("Discharges: ${discharges.roundToInt()}", style = MaterialTheme.typography.bodyMedium)
                }
                Slider(
                    value = inpatientDays,
                    onValueChange = { inpatientDays = it },
                    valueRange = 10f..1000f,
                    modifier = Modifier.testTag("alos_days_slider")
                )
                Slider(
                    value = discharges,
                    onValueChange = { discharges = it.coerceAtLeast(1f) },
                    valueRange = 1f..300f,
                    modifier = Modifier.testTag("alos_discharges_slider")
                )

                Spacer(modifier = Modifier.height(8.dp))
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            color = MaterialTheme.colorScheme.primary.copy(alpha = 0.08f),
                            shape = RoundedCornerShape(8.dp)
                        )
                        .padding(12.dp)
                ) {
                    Column {
                        Text(
                            text = "ALOS = ${String.format(Locale.getDefault(), "%.1f", alos)} days",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = if (alos > 7.0f) "🔴 CHRONIC DELAYS! Over-staying patient blockages. High risk of HAIs. Coordinate rapid discharges."
                            else if (alos >= 4.0f) "💚 NORMAL ACUTE CARE ZONE (4-7 days). Highly balanced and cost-efficient inpatient care."
                            else "🟡 SUPER-FAST TRANSITS. Verify readmission risks. Ensure comprehensive homecare instructions.",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = if (alos in 4.0f..7.0f) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error,
                            modifier = Modifier.padding(top = 4.dp)
                        )
                    }
                }
            }
        }

        // KPI 3: TPA Claim Rejection Rate
        var rejectedClaims by remember { mutableStateOf(15f) }
        var totalClaims by remember { mutableStateOf(100f) }
        val rejectionRate = if (totalClaims > 0) (rejectedClaims / totalClaims) * 100 else 0f

        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 8.dp)
                .testTag("tpa_calculator_card"),
            shape = RoundedCornerShape(12.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = "3. TPA Claim Rejection Rate",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.tertiary
                )
                Spacer(modifier = Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                    Text("Rejected Claims: ${rejectedClaims.roundToInt()}", style = MaterialTheme.typography.bodyMedium)
                    Text("Total Claims: ${totalClaims.roundToInt()}", style = MaterialTheme.typography.bodyMedium)
                }
                Slider(
                    value = rejectedClaims,
                    onValueChange = { rejectedClaims = it.coerceAtMost(totalClaims) },
                    valueRange = 0f..50f,
                    modifier = Modifier.testTag("tpa_rejected_slider")
                )
                Slider(
                    value = totalClaims,
                    onValueChange = { 
                        totalClaims = it.coerceAtLeast(10f)
                        if (rejectedClaims > totalClaims) rejectedClaims = totalClaims
                    },
                    valueRange = 10f..200f,
                    modifier = Modifier.testTag("tpa_total_slider")
                )

                Spacer(modifier = Modifier.height(8.dp))
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            color = MaterialTheme.colorScheme.tertiary.copy(alpha = 0.08f),
                            shape = RoundedCornerShape(8.dp)
                        )
                        .padding(12.dp)
                ) {
                    Column {
                        Text(
                            text = "Claim Rejection Rate = ${String.format(Locale.getDefault(), "%.1f", rejectionRate)}%",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.tertiary
                        )
                        Text(
                            text = if (rejectionRate > 10f) "🔴 SEVERE REVENUE LOSS! Delayed cash flow. Audit clinical pre-auth documentation."
                            else if (rejectionRate >= 4f) "⚠️ MEDIUM RISK. Review diagnostic codes. Retrain billing executives."
                            else "💚 OUTSTANDING EFFICIENCY (<4% rejections). Best-in-class Billing & RCM compliance.",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = if (rejectionRate < 4f) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error,
                            modifier = Modifier.padding(top = 4.dp)
                        )
                    }
                }
            }
        }
    }
}


// --- SCREEN 4: PROGRESS HISTORY / TRANSCRIPT ---
@Composable
fun HistoryRoom(viewModel: HospitalManagementViewModel) {
    val history by viewModel.progressHistory.collectAsStateWithLifecycle()
    val sdf = remember { SimpleDateFormat("dd MMM yyyy, HH:mm", Locale.getDefault()) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        // App header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column {
                Text(
                    text = "📜 Official Transcript",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Text(
                    text = "Your permanent record of graded operational directives.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.7f)
                )
            }
            if (history.isNotEmpty()) {
                IconButton(
                    onClick = { viewModel.clearAllHistory() },
                    modifier = Modifier.testTag("clear_history_button")
                ) {
                    Icon(Icons.Default.Delete, contentDescription = "Clear Transcript", tint = MaterialTheme.colorScheme.error)
                }
            }
        }

        if (history.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(32.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text("📖", fontSize = 64.sp)
                    Text(
                        text = "Transcript is Empty",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.7f)
                    )
                    Text(
                        text = "Go to the Classroom, read clinical lessons, and submit your Action Plans to generate official grades.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.5f),
                        textAlign = TextAlign.Center
                    )
                    Button(
                        onClick = { viewModel.navigateTo(Screen.Dashboard) },
                        modifier = Modifier.padding(top = 8.dp)
                    ) {
                        Text("Go to Classroom")
                    }
                }
            }
        } else {
            // Aggregate score metrics
            val avgScore = history.map { it.score }.average()

            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.05f)),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.2f))
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text("OVERALL ACADEMIC STANDING", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                        Text(
                            text = if (avgScore >= 9.0) "Summa Cum Laude"
                            else if (avgScore >= 8.0) "Magna Cum Laude"
                            else if (avgScore >= 7.0) "Satisfactory Operations"
                            else "Requires Improvement",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                    Column(horizontalAlignment = Alignment.End) {
                        Text("AVG GRADE", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f))
                        Text(
                            text = String.format(Locale.getDefault(), "%.2f/10", avgScore),
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.ExtraBold,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }

            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .weight(1f),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                items(history) { record ->
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("transcript_item_${record.id}"),
                        shape = RoundedCornerShape(12.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        elevation = CardDefaults.cardElevation(1.dp)
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = record.topicName,
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.secondary,
                                    modifier = Modifier.weight(1f)
                                )
                                Box(
                                    modifier = Modifier
                                        .background(
                                            color = MaterialTheme.colorScheme.primary.copy(alpha = 0.1f),
                                            shape = RoundedCornerShape(6.dp)
                                        )
                                        .padding(horizontal = 8.dp, vertical = 4.dp)
                                ) {
                                    Text(
                                        text = "${record.score}/10",
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                }
                            }
                            Text(
                                text = sdf.format(Date(record.timestamp)),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.4f),
                                modifier = Modifier.padding(vertical = 4.dp)
                            )
                            HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.1f), modifier = Modifier.padding(vertical = 8.dp))
                            Text(
                                text = "Your Directive:",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
                            )
                            Text(
                                text = record.userResponse,
                                style = MaterialTheme.typography.bodySmall,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.padding(bottom = 8.dp)
                            )
                            Text(
                                text = "Professor's Assessment:",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Text(
                                text = record.feedback,
                                style = MaterialTheme.typography.bodySmall,
                                maxLines = 3,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }
        }
    }
}
