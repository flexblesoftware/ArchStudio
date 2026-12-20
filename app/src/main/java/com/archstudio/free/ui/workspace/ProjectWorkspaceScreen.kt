package com.archstudio.free.ui.workspace

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.CheckBox
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Code
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.FormatBold
import androidx.compose.material.icons.rounded.FormatListBulleted
import androidx.compose.material.icons.rounded.Layers
import androidx.compose.material.icons.rounded.Title
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.InputChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.PrimaryTabRow
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.archstudio.free.domain.model.BlueprintDefaults
import com.archstudio.free.domain.model.ProjectBlueprint
import com.archstudio.free.domain.model.ProjectPriority
import com.archstudio.free.domain.model.ProjectStatus
import com.archstudio.free.domain.model.TechCategory
import com.archstudio.free.domain.model.TechStackItem

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProjectWorkspaceScreen(
    onNavigateBack: () -> Unit,
    viewModel: ProjectWorkspaceViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    var selectedTab by remember { mutableIntStateOf(0) }
    var showDeleteConfirm by remember { mutableStateOf(false) }

    LaunchedEffect(uiState.saveBannerMessage) {
        uiState.saveBannerMessage?.let { msg ->
            snackbarHostState.showSnackbar(msg)
            viewModel.clearBanner()
        }
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            TopAppBar(
                navigationIcon = {
                    IconButton(onClick = {
                        if (uiState.hasUnsavedChanges) viewModel.saveChanges()
                        onNavigateBack()
                    }) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = "Back"
                        )
                    }
                },
                title = {
                    Text(
                        text = uiState.project?.title ?: "Blueprint",
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                },
                actions = {
                    IconButton(onClick = { viewModel.saveChanges() }) {
                        Icon(
                            imageVector = Icons.Rounded.Check,
                            contentDescription = "Save blueprint",
                            tint = if (uiState.hasUnsavedChanges) {
                                MaterialTheme.colorScheme.primary
                            } else {
                                MaterialTheme.colorScheme.onSurfaceVariant
                            }
                        )
                    }
                    IconButton(onClick = { showDeleteConfirm = true }) {
                        Icon(
                            imageVector = Icons.Rounded.Delete,
                            contentDescription = "Delete blueprint",
                            tint = MaterialTheme.colorScheme.error
                        )
                    }
                }
            )
        }
    ) { innerPadding ->
        val project = uiState.project
        when {
            uiState.isLoading -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator()
                }
            }
            project == null -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding),
                    contentAlignment = Alignment.Center
                ) {
                    Text("Blueprint not found.")
                }
            }
            else -> {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                ) {
                    PrimaryTabRow(selectedTabIndex = selectedTab) {
                        Tab(
                            selected = selectedTab == 0,
                            onClick = { selectedTab = 0 },
                            text = { Text("Overview") },
                            icon = { Icon(Icons.Rounded.Description, contentDescription = null, modifier = Modifier.size(18.dp)) }
                        )
                        Tab(
                            selected = selectedTab == 1,
                            onClick = { selectedTab = 1 },
                            text = { Text("Tech Stack") },
                            icon = { Icon(Icons.Rounded.Layers, contentDescription = null, modifier = Modifier.size(18.dp)) }
                        )
                        Tab(
                            selected = selectedTab == 2,
                            onClick = { selectedTab = 2 },
                            text = { Text("Dev Notes") },
                            icon = { Icon(Icons.Rounded.Code, contentDescription = null, modifier = Modifier.size(18.dp)) }
                        )
                    }

                    when (selectedTab) {
                        0 -> OverviewTab(
                            project = project,
                            onTitleChange = viewModel::updateTitle,
                            onTaglineChange = viewModel::updateTagline,
                            onProblemChange = viewModel::updateProblemStatement,
                            onAudienceChange = viewModel::updateTargetAudience,
                            onStatusChange = viewModel::updateStatus,
                            onPriorityChange = viewModel::updatePriority,
                            onTogglePlatform = viewModel::togglePlatform
                        )
                        1 -> TechStackTab(
                            project = project,
                            onAddItem = viewModel::addTechStackItem,
                            onRemoveItem = viewModel::removeTechStackItem
                        )
                        2 -> DevNotesTab(
                            markdown = project.notesMarkdown,
                            onMarkdownChange = viewModel::updateNotesMarkdown
                        )
                    }
                }
            }
        }
    }

    if (showDeleteConfirm) {
        AlertDialog(
            onDismissRequest = { showDeleteConfirm = false },
            title = { Text("Delete Blueprint?") },
            text = { Text("This will permanently remove this app blueprint and all its notes from your device.") },
            confirmButton = {
                Button(onClick = {
                    showDeleteConfirm = false
                    viewModel.deleteProject(onNavigateBack)
                }) {
                    Text("Delete")
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteConfirm = false }) {
                    Text("Cancel")
                }
            }
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun OverviewTab(
    project: ProjectBlueprint,
    onTitleChange: (String) -> Unit,
    onTaglineChange: (String) -> Unit,
    onProblemChange: (String) -> Unit,
    onAudienceChange: (String) -> Unit,
    onStatusChange: (ProjectStatus) -> Unit,
    onPriorityChange: (ProjectPriority) -> Unit,
    onTogglePlatform: (String) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        OutlinedTextField(
            value = project.title,
            onValueChange = onTitleChange,
            label = { Text("App / Project Name") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )

        OutlinedTextField(
            value = project.tagline,
            onValueChange = onTaglineChange,
            label = { Text("One-Line Pitch / Tagline") },
            modifier = Modifier.fillMaxWidth(),
            minLines = 2
        )

        SectionTitle("Lifecycle Status")
        Row(
            modifier = Modifier.horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            ProjectStatus.entries.forEach { status ->
                FilterChip(
                    selected = project.status == status,
                    onClick = { onStatusChange(status) },
                    label = { Text(status.label) }
                )
            }
        }

        SectionTitle("Priority")
        Row(
            modifier = Modifier.horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            ProjectPriority.entries.forEach { priority ->
                FilterChip(
                    selected = project.priority == priority,
                    onClick = { onPriorityChange(priority) },
                    label = { Text(priority.label) }
                )
            }
        }

        SectionTitle("Target Platforms")
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            BlueprintDefaults.availablePlatforms.forEach { platform ->
                FilterChip(
                    selected = platform in project.platforms,
                    onClick = { onTogglePlatform(platform) },
                    label = { Text(platform) }
                )
            }
        }

        OutlinedTextField(
            value = project.problemStatement,
            onValueChange = onProblemChange,
            label = { Text("Problem Statement") },
            placeholder = { Text("What painful problem does this app solve?") },
            modifier = Modifier.fillMaxWidth(),
            minLines = 3
        )

        OutlinedTextField(
            value = project.targetAudience,
            onValueChange = onAudienceChange,
            label = { Text("Target Audience & Market") },
            placeholder = { Text("Who will use this app daily?") },
            modifier = Modifier.fillMaxWidth(),
            minLines = 2
        )

        Spacer(modifier = Modifier.height(24.dp))
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun TechStackTab(
    project: ProjectBlueprint,
    onAddItem: (String, TechCategory) -> Unit,
    onRemoveItem: (TechStackItem) -> Unit
) {
    var addDialogCategory by remember { mutableStateOf<TechCategory?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        TechCategory.entries.forEach { category ->
            val itemsInCategory = project.techStack.filter { it.category == category.name }
            val presets = BlueprintDefaults.stackPresets[category].orEmpty()

            Card(
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.45f))
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = category.label,
                            style = MaterialTheme.typography.titleMedium
                        )
                        TextButton(onClick = { addDialogCategory = category }) {
                            Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Custom")
                        }
                    }

                    if (itemsInCategory.isNotEmpty()) {
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            itemsInCategory.forEach { item ->
                                InputChip(
                                    selected = true,
                                    onClick = { onRemoveItem(item) },
                                    label = { Text(item.name) },
                                    trailingIcon = {
                                        Icon(
                                            imageVector = Icons.Rounded.Close,
                                            contentDescription = "Remove",
                                            modifier = Modifier.size(16.dp)
                                        )
                                    }
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                    }

                    Text(
                        text = "Quick Add",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        presets.filter { preset ->
                            itemsInCategory.none { it.name.equals(preset, ignoreCase = true) }
                        }.forEach { preset ->
                            AssistChip(
                                onClick = { onAddItem(preset, category) },
                                label = { Text(preset) }
                            )
                        }
                    }
                }
            }
        }
        Spacer(modifier = Modifier.height(24.dp))
    }

    addDialogCategory?.let { category ->
        var customTech by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { addDialogCategory = null },
            title = { Text("Add to ${category.label}") },
            text = {
                OutlinedTextField(
                    value = customTech,
                    onValueChange = { customTech = it },
                    label = { Text("Technology / Tool Name") },
                    placeholder = { Text("e.g., Supabase, Hilt, WebRTC") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        onAddItem(customTech, category)
                        addDialogCategory = null
                    },
                    enabled = customTech.trim().isNotEmpty()
                ) {
                    Text("Add")
                }
            },
            dismissButton = {
                TextButton(onClick = { addDialogCategory = null }) {
                    Text("Cancel")
                }
            }
        )
    }
}

