package com.example

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.animation.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.Decision
import com.example.ui.theme.*
import com.example.viewmodel.DecisionViewModel
import com.example.viewmodel.DecisionViewModelFactory

class MainActivity : ComponentActivity() {
    private val viewModel: DecisionViewModel by viewModels {
        DecisionViewModelFactory(application)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MyApplicationTheme {
                MainScreen(viewModel = viewModel)
            }
        }
    }
}

@Composable
fun MainScreen(viewModel: DecisionViewModel) {
    var currentTab by remember { mutableStateOf("forge") }
    val activeDecision by viewModel.activeDecision.collectAsStateWithLifecycle()
    val stage by viewModel.currentStage.collectAsStateWithLifecycle()

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = OffWhite,
        bottomBar = {
            BottomNavigationBar(currentTab = currentTab, onTabSelected = { tab ->
                currentTab = tab
            })
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(OffWhite)
        ) {
            Column(modifier = Modifier.fillMaxSize()) {
                HeaderBar(
                    activeDecisionTitle = activeDecision?.title,
                    stage = stage,
                    onExitActive = { viewModel.clearActiveDecision() }
                )

                AnimatedContent(
                    targetState = currentTab,
                    transitionSpec = {
                        fadeIn() togetherWith fadeOut()
                    },
                    modifier = Modifier.weight(1f),
                    label = "TabTransition"
                ) { targetTab ->
                    when (targetTab) {
                        "forge" -> ForgeWorkspaceTab(viewModel)
                        "vault" -> VaultTab(viewModel)
                        "coach" -> AICoachTab(viewModel)
                        "premium" -> PremiumTab(viewModel)
                    }
                }
            }
        }
    }
}

@Composable
fun HeaderBar(
    activeDecisionTitle: String?,
    stage: Int,
    onExitActive: () -> Unit
) {
    val headerBg = if (ThemeConfig.isDarkMode) Color(0xFF1E1F22) else Color(0xFF2C2F33)
    val headerText = Color.White
    val headerLabel = Color(0xFFA3A9B0)

    Surface(
        modifier = Modifier.fillMaxWidth(),
        color = headerBg,
        tonalElevation = 8.dp
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 20.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(24.dp)
                            .border(BorderStroke(1.dp, Color(0x80FFFFFF)), RoundedCornerShape(4.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "DF",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = headerText
                        )
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "DECISION FORGE",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = headerText,
                        letterSpacing = 1.sp
                    )
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    IconButton(
                        onClick = { ThemeConfig.isDarkMode = !ThemeConfig.isDarkMode },
                        modifier = Modifier.size(32.dp)
                    ) {
                        Text(
                            text = if (ThemeConfig.isDarkMode) "☀️" else "🌙",
                            fontSize = 16.sp
                        )
                    }

                    if (activeDecisionTitle != null) {
                        Button(
                            onClick = onExitActive,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Color(0x22FFFFFF),
                                contentColor = headerText
                            ),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 2.dp),
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier.height(28.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Close,
                                contentDescription = "Close workspace",
                                modifier = Modifier.size(14.dp),
                                tint = headerText
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Exit", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }
                    } else {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(8.dp)
                                    .clip(CircleShape)
                                    .background(FieryOrange)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "ARCHITECT ACTIVE",
                                fontSize = 10.sp,
                                color = headerLabel,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 0.5.sp
                            )
                        }
                    }
                }
            }

            if (activeDecisionTitle != null) {
                Spacer(modifier = Modifier.height(14.dp))
                Text(
                    text = "CURRENT FRAMEWORK STAGE",
                    fontSize = 10.sp,
                    color = headerLabel,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.5.sp
                )
                Spacer(modifier = Modifier.height(2.dp))
                val stageName = when (stage) {
                    1 -> "01. Awareness"
                    2 -> "02. Ownership"
                    3 -> "03. Vision"
                    4 -> "04. Decision"
                    5 -> "05. Alignment"
                    else -> "03. Vision"
                }
                Text(
                    text = stageName,
                    fontSize = 28.sp,
                    fontWeight = FontWeight.Light,
                    color = headerText,
                    letterSpacing = 0.5.sp
                )
            }
        }
    }
}

@Composable
fun BottomNavigationBar(
    currentTab: String,
    onTabSelected: (String) -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .navigationBarsPadding(),
        color = PureWhite,
        tonalElevation = 4.dp,
        border = BorderStroke(1.dp, Color(0x0C000000))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 8.dp),
            horizontalArrangement = Arrangement.SpaceAround,
            verticalAlignment = Alignment.CenterVertically
        ) {
            val items = listOf(
                Triple("forge", "Forge", Icons.Default.Build),
                Triple("vault", "Vault", Icons.Default.List),
                Triple("coach", "AI Coach", Icons.Default.Check),
                Triple("premium", "Hub", Icons.Default.Settings)
            )

            items.forEach { (tabId, label, icon) ->
                val isSelected = currentTab == tabId
                Column(
                    modifier = Modifier
                        .clickable { onTabSelected(tabId) }
                        .padding(horizontal = 12.dp, vertical = 4.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = label,
                        tint = if (isSelected) FieryOrange else DeepCharcoal.copy(alpha = 0.4f),
                        modifier = Modifier
                            .size(24.dp)
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = label.uppercase(),
                        fontSize = 8.sp,
                        color = if (isSelected) FieryOrange else DeepCharcoal.copy(alpha = 0.4f),
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 0.5.sp
                    )
                }
            }
        }
    }
}

// ---------------- TAB 1: WORKSPACE ----------------

