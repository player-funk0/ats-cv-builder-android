package com.example.ui

import android.app.Activity
import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ats.AtsOptimizer
import com.example.data.*
import com.example.pdf.PdfExporter

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ResumeBuilderApp(viewModel: ResumeViewModel) {
    val context = LocalContext.current
    val resumes by viewModel.resumes.collectAsStateWithLifecycle()
    val currentResume by viewModel.currentResume.collectAsStateWithLifecycle()
    val jobDescription by viewModel.jobDescription.collectAsStateWithLifecycle()
    val atsAnalysis by viewModel.atsAnalysis.collectAsStateWithLifecycle()

    var showCreateDialog by remember { mutableStateOf(false) }
    var newResumeTitle by remember { mutableStateOf("") }
    var selectedIndustryForNewResume by remember { mutableStateOf("") }
    var showQuickAtsTester by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.FluxDp())
                    ) {
                        Icon(
                            imageVector = Icons.Default.Description,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(28.dp)
                        )
                        Text(
                            text = if (currentResume != null) currentResume!!.title else "ATS CV Builder",
                            fontWeight = FontWeight.Bold,
                            style = MaterialTheme.typography.titleLarge
                        )
                    }
                },
                navigationIcon = {
                    if (currentResume != null) {
                        IconButton(onClick = { viewModel.selectResume(null) }) {
                            Icon(Icons.Default.ArrowBack, contentDescription = "Back to Resumes list")
                        }
                    }
                },
                actions = {
                    if (currentResume != null) {
                        IconButton(onClick = {
                            PdfExporter.exportToPdf(context, currentResume!!)
                            Toast.makeText(context, "Exporting PDF offline...", Toast.LENGTH_LONG).show()
                        }) {
                            Icon(Icons.Default.PictureAsPdf, contentDescription = "Export to PDF", tint = MaterialTheme.colorScheme.primary)
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surfaceColorAtElevation(2.dp)
                )
            )
        }
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            if (currentResume == null) {
                // DASHBOARD LIST OF RESUMES
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(16.dp)
                ) {
                    // Quick stats/hero header
                    AtsDashboardHeroHeader(resumes.size)

                    Spacer(modifier = Modifier.height(16.dp))

                    QuickAtsTesterCard(onOpenTester = { showQuickAtsTester = true })

                    Spacer(modifier = Modifier.height(20.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Your Resumes",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        Button(
                            onClick = {
                                newResumeTitle = ""
                                showCreateDialog = true
                            },
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Create CV")
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    if (resumes.isEmpty()) {
                        EmptyStateView(
                            title = "No CVs Built Yet",
                            description = "Start building an ATS-optimized, high-scoring CV to land your dream role in tech, business, healthcare, or academia.",
                            onAction = {
                                newResumeTitle = ""
                                showCreateDialog = true
                            }
                        )
                    } else {
                        LazyColumn(
                            verticalArrangement = Arrangement.spacedBy(12.dp),
                            modifier = Modifier.fillMaxSize()
                        ) {
                            items(resumes) { resume ->
                                ResumeItemCard(
                                    resume = resume,
                                    onClick = { viewModel.selectResume(resume) },
                                    onDelete = { viewModel.deleteResume(resume) }
                                )
                            }
                        }
                    }
                }
            } else {
                // ACTIVE RESUME WORKSPACE (Editor, ATS Scanner, Template Chooser, PDF Export)
                ActiveResumeWorkspace(
                    resume = currentResume!!,
                    viewModel = viewModel,
                    jobDescription = jobDescription,
                    atsAnalysis = atsAnalysis,
                    onBack = { viewModel.selectResume(null) }
                )
            }
        }
    }

    if (showCreateDialog) {
        AlertDialog(
            onDismissRequest = { showCreateDialog = false },
            title = { Text("Create New ATS Resume") },
            text = {
                Column(
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    OutlinedTextField(
                        value = newResumeTitle,
                        onValueChange = { newResumeTitle = it },
                        label = { Text("Resume Title (e.g., Software Dev 2026)") },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("new_resume_title_input"),
                        singleLine = true
                    )

                    Text(
                        text = "Target Industry Template Preset",
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.SemiBold
                    )

                    val industries = listOf("Technology", "Business", "Creative", "Healthcare", "Academic")
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        items(industries) { industry ->
                            val isSelected = selectedIndustryForNewResume == industry
                            FilterChip(
                                selected = isSelected,
                                onClick = { selectedIndustryForNewResume = industry },
                                label = { Text(industry) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                                    selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer
                                )
                            )
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (newResumeTitle.isNotBlank()) {
                            viewModel.createNewResume(newResumeTitle.trim(), selectedIndustryForNewResume)
                            showCreateDialog = false
                        }
                    },
                    enabled = newResumeTitle.isNotBlank()
                ) {
                    Text("Create")
                }
            },
            dismissButton = {
                TextButton(onClick = { showCreateDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }

    if (showQuickAtsTester) {
        QuickAtsTesterDialog(onDismissRequest = { showQuickAtsTester = false })
    }
}

// Helper to avoid syntax spacing errors
private fun Int.FluxDp() = this.dp

@Composable
fun AtsDashboardHeroHeader(resumesCount: Int) {
    val primaryColor = MaterialTheme.colorScheme.primary
    val secondaryColor = MaterialTheme.colorScheme.secondary
    
    Card(
        shape = RoundedCornerShape(20.dp),
        modifier = Modifier
            .fillMaxWidth()
            .drawBehind {
                drawRoundRect(
                    brush = Brush.linearGradient(
                        colors = listOf(primaryColor.copy(alpha = 0.15f), secondaryColor.copy(alpha = 0.05f)),
                        start = Offset(0f, 0f),
                        end = Offset(size.width, size.height)
                    ),
                    cornerRadius = androidx.compose.ui.geometry.CornerRadius(20.dp.toPx(), 20.dp.toPx())
                )
            },
        colors = CardDefaults.cardColors(containerColor = Color.Transparent)
    ) {
        Row(
            modifier = Modifier
                .padding(20.dp)
                .fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Land Your Next Interview",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.ExtraBold,
                    color = MaterialTheme.colorScheme.primary
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Your resume will be parsed completely offline. Ensure keywords, metrics, and standard ATS headings match modern requirements.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(12.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Text(
                        text = "100% On-Device",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }
    }
}

@Composable
fun EmptyStateView(
    title: String,
    description: String,
    onAction: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 32.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f)),
        shape = RoundedCornerShape(16.dp)
    ) {
        Column(
            modifier = Modifier
                .padding(24.dp)
                .fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = Icons.Outlined.Assignment,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary.copy(alpha = 0.6f),
                modifier = Modifier.size(64.dp)
            )
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = description,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(horizontal = 16.dp)
            )
            Spacer(modifier = Modifier.height(20.dp))
            Button(onClick = onAction) {
                Icon(Icons.Default.Add, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text("Create New Resume")
            }
        }
    }
}

@Composable
fun ResumeItemCard(
    resume: ResumeEntity,
    onClick: () -> Unit,
    onDelete: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Row(
            modifier = Modifier
                .padding(16.dp)
                .fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .background(MaterialTheme.colorScheme.primaryContainer, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = when(resume.industry) {
                        "Technology" -> Icons.Default.Code
                        "Business" -> Icons.Default.BusinessCenter
                        "Creative" -> Icons.Default.Brush
                        "Healthcare" -> Icons.Default.MedicalServices
                        else -> Icons.Default.School
                    },
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onPrimaryContainer
                )
            }

            Spacer(modifier = Modifier.width(16.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = resume.title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = resume.fullName.ifBlank { "Uncompleted Profile" },
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(4.dp))
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    SuggestionChip(
                        onClick = {},
                        label = { Text(resume.industry, fontSize = 11.sp) },
                        colors = SuggestionChipDefaults.suggestionChipColors(
                            containerColor = MaterialTheme.colorScheme.surfaceVariant,
                            labelColor = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    )
                    
                    val parsed = AtsOptimizer.analyzeResume(resume)
                    Text(
                        text = "Score: ${parsed.matchScore}%",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (parsed.matchScore >= 80) Color(0xFF5D624C) else if (parsed.matchScore >= 50) Color(0xFFB4904C) else Color(0xFF9E4D45)
                    )
                }
            }

            IconButton(onClick = onDelete) {
                Icon(Icons.Default.Delete, contentDescription = "Delete CV Profile", tint = MaterialTheme.colorScheme.error)
            }
        }
    }
}