@Composable
private fun DevNotesTab(
    markdown: String,
    onMarkdownChange: (String) -> Unit
) {
    var previewMode by remember { mutableStateOf(false) }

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
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                FilterChip(
                    selected = !previewMode,
                    onClick = { previewMode = false },
                    label = { Text("Write") },
                    leadingIcon = { Icon(Icons.Rounded.Edit, contentDescription = null, modifier = Modifier.size(16.dp)) }
                )
                FilterChip(
                    selected = previewMode,
                    onClick = { previewMode = true },
                    label = { Text("Preview") },
                    leadingIcon = { Icon(Icons.Rounded.Visibility, contentDescription = null, modifier = Modifier.size(16.dp)) }
                )
            }
            Text(
                text = "${markdown.length} chars",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        if (!previewMode) {
            Spacer(modifier = Modifier.height(8.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                MarkdownActionChip(Icons.Rounded.Title, "H1") {
                    onMarkdownChange(appendSnippet(markdown, "# Heading"))
                }
                MarkdownActionChip(Icons.Rounded.Title, "H2") {
                    onMarkdownChange(appendSnippet(markdown, "## Section"))
                }
                MarkdownActionChip(Icons.Rounded.FormatBold, "Bold") {
                    onMarkdownChange(appendSnippet(markdown, "**important**"))
                }
                MarkdownActionChip(Icons.Rounded.FormatListBulleted, "Bullet") {
                    onMarkdownChange(appendSnippet(markdown, "- Item"))
                }
                MarkdownActionChip(Icons.Rounded.CheckBox, "Task") {
                    onMarkdownChange(appendSnippet(markdown, "- [ ] Task item"))
                }
                MarkdownActionChip(Icons.Rounded.Code, "Code") {
                    onMarkdownChange(appendSnippet(markdown, "```kotlin\n// code\n```"))
                }
            }
            Spacer(modifier = Modifier.height(10.dp))
            OutlinedTextField(
                value = markdown,
                onValueChange = onMarkdownChange,
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                placeholder = { Text("# Architecture & Engineering Notes\n\nWrite specs, user flows, edge cases, and code snippets...") },
                textStyle = MaterialTheme.typography.bodyMedium.copy(fontFamily = FontFamily.Monospace)
            )
        } else {
            Spacer(modifier = Modifier.height(10.dp))
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.45f))
            ) {
                MarkdownPreview(
                    markdown = markdown,
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .padding(16.dp)
                )
            }
        }
    }
}