@Composable
fun ForgeWorkspaceTab(viewModel: DecisionViewModel) {
    val activeDecision by viewModel.activeDecision.collectAsStateWithLifecycle()
    val scrollState = rememberScrollState()
    val context = LocalContext.current

    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        if (activeDecision == null) {
            var newTitle by remember { mutableStateOf("") }
            var showHeroJoinDialog by remember { mutableStateOf(false) }
            var heroUserEmail by remember { mutableStateOf("HectorVerdugoJr@gmail.com") }
            
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(scrollState),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Text(
                    text = "STOP OVERTHINKING:",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = FieryOrange,
                    letterSpacing = 2.sp
                )
                
                Spacer(modifier = Modifier.height(4.dp))
                
                Text(
                    text = "Make Clear Decisions Fast",
                    fontSize = 26.sp,
                    fontWeight = FontWeight.Light,
                    color = DeepCharcoal,
                    textAlign = TextAlign.Center,
                    lineHeight = 32.sp
                )
                
                Spacer(modifier = Modifier.height(16.dp))

                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 8.dp),
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.dp, Color(0x0C000000)),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.img_decision_forge),
                        contentDescription = "Decision Forge Mockup",
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(200.dp),
                        contentScale = ContentScale.Crop
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                Button(
                    onClick = { showHeroJoinDialog = true },
                    colors = ButtonDefaults.buttonColors(containerColor = FieryOrange, contentColor = PureWhite),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.padding(bottom = 16.dp)
                ) {
                    Icon(imageVector = Icons.Default.Star, contentDescription = "Join Waitlist", modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Join the Waitlist", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                }
                
                Text(
                    text = "A no-fluff, 5-step framework to cut through indecision and choose with confidence—backed by real science, not hype.",
                    fontSize = 13.sp,
                    color = DeepCharcoal.copy(alpha = 0.7f),
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(horizontal = 8.dp),
                    lineHeight = 18.sp
                )

                Spacer(modifier = Modifier.height(24.dp))

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = PureWhite),
                    border = BorderStroke(1.dp, Color(0x0C000000))
                ) {
                    Column(modifier = Modifier.padding(18.dp)) {
                        Text(
                            text = "What high-stakes decision are you facing?",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            color = DeepCharcoal
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "Examples: Switching careers, relocating, resource investments",
                            fontSize = 12.sp,
                            color = SteelGray
                        )
                        Spacer(modifier = Modifier.height(12.dp))

                        OutlinedTextField(
                            value = newTitle,
                            onValueChange = { newTitle = it },
                            placeholder = { Text("e.g. Switch careers to Software Engineer", color = SteelGray, fontSize = 13.sp) },
                            textStyle = TextStyle(color = DeepCharcoal, fontSize = 13.sp),
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true,
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedTextColor = DeepCharcoal,
                                unfocusedTextColor = DeepCharcoal,
                                focusedBorderColor = FieryOrange,
                                unfocusedBorderColor = SteelGray.copy(alpha = 0.3f),
                                focusedContainerColor = OffWhite,
                                unfocusedContainerColor = OffWhite
                            )
                        )

                        Spacer(modifier = Modifier.height(20.dp))

                        Button(
                            onClick = {
                                if (newTitle.isNotBlank()) {
                                    viewModel.startNewDecision(newTitle)
                                }
                            },
                            enabled = newTitle.isNotBlank(),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = FieryOrange,
                                contentColor = PureWhite,
                                disabledContainerColor = SteelGray.copy(alpha = 0.3f)
                            ),
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text(
                                "Enter the Decision Forge",
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(20.dp))

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = PureWhite),
                    border = BorderStroke(1.dp, Color(0x0C000000))
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        Icon(
                            imageVector = Icons.Default.Info,
                            contentDescription = "Blueprint Info",
                            tint = FieryOrange,
                            modifier = Modifier.size(24.dp)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text(
                                text = "Pre-Mortem Gary Klein Method",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = DeepCharcoal
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = "Assume the decision failed completely. Move backward to inspect threats, calibrate overconfidence biases, and formulate real safeguards.",
                                fontSize = 11.sp,
                                color = DeepCharcoal.copy(alpha = 0.7f),
                                lineHeight = 16.sp
                            )
                        }
                    }
                }
            }

            if (showHeroJoinDialog) {
                AlertDialog(
                    onDismissRequest = { showHeroJoinDialog = false },
                    containerColor = PureWhite,
                    title = { Text("Secure Your Waitlist Slot", color = DeepCharcoal, fontWeight = FontWeight.Bold) },
                    text = {
                        Column {
                            Text("Enter your email address to lock in strategic pre-order bonuses:", fontSize = 12.sp, color = DeepCharcoal.copy(alpha = 0.7f))
                            Spacer(modifier = Modifier.height(10.dp))
                            OutlinedTextField(
                                value = heroUserEmail,
                                onValueChange = { heroUserEmail = it },
                                placeholder = { Text("e.g. user@domain.com", color = SteelGray) },
                                textStyle = TextStyle(color = DeepCharcoal),
                                modifier = Modifier.fillMaxWidth(),
                                singleLine = true,
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedTextColor = DeepCharcoal,
                                    unfocusedTextColor = DeepCharcoal,
                                    focusedBorderColor = FieryOrange,
                                    unfocusedBorderColor = SteelGray.copy(alpha = 0.3f),
                                    focusedContainerColor = OffWhite,
                                    unfocusedContainerColor = OffWhite
                                )
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = "Mailchimp and Stripe mock pipelines are active. By confirming below, you will receive priority alerts.",
                                fontSize = 11.sp,
                                color = SteelGray
                            )
                        }
                    },
                    confirmButton = {
                        Button(
                            onClick = {
                                showHeroJoinDialog = false
                                Toast.makeText(context, "Confirmed for $heroUserEmail! Mailchimp slot reserved.", Toast.LENGTH_LONG).show()
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = FieryOrange),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text("Confirm slot")
                        }
                    },
                    dismissButton = {
                        TextButton(onClick = { showHeroJoinDialog = false }, colors = ButtonDefaults.textButtonColors(contentColor = SteelGray)) {
                            Text("Cancel")
                        }
                    }
                )
            }
        } else {
            val decisionInstance = activeDecision!!
            val stage by viewModel.currentStage.collectAsStateWithLifecycle()

            if (decisionInstance.isCompleted) {
                DecisionResultsView(decision = decisionInstance, viewModel = viewModel)
            } else {
                DecisionForgeWizard(decision = decisionInstance, stage = stage, viewModel = viewModel)
            }
        }
    }
}