@Composable
fun ActiveResumeWorkspace(
    resume: ResumeEntity,
    viewModel: ResumeViewModel,
    jobDescription: String,
    atsAnalysis: AtsOptimizer.AnalysisResult?,
    onBack: () -> Unit
) {
    // 4 workspace tabs: 0 - Edit Resume, 1 - Style Templates, 2 - ATS Optimizer, 3 - Review & PDF Export
    var selectedTab by remember { mutableIntStateOf(0) }
    
    // Auto back button handling
    BackHandler {
        onBack()
    }

    Column(modifier = Modifier.fillMaxSize()) {
        TabRow(
            selectedTabIndex = selectedTab,
            containerColor = MaterialTheme.colorScheme.surfaceColorAtElevation(1.dp)
        ) {
            Tab(
                selected = selectedTab == 0,
                onClick = { selectedTab = 0 },
                text = { Text("Edit") },
                icon = { Icon(Icons.Default.Edit, contentDescription = null) }
            )
            Tab(
                selected = selectedTab == 1,
                onClick = { selectedTab = 1 },
                text = { Text("Templates") },
                icon = { Icon(Icons.Default.Palette, contentDescription = null) }
            )
            Tab(
                selected = selectedTab == 2,
                onClick = { selectedTab = 2 },
                text = { Text("ATS Scan") },
                icon = {
                    BadgedBox(badge = {
                        if (atsAnalysis != null && atsAnalysis.matchScore < 70) {
                            Badge(containerColor = MaterialTheme.colorScheme.error) { Text("!") }
                        }
                    }) {
                        Icon(Icons.Default.QueryStats, contentDescription = null)
                    }
                }
            )
            Tab(
                selected = selectedTab == 3,
                onClick = { selectedTab = 3 },
                text = { Text("Export PDF") },
                icon = { Icon(Icons.Default.PictureAsPdf, contentDescription = null) }
            )
        }

        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
        ) {
            AnimatedContent(
                targetState = selectedTab,
                transitionSpec = {
                    fadeIn() togetherWith fadeOut()
                },
                label = "workspace_tab_change"
            ) { tab ->
                when (tab) {
                    0 -> EditResumeSection(resume = resume, viewModel = viewModel)
                    1 -> TemplateSelectorSection(resume = resume, viewModel = viewModel)
                    2 -> AtsOptimizerSection(resume = resume, viewModel = viewModel, jobDescription = jobDescription, analysis = atsAnalysis)
                    3 -> PreviewAndExportSection(resume = resume, viewModel = viewModel)
                }
            }
        }
    }
}

@Composable
fun EditResumeSection(resume: ResumeEntity, viewModel: ResumeViewModel) {
    // Subsection selector: 0 - Personal info, 1 - Experience, 2 - Education, 3 - Skills, 4 - Projects, 5 - Certifications/Langs
    var subSection by remember { mutableIntStateOf(0) }
    
    val menuItems = listOf("Profile", "Experience", "Education", "Skills", "Projects", "Certifications")

    Column(modifier = Modifier.fillMaxSize()) {
        ScrollableTabRow(
            selectedTabIndex = subSection,
            edgePadding = 16.dp,
            containerColor = MaterialTheme.colorScheme.surfaceColorAtElevation(1.dp)
        ) {
            menuItems.forEachIndexed { index, name ->
                Tab(
                    selected = subSection == index,
                    onClick = { subSection = index },
                    text = { Text(name) }
                )
            }
        }

        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            when (subSection) {
                0 -> PersonalInfoEditor(resume = resume, viewModel = viewModel)
                1 -> ExperienceEditor(resume = resume, viewModel = viewModel)
                2 -> EducationEditor(resume = resume, viewModel = viewModel)
                3 -> SkillsEditor(resume = resume, viewModel = viewModel)
                4 -> ProjectsEditor(resume = resume, viewModel = viewModel)
                5 -> CustomSectionsEditor(resume = resume, viewModel = viewModel)
            }
        }
    }
}

@Composable
fun PersonalInfoEditor(resume: ResumeEntity, viewModel: ResumeViewModel) {
    var fullName by remember(resume) { mutableStateOf(resume.fullName) }
    var email by remember(resume) { mutableStateOf(resume.email) }
    var phone by remember(resume) { mutableStateOf(resume.phone) }
    var location by remember(resume) { mutableStateOf(resume.location) }
    var linkedin by remember(resume) { mutableStateOf(resume.linkedin) }
    var website by remember(resume) { mutableStateOf(resume.website) }
    var summary by remember(resume) { mutableStateOf(resume.summary) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            text = "Personal & Contact Information",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold
        )

        OutlinedTextField(
            value = fullName,
            onValueChange = {
                fullName = it
                viewModel.updatePersonalInfo(fullName, email, phone, location, linkedin, website, summary)
            },
            label = { Text("Full Name") },
            leadingIcon = { Icon(Icons.Default.Person, contentDescription = null) },
            modifier = Modifier.fillMaxWidth()
        )

        Row(
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            OutlinedTextField(
                value = email,
                onValueChange = {
                    email = it
                    viewModel.updatePersonalInfo(fullName, email, phone, location, linkedin, website, summary)
                },
                label = { Text("Email Address") },
                leadingIcon = { Icon(Icons.Default.Email, contentDescription = null) },
                modifier = Modifier.weight(1f),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email)
            )

            OutlinedTextField(
                value = phone,
                onValueChange = {
                    phone = it
                    viewModel.updatePersonalInfo(fullName, email, phone, location, linkedin, website, summary)
                },
                label = { Text("Phone Number") },
                leadingIcon = { Icon(Icons.Default.Phone, contentDescription = null) },
                modifier = Modifier.weight(1f),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone)
            )
        }

        OutlinedTextField(
            value = location,
            onValueChange = {
                location = it
                viewModel.updatePersonalInfo(fullName, email, phone, location, linkedin, website, summary)
            },
            label = { Text("Location (e.g. San Francisco, CA)") },
            leadingIcon = { Icon(Icons.Default.LocationOn, contentDescription = null) },
            modifier = Modifier.fillMaxWidth()
        )

        Row(
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            OutlinedTextField(
                value = linkedin,
                onValueChange = {
                    linkedin = it
                    viewModel.updatePersonalInfo(fullName, email, phone, location, linkedin, website, summary)
                },
                label = { Text("LinkedIn Profile Link") },
                leadingIcon = { Icon(Icons.Default.Link, contentDescription = null) },
                modifier = Modifier.weight(1f)
            )

            OutlinedTextField(
                value = website,
                onValueChange = {
                    website = it
                    viewModel.updatePersonalInfo(fullName, email, phone, location, linkedin, website, summary)
                },
                label = { Text("GitHub / Portfolio Link") },
                leadingIcon = { Icon(Icons.Default.Public, contentDescription = null) },
                modifier = Modifier.weight(1f)
            )
        }

        Divider()

        Text(
            text = "Professional Summary",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold
        )
        Text(
            text = "An ATS-friendly summary should highlight your core value, top accomplishments, and critical keywords in 2-4 sentences.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        OutlinedTextField(
            value = summary,
            onValueChange = {
                summary = it
                viewModel.updatePersonalInfo(fullName, email, phone, location, linkedin, website, summary)
            },
            label = { Text("Summary") },
            modifier = Modifier
                .fillMaxWidth()
                .height(150.dp),
            maxLines = 10
        )
        
        val summaryWords = summary.split(Regex("\\s+")).filter { it.isNotBlank() }.size
        Text(
            text = "Word count: $summaryWords words (Optimal range: 40 - 150 words)",
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold,
            color = if (summaryWords in 40..150) Color(0xFF5D624C) else Color(0xFFB4904C)
        )
    }
}