@Composable
private fun MarkdownActionChip(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    onClick: () -> Unit
) {
    AssistChip(
        onClick = onClick,
        label = { Text(label) },
        leadingIcon = { Icon(icon, contentDescription = null, modifier = Modifier.size(16.dp)) }
    )
}

private fun appendSnippet(current: String, snippet: String): String {
    return if (current.isBlank()) snippet else "$current\n$snippet"
}

@Composable
private fun MarkdownPreview(markdown: String, modifier: Modifier = Modifier) {
    if (markdown.isBlank()) {
        Text(
            text = "No notes written yet. Switch to Write mode to document your app architecture.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = modifier
        )
        return
    }

    val lines = remember(markdown) { markdown.lines() }
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        var inCodeBlock = false
        val codeBuffer = StringBuilder()

        lines.forEach { rawLine ->
            val trimmed = rawLine.trim()
            if (trimmed.startsWith("```")) {
                if (inCodeBlock) {
                    CodeBlockCard(codeBuffer.toString().trimEnd())
                    codeBuffer.clear()
                    inCodeBlock = false
                } else {
                    inCodeBlock = true
                }
            } else if (inCodeBlock) {
                codeBuffer.appendLine(rawLine)
            } else {
                when {
                    trimmed.startsWith("### ") -> Text(
                        text = trimmed.removePrefix("### "),
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.secondary
                    )
                    trimmed.startsWith("## ") -> Text(
                        text = trimmed.removePrefix("## "),
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.primary
                    )
                    trimmed.startsWith("# ") -> Text(
                        text = trimmed.removePrefix("# "),
                        style = MaterialTheme.typography.headlineMedium
                    )
                    trimmed.startsWith("- [x] ") || trimmed.startsWith("- [X] ") -> Row(
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Check,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = trimmed.substring(6),
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                    trimmed.startsWith("- [ ] ") -> Row(
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.CheckBox,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = trimmed.removePrefix("- [ ] "),
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                    trimmed.startsWith("- ") -> Text(
                        text = "• ${trimmed.removePrefix("- ").replace("**", "")}",
                        style = MaterialTheme.typography.bodyMedium
                    )
                    trimmed.isNotEmpty() -> Text(
                        text = trimmed.replace("**", ""),
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            }
        }
        if (inCodeBlock && codeBuffer.isNotEmpty()) {
            CodeBlockCard(codeBuffer.toString().trimEnd())
        }
    }
}

@Composable
private fun CodeBlockCard(code: String) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(
                color = MaterialTheme.colorScheme.surfaceVariant,
                shape = RoundedCornerShape(10.dp)
            )
            .padding(12.dp)
    ) {
        Text(
            text = code,
            style = MaterialTheme.typography.bodyMedium.copy(fontFamily = FontFamily.Monospace),
            color = MaterialTheme.colorScheme.onSurface
        )
    }
}

@Composable
private fun SectionTitle(title: String) {
    Text(
        text = title,
        style = MaterialTheme.typography.labelMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        fontWeight = FontWeight.SemiBold
    )
}