@Composable
fun DecisionForgeWizard(
    decision: Decision,
    stage: Int,
    viewModel: DecisionViewModel
) {
    val scrollState = rememberScrollState()

    Column(modifier = Modifier.fillMaxSize()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            val stages = listOf("Awareness", "Ownership", "Vision", "Decision", "Alignment")
            stages.forEachIndexed { index, name ->
                val num = index + 1
                val isCurrent = num == stage
                val isDone = num < stage
                
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.weight(1f)
                ) {
                    Box(
                        modifier = Modifier
                            .size(28.dp)
                            .clip(CircleShape)
                            .background(
                                if (isCurrent) FieryOrange 
                                else if (isDone) MintGreen 
                                else OffWhite
                            )
                            .border(
                                width = if (isCurrent) 4.dp else 1.dp,
                                color = if (isCurrent) Color(0x33F28C38) else if (isDone) Color.Transparent else SteelGray.copy(alpha = 0.3f),
                                shape = CircleShape
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        if (isDone) {
                            Icon(
                                imageVector = Icons.Default.Check,
                                contentDescription = "Done",
                                tint = PureWhite,
                                modifier = Modifier.size(14.dp)
                            )
                        } else {
                            Text(
                                text = "$num",
                                color = if (isCurrent) PureWhite else SteelGray,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = name,
                        fontSize = 8.sp,
                        color = if (isCurrent) FieryOrange else if (isDone) MintGreen else SteelGray,
                        maxLines = 1,
                        fontWeight = if (isCurrent) FontWeight.Bold else FontWeight.Normal
                    )
                }
            }
        }

        Divider(color = Color(0x0C000000), thickness = 1.dp, modifier = Modifier.padding(vertical = 4.dp))

        Card(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = PureWhite),
            border = BorderStroke(1.dp, Color(0x0C000000))
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp)
                    .verticalScroll(scrollState)
            ) {
                when (stage) {
                    1 -> {
                        Text(
                            text = "Stage 1: Awareness facts",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = FieryOrange
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Extract key variables. What are the base facts, resource limits, and real constraints driving this choice?",
                            fontSize = 12.sp,
                            color = DeepCharcoal.copy(alpha = 0.7f),
                            lineHeight = 18.sp
                        )
                        
                        Spacer(modifier = Modifier.height(16.dp))

                        var factsState by remember { mutableStateOf(decision.stage1Facts) }
                        
                        OutlinedTextField(
                            value = factsState,
                            onValueChange = { 
                                factsState = it
                                viewModel.updateActiveStageData(facts = it)
                            },
                            placeholder = { 
                                Text(
                                    "State constraints objectively. e.g.\n- Cash runway of $10k available\n- Deadline of Nov 1st to land any contract\n- Commitment of 20 hours/week max.",
                                    color = SteelGray,
                                    fontSize = 12.sp
                                ) 
                            },
                            textStyle = TextStyle(color = DeepCharcoal, fontSize = 13.sp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(200.dp),
                            maxLines = 10,
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedTextColor = DeepCharcoal,
                                unfocusedTextColor = DeepCharcoal,
                                focusedBorderColor = FieryOrange,
                                unfocusedBorderColor = SteelGray.copy(alpha = 0.3f),
                                focusedContainerColor = OffWhite,
                                unfocusedContainerColor = OffWhite
                            )
                        )
                    }
                    2 -> {
                        Text(
                            text = "Stage 2: Ownership control boundaries",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = FieryOrange
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Extreme responsibility. Draw clear lines between what is inside your circle of direct influence vs external elements you must simply absorb.",
                            fontSize = 12.sp,
                            color = DeepCharcoal.copy(alpha = 0.7f),
                            lineHeight = 18.sp
                        )

                        Spacer(modifier = Modifier.height(14.dp))
                        
                        var controlState by remember { mutableStateOf(decision.stage2Control) }
                        var noControlState by remember { mutableStateOf(decision.stage2NoControl) }

                        Text("Strictly in My Control:", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = DeepCharcoal)
                        Spacer(modifier = Modifier.height(4.dp))
                        OutlinedTextField(
                            value = controlState,
                            onValueChange = { 
                                controlState = it
                                viewModel.updateActiveStageData(control = it)
                            },
                            placeholder = { Text("e.g. Daily coding blocks, resume submission ratios, physical activity.", color = SteelGray, fontSize = 12.sp) },
                            textStyle = TextStyle(color = DeepCharcoal, fontSize = 13.sp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(100.dp),
                            maxLines = 5,
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedTextColor = DeepCharcoal,
                                unfocusedTextColor = DeepCharcoal,
                                focusedBorderColor = FieryOrange,
                                unfocusedBorderColor = SteelGray.copy(alpha = 0.3f),
                                focusedContainerColor = OffWhite,
                                unfocusedContainerColor = OffWhite
                            )
                        )

                        Spacer(modifier = Modifier.height(14.dp))

                        Text("Completely Outside My Control:", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = DeepCharcoal)
                        Spacer(modifier = Modifier.height(4.dp))
                        OutlinedTextField(
                            value = noControlState,
                            onValueChange = { 
                                noControlState = it
                                viewModel.updateActiveStageData(noControl = it)
                            },
                            placeholder = { Text("e.g. Interest rates, employer callbacks, market recessions.", color = SteelGray, fontSize = 12.sp) },
                            textStyle = TextStyle(color = DeepCharcoal, fontSize = 13.sp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(100.dp),
                            maxLines = 5,
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedTextColor = DeepCharcoal,
                                unfocusedTextColor = DeepCharcoal,
                                focusedBorderColor = FieryOrange,
                                unfocusedBorderColor = SteelGray.copy(alpha = 0.3f),
                                focusedContainerColor = OffWhite,
                                unfocusedContainerColor = OffWhite
                            )
                        )
                    }
                    3 -> {
                        Text(
                            text = "Stage 3: Vision metrics",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = FieryOrange
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Frame the ideal success criteria clearly without self-vague restrictions.",
                            fontSize = 12.sp,
                            color = DeepCharcoal.copy(alpha = 0.7f),
                            lineHeight = 18.sp
                        )

                        Spacer(modifier = Modifier.height(14.dp))

                        var visionState by remember { mutableStateOf(decision.stage3VisionScenario) }
                        var timelineState by remember { mutableStateOf(decision.stage3Timeline) }

                        Text("Ideal Scenario Details:", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = DeepCharcoal)
                        Spacer(modifier = Modifier.height(4.dp))
                        OutlinedTextField(
                            value = visionState,
                            onValueChange = { 
                                visionState = it
                                viewModel.updateActiveStageData(vision = it)
                            },
                            placeholder = { Text("e.g. Work from home as an Android Dev, earning $80k sustainably.", color = SteelGray, fontSize = 12.sp) },
                            textStyle = TextStyle(color = DeepCharcoal, fontSize = 13.sp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(100.dp),
                            maxLines = 5,
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedTextColor = DeepCharcoal,
                                unfocusedTextColor = DeepCharcoal,
                                focusedBorderColor = FieryOrange,
                                unfocusedBorderColor = SteelGray.copy(alpha = 0.3f),
                                focusedContainerColor = OffWhite,
                                unfocusedContainerColor = OffWhite
                            )
                        )

                        Spacer(modifier = Modifier.height(14.dp))

                        Text("Target Timeline:", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = DeepCharcoal)
                        Spacer(modifier = Modifier.height(4.dp))
                        OutlinedTextField(
                            value = timelineState,
                            onValueChange = { 
                                timelineState = it
                                viewModel.updateActiveStageData(timeline = it)
                            },
                            placeholder = { Text("e.g. Within 12 months (By December 2026)", color = SteelGray, fontSize = 12.sp) },
                            textStyle = TextStyle(color = DeepCharcoal, fontSize = 13.sp),
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true,
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedTextColor = DeepCharcoal,
                                unfocusedTextColor = DeepCharcoal,
                                focusedBorderColor = FieryOrange,
                                unfocusedBorderColor = SteelGray.copy(alpha = 0.3f),
                                focusedContainerColor = OffWhite,
                                unfocusedContainerColor = OffWhite
                            )
                        )
                    }
                    4 -> {
                        Text(
                            text = "Stage 4: Decision backup shield",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = FieryOrange
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Detail the chosen path contrasting with a secure structural fallback.",
                            fontSize = 12.sp,
                            color = DeepCharcoal.copy(alpha = 0.7f),
                            lineHeight = 18.sp
                        )

                        Spacer(modifier = Modifier.height(14.dp))

                        var primaryState by remember { mutableStateOf(decision.stage4PrimaryOption) }
                        var backupState by remember { mutableStateOf(decision.stage4BackupOption) }

                        Text("Primary Chosen Blueprint:", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = DeepCharcoal)
                        Spacer(modifier = Modifier.height(4.dp))
                        OutlinedTextField(
                            value = primaryState,
                            onValueChange = { 
                                primaryState = it
                                viewModel.updateActiveStageData(primary = it)
                            },
                            placeholder = { Text("e.g. Quit current job, commit full-time to study and portfolios.", color = SteelGray, fontSize = 12.sp) },
                            textStyle = TextStyle(color = DeepCharcoal, fontSize = 13.sp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(100.dp),
                            maxLines = 5,
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedTextColor = DeepCharcoal,
                                unfocusedTextColor = DeepCharcoal,
                                focusedBorderColor = FieryOrange,
                                unfocusedBorderColor = SteelGray.copy(alpha = 0.3f),
                                focusedContainerColor = OffWhite,
                                unfocusedContainerColor = OffWhite
                            )
                        )

                        Spacer(modifier = Modifier.height(14.dp))

                        Text("Fallback Safeguard (If Primary fails):", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = DeepCharcoal)
                        Spacer(modifier = Modifier.height(4.dp))
                        OutlinedTextField(
                            value = backupState,
                            onValueChange = { 
                                backupState = it
                                viewModel.updateActiveStageData(backup = it)
                            },
                            placeholder = { Text("e.g. Freelance consulting, fallback to part-time HR advisory.", color = SteelGray, fontSize = 12.sp) },
                            textStyle = TextStyle(color = DeepCharcoal, fontSize = 13.sp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(100.dp),
                            maxLines = 5,
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedTextColor = DeepCharcoal,
                                unfocusedTextColor = DeepCharcoal,
                                focusedBorderColor = FieryOrange,
                                unfocusedBorderColor = SteelGray.copy(alpha = 0.3f),
                                focusedContainerColor = OffWhite,
                                unfocusedContainerColor = OffWhite
                            )
                        )
                    }
                    5 -> {
                        Text(
                            text = "Stage 5: Alignment action list",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = FieryOrange
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Translate into immediate action and inspect how this matches your highest intrinsic values.",
                            fontSize = 12.sp,
                            color = DeepCharcoal.copy(alpha = 0.7f),
                            lineHeight = 18.sp
                        )

                        Spacer(modifier = Modifier.height(14.dp))

                        var actionsState by remember { mutableStateOf(decision.stage5Actions) }
                        var valuesState by remember { mutableStateOf(decision.stage5Values) }

                        Text("3 Action Steps I Can Launch TODAY:", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = DeepCharcoal)
                        Spacer(modifier = Modifier.height(4.dp))
                        OutlinedTextField(
                            value = actionsState,
                            onValueChange = { 
                                actionsState = it
                                viewModel.updateActiveStageData(actions = it)
                            },
                            placeholder = { Text("e.g. 1. Draft Kotlin plan, 2. Tell current boss, 3. Block schedule.", color = SteelGray, fontSize = 12.sp) },
                            textStyle = TextStyle(color = DeepCharcoal, fontSize = 13.sp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(100.dp),
                            maxLines = 5,
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedTextColor = DeepCharcoal,
                                unfocusedTextColor = DeepCharcoal,
                                focusedBorderColor = FieryOrange,
                                unfocusedBorderColor = SteelGray.copy(alpha = 0.3f),
                                focusedContainerColor = OffWhite,
                                unfocusedContainerColor = OffWhite
                            )
                        )

                        Spacer(modifier = Modifier.height(14.dp))

                        Text("Core Values This choice Honours:", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = DeepCharcoal)
                        Spacer(modifier = Modifier.height(4.dp))
                        OutlinedTextField(
                            value = valuesState,
                            onValueChange = { 
                                valuesState = it
                                viewModel.updateActiveStageData(values = it)
                            },
                            placeholder = { Text("e.g. Independence, constant growth, long-term creativity.", color = SteelGray, fontSize = 12.sp) },
                            textStyle = TextStyle(color = DeepCharcoal, fontSize = 13.sp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(80.dp),
                            maxLines = 4,
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedTextColor = DeepCharcoal,
                                unfocusedTextColor = DeepCharcoal,
                                focusedBorderColor = FieryOrange,
                                unfocusedBorderColor = SteelGray.copy(alpha = 0.3f),
                                focusedContainerColor = OffWhite,
                                unfocusedContainerColor = OffWhite
                            )
                        )
                    }
                }

                Spacer(modifier = Modifier.height(20.dp))
                Divider(color = Color(0x0C000000), thickness = 1.dp)
                Spacer(modifier = Modifier.height(16.dp))

                val stageAnalysis by viewModel.stageAnalysis.collectAsStateWithLifecycle()
                val isStageAnalyzing by viewModel.isStageAnalyzing.collectAsStateWithLifecycle()
                val isStageInputReady = decision.isStageCompleted(stage)

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(if (ThemeConfig.isDarkMode) Color(0xFF232428) else OffWhite, RoundedCornerShape(12.dp))
                        .padding(14.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "STAGE COGNITIVE AUDIT",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = FieryOrange,
                                letterSpacing = 1.sp
                            )
                            Text(
                                text = "Pre-flight bias & regret checking",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = DeepCharcoal
                            )
                        }
                        
                        if (isStageAnalyzing) {
                            CircularProgressIndicator(modifier = Modifier.size(16.dp), color = FieryOrange, strokeWidth = 2.dp)
                        } else if (isStageInputReady) {
                            Button(
                                onClick = { viewModel.triggerStageAnalysis() },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = FieryOrange,
                                    contentColor = PureWhite
                                ),
                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 2.dp),
                                shape = RoundedCornerShape(8.dp),
                                modifier = Modifier.height(28.dp)
                            ) {
                                Text("Scan Inputs", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }

                    if (!isStageInputReady) {
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "🔒 Finish writing your answers for this stage to unlock real-time pre-flight AI bias scanning.",
                            fontSize = 11.sp,
                            color = SteelGray,
                            fontWeight = FontWeight.Medium
                        )
                    } else if (stageAnalysis != null && stageAnalysis?.stage == stage) {
                        val analysis = stageAnalysis!!
                        Spacer(modifier = Modifier.height(12.dp))
                        
                        // Feedback banner
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(FieryOrange.copy(alpha = 0.1f), RoundedCornerShape(8.dp))
                                .border(BorderStroke(1.dp, FieryOrange.copy(alpha = 0.25f)), RoundedCornerShape(8.dp))
                                .padding(10.dp)
                        ) {
                            Text(
                                text = "💡 Coach advice: " + analysis.feedback,
                                fontSize = 11.sp,
                                color = DeepCharcoal,
                                fontWeight = FontWeight.Medium,
                                lineHeight = 15.sp
                            )
                        }

                        // Biases List
                        if (analysis.biases.isNotEmpty()) {
                            Spacer(modifier = Modifier.height(10.dp))
                            Text(
                                text = "DETECTED COGNITIVE BIASES",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = SteelGray,
                                letterSpacing = 0.5.sp
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            analysis.biases.forEach { bias ->
                                Card(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 4.dp),
                                    colors = CardDefaults.cardColors(containerColor = if (ThemeConfig.isDarkMode) Color(0xFF2B2D31) else PureWhite),
                                    border = BorderStroke(1.dp, WarningRed.copy(alpha = 0.2f)),
                                    shape = RoundedCornerShape(8.dp)
                                ) {
                                    Column(modifier = Modifier.padding(10.dp)) {
                                        Text(
                                            text = bias.name,
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = WarningRed
                                        )
                                        Spacer(modifier = Modifier.height(2.dp))
                                        Text(
                                            text = bias.description,
                                            fontSize = 11.sp,
                                            color = DeepCharcoal,
                                            lineHeight = 15.sp
                                        )
                                        Spacer(modifier = Modifier.height(6.dp))
                                        Text(
                                            text = "🛡️ Prescription remedy:",
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = MintGreen
                                        )
                                        Text(
                                            text = bias.remedy,
                                            fontSize = 11.sp,
                                            color = DeepCharcoal,
                                            lineHeight = 15.sp
                                        )
                                    }
                                }
                            }
                        }

                        // Regret Scenarios List
                        if (analysis.regretScenarios.isNotEmpty()) {
                            Spacer(modifier = Modifier.height(10.dp))
                            Text(
                                text = "REGRET MINIMIZATION SCENARIOS",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = SteelGray,
                                letterSpacing = 0.5.sp
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            analysis.regretScenarios.forEach { scenario ->
                                Card(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 4.dp),
                                    colors = CardDefaults.cardColors(containerColor = if (ThemeConfig.isDarkMode) Color(0xFF2B2D31) else PureWhite),
                                    border = BorderStroke(1.dp, FieryOrange.copy(alpha = 0.2f)),
                                    shape = RoundedCornerShape(8.dp)
                                ) {
                                    Column(modifier = Modifier.padding(10.dp)) {
                                        Text(
                                            text = "⚠️ Potential Failure Scenario",
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = FieryOrange
                                        )
                                        Spacer(modifier = Modifier.height(2.dp))
                                        Text(
                                            text = scenario.danger,
                                            fontSize = 11.sp,
                                            color = DeepCharcoal,
                                            lineHeight = 15.sp
                                        )
                                        Spacer(modifier = Modifier.height(6.dp))
                                        Text(
                                            text = "🛡️ Mitigation Strategy:",
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = DeepCharcoal
                                        )
                                        Text(
                                            text = scenario.mitigation,
                                            fontSize = 11.sp,
                                            color = DeepCharcoal,
                                            lineHeight = 15.sp
                                        )
                                    }
                                }
                            }
                        }
                    } else if (isStageInputReady && !isStageAnalyzing) {
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "Answers are looking fully detailed! Click 'Scan Inputs' above to request AI analysis for hidden cognitive traps before forging.",
                            fontSize = 11.sp,
                            color = SteelGray,
                            lineHeight = 15.sp
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Button(
                onClick = { viewModel.prevStage() },
                enabled = stage > 1,
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color(0x33FFFFFF),
                    disabledContainerColor = Color(0x11FFFFFF),
                    contentColor = DeepCharcoal,
                    disabledContentColor = SteelGray
                ),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.width(100.dp)
            ) {
                Icon(imageVector = Icons.Default.ArrowBack, contentDescription = "Prev", modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text("Back", fontSize = 12.sp)
            }

            if (stage < 5) {
                Button(
                    onClick = { viewModel.nextStage() },
                    enabled = decision.isStageCompleted(stage),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = FieryOrange,
                        disabledContainerColor = SteelGray,
                        contentColor = PureWhite
                    ),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.width(120.dp)
                ) {
                    Text("Next", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.width(4.dp))
                    Icon(imageVector = Icons.Default.ArrowForward, contentDescription = "Next", modifier = Modifier.size(16.dp))
                }
            } else {
                val formsComplete = decision.isStageCompleted(1) &&
                        decision.isStageCompleted(2) &&
                        decision.isStageCompleted(3) &&
                        decision.isStageCompleted(4) &&
                        decision.isStageCompleted(5)

                if (decision.isAnalyzing) {
                    Button(
                        onClick = {},
                        enabled = false,
                        colors = ButtonDefaults.buttonColors(containerColor = OffWhite),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp, color = FieryOrange)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Forging", fontSize = 12.sp, color = FieryOrange)
                    }
                } else {
                    Button(
                        onClick = { viewModel.triggerAiAnalysis() },
                        enabled = formsComplete,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = FieryOrange,
                            disabledContainerColor = SteelGray,
                            contentColor = PureWhite
                        ),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Icon(imageVector = Icons.Default.PlayArrow, contentDescription = "Forge", modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Audit", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@Composable
fun DecisionResultsView(decision: Decision, viewModel: DecisionViewModel) {
    val scrollState = rememberScrollState()
    val context = LocalContext.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(scrollState)
    ) {
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = PureWhite),
            border = BorderStroke(1.dp, Color(0x0C000000))
        ) {
            Column(
                modifier = Modifier
                    .padding(16.dp)
                    .fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "FORGE ANALYSIS COMPLETE",
                    fontWeight = FontWeight.Bold,
                    fontSize = 11.sp,
                    color = FieryOrange,
                    letterSpacing = 2.sp
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = decision.title,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 20.sp,
                    color = DeepCharcoal,
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(18.dp))

                Box(contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(
                        progress = decision.regretScore.toFloat() / 100f,
                        modifier = Modifier.size(130.dp),
                        strokeWidth = 10.dp,
                        color = when {
                            decision.regretScore < 35 -> MintGreen
                            decision.regretScore < 65 -> FieryOrange
                            else -> WarningRed
                        },
                        trackColor = OffWhite
                    )

                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = "${decision.regretScore}%",
                            fontSize = 32.sp,
                            fontWeight = FontWeight.Black,
                            color = DeepCharcoal
                        )
                        Text(
                            text = "REGRET RISK",
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Bold,
                            color = SteelGray
                        )
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                Text(
                    text = when {
                        decision.regretScore < 35 -> "Excellent risk profile. Safely buffered. Action steps are highly aligned."
                        decision.regretScore < 65 -> "Moderate oversight detected. Some cognitive biases are present. Check guidelines."
                        else -> "High danger predicted. Fallbacks are unstable relative to timeline pressure."
                    },
                    fontSize = 12.sp,
                    color = DeepCharcoal.copy(alpha = 0.7f),
                    textAlign = TextAlign.Center,
                    fontWeight = FontWeight.Medium,
                    modifier = Modifier.padding(horizontal = 10.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = "AI Cognitive Bias Audits",
            fontSize = 15.sp,
            fontWeight = FontWeight.Bold,
            color = DeepCharcoal,
            modifier = Modifier.padding(bottom = 6.dp)
        )
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = PureWhite),
            border = BorderStroke(1.dp, Color(0x0C000000))
        ) {
            Column(modifier = Modifier.padding(14.dp)) {
                if (decision.aiBiasCheck.trim().isNotBlank()) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(SteelGray.copy(alpha = 0.05f), RoundedCornerShape(12.dp))
                            .border(BorderStroke(1.dp, SteelGray.copy(alpha = 0.2f)), RoundedCornerShape(12.dp))
                            .padding(12.dp)
                    ) {
                        Text(
                            text = decision.aiBiasCheck.replace("**", "").replace("*", ""),
                            fontSize = 12.sp,
                            color = DeepCharcoal.copy(alpha = 0.85f),
                            lineHeight = 18.sp
                        )
                    }
                } else {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(imageVector = Icons.Default.Warning, contentDescription = "Calibration", tint = FieryOrange)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("No specific bias check logged from AI server fallback.", color = DeepCharcoal.copy(alpha = 0.7f), fontSize = 12.sp)
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = "AI Pre-Mortem Mitigations",
            fontSize = 15.sp,
            fontWeight = FontWeight.Bold,
            color = DeepCharcoal,
            modifier = Modifier.padding(bottom = 6.dp)
        )
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = PureWhite),
            border = BorderStroke(1.dp, Color(0x0C000000))
        ) {
            Column(modifier = Modifier.padding(14.dp)) {
                if (decision.aiRegretScenarios.trim().isNotBlank()) {
                    Text(
                        text = decision.aiRegretScenarios.replace("**", "").replace("*", ""),
                        fontSize = 12.sp,
                        color = DeepCharcoal.copy(alpha = 0.85f),
                        lineHeight = 18.sp
                    )
                } else {
                    Text("Self-assess mitigations loaded statically inside layout instructions.", color = DeepCharcoal.copy(alpha = 0.7f), fontSize = 12.sp)
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedButton(
                onClick = {
                    val formatted = buildString {
                        appendLine("=== DECISION FORGE STRATEGIC BLUEPRINT ===")
                        appendLine("Goal: ${decision.title}")
                        appendLine("Regret Risk index: ${decision.regretScore}%")
                        appendLine("Awareness stage: ${decision.stage1Facts}")
                        appendLine("Ownership stage: ${decision.stage2Control}")
                        appendLine("Vision stage: ${decision.stage3VisionScenario}")
                        appendLine("Decision Choice: ${decision.stage4PrimaryOption}")
                        appendLine("Backup Shield: ${decision.stage4BackupOption}")
                        appendLine("Aligned Actions: ${decision.stage5Actions}")
                        appendLine("Cognitive biases flagged:\n${decision.aiBiasCheck}")
                        appendLine("Regret minimization scenarios:\n${decision.aiRegretScenarios}")
                    }
                    val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                    val clip = ClipData.newPlainText("Decision Forge Blueprint", formatted)
                    clipboard.setPrimaryClip(clip)
                    Toast.makeText(context, "Log copied to clipboard!", Toast.LENGTH_SHORT).show()
                },
                modifier = Modifier.weight(1f),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = FieryOrange),
                border = BorderStroke(1.dp, FieryOrange),
                shape = RoundedCornerShape(12.dp)
            ) {
                Icon(imageVector = Icons.Default.Share, contentDescription = "Export Text", modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Export Text", fontSize = 13.sp)
            }

            Button(
                onClick = { viewModel.clearActiveDecision() },
                modifier = Modifier.weight(1f),
                colors = ButtonDefaults.buttonColors(containerColor = FieryOrange, contentColor = PureWhite),
                shape = RoundedCornerShape(12.dp)
            ) {
                Icon(imageVector = Icons.Default.Check, contentDescription = "Lock blueprint in vault", modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Lock in Vault", fontSize = 13.sp, fontWeight = FontWeight.Bold)
            }
        }

        Spacer(modifier = Modifier.height(30.dp))
    }
}


// ---------------- TAB 2: DECISION VAULT ----------------

@Composable
fun VaultTab(viewModel: DecisionViewModel) {
    val decisions by viewModel.allDecisions.collectAsStateWithLifecycle()
    val context = LocalContext.current

    if (decisions.isEmpty()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .background(Color(0x0C000000), CircleShape)
                    .padding(24.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.List,
                    contentDescription = "Empty list",
                    tint = SteelGray,
                    modifier = Modifier.size(48.dp)
                )
            }
            Spacer(modifier = Modifier.height(14.dp))
            Text(
                text = "Decision Vault Empty",
                fontSize = 18.sp,
                color = DeepCharcoal,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "Your blueprints will appear here. Build your first decision inside the Forge to identify structural traps and record your metrics.",
                fontSize = 12.sp,
                color = DeepCharcoal.copy(alpha = 0.6f),
                textAlign = TextAlign.Center,
                lineHeight = 18.sp
            )
        }
    } else {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp)
        ) {
            Text(
                text = "YOUR STRATEGIC ARCHIVE",
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                color = FieryOrange,
                letterSpacing = 1.sp
            )
            Spacer(modifier = Modifier.height(10.dp))

            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                items(decisions, key = { it.id }) { decision ->
                    var isExpanded by remember { mutableStateOf(false) }

                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { isExpanded = !isExpanded },
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = PureWhite),
                        border = BorderStroke(1.dp, if (isExpanded) FieryOrange else Color(0x0C000000))
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = decision.title,
                                        fontSize = 15.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = DeepCharcoal
                                    )
                                    Spacer(modifier = Modifier.height(2.dp))
                                    Text(
                                        text = "Risk Quotient: ${decision.regretScore}%",
                                        fontSize = 11.sp,
                                        color = when {
                                            decision.regretScore < 35 -> MintGreen
                                            decision.regretScore < 65 -> FieryOrange
                                            else -> WarningRed
                                        },
                                        fontWeight = FontWeight.Bold
                                    )
                                }

                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Box(
                                        modifier = Modifier
                                            .size(24.dp)
                                            .clip(CircleShape)
                                            .background(
                                                when {
                                                    decision.regretScore < 35 -> Color(0x194CAF50)
                                                    decision.regretScore < 65 -> Color(0x19F28C38)
                                                    else -> Color(0x19E53935)
                                                }
                                            ),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = if (decision.regretScore < 50) Icons.Default.Check else Icons.Default.Warning,
                                            contentDescription = "Risk rating flag",
                                            tint = if (decision.regretScore < 35) MintGreen else if (decision.regretScore < 65) FieryOrange else WarningRed,
                                            modifier = Modifier.size(12.dp)
                                        )
                                    }
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Icon(
                                        imageVector = if (isExpanded) Icons.Default.KeyboardArrowUp else Icons.Default.KeyboardArrowDown,
                                        contentDescription = "Expand item layout",
                                        tint = DeepCharcoal.copy(alpha = 0.5f)
                                    )
                                }
                            }

                            AnimatedVisibility(
                                visible = isExpanded,
                                enter = expandVertically() + fadeIn(),
                                exit = shrinkVertically() + fadeOut()
                            ) {
                                Column(modifier = Modifier.padding(top = 10.dp)) {
                                    Divider(color = Color(0x0C000000), thickness = 1.dp)
                                    Spacer(modifier = Modifier.height(8.dp))

                                    LabeledValueSection("Stage 1 - Awareness facts:", decision.stage1Facts)
                                    LabeledValueSection("Stage 2 - Direct control list:", decision.stage2Control)
                                    LabeledValueSection("Stage 2 - System constraints / Out-of-control:", decision.stage2NoControl)
                                    LabeledValueSection("Stage 3 - Target metrics scenario:", decision.stage3VisionScenario)
                                    LabeledValueSection("Stage 3 - Milestone objective timeline:", decision.stage3Timeline)
                                    LabeledValueSection("Stage 4 - Main option:", decision.stage4PrimaryOption)
                                    LabeledValueSection("Stage 4 - Safeguard guardrail:", decision.stage4BackupOption)
                                    LabeledValueSection("Stage 5 - Action list:", decision.stage5Actions)
                                    LabeledValueSection("Stage 5 - Underlying personal values:", decision.stage5Values)

                                    if (decision.aiBiasCheck.isNotBlank()) {
                                        Text(
                                            "AI Bias Analysis Report:",
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = FieryOrange,
                                            modifier = Modifier.padding(top = 8.dp, bottom = 2.dp)
                                        )
                                        Text(
                                            text = decision.aiBiasCheck.replace("**", "").replace("*", ""),
                                            fontSize = 11.sp,
                                            color = DeepCharcoal.copy(alpha = 0.85f),
                                            lineHeight = 16.sp
                                        )
                                    }

                                    if (decision.aiRegretScenarios.isNotBlank()) {
                                        Text(
                                            "AI Gary Klein Mitigations:",
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = FieryOrange,
                                            modifier = Modifier.padding(top = 8.dp, bottom = 2.dp)
                                        )
                                        Text(
                                            text = decision.aiRegretScenarios.replace("**", "").replace("*", ""),
                                            fontSize = 11.sp,
                                            color = DeepCharcoal.copy(alpha = 0.85f),
                                            lineHeight = 16.sp
                                        )
                                    }

                                    Spacer(modifier = Modifier.height(12.dp))

                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        IconButton(onClick = { viewModel.deleteDecision(decision) }) {
                                            Icon(
                                                imageVector = Icons.Default.Delete,
                                                contentDescription = "Delete from local vault",
                                                tint = WarningRed,
                                                modifier = Modifier.size(20.dp)
                                              )
                                        }

                                        Row {
                                            Button(
                                                onClick = {
                                                    val formattedLog = buildString {
                                                        appendLine("Blueprint: ${decision.title}")
                                                        appendLine("Regret Risk Level: ${decision.regretScore}%")
                                                        appendLine("1. Facts: ${decision.stage1Facts}")
                                                        appendLine("2. Control bounds: ${decision.stage2Control}")
                                                        appendLine("3. High vision: ${decision.stage3VisionScenario}")
                                                        appendLine("4. Backup: ${decision.stage4BackupOption}")
                                                        appendLine("5. Core value: ${decision.stage5Values}")
                                                    }
                                                    val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                                                    val clip = ClipData.newPlainText("Decision Forge Blueprint QuickLog", formattedLog)
                                                    clipboard.setPrimaryClip(clip)
                                                    Toast.makeText(context, "Log Copied!", Toast.LENGTH_SHORT).show()
                                                },
                                                colors = ButtonDefaults.buttonColors(containerColor = OffWhite, contentColor = DeepCharcoal),
                                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 2.dp),
                                                modifier = Modifier.height(30.dp),
                                                shape = RoundedCornerShape(8.dp)
                                            ) {
                                                Icon(imageVector = Icons.Default.Share, contentDescription = "Quick Share", tint = DeepCharcoal, modifier = Modifier.size(12.dp))
                                                Spacer(modifier = Modifier.width(4.dp))
                                                Text("Log Copy", fontSize = 10.sp, color = DeepCharcoal)
                                            }
                                            
                                            Spacer(modifier = Modifier.width(6.dp))

                                            Button(
                                                onClick = { viewModel.loadExistingDecision(decision) },
                                                colors = ButtonDefaults.buttonColors(containerColor = FieryOrange, contentColor = PureWhite),
                                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 2.dp),
                                                modifier = Modifier.height(30.dp),
                                                shape = RoundedCornerShape(8.dp)
                                            ) {
                                                Icon(imageVector = Icons.Default.PlayArrow, contentDescription = "Edit choice", tint = PureWhite, modifier = Modifier.size(12.dp))
                                                Spacer(modifier = Modifier.width(4.dp))
                                                Text("Review", fontSize = 10.sp, color = PureWhite)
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
    }
}