@Composable
fun ExperienceEditor(resume: ResumeEntity, viewModel: ResumeViewModel) {
    val experiences = resume.getExperiences()
    var showAddDialog by remember { mutableStateOf(false) }
    var editingExp by remember { mutableStateOf<Experience?>(null) }

    Column(modifier = Modifier.fillMaxSize()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Work Experience",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            IconButton(onClick = {
                editingExp = null
                showAddDialog = true
            }) {
                Icon(Icons.Default.Add, contentDescription = "Add Work Experience", tint = MaterialTheme.colorScheme.primary)
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        if (experiences.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(24.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "No experience items added yet. Click '+' above.",
                    style = MaterialTheme.typography.bodyMedium,
                    fontStyle = FontStyle.Italic,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        } else {
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                items(experiences) { exp ->
                    Card(
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f)),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.Top
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = exp.jobTitle,
                                        fontWeight = FontWeight.Bold,
                                        style = MaterialTheme.typography.bodyLarge
                                    )
                                    Text(
                                        text = exp.company,
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontWeight = FontWeight.Medium,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                    Text(
                                        text = "${exp.startDate} - ${exp.endDate}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Row {
                                    IconButton(onClick = {
                                        editingExp = exp
                                        showAddDialog = true
                                    }) {
                                        Icon(Icons.Default.Edit, contentDescription = "Edit Experience", modifier = Modifier.size(18.dp))
                                    }
                                    IconButton(onClick = { viewModel.removeExperience(exp.id) }) {
                                        Icon(Icons.Default.Delete, contentDescription = "Delete", tint = MaterialTheme.colorScheme.error, modifier = Modifier.size(18.dp))
                                    }
                                }
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = exp.description,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 4,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }
        }
    }

    if (showAddDialog) {
        ExperienceFormDialog(
            exp = editingExp,
            onDismiss = { showAddDialog = false },
            onSave = { savedExp ->
                if (editingExp == null) {
                    viewModel.addExperience(savedExp)
                } else {
                    viewModel.updateExperience(savedExp)
                }
                showAddDialog = false
            }
        )
    }
}