// ---------------- TAB 3: AI COACH ----------------

@Composable
fun AICoachTab(viewModel: DecisionViewModel) {
    var query by remember { mutableStateOf("") }
    val response by viewModel.coachResponse.collectAsStateWithLifecycle()
    val isLoading by viewModel.isCoachLoading.collectAsStateWithLifecycle()
    val scrollState = rememberScrollState()

    val suggestionsList = listOf(
        "Quit stable job for tech bootcamp?",
        "Postpone startup launching or self-fund now?",
        "Relocate family to expensive research hub?"
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
            .verticalScroll(scrollState),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = PureWhite),
            border = BorderStroke(1.dp, Color(0x0C000000))
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = "AI DECISION COACH",
                    fontWeight = FontWeight.Bold,
                    fontSize = 11.sp,
                    color = FieryOrange,
                    letterSpacing = 2.sp
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "High-Stakes Frame Auditor",
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    color = DeepCharcoal
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "Describe some dilemma. The specialized model will audit Sunk Cost Fallacies, Optimism Biases, or Risk Aversions immediately.",
                    fontSize = 11.sp,
                    color = DeepCharcoal.copy(alpha = 0.7f),
                    lineHeight = 16.sp
                )

                Spacer(modifier = Modifier.height(14.dp))

                OutlinedTextField(
                    value = query,
                    onValueChange = { query = it },
                    placeholder = { Text("e.g. Should I accept an unpaid internship to switch careers or stay in current role?", color = SteelGray, fontSize = 12.sp) },
                    textStyle = TextStyle(color = DeepCharcoal, fontSize = 13.sp),
                    modifier = Modifier.fillMaxWidth(),
                    maxLines = 4,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = DeepCharcoal,
                        unfocusedTextColor = DeepCharcoal,
                        focusedBorderColor = FieryOrange,
                        unfocusedBorderColor = SteelGray.copy(alpha = 0.3f),
                        focusedContainerColor = OffWhite,
                        unfocusedContainerColor = OffWhite
                    )
                )

                Spacer(modifier = Modifier.height(14.dp))

                if (isLoading) {
                    ElevatedButton(
                        onClick = {},
                        enabled = false,
                        colors = ButtonDefaults.elevatedButtonColors(disabledContainerColor = OffWhite),
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp, color = FieryOrange)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Consulting Model", color = FieryOrange, fontWeight = FontWeight.Bold)
                    }
                } else {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        if (response.isNotBlank()) {
                            OutlinedButton(
                                onClick = { viewModel.clearCoach(); query = "" },
                                modifier = Modifier.weight(1.0f),
                                border = BorderStroke(1.dp, SteelGray.copy(alpha = 0.5f)),
                                colors = ButtonDefaults.outlinedButtonColors(contentColor = DeepCharcoal),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Text("Clear")
                            }
                        }

                        Button(
                            onClick = { viewModel.askCoach(query) },
                            enabled = query.isNotBlank(),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = FieryOrange,
                                contentColor = PureWhite,
                                disabledContainerColor = SteelGray.copy(alpha = 0.3f),
                                disabledContentColor = SteelGray
                            ),
                            modifier = Modifier.weight(2.0f),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Icon(imageVector = Icons.Default.Send, contentDescription = "Query AI Coach", modifier = Modifier.size(14.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Consult Coach", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        if (response.isBlank() && !isLoading) {
            Column(modifier = Modifier.fillMaxWidth()) {
                Text(
                    "Click to load expert coach framing:",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = DeepCharcoal.copy(alpha = 0.6f)
                )
                Spacer(modifier = Modifier.height(6.dp))

                suggestionsList.forEach { prompt ->
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 6.dp)
                            .clickable {
                                query = prompt
                                viewModel.askCoach(prompt)
                            },
                        shape = RoundedCornerShape(12.dp),
                        colors = CardDefaults.cardColors(containerColor = PureWhite),
                        border = BorderStroke(1.dp, Color(0x0C000000))
                    ) {
                        Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.PlayArrow,
                                contentDescription = "Predefined prompts",
                                tint = FieryOrange,
                                modifier = Modifier.size(14.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(text = prompt, fontSize = 11.sp, color = DeepCharcoal.copy(alpha = 0.85f))
                        }
                    }
                }
            }
        }

        if (response.isNotBlank() && !isLoading) {
            Spacer(modifier = Modifier.height(12.dp))
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = PureWhite),
                border = BorderStroke(1.dp, Color(0x0C000000))
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        "AI COACH BLUEPRINT AUDIT",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = FieryOrange,
                        letterSpacing = 1.sp
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = response,
                        fontSize = 12.sp,
                        color = DeepCharcoal.copy(alpha = 0.85f),
                        lineHeight = 18.sp
                    )
                }
            }
        }
    }
}