@Composable
fun ExperienceFormDialog(
    exp: Experience?,
    onDismiss: () -> Unit,
    onSave: (Experience) -> Unit
) {
    var jobTitle by remember { mutableStateOf(exp?.jobTitle ?: "") }
    var company by remember { mutableStateOf(exp?.company ?: "") }
    var startDate by remember { mutableStateOf(exp?.startDate ?: "") }
    var endDate by remember { mutableStateOf(exp?.endDate ?: "") }
    var description by remember { mutableStateOf(exp?.description ?: "") }

    var selectedVerbCategory by remember { mutableStateOf("Leadership & Management") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (exp == null) "Add Work Experience" else "Edit Work Experience") },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedTextField(
                    value = jobTitle,
                    onValueChange = { jobTitle = it },
                    label = { Text("Job Title (e.g. Software Engineer)") },
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = company,
                    onValueChange = { company = it },
                    label = { Text("Company (e.g. Acme Corp)") },
                    modifier = Modifier.fillMaxWidth()
                )

                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    OutlinedTextField(
                        value = startDate,
                        onValueChange = { startDate = it },
                        label = { Text("Start (e.g., Jan 2024)") },
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = endDate,
                        onValueChange = { endDate = it },
                        label = { Text("End (e.g., Present)") },
                        modifier = Modifier.weight(1f)
                    )
                }

                Divider()

                // ATS Action Verbs Injector:
                Text(
                    text = "ATS Action Verbs Assistant (Tap to Add)",
                    style = MaterialTheme.typography.bodySmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )

                // Verb Category Tabs
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    items(AtsOptimizer.ACTION_VERBS_CATEGORIES.keys.toList()) { cat ->
                        FilterChip(
                            selected = selectedVerbCategory == cat,
                            onClick = { selectedVerbCategory = cat },
                            label = { Text(cat.split(" & ").first(), fontSize = 11.sp) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = MaterialTheme.colorScheme.primaryContainer
                            )
                        )
                    }
                }

                // Verb list
                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    mainAxisSpacing = 6.FluxDp(),
                    crossAxisSpacing = 6.FluxDp()
                ) {
                    val verbs = AtsOptimizer.ACTION_VERBS_CATEGORIES[selectedVerbCategory] ?: emptyList()
                    verbs.forEach { verb ->
                        Card(
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                            modifier = Modifier.clickable {
                                val sentenceStart = if (description.isEmpty()) "" else if (description.endsWith("\n") || description.endsWith(" ")) "" else " "
                                description += "$sentenceStart$verb "
                            },
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text(
                                text = verb,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }

                OutlinedTextField(
                    value = description,
                    onValueChange = { description = it },
                    label = { Text("Job Description (Bullet Points)") },
                    placeholder = { Text("• Spearheaded redesign of API...\n• Reduced latency by 20%...") },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(140.dp),
                    maxLines = 10
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onSave(
                        Experience(
                            id = exp?.id ?: java.util.UUID.randomUUID().toString(),
                            jobTitle = jobTitle,
                            company = company,
                            startDate = startDate,
                            endDate = endDate,
                            description = description
                        )
                    )
                },
                enabled = jobTitle.isNotBlank() && company.isNotBlank()
            ) {
                Text("Save")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}

@Composable
fun EducationEditor(resume: ResumeEntity, viewModel: ResumeViewModel) {
    val educations = resume.getEducations()
    var showAddDialog by remember { mutableStateOf(false) }
    var editingEdu by remember { mutableStateOf<Education?>(null) }

    Column(modifier = Modifier.fillMaxSize()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Education Details",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            IconButton(onClick = {
                editingEdu = null
                showAddDialog = true
            }) {
                Icon(Icons.Default.Add, contentDescription = "Add Education", tint = MaterialTheme.colorScheme.primary)
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        if (educations.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(24.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "No education details added yet.",
                    style = MaterialTheme.typography.bodyMedium,
                    fontStyle = FontStyle.Italic,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        } else {
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                items(educations) { edu ->
                    Card(
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f)),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.Top
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = edu.degree,
                                        fontWeight = FontWeight.Bold,
                                        style = MaterialTheme.typography.bodyLarge
                                    )
                                    Text(
                                        text = edu.school,
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontWeight = FontWeight.Medium,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                    Text(
                                        text = "${edu.startDate} - ${edu.endDate} | GPA: ${edu.gpa}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Row {
                                    IconButton(onClick = {
                                        editingEdu = edu
                                        showAddDialog = true
                                    }) {
                                        Icon(Icons.Default.Edit, contentDescription = "Edit Education", modifier = Modifier.size(18.dp))
                                    }
                                    IconButton(onClick = { viewModel.removeEducation(edu.id) }) {
                                        Icon(Icons.Default.Delete, contentDescription = "Delete", tint = MaterialTheme.colorScheme.error, modifier = Modifier.size(18.dp))
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showAddDialog) {
        EducationFormDialog(
            edu = editingEdu,
            onDismiss = { showAddDialog = false },
            onSave = { savedEdu ->
                if (editingEdu == null) {
                    viewModel.addEducation(savedEdu)
                } else {
                    viewModel.updateEducation(savedEdu)
                }
                showAddDialog = false
            }
        )
    }
}

@Composable
fun EducationFormDialog(
    edu: Education?,
    onDismiss: () -> Unit,
    onSave: (Education) -> Unit
) {
    var degree by remember { mutableStateOf(edu?.degree ?: "") }
    var school by remember { mutableStateOf(edu?.school ?: "") }
    var startDate by remember { mutableStateOf(edu?.startDate ?: "") }
    var endDate by remember { mutableStateOf(edu?.endDate ?: "") }
    var gpa by remember { mutableStateOf(edu?.gpa ?: "") }
    var description by remember { mutableStateOf(edu?.description ?: "") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (edu == null) "Add Education" else "Edit Education") },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedTextField(
                    value = degree,
                    onValueChange = { degree = it },
                    label = { Text("Degree (e.g. BS in CS)") },
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = school,
                    onValueChange = { school = it },
                    label = { Text("School / University (e.g. Stanford)") },
                    modifier = Modifier.fillMaxWidth()
                )

                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    OutlinedTextField(
                        value = startDate,
                        onValueChange = { startDate = it },
                        label = { Text("Start Year (e.g., 2018)") },
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = endDate,
                        onValueChange = { endDate = it },
                        label = { Text("Grad Year (e.g., 2022)") },
                        modifier = Modifier.weight(1f)
                    )
                }

                OutlinedTextField(
                    value = gpa,
                    onValueChange = { gpa = it },
                    label = { Text("GPA (e.g., 3.8/4.0)") },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onSave(
                        Education(
                            id = edu?.id ?: java.util.UUID.randomUUID().toString(),
                            degree = degree,
                            school = school,
                            startDate = startDate,
                            endDate = endDate,
                            gpa = gpa,
                            description = description
                        )
                    )
                },
                enabled = degree.isNotBlank() && school.isNotBlank()
            ) {
                Text("Save")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}

@Composable
fun SkillsEditor(resume: ResumeEntity, viewModel: ResumeViewModel) {
    val skills = resume.getSkills()
    var newSkillName by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf("Technical") }

    val categories = listOf("Technical", "Soft Skills", "Tools", "Languages", "Frameworks")

    Column(modifier = Modifier.fillMaxSize()) {
        Text(
            text = "Skills Inventory",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold
        )
        Text(
            text = "Clean skills list categorized cleanly increases search matches by up to 40%.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Spacer(modifier = Modifier.height(16.dp))

        // Quick skill adder bar
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedTextField(
                value = newSkillName,
                onValueChange = { newSkillName = it },
                label = { Text("Add Skill (e.g., Kotlin)") },
                modifier = Modifier.weight(1f),
                singleLine = true,
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done)
            )

            Button(
                onClick = {
                    if (newSkillName.isNotBlank()) {
                        viewModel.addSkill(Skill(name = newSkillName.trim(), category = selectedCategory))
                        newSkillName = ""
                    }
                },
                modifier = Modifier.height(56.dp)
            ) {
                Icon(Icons.Default.Add, contentDescription = "Add skill")
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        // Category selection row
        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            items(categories) { category ->
                val isSelected = selectedCategory == category
                FilterChip(
                    selected = isSelected,
                    onClick = { selectedCategory = category },
                    label = { Text(category) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = MaterialTheme.colorScheme.primaryContainer
                    )
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // List skills grouped by category
        val grouped = skills.groupBy { it.category }

        if (skills.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(24.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "No skills added yet.",
                    style = MaterialTheme.typography.bodyMedium,
                    fontStyle = FontStyle.Italic,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        } else {
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(16.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                grouped.forEach { (cat, list) ->
                    item {
                        Column {
                            Text(
                                text = cat,
                                style = MaterialTheme.typography.bodyLarge,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            
                            FlowRow(
                                modifier = Modifier.fillMaxWidth(),
                                mainAxisSpacing = 8.FluxDp(),
                                crossAxisSpacing = 8.FluxDp()
                            ) {
                                list.forEach { skill ->
                                    InputChip(
                                        selected = true,
                                        onClick = {},
                                        label = { Text(skill.name) },
                                        trailingIcon = {
                                            Icon(
                                                imageVector = Icons.Default.Close,
                                                contentDescription = "Remove skill",
                                                modifier = Modifier
                                                    .size(16.dp)
                                                    .clickable { viewModel.removeSkill(skill.id) }
                                            )
                                        }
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

@Composable
fun ProjectsEditor(resume: ResumeEntity, viewModel: ResumeViewModel) {
    val projects = resume.getProjects()
    var showAddDialog by remember { mutableStateOf(false) }
    var editingProj by remember { mutableStateOf<Project?>(null) }

    Column(modifier = Modifier.fillMaxSize()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Key Projects",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            IconButton(onClick = {
                editingProj = null
                showAddDialog = true
            }) {
                Icon(Icons.Default.Add, contentDescription = "Add Project", tint = MaterialTheme.colorScheme.primary)
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        if (projects.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(24.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "No projects added yet.",
                    style = MaterialTheme.typography.bodyMedium,
                    fontStyle = FontStyle.Italic,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        } else {
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                items(projects) { proj ->
                    Card(
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f)),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.Top
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = proj.title,
                                        fontWeight = FontWeight.Bold,
                                        style = MaterialTheme.typography.bodyLarge
                                    )
                                    Text(
                                        text = "Role: ${proj.role}",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                    if (proj.url.isNotBlank()) {
                                        Text(
                                            text = proj.url,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.secondary,
                                            fontWeight = FontWeight.SemiBold
                                        )
                                    }
                                }
                                Row {
                                    IconButton(onClick = {
                                        editingProj = proj
                                        showAddDialog = true
                                    }) {
                                        Icon(Icons.Default.Edit, contentDescription = "Edit Project", modifier = Modifier.size(18.dp))
                                    }
                                    IconButton(onClick = { viewModel.removeProject(proj.id) }) {
                                        Icon(Icons.Default.Delete, contentDescription = "Delete", tint = MaterialTheme.colorScheme.error, modifier = Modifier.size(18.dp))
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showAddDialog) {
        ProjectFormDialog(
            proj = editingProj,
            onDismiss = { showAddDialog = false },
            onSave = { savedProj ->
                if (editingProj == null) {
                    viewModel.addProject(savedProj)
                } else {
                    viewModel.updateProject(savedProj)
                }
                showAddDialog = false
            }
        )
    }
}

@Composable
fun ProjectFormDialog(
    proj: Project?,
    onDismiss: () -> Unit,
    onSave: (Project) -> Unit
) {
    var title by remember { mutableStateOf(proj?.title ?: "") }
    var role by remember { mutableStateOf(proj?.role ?: "") }
    var startDate by remember { mutableStateOf(proj?.startDate ?: "") }
    var endDate by remember { mutableStateOf(proj?.endDate ?: "") }
    var url by remember { mutableStateOf(proj?.url ?: "") }
    var description by remember { mutableStateOf(proj?.description ?: "") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (proj == null) "Add Project" else "Edit Project") },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Project Title") },
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = role,
                    onValueChange = { role = it },
                    label = { Text("Your Role (e.g. Lead Dev)") },
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = url,
                    onValueChange = { url = it },
                    label = { Text("Project URL (e.g. github.com/user/app)") },
                    modifier = Modifier.fillMaxWidth()
                )

                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    OutlinedTextField(
                        value = startDate,
                        onValueChange = { startDate = it },
                        label = { Text("Start") },
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = endDate,
                        onValueChange = { endDate = it },
                        label = { Text("End") },
                        modifier = Modifier.weight(1f)
                    )
                }

                OutlinedTextField(
                    value = description,
                    onValueChange = { description = it },
                    label = { Text("Project Description") },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(100.dp),
                    maxLines = 5
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onSave(
                        Project(
                            id = proj?.id ?: java.util.UUID.randomUUID().toString(),
                            title = title,
                            role = role,
                            startDate = startDate,
                            endDate = endDate,
                            url = url,
                            description = description
                        )
                    )
                },
                enabled = title.isNotBlank()
            ) {
                Text("Save")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}

@Composable
fun CustomSectionsEditor(resume: ResumeEntity, viewModel: ResumeViewModel) {
    val certs = resume.getCertificationsList()
    val langs = resume.getLanguagesList()

    var newCert by remember { mutableStateOf("") }
    var newLang by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        // Certifications
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text(
                text = "Certifications & Licensure",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = newCert,
                    onValueChange = { newCert = it },
                    label = { Text("Add Certification (e.g. AWS Cloud)") },
                    modifier = Modifier.weight(1f),
                    singleLine = true
                )
                Button(
                    onClick = {
                        if (newCert.isNotBlank()) {
                            viewModel.addCertification(newCert.trim())
                            newCert = ""
                        }
                    },
                    modifier = Modifier.height(56.dp)
                ) {
                    Icon(Icons.Default.Add, contentDescription = "Add cert")
                }
            }

            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                mainAxisSpacing = 8.FluxDp(),
                crossAxisSpacing = 8.FluxDp()
            ) {
                certs.forEach { cert ->
                    InputChip(
                        selected = true,
                        onClick = {},
                        label = { Text(cert, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                        trailingIcon = {
                            Icon(
                                imageVector = Icons.Default.Close,
                                contentDescription = "Remove cert",
                                modifier = Modifier
                                    .size(16.dp)
                                    .clickable { viewModel.removeCertification(cert) }
                            )
                        }
                    )
                }
            }
        }

        Divider()

        // Languages
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text(
                text = "Languages",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = newLang,
                    onValueChange = { newLang = it },
                    label = { Text("Add Language (e.g. Spanish (Fluent))") },
                    modifier = Modifier.weight(1f),
                    singleLine = true
                )
                Button(
                    onClick = {
                        if (newLang.isNotBlank()) {
                            viewModel.addLanguage(newLang.trim())
                            newLang = ""
                        }
                    },
                    modifier = Modifier.height(56.dp)
                ) {
                    Icon(Icons.Default.Add, contentDescription = "Add language")
                }
            }

            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                mainAxisSpacing = 8.FluxDp(),
                crossAxisSpacing = 8.FluxDp()
            ) {
                langs.forEach { lang ->
                    InputChip(
                        selected = true,
                        onClick = {},
                        label = { Text(lang) },
                        trailingIcon = {
                            Icon(
                                imageVector = Icons.Default.Close,
                                contentDescription = "Remove language",
                                modifier = Modifier
                                    .size(16.dp)
                                    .clickable { viewModel.removeLanguage(lang) }
                            )
                        }
                    )
                }
            }
        }
    }
}

@Composable
fun TemplateSelectorSection(resume: ResumeEntity, viewModel: ResumeViewModel) {
    val templates = listOf(
        TemplateItem("modern_ats", "Technology / ATS Optim", "Perfect for tech positions. Features bold headers, clean skills layout, and standard sans-serif font.", Icons.Default.Code),
        TemplateItem("classic_executive", "Business / Executive", "Traditional serif design. Elegant centered heading, perfect for management, consulting, and finance.", Icons.Default.BusinessCenter),
        TemplateItem("creative_accent", "Creative / Marketing", "Stylish design with left colored indicators. Best for marketing, visual design, and product management.", Icons.Default.Brush),
        TemplateItem("clinical_clean", "Healthcare / Medicine", "Structured teal design emphasizing Certifications, Licensure, and clean experience blocks upfront.", Icons.Default.MedicalServices),
        TemplateItem("academic_serif", "Academic / Research CV", "Minimalist, high-density traditional serif resume. High priority on education, details, and traditional style.", Icons.Default.School)
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            text = "Choose Industry-Optimized Style",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold
        )
        Text(
            text = "Different industries prioritize different styles. ATS scanners easily parse all these layouts, but hiring managers prefer specific visual cues.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        templates.forEach { temp ->
            val isSelected = resume.templateId == temp.id
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { viewModel.updateTemplate(temp.id) },
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(
                    containerColor = if (isSelected) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.3f) else MaterialTheme.colorScheme.surface
                ),
                border = BorderStroke(
                    width = if (isSelected) 2.dp else 1.dp,
                    color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant
                )
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .background(
                                color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant,
                                shape = CircleShape
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = temp.icon,
                            contentDescription = null,
                            tint = if (isSelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    Spacer(modifier = Modifier.width(16.dp))

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = temp.name,
                            fontWeight = FontWeight.Bold,
                            style = MaterialTheme.typography.titleMedium
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = temp.description,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    if (isSelected) {
                        Icon(
                            imageVector = Icons.Default.CheckCircle,
                            contentDescription = "Selected",
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                }
            }
        }
    }
}

data class TemplateItem(
    val id: String,
    val name: String,
    val description: String,
    val icon: ImageVector
)

@Composable
fun AtsOptimizerSection(
    resume: ResumeEntity,
    viewModel: ResumeViewModel,
    jobDescription: String,
    analysis: AtsOptimizer.AnalysisResult?
) {
    var showVerbInfoDialog by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = "ATS Core Optimizer",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "100% Offline On-Device Parsing Engine",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.Bold
                )
            }
            TextButton(onClick = { showVerbInfoDialog = true }) {
                Icon(Icons.Default.HelpOutline, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text("Verb Guide")
            }
        }

        // Job Description Input Box
        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = "Paste Job Description to Analyze Fit",
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "We'll run an offline text scanner to extract target keywords and compare them against your resume content.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(12.dp))
                OutlinedTextField(
                    value = jobDescription,
                    onValueChange = { viewModel.updateJobDescription(it) },
                    label = { Text("Job Description Text") },
                    placeholder = { Text("Paste requirements, skillsets, and duties here...") },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(120.dp),
                    maxLines = 10
                )
            }
        }

        if (analysis != null) {
            // Match score circle/metric
            Card(
                colors = CardDefaults.cardColors(
                    containerColor = when {
                        analysis.matchScore >= 80 -> Color(0xFFEAF0D8)
                        analysis.matchScore >= 50 -> Color(0xFFF9F6E0)
                        else -> Color(0xFFF6ECE8)
                    }
                ),
                shape = RoundedCornerShape(16.dp)
            ) {
                Row(
                    modifier = Modifier
                        .padding(16.dp)
                        .fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(72.dp)
                            .background(
                                color = when {
                                    analysis.matchScore >= 80 -> Color(0xFF5D624C)
                                    analysis.matchScore >= 50 -> Color(0xFFB4904C)
                                    else -> Color(0xFF9E4D45)
                                },
                                shape = CircleShape
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "${analysis.matchScore}%",
                            color = Color.White,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 20.sp
                        )
                    }

                    Spacer(modifier = Modifier.width(16.dp))

                    Column {
                        Text(
                            text = when {
                                analysis.matchScore >= 80 -> "High ATS Fit Potential!"
                                analysis.matchScore >= 50 -> "Moderate ATS Match"
                                else -> "Requires Keyword Alignment"
                            },
                            fontWeight = FontWeight.Bold,
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = when {
                                analysis.matchScore >= 80 -> "Your CV has exceptional keyword parity and meets core formatting criteria."
                                analysis.matchScore >= 50 -> "Adding a few missing keywords and polishing summary length will boost your rank."
                                else -> "Recruiter parsers might filter this out. Add the recommended keywords below and use action verbs."
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            // Keyword analysis results if JD entered
            if (jobDescription.isNotBlank()) {
                Text(
                    text = "Keyword Parity Analysis",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )

                if (analysis.missingKeywords.isNotEmpty()) {
                    Card(
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f)),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Text(
                                text = "Missing Key Terms (Incorporate these):",
                                fontWeight = FontWeight.Bold,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.error
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            FlowRow(
                                modifier = Modifier.fillMaxWidth(),
                                mainAxisSpacing = 6.FluxDp(),
                                crossAxisSpacing = 6.FluxDp()
                            ) {
                                analysis.missingKeywords.forEach { kw ->
                                    SuggestionChip(
                                        onClick = {
                                            // Quick copy click
                                        },
                                        label = { Text(kw) }
                                    )
                                }
                            }
                        }
                    }
                }

                if (analysis.foundKeywords.isNotEmpty()) {
                    Card(
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.2f)),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Text(
                                text = "Successfully Matched Terms:",
                                fontWeight = FontWeight.Bold,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            FlowRow(
                                modifier = Modifier.fillMaxWidth(),
                                mainAxisSpacing = 6.FluxDp(),
                                crossAxisSpacing = 6.FluxDp()
                            ) {
                                analysis.foundKeywords.forEach { kw ->
                                    InputChip(
                                        selected = true,
                                        onClick = {},
                                        label = { Text(kw) },
                                        leadingIcon = { Icon(Icons.Default.Check, contentDescription = null, modifier = Modifier.size(12.dp)) }
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Formatting & Structure Checklist
            Text(
                text = "ATS Compliance Checklist",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )

            analysis.checklist.forEach { item ->
                Card(
                    colors = CardDefaults.cardColors(
                        containerColor = if (item.isPassed) MaterialTheme.colorScheme.surface else MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.2f)
                    ),
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, if (item.isPassed) MaterialTheme.colorScheme.outlineVariant else MaterialTheme.colorScheme.error.copy(alpha = 0.3f))
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Icon(
                                imageVector = if (item.isPassed) Icons.Default.CheckCircle else Icons.Default.Cancel,
                                contentDescription = null,
                                tint = if (item.isPassed) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error,
                                modifier = Modifier.size(24.dp)
                            )
                            Column {
                                Text(
                                    text = item.title,
                                    fontWeight = FontWeight.Bold,
                                    style = MaterialTheme.typography.bodyMedium
                                )
                                Text(
                                    text = item.suggestions,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    if (showVerbInfoDialog) {
        AlertDialog(
            onDismissRequest = { showVerbInfoDialog = false },
            title = { Text("ATS Strong Verbs Directory") },
            text = {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Text(
                        text = "ATS algorithms look for active descriptions of achievements. Start bullet points with action verbs, and avoid weak passive language like 'helped' or 'responsible for'.",
                        style = MaterialTheme.typography.bodyMedium
                    )

                    AtsOptimizer.ACTION_VERBS_CATEGORIES.forEach { (cat, verbs) ->
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(
                                text = cat,
                                fontWeight = FontWeight.Bold,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Text(
                                text = verbs.joinToString(", "),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            },
            confirmButton = {
                Button(onClick = { showVerbInfoDialog = false }) {
                    Text("Understood")
                }
            }
        )
    }
}

@Composable
fun PreviewAndExportSection(resume: ResumeEntity, viewModel: ResumeViewModel) {
    val context = LocalContext.current
    val experiences = resume.getExperiences()
    val educations = resume.getEducations()
    val skills = resume.getSkills()
    val projects = resume.getProjects()
    val certs = resume.getCertificationsList()
    val langs = resume.getLanguagesList()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = "PDF Export",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "Convert to PDF completely offline",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Button(
                onClick = {
                    PdfExporter.exportToPdf(context, resume)
                    Toast.makeText(context, "Exporting PDF...", Toast.LENGTH_SHORT).show()
                },
                shape = RoundedCornerShape(12.dp)
            ) {
                Icon(Icons.Default.PictureAsPdf, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Save as PDF")
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Visual representation of the Resume sheet
        Card(
            colors = CardDefaults.cardColors(containerColor = Color.White),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
            shape = RoundedCornerShape(8.dp),
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
        ) {
            Column(
                modifier = Modifier
                    .padding(20.dp)
                    .fillMaxWidth()
            ) {
                // Header
                Text(
                    text = resume.fullName.ifBlank { "YOUR NAME" },
                    fontSize = 22.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = Color.Black,
                    textAlign = if (resume.templateId == "classic_executive") TextAlign.Center else TextAlign.Start,
                    modifier = Modifier.fillMaxWidth()
                )
                
                Spacer(modifier = Modifier.height(6.dp))
                
                // Contact info
                val contacts = listOf(resume.email, resume.phone, resume.location, resume.linkedin, resume.website).filter { it.isNotBlank() }
                Text(
                    text = contacts.joinToString("  •  "),
                    fontSize = 11.sp,
                    color = Color.DarkGray,
                    textAlign = if (resume.templateId == "classic_executive") TextAlign.Center else TextAlign.Start,
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(12.dp))

                if (resume.summary.isNotBlank()) {
                    Text(
                        text = resume.summary,
                        fontSize = 12.sp,
                        color = Color.Black,
                        lineHeight = 18.sp,
                        textAlign = TextAlign.Justify
                    )
                }

                // Experience section
                if (experiences.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        text = "WORK EXPERIENCE",
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                        color = Color.Black,
                        letterSpacing = 1.sp
                    )
                    Divider(color = Color.Black, thickness = 1.dp, modifier = Modifier.padding(vertical = 4.dp))

                    experiences.forEach { exp ->
                        Column(modifier = Modifier.padding(vertical = 4.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = "${exp.jobTitle} - ${exp.company}",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 12.sp,
                                    color = Color.Black
                                )
                                Text(
                                    text = "${exp.startDate} - ${exp.endDate}",
                                    fontSize = 11.sp,
                                    color = Color.DarkGray
                                )
                            }
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = exp.description,
                                fontSize = 11.sp,
                                color = Color.DarkGray,
                                lineHeight = 16.sp
                            )
                        }
                    }
                }

                // Projects Section
                if (projects.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        text = "KEY PROJECTS",
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                        color = Color.Black,
                        letterSpacing = 1.sp
                    )
                    Divider(color = Color.Black, thickness = 1.dp, modifier = Modifier.padding(vertical = 4.dp))

                    projects.forEach { proj ->
                        Column(modifier = Modifier.padding(vertical = 4.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = proj.title + if (proj.role.isNotBlank()) " (${proj.role})" else "",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 12.sp,
                                    color = Color.Black
                                )
                                Text(
                                    text = "${proj.startDate} - ${proj.endDate}",
                                    fontSize = 11.sp,
                                    color = Color.DarkGray
                                )
                            }
                            if (proj.url.isNotBlank()) {
                                Text(text = proj.url, fontSize = 10.sp, color = Color.Gray)
                            }
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = proj.description,
                                fontSize = 11.sp,
                                color = Color.DarkGray,
                                lineHeight = 16.sp
                            )
                        }
                    }
                }

                // Skills Section
                if (skills.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        text = "CORE SKILLS",
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                        color = Color.Black,
                        letterSpacing = 1.sp
                    )
                    Divider(color = Color.Black, thickness = 1.dp, modifier = Modifier.padding(vertical = 4.dp))

                    val skillGroups = skills.groupBy { it.category }
                    skillGroups.forEach { (cat, list) ->
                        Row(modifier = Modifier.padding(vertical = 2.dp)) {
                            Text(text = "$cat: ", fontWeight = FontWeight.Bold, fontSize = 11.sp, color = Color.Black)
                            Text(text = list.joinToString(", ") { it.name }, fontSize = 11.sp, color = Color.DarkGray)
                        }
                    }
                }

                // Education Section
                if (educations.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        text = "EDUCATION",
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                        color = Color.Black,
                        letterSpacing = 1.sp
                    )
                    Divider(color = Color.Black, thickness = 1.dp, modifier = Modifier.padding(vertical = 4.dp))

                    educations.forEach { edu ->
                        Column(modifier = Modifier.padding(vertical = 4.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = "${edu.degree} - ${edu.school}",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 12.sp,
                                    color = Color.Black
                                )
                                Text(
                                    text = "${edu.startDate} - ${edu.endDate}",
                                    fontSize = 11.sp,
                                    color = Color.DarkGray
                                )
                            }
                            if (edu.gpa.isNotBlank()) {
                                Text(text = "GPA: ${edu.gpa}", fontSize = 11.sp, color = Color.DarkGray)
                            }
                        }
                    }
                }

                // Certifications & Languages
                if (certs.isNotEmpty() || langs.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        text = "CERTIFICATIONS & LANGUAGES",
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                        color = Color.Black,
                        letterSpacing = 1.sp
                    )
                    Divider(color = Color.Black, thickness = 1.dp, modifier = Modifier.padding(vertical = 4.dp))

                    if (certs.isNotEmpty()) {
                        Text(text = "Certifications:", fontWeight = FontWeight.Bold, fontSize = 11.sp, color = Color.Black)
                        certs.forEach { cert ->
                            Text(text = "• $cert", fontSize = 11.sp, color = Color.DarkGray)
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                    }

                    if (langs.isNotEmpty()) {
                        Text(text = "Languages:", fontWeight = FontWeight.Bold, fontSize = 11.sp, color = Color.Black)
                        Text(text = langs.joinToString(", "), fontSize = 11.sp, color = Color.DarkGray)
                    }
                }
            }
        }
    }
}

/**
 * Super lightweight FlowRow implementation for older Compose versions.
 * Arranges items in horizontal rows and wraps them when they exceed maximum available width.
 */
@Composable
fun FlowRow(
    modifier: Modifier = Modifier,
    mainAxisSpacing: androidx.compose.ui.unit.Dp = 0.dp,
    crossAxisSpacing: androidx.compose.ui.unit.Dp = 0.dp,
    content: @Composable () -> Unit
) {
    androidx.compose.ui.layout.Layout(
        content = content,
        modifier = modifier
    ) { measurables, constraints ->
        val placeables = measurables.map { it.measure(constraints.copy(minWidth = 0, minHeight = 0)) }
        val layoutWidth = constraints.maxWidth
        
        val rows = mutableListOf<List<androidx.compose.ui.layout.Placeable>>()
        var currentRow = mutableListOf<androidx.compose.ui.layout.Placeable>()
        var currentRowWidth = 0
        
        val mainSpacingPx = mainAxisSpacing.roundToPx()
        val crossSpacingPx = crossAxisSpacing.roundToPx()

        placeables.forEach { placeable ->
            if (currentRowWidth + placeable.width > layoutWidth && currentRow.isNotEmpty()) {
                rows.add(currentRow)
                currentRow = mutableListOf()
                currentRowWidth = 0
            }
            currentRow.add(placeable)
            currentRowWidth += placeable.width + mainSpacingPx
        }
        if (currentRow.isNotEmpty()) {
            rows.add(currentRow)
        }

        var totalHeight = 0
        val rowHeights = rows.map { row ->
            val rowHeight = row.maxOfOrNull { it.height } ?: 0
            totalHeight += rowHeight + crossSpacingPx
            rowHeight
        }
        if (totalHeight > 0) totalHeight -= crossSpacingPx

        layout(layoutWidth, totalHeight.coerceAtLeast(0)) {
            var y = 0
            rows.forEachIndexed { rowIndex, row ->
                var x = 0
                val rowHeight = rowHeights[rowIndex]
                row.forEach { placeable ->
                    placeable.placeRelative(x, y + (rowHeight - placeable.height) / 2)
                    x += placeable.width + mainSpacingPx
                }
                y += rowHeight + crossSpacingPx
            }
        }
    }
}

@Composable
fun QuickAtsTesterCard(onOpenTester: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer
        ),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .background(
                        color = MaterialTheme.colorScheme.primary,
                        shape = CircleShape
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.QueryStats,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onPrimary,
                    modifier = Modifier.size(24.dp)
                )
            }
            Spacer(modifier = Modifier.width(16.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Quick ATS CV Tester",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onPrimaryContainer
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = "Paste any existing CV text and Job Description to run an instant offline compliance match check.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f)
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Button(
                onClick = onOpenTester,
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary
                ),
                shape = RoundedCornerShape(10.dp)
            ) {
                Text("Test", fontWeight = FontWeight.Bold)
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun QuickAtsTesterDialog(
    onDismissRequest: () -> Unit
) {
    var cvText by remember { mutableStateOf("") }
    var jobDesc by remember { mutableStateOf("") }
    var result by remember { mutableStateOf<AtsOptimizer.PastedAnalysisResult?>(null) }
    var isAnalyzing by remember { mutableStateOf(false) }

    val context = LocalContext.current
    val fileLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        uri?.let {
            try {
                context.contentResolver.openInputStream(it)?.use { inputStream ->
                    val text = inputStream.bufferedReader().use { reader -> reader.readText() }
                    if (text.isNotBlank()) {
                        cvText = text
                        Toast.makeText(context, "CV file loaded successfully!", Toast.LENGTH_SHORT).show()
                    } else {
                        Toast.makeText(context, "The selected file is empty.", Toast.LENGTH_SHORT).show()
                    }
                }
            } catch (e: Exception) {
                Toast.makeText(context, "Failed to read file: ${e.localizedMessage}", Toast.LENGTH_LONG).show()
            }
        }
    }

    Dialog(
        onDismissRequest = onDismissRequest,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier.fillMaxSize(),
            color = MaterialTheme.colorScheme.background
        ) {
            Column(
                modifier = Modifier.fillMaxSize()
            ) {
                // Header Bar
                TopAppBar(
                    title = {
                        Text(
                            text = "Quick ATS CV Tester",
                            fontWeight = FontWeight.Bold,
                            style = MaterialTheme.typography.titleLarge
                        )
                    },
                    navigationIcon = {
                        IconButton(onClick = onDismissRequest) {
                            Icon(Icons.Default.Close, contentDescription = "Close")
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = MaterialTheme.colorScheme.surfaceColorAtElevation(2.dp)
                    )
                )

                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(16.dp)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    if (result == null) {
                        // Intro text
                        Card(
                            colors = CardDefaults.cardColors(
                                containerColor = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.5f)
                            ),
                            shape = RoundedCornerShape(16.dp)
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Text(
                                    text = "Ready to audit your CV?",
                                    fontWeight = FontWeight.Bold,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.onSecondaryContainer
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = "Paste any existing text-based CV or resume below. We'll extract its sections, contact details, action verb count, and perform an instant compliance check against standard ATS criteria.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSecondaryContainer.copy(alpha = 0.8f)
                                )
                            }
                        }

                        // CV Text Input & Upload File Trigger
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "CV / Resume Content",
                                fontWeight = FontWeight.Bold,
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.primary
                            )
                            FilledTonalButton(
                                onClick = { fileLauncher.launch("*/*") },
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Upload,
                                    contentDescription = "Upload CV File",
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Upload File", style = MaterialTheme.typography.bodySmall)
                            }
                        }

                        // CV Text Input
                        OutlinedTextField(
                            value = cvText,
                            onValueChange = { cvText = it },
                            label = { Text("Paste or Upload Your CV / Resume Text") },
                            placeholder = { Text("Paste all content from your PDF or Word resume here, or upload a text file...") },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(220.dp),
                            maxLines = 25,
                            shape = RoundedCornerShape(12.dp)
                        )

                        // Job Description Input
                        OutlinedTextField(
                            value = jobDesc,
                            onValueChange = { jobDesc = it },
                            label = { Text("Paste Job Description (Optional but Recommended)") },
                            placeholder = { Text("Paste target job requirements and duties to check keyword match percentage...") },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(140.dp),
                            maxLines = 15,
                            shape = RoundedCornerShape(12.dp)
                        )

                        Spacer(modifier = Modifier.height(8.dp))

                        // Scan Action Button
                        Button(
                            onClick = {
                                isAnalyzing = true
                                result = AtsOptimizer.analyzePastedResume(cvText, jobDesc)
                                isAnalyzing = false
                            },
                            enabled = cvText.isNotBlank() && !isAnalyzing,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(56.dp),
                            shape = RoundedCornerShape(14.dp)
                        ) {
                            if (isAnalyzing) {
                                CircularProgressIndicator(
                                    color = MaterialTheme.colorScheme.onPrimary,
                                    modifier = Modifier.size(24.dp)
                                )
                            } else {
                                Icon(Icons.Default.QueryStats, contentDescription = null)
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Analyze CV for ATS", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                            }
                        }
                    } else {
                        // Results Screen
                        val analysis = result!!

                        // Large Score Card
                        Card(
                            colors = CardDefaults.cardColors(
                                containerColor = when {
                                    analysis.matchScore >= 80 -> Color(0xFFEAF0D8)
                                    analysis.matchScore >= 50 -> Color(0xFFF9F6E0)
                                    else -> Color(0xFFF6ECE8)
                                }
                            ),
                            shape = RoundedCornerShape(24.dp)
                        ) {
                            Row(
                                modifier = Modifier
                                    .padding(20.dp)
                                    .fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(84.dp)
                                        .background(
                                            color = when {
                                                analysis.matchScore >= 80 -> Color(0xFF5D624C)
                                                analysis.matchScore >= 50 -> Color(0xFFB4904C)
                                                else -> Color(0xFF9E4D45)
                                            },
                                            shape = CircleShape
                                        ),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = "${analysis.matchScore}%",
                                        color = Color.White,
                                        fontWeight = FontWeight.ExtraBold,
                                        fontSize = 24.sp
                                    )
                                }

                                Spacer(modifier = Modifier.width(20.dp))

                                Column {
                                    Text(
                                        text = when {
                                            analysis.matchScore >= 80 -> "High ATS Fit Potential!"
                                            analysis.matchScore >= 50 -> "Moderate ATS Match"
                                            else -> "Requires Alignment"
                                        },
                                        fontWeight = FontWeight.Bold,
                                        style = MaterialTheme.typography.titleMedium,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = "This score reflects contact details completeness, keywords matched, action verbs used, and formatting compliance.",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }

                        // Section Detection Details
                        Card(
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                            shape = RoundedCornerShape(16.dp)
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Text(
                                    text = "Resume Parse Statistics",
                                    fontWeight = FontWeight.Bold,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                Spacer(modifier = Modifier.height(12.dp))
                                
                                Row(
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text("Word Count:", style = MaterialTheme.typography.bodyMedium)
                                    Text("${cvText.split(Regex("\\s+")).filter { it.isNotBlank() }.size} words", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.bodyMedium)
                                }
                                Divider(
                                    modifier = Modifier.padding(vertical = 8.dp),
                                    color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
                                )
                                
                                Row(
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text("Email Detected:", style = MaterialTheme.typography.bodyMedium)
                                    Text(analysis.detectedEmail ?: "None found ❌", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.bodyMedium)
                                }
                                Divider(
                                    modifier = Modifier.padding(vertical = 8.dp),
                                    color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
                                )

                                Row(
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text("Phone Detected:", style = MaterialTheme.typography.bodyMedium)
                                    Text(analysis.detectedPhone ?: "None found ❌", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.bodyMedium)
                                }
                                Divider(
                                    modifier = Modifier.padding(vertical = 8.dp),
                                    color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
                                )

                                Row(
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text("Found Key Sections:", style = MaterialTheme.typography.bodyMedium)
                                    Text(
                                        if (analysis.detectedSections.isEmpty()) "None" else analysis.detectedSections.joinToString(", "),
                                        fontWeight = FontWeight.Bold,
                                        style = MaterialTheme.typography.bodyMedium
                                    )
                                }
                                if (analysis.missingSections.isNotEmpty()) {
                                    Divider(
                                        modifier = Modifier.padding(vertical = 8.dp),
                                        color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
                                    )
                                    Row(
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Text("Missing Core Sections:", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.error)
                                        Text(
                                            analysis.missingSections.joinToString(", "),
                                            fontWeight = FontWeight.Bold,
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = MaterialTheme.colorScheme.error
                                        )
                                    }
                                }
                            }
                        }

                        // Keywords Matching Section
                        if (jobDesc.isNotBlank()) {
                            Text(
                                text = "Job Requirements Match",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )

                            if (analysis.missingKeywords.isNotEmpty()) {
                                Card(
                                    colors = CardDefaults.cardColors(
                                        containerColor = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.15f)
                                    ),
                                    shape = RoundedCornerShape(12.dp)
                                ) {
                                    Column(modifier = Modifier.padding(12.dp)) {
                                        Text(
                                            text = "Missing Keywords (Incorporate these):",
                                            fontWeight = FontWeight.Bold,
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = MaterialTheme.colorScheme.error
                                        )
                                        Spacer(modifier = Modifier.height(8.dp))
                                        FlowRow(
                                            modifier = Modifier.fillMaxWidth(),
                                            mainAxisSpacing = 6.FluxDp(),
                                            crossAxisSpacing = 6.FluxDp()
                                        ) {
                                            analysis.missingKeywords.forEach { kw ->
                                                SuggestionChip(
                                                    onClick = {},
                                                    label = { Text(kw) }
                                                )
                                            }
                                        }
                                    }
                                }
                            }

                            if (analysis.foundKeywords.isNotEmpty()) {
                                Card(
                                    colors = CardDefaults.cardColors(
                                        containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.2f)
                                    ),
                                    shape = RoundedCornerShape(12.dp)
                                ) {
                                    Column(modifier = Modifier.padding(12.dp)) {
                                        Text(
                                            text = "Successfully Matched Keywords:",
                                            fontWeight = FontWeight.Bold,
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                        Spacer(modifier = Modifier.height(8.dp))
                                        FlowRow(
                                            modifier = Modifier.fillMaxWidth(),
                                            mainAxisSpacing = 6.FluxDp(),
                                            crossAxisSpacing = 6.FluxDp()
                                        ) {
                                            analysis.foundKeywords.forEach { kw ->
                                                InputChip(
                                                    selected = true,
                                                    onClick = {},
                                                    label = { Text(kw) },
                                                    leadingIcon = {
                                                        Icon(
                                                            imageVector = Icons.Default.Check,
                                                            contentDescription = null,
                                                            modifier = Modifier.size(12.dp)
                                                        )
                                                    }
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        // Checklist Cards
                        Text(
                            text = "Formatting Compliance Audit Details",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )

                        analysis.checklist.forEach { item ->
                            Card(
                                colors = CardDefaults.cardColors(
                                    containerColor = if (item.isPassed) MaterialTheme.colorScheme.surface else MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.1f)
                                ),
                                shape = RoundedCornerShape(12.dp),
                                border = BorderStroke(
                                    width = 1.dp,
                                    color = if (item.isPassed) MaterialTheme.colorScheme.outlineVariant else MaterialTheme.colorScheme.error.copy(alpha = 0.3f)
                                )
                            ) {
                                Column(modifier = Modifier.padding(12.dp)) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                                    ) {
                                        Icon(
                                            imageVector = if (item.isPassed) Icons.Default.CheckCircle else Icons.Default.Cancel,
                                            contentDescription = null,
                                            tint = if (item.isPassed) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error,
                                            modifier = Modifier.size(24.dp)
                                        )
                                        Column {
                                            Text(
                                                text = item.title,
                                                fontWeight = FontWeight.Bold,
                                                style = MaterialTheme.typography.bodyMedium
                                            )
                                            Text(
                                                text = item.suggestions,
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        // Recommended verbs to add
                        Card(
                            colors = CardDefaults.cardColors(
                                containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f)
                            ),
                            shape = RoundedCornerShape(16.dp),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Text(
                                    text = "Recommended High-Impact Action Verbs",
                                    fontWeight = FontWeight.Bold,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = "Substitute generic responsibility phrases with some of these active verbs:",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Spacer(modifier = Modifier.height(12.dp))
                                FlowRow(
                                    modifier = Modifier.fillMaxWidth(),
                                    mainAxisSpacing = 6.FluxDp(),
                                    crossAxisSpacing = 6.FluxDp()
                                ) {
                                    analysis.recommendedVerbs.forEach { verb ->
                                        SuggestionChip(
                                            onClick = {},
                                            label = { Text(verb) }
                                        )
                                    }
                                }
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            OutlinedButton(
                                onClick = { result = null },
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Text("Scan Another CV")
                            }
                            Button(
                                onClick = onDismissRequest,
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Text("Finish Test")
                            }
                        }
                    }
                }
            }
        }
    }
}