// ---------------- TAB 4: PREMIUM & SETTINGS TAB ----------------

@Composable
fun PremiumTab(viewModel: DecisionViewModel) {
    val nudgeEnabled by viewModel.nudgeEnabled.collectAsStateWithLifecycle()
    val nudgeTime by viewModel.nudgeTime.collectAsStateWithLifecycle()
    var showJoinDialog by remember { mutableStateOf(false) }
    var userEmail by remember { mutableStateOf("HectorVerdugoJr@gmail.com") }
    val context = LocalContext.current
    val scrollState = rememberScrollState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
            .verticalScroll(scrollState),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "Decision Forge Premium Hub",
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold,
            color = DeepCharcoal
        )
        Text(
            text = "Architect mode for careerists and high-stakes builders",
            fontSize = 12.sp,
            color = DeepCharcoal.copy(alpha = 0.6f),
            modifier = Modifier.padding(bottom = 12.dp)
        )

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = PureWhite),
            border = BorderStroke(1.dp, Color(0x0C000000))
        ) {
            Column(modifier = Modifier.padding(14.dp)) {
                Text(
                    text = "PRO SYSTEM INTERFACE PREVIEW",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = FieryOrange,
                    letterSpacing = 1.sp
                )
                Spacer(modifier = Modifier.height(8.dp))

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(200.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(OffWhite, Color(0xFFE8E8E1))
                            )
                        )
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(10.dp),
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(DeepCharcoal, RoundedCornerShape(6.dp))
                                .padding(horizontal = 10.dp, vertical = 6.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("Decision Forge Canvas", fontSize = 9.sp, color = PureWhite, fontWeight = FontWeight.Bold)
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    modifier = Modifier
                                        .size(6.dp)
                                        .clip(CircleShape)
                                        .background(FieryOrange)
                                )
                                Spacer(modifier = Modifier.width(3.dp))
                                Text("Stage 3: Vision", fontSize = 7.sp, color = FieryOrange)
                            }
                        }

                        Row(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxWidth()
                                .padding(vertical = 4.dp),
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Column(
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxHeight()
                                    .background(DeepCharcoal, RoundedCornerShape(4.dp))
                                    .padding(4.dp),
                                verticalArrangement = Arrangement.SpaceAround
                            ) {
                                listOf("Awareness", "Ownership", "Vision", "Decision", "Alignment").forEach { name ->
                                    val isHighlighted = name == "Vision"
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .border(
                                                width = if (isHighlighted) 1.dp else 0.dp,
                                                color = if (isHighlighted) FieryOrange else Color.Transparent,
                                                shape = RoundedCornerShape(3.dp)
                                            )
                                            .padding(vertical = 1.dp)
                                    ) {
                                        Text(
                                            name,
                                            fontSize = 6.sp,
                                            color = if (isHighlighted) FieryOrange else PureWhite,
                                            fontWeight = if (isHighlighted) FontWeight.Bold else FontWeight.Normal,
                                            modifier = Modifier.padding(start = 2.dp)
                                        )
                                    }
                                }
                            }

                            Column(
                                modifier = Modifier
                                    .weight(2f)
                                    .fillMaxHeight()
                                    .background(SteelGray, RoundedCornerShape(4.dp))
                                    .padding(4.dp),
                                verticalArrangement = Arrangement.Center
                            ) {
                                Text(
                                    text = "Goal: Switch Jobs.\nVision: Feel energized, earn \$80k by Dec 2025.\nBias Check: Fear of rejection detected.",
                                    fontSize = 7.sp,
                                    color = DeepCharcoal,
                                    lineHeight = 9.sp,
                                    fontWeight = FontWeight.Medium
                                )
                            }

                            Column(
                                modifier = Modifier
                                    .weight(1.3f)
                                    .fillMaxHeight()
                                    .background(DeepCharcoal, RoundedCornerShape(4.dp))
                                    .padding(4.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.SpaceAround
                            ) {
                                Text("Regret Score", fontSize = 5.sp, color = PureWhite)
                                Text("20%", fontSize = 10.sp, color = FieryOrange, fontWeight = FontWeight.Bold)
                                Box(
                                    modifier = Modifier
                                        .background(FieryOrange, RoundedCornerShape(2.dp))
                                        .padding(horizontal = 4.dp, vertical = 2.dp)
                                ) {
                                    Text("Next Step", fontSize = 5.sp, color = PureWhite)
                                }
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("Join waitlist to shape the future", fontSize = 6.sp, color = DeepCharcoal)
                            Icon(imageVector = Icons.Default.ArrowForward, contentDescription = "", tint = FieryOrange, modifier = Modifier.size(8.dp))
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = PureWhite),
            border = BorderStroke(1.dp, FieryOrange.copy(alpha = 0.15f))
        ) {
            Column(modifier = Modifier.padding(16.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = "PRE-ORDER FOR CURRENT BONUS PRICE OF $5",
                    fontSize = 11.sp,
                    color = FieryOrange,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.sp
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "Get priority invitations to the Desktop Sandbox, larger context window AI scans, and personal dashboard metrics.",
                    fontSize = 11.sp,
                    color = DeepCharcoal.copy(alpha = 0.7f),
                    textAlign = TextAlign.Center,
                    lineHeight = 16.sp
                )
                Spacer(modifier = Modifier.height(14.dp))

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(
                        onClick = { showJoinDialog = true },
                        colors = ButtonDefaults.buttonColors(containerColor = FieryOrange, contentColor = PureWhite),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("Pre-Order $5", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }

                    OutlinedButton(
                        onClick = { showJoinDialog = true },
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = DeepCharcoal),
                        border = BorderStroke(1.dp, SteelGray.copy(alpha = 0.5f)),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("Join Waitlist", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "Be the first to test it. Spots limited.",
                    fontSize = 11.sp,
                    color = SteelGray,
                    fontWeight = FontWeight.Medium
                )
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        Text(
            text = "Strategic Market Advantage",
            fontSize = 15.sp,
            fontWeight = FontWeight.Bold,
            color = DeepCharcoal,
            modifier = Modifier.align(Alignment.Start)
        )
        Spacer(modifier = Modifier.height(6.dp))

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = PureWhite),
            border = BorderStroke(1.dp, Color(0x0C000000))
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = "THE DECISION FORGE EDGE",
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    color = FieryOrange,
                    letterSpacing = 1.sp
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Personalized framework vs. generic tools",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = DeepCharcoal
                )
                Spacer(modifier = Modifier.height(12.dp))

                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(OffWhite, RoundedCornerShape(8.dp))
                            .padding(horizontal = 10.dp, vertical = 6.dp)
                    ) {
                        Text("App / Platform", modifier = Modifier.weight(1.1f), fontSize = 10.sp, fontWeight = FontWeight.Bold, color = DeepCharcoal)
                        Text("Core Offer", modifier = Modifier.weight(1.4f), fontSize = 10.sp, fontWeight = FontWeight.Bold, color = DeepCharcoal)
                        Text("Limitations & Gaps", modifier = Modifier.weight(1.5f), fontSize = 10.sp, fontWeight = FontWeight.Bold, color = DeepCharcoal)
                    }

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(BorderStroke(1.dp, FieryOrange.copy(alpha = 0.3f)), RoundedCornerShape(8.dp))
                            .background(FieryOrange.copy(alpha = 0.03f))
                            .padding(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1.1f)) {
                            Text("Decision Forge", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = FieryOrange)
                            Box(
                                modifier = Modifier
                                    .padding(top = 2.dp)
                                    .background(FieryOrange, RoundedCornerShape(4.dp))
                                    .padding(horizontal = 4.dp, vertical = 1.dp)
                            ) {
                                Text("PRO", fontSize = 7.sp, color = PureWhite, fontWeight = FontWeight.Bold)
                            }
                        }
                        Text(
                            "5-Stage Process, AI Bias Audit, Identity Nudges",
                            modifier = Modifier.weight(1.4f),
                            fontSize = 10.sp,
                            color = DeepCharcoal,
                            fontWeight = FontWeight.Medium
                        )
                        Text(
                            "None. Affordable ($9/mo), personalized, and fully structured.",
                            modifier = Modifier.weight(1.5f),
                            fontSize = 10.sp,
                            color = Color(0xFF28A745),
                            fontWeight = FontWeight.Bold
                        )
                    }

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(OffWhite.copy(alpha = 0.5f), RoundedCornerShape(8.dp))
                            .padding(10.dp)
                    ) {
                        Text("Clarity.fm", modifier = Modifier.weight(1.1f), fontSize = 11.sp, fontWeight = FontWeight.Bold, color = DeepCharcoal.copy(alpha = 0.7f))
                        Text("Human-driven 1-on-1 coaching", modifier = Modifier.weight(1.4f), fontSize = 10.sp, color = DeepCharcoal.copy(alpha = 0.7f))
                        Text("Very costly ($1/min), no automated framework or recurring audit", modifier = Modifier.weight(1.5f), fontSize = 10.sp, color = SteelGray)
                    }

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(OffWhite.copy(alpha = 0.5f), RoundedCornerShape(8.dp))
                            .padding(10.dp)
                    ) {
                        Text("Decision Buddy", modifier = Modifier.weight(1.1f), fontSize = 11.sp, fontWeight = FontWeight.Bold, color = DeepCharcoal.copy(alpha = 0.7f))
                        Text("Simple list-based pros & cons app", modifier = Modifier.weight(1.4f), fontSize = 10.sp, color = DeepCharcoal.copy(alpha = 0.7f))
                        Text("Highly basic ($2.99), lacks structured stages or identity alignment", modifier = Modifier.weight(1.5f), fontSize = 10.sp, color = SteelGray)
                    }

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(OffWhite.copy(alpha = 0.5f), RoundedCornerShape(8.dp))
                            .padding(10.dp)
                    ) {
                        Text("Think Clearly", modifier = Modifier.weight(1.1f), fontSize = 11.sp, fontWeight = FontWeight.Bold, color = DeepCharcoal.copy(alpha = 0.7f))
                        Text("Corporate decision trees ($9/mo)", modifier = Modifier.weight(1.4f), fontSize = 10.sp, color = DeepCharcoal.copy(alpha = 0.7f))
                        Text("Too corporate/dry, lacks self-growth emphasis or daily coaching", modifier = Modifier.weight(1.5f), fontSize = 10.sp, color = SteelGray)
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))
                Divider(color = Color(0x0C000000), thickness = 1.dp)
                Spacer(modifier = Modifier.height(12.dp))

                Text(
                    text = "MARKET OPPORTUNITY & TRENDS",
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    color = DeepCharcoal.copy(alpha = 0.5f),
                    letterSpacing = 1.sp
                )
                Spacer(modifier = Modifier.height(6.dp))

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Color(0x05F28C38), RoundedCornerShape(10.dp))
                        .border(BorderStroke(1.dp, FieryOrange.copy(alpha = 0.15f)), RoundedCornerShape(10.dp))
                        .padding(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(FieryOrange.copy(alpha = 0.12f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Star,
                            contentDescription = "Market growth",
                            tint = FieryOrange,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(
                            text = "15% Jump in Practical Decision Searches",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = DeepCharcoal
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = "Web articles flag rising demand for structured, non-corporate self-growth tools. Standard tools leave a glaring void in AI-assisted bias checks and Identity Alignment coaching.",
                            fontSize = 10.sp,
                            color = DeepCharcoal.copy(alpha = 0.7f),
                            lineHeight = 14.sp
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        Text(
            text = "Cognitive Call-in Nudges",
            fontSize = 15.sp,
            fontWeight = FontWeight.Bold,
            color = DeepCharcoal,
            modifier = Modifier.align(Alignment.Start)
        )
        Spacer(modifier = Modifier.height(6.dp))

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = PureWhite),
            border = BorderStroke(1.dp, Color(0x0C000000))
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text("Daily Decision Prompt", fontSize = 14.sp, color = DeepCharcoal, fontWeight = FontWeight.Bold)
                        Text("Prompts to monitor registered blindspots", fontSize = 11.sp, color = SteelGray)
                    }

                    Switch(
                        checked = nudgeEnabled,
                        onCheckedChange = { viewModel.toggleNudge(it) },
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = PureWhite,
                            checkedTrackColor = FieryOrange,
                            uncheckedThumbColor = SteelGray,
                            uncheckedTrackColor = OffWhite
                        )
                    )
                }

                if (nudgeEnabled) {
                    Spacer(modifier = Modifier.height(14.dp))
                    Text("Daily Calibration Time:", fontSize = 12.sp, color = DeepCharcoal.copy(alpha = 0.8f))
                    Spacer(modifier = Modifier.height(6.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        listOf("08:00", "09:00", "12:00", "18:00", "21:00").forEach { timeOption ->
                            val isSelected = nudgeTime == timeOption
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(if (isSelected) FieryOrange else OffWhite)
                                    .border(BorderStroke(1.dp, if (isSelected) FieryOrange else Color(0x0C000000)), RoundedCornerShape(8.dp))
                                    .clickable { viewModel.updateNudgeTime(timeOption) }
                                    .padding(horizontal = 10.dp, vertical = 6.dp)
                            ) {
                                Text(
                                    text = timeOption,
                                    fontSize = 11.sp,
                                    color = if (isSelected) PureWhite else DeepCharcoal.copy(alpha = 0.8f),
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(30.dp))

        if (showJoinDialog) {
            AlertDialog(
                onDismissRequest = { showJoinDialog = false },
                containerColor = PureWhite,
                title = { Text("Secure Your Waitlist Slot", color = DeepCharcoal, fontWeight = FontWeight.Bold) },
                text = {
                    Column {
                        Text("Enter your email address to lock in strategic pre-order bonuses:", fontSize = 12.sp, color = DeepCharcoal.copy(alpha = 0.7f))
                        Spacer(modifier = Modifier.height(10.dp))
                        OutlinedTextField(
                            value = userEmail,
                            onValueChange = { userEmail = it },
                            placeholder = { Text("e.g. user@domain.com", color = SteelGray) },
                            textStyle = TextStyle(color = DeepCharcoal),
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true,
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedTextColor = DeepCharcoal,
                                unfocusedTextColor = DeepCharcoal,
                                focusedBorderColor = FieryOrange,
                                unfocusedBorderColor = SteelGray.copy(alpha = 0.3f),
                                focusedContainerColor = OffWhite,
                                unfocusedContainerColor = OffWhite
                            )
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "Mailchimp and Stripe mock pipelines are active. By confirming below, you will receive priority alerts.",
                            fontSize = 11.sp,
                            color = SteelGray
                        )
                    }
                },
                confirmButton = {
                    Button(
                        onClick = {
                            showJoinDialog = false
                            Toast.makeText(context, "Confirmed for $userEmail! Mailchimp slot reserved.", Toast.LENGTH_LONG).show()
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = FieryOrange),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text("Confirm slot")
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showJoinDialog = false }, colors = ButtonDefaults.textButtonColors(contentColor = SteelGray)) {
                        Text("Cancel")
                    }
                }
            )
        }
    }
}

@Composable
fun LabeledValueSection(label: String, value: String) {
    if (value.isNotBlank()) {
        Column(modifier = Modifier.padding(bottom = 6.dp)) {
            Text(text = label, fontSize = 10.sp, color = DeepCharcoal.copy(alpha = 0.5f), fontWeight = FontWeight.Bold)
            Text(text = value, fontSize = 11.sp, color = DeepCharcoal.copy(alpha = 0.85f))
        }
    }
}

