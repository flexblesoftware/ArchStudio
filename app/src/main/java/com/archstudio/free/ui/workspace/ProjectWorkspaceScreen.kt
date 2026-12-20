package com.archstudio.free.ui.workspace

import android.content.Intent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.material.icons.rounded.AccountTree
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Api
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.CheckBox
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Code
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.FormatBold
import androidx.compose.material.icons.rounded.FormatListBulleted
import androidx.compose.material.icons.rounded.Layers
import androidx.compose.material.icons.rounded.PictureAsPdf
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Storage
import androidx.compose.material.icons.rounded.Title
import androidx.compose.material.icons.rounded.ViewKanban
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
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.PrimaryScrollableTabRow
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.core.content.FileProvider
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.archstudio.free.domain.export.BlueprintGenerators
import com.archstudio.free.domain.export.PdfBlueprintExporter
import com.archstudio.free.domain.model.BlueprintDefaults
import com.archstudio.free.domain.model.ProjectBlueprint
import com.archstudio.free.domain.model.ProjectPriority
import com.archstudio.free.domain.model.ProjectStatus
import com.archstudio.free.domain.model.TechCategory
import com.archstudio.free.domain.model.TechStackItem
import com.archstudio.free.ui.workspace.tabs.ApiContractTab
import com.archstudio.free.ui.workspace.tabs.ArchitectureCanvasTab
import com.archstudio.free.ui.workspace.tabs.DbSchemaTab
import com.archstudio.free.ui.workspace.tabs.KanbanRoadmapTab

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProjectWorkspaceScreen(
    onNavigateBack: () -> Unit,
    viewModel: ProjectWorkspaceViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val context = LocalContext.current
    val clipboard = LocalClipboardManager.current

    var selectedTab by remember { mutableIntStateOf(0) }
    var showDeleteConfirm by remember { mutableStateOf(false) }
    var showExportSheet by remember { mutableStateOf(false) }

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
                        if (uiState.hasUnsavedChanges) viewModel.saveChanges(silent = true)
                        onNavigateBack()
                    }) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back")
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
                    IconButton(onClick = { showExportSheet = true }) {
                        Icon(Icons.Rounded.Share, contentDescription = "Export Blueprint", tint = MaterialTheme.colorScheme.secondary)
                    }
                    IconButton(onClick = { viewModel.saveChanges() }) {
                        Icon(
                            imageVector = Icons.Rounded.Check,
                            contentDescription = "Save blueprint",
                            tint = if (uiState.hasUnsavedChanges) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    IconButton(onClick = { showDeleteConfirm = true }) {
                        Icon(Icons.Rounded.Delete, contentDescription = "Delete blueprint", tint = MaterialTheme.colorScheme.error)
                    }
                }
            )
        }
    ) { innerPadding ->
        val project = uiState.project
        when {
            uiState.isLoading -> {
                Box(modifier = Modifier.fillMaxSize().padding(innerPadding), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator()
                }
            }
            project == null -> {
                Box(modifier = Modifier.fillMaxSize().padding(innerPadding), contentAlignment = Alignment.Center) {
                    Text("Blueprint not found.")
                }
            }
            else -> {
                Column(modifier = Modifier.fillMaxSize().padding(innerPadding)) {
                    val tabs = listOf(
                        "Overview" to Icons.Rounded.Description,
                        "Stack" to Icons.Rounded.Layers,
                        "DB Schema" to Icons.Rounded.Storage,
                        "APIs" to Icons.Rounded.Api,
                        "Canvas" to Icons.Rounded.AccountTree,
                        "Kanban" to Icons.Rounded.ViewKanban,
                        "Notes" to Icons.Rounded.Code
                    )
                    PrimaryScrollableTabRow(selectedTabIndex = selectedTab, edgePadding = 8.dp) {
                        tabs.forEachIndexed { idx, (label, icon) ->
                            Tab(
                                selected = selectedTab == idx,
                                onClick = { selectedTab = idx },
                                text = { Text(label) },
                                icon = { Icon(icon, contentDescription = null, modifier = Modifier.size(18.dp)) }
                            )
                        }
                    }

                    when (selectedTab) {
                        0 -> OverviewTab(
                            project = project,
                            onTitleChange = viewModel::updateTitle,
                            onTaglineChange = viewModel::updateTagline,
                            onProblemChange = viewModel::updateProblemStatement,
                            onAudienceChange = viewModel::updateTargetAudience,
                            onMonetizationChange = viewModel::updateMonetizationNotes,
                            onStatusChange = viewModel::updateStatus,
                            onPriorityChange = viewModel::updatePriority,
                            onTogglePlatform = viewModel::togglePlatform
                        )
                        1 -> TechStackTab(
                            project = project,
                            onAddItem = viewModel::addTechStackItem,
                            onRemoveItem = viewModel::removeTechStackItem
                        )
                        2 -> DbSchemaTab(
                            tables = project.dbTables,
                            onAddTable = viewModel::addDbTable,
                            onDeleteTable = viewModel::deleteDbTable,
                            onAddColumn = viewModel::addDbColumn,
                            onDeleteColumn = viewModel::deleteDbColumn,
                            onNotify = viewModel::showMessage
                        )
                        3 -> ApiContractTab(
                            project = project,
                            onAddEndpoint = viewModel::addApiEndpoint,
                            onDeleteEndpoint = viewModel::deleteApiEndpoint,
                            onNotify = viewModel::showMessage
                        )
                        4 -> ArchitectureCanvasTab(
                            nodes = project.canvasNodes,
                            edges = project.canvasEdges,
                            onAddNode = viewModel::addCanvasNode,
                            onMoveNode = viewModel::moveCanvasNode,
                            onCommitPositions = viewModel::commitCanvasPositions,
                            onDeleteNode = viewModel::deleteCanvasNode,
                            onAddEdge = viewModel::addCanvasEdge,
                            onDeleteEdge = viewModel::deleteCanvasEdge
                        )
                        5 -> KanbanRoadmapTab(
                            tasks = project.kanbanTasks,
                            progressPercent = project.mvpProgressPercent,
                            onAddTask = viewModel::addKanbanTask,
                            onMoveTask = viewModel::moveKanbanTask,
                            onDeleteTask = viewModel::deleteKanbanTask
                        )
                        6 -> DevNotesTab(
                            markdown = project.notesMarkdown,
                            onMarkdownChange = viewModel::updateNotesMarkdown
                        )
                    }
                }
            }
        }
    }

    val activeProject = uiState.project
    if (showExportSheet && activeProject != null) {
        ModalBottomSheet(
            onDismissRequest = { showExportSheet = false },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text("Pro Export Engine", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                ExportActionCard(
                    icon = Icons.Rounded.Description,
                    title = "Copy GitHub PRD.md",
                    subtitle = "Complete Markdown spec with stack, SQL, APIs & roadmap"
                ) {
                    clipboard.setText(AnnotatedString(BlueprintGenerators.generatePrdMarkdown(activeProject)))
                    showExportSheet = false
                    viewModel.showMessage("PRD.md copied to clipboard")
                }
                ExportActionCard(
                    icon = Icons.Rounded.AutoAwesome,
                    title = "Copy AI Coding Master Prompt",
                    subtitle = "Paste directly into Gemini, Claude, or Cursor to start coding"
                ) {
                    clipboard.setText(AnnotatedString(BlueprintGenerators.generateAiMasterPrompt(activeProject)))
                    showExportSheet = false
                    viewModel.showMessage("AI Master Prompt copied")
                }
                ExportActionCard(
                    icon = Icons.Rounded.PictureAsPdf,
                    title = "Share Printable A4 PDF",
                    subtitle = "Generate offline PDF blueprint and open share sheet"
                ) {
                    showExportSheet = false
                    runCatching {
                        val pdfFile = PdfBlueprintExporter.exportToPdfFile(context, activeProject)
                        val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", pdfFile)
                        val intent = Intent(Intent.ACTION_SEND).apply {
                            type = "application/pdf"
                            putExtra(Intent.EXTRA_STREAM, uri)
                            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                        }
                        context.startActivity(Intent.createChooser(intent, "Share Blueprint PDF"))
                    }.onFailure {
                        viewModel.showMessage("PDF export failed: ${it.message}")
                    }
                }
                ExportActionCard(
                    icon = Icons.Rounded.ContentCopy,
                    title = "Copy JSON Backup",
                    subtitle = "Full portable JSON for offline backup & import"
                ) {
                    clipboard.setText(AnnotatedString(viewModel.exportProjectJson()))
                    showExportSheet = false
                    viewModel.showMessage("JSON backup copied to clipboard")
                }
                Spacer(modifier = Modifier.height(20.dp))
            }
        }
    }

    if (showDeleteConfirm) {
        AlertDialog(
            onDismissRequest = { showDeleteConfirm = false },
            title = { Text("Delete Blueprint?") },
            text = { Text("This will permanently remove this app blueprint and all schemas, APIs, canvas nodes, and notes.") },
            confirmButton = {
                Button(onClick = { showDeleteConfirm = false; viewModel.deleteProject(onNavigateBack) }) { Text("Delete") }
            },
            dismissButton = { TextButton(onClick = { showDeleteConfirm = false }) { Text("Cancel") } }
        )
    }
}

@Composable
private fun ExportActionCard(
    icon: ImageVector,
    title: String,
    subtitle: String,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f))
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
            Spacer(modifier = Modifier.width(12.dp))
            Column {
                Text(title, style = MaterialTheme.typography.titleMedium)
                Text(subtitle, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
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
    onMonetizationChange: (String) -> Unit,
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
        OutlinedTextField(value = project.title, onValueChange = onTitleChange, label = { Text("App / Project Name") }, singleLine = true, modifier = Modifier.fillMaxWidth())
        OutlinedTextField(value = project.tagline, onValueChange = onTaglineChange, label = { Text("One-Line Pitch / Tagline") }, modifier = Modifier.fillMaxWidth(), minLines = 2)

        SectionTitle("Lifecycle Status")
        Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            ProjectStatus.entries.forEach { status ->
                FilterChip(selected = project.status == status, onClick = { onStatusChange(status) }, label = { Text(status.label) })
            }
        }

        SectionTitle("Priority")
        Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            ProjectPriority.entries.forEach { priority ->
                FilterChip(selected = project.priority == priority, onClick = { onPriorityChange(priority) }, label = { Text(priority.label) })
            }
        }

        SectionTitle("Target Platforms")
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            BlueprintDefaults.availablePlatforms.forEach { platform ->
                FilterChip(selected = platform in project.platforms, onClick = { onTogglePlatform(platform) }, label = { Text(platform) })
            }
        }

        OutlinedTextField(value = project.problemStatement, onValueChange = onProblemChange, label = { Text("Problem Statement") }, modifier = Modifier.fillMaxWidth(), minLines = 3)
        OutlinedTextField(value = project.targetAudience, onValueChange = onAudienceChange, label = { Text("Target Audience & Market") }, modifier = Modifier.fillMaxWidth(), minLines = 2)
        OutlinedTextField(value = project.monetizationNotes, onValueChange = onMonetizationChange, label = { Text("Monetization & Distribution") }, placeholder = { Text("FOSS, Freemium, SaaS tiers, Ads, etc.") }, modifier = Modifier.fillMaxWidth(), minLines = 2)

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
                        Text(category.label, style = MaterialTheme.typography.titleMedium)
                        TextButton(onClick = { addDialogCategory = category }) {
                            Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Custom")
                        }
                    }

                    if (itemsInCategory.isNotEmpty()) {
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            itemsInCategory.forEach { item ->
                                InputChip(
                                    selected = true,
                                    onClick = { onRemoveItem(item) },
                                    label = { Text(item.name) },
                                    trailingIcon = { Icon(Icons.Rounded.Close, contentDescription = "Remove", modifier = Modifier.size(16.dp)) }
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                    }

                    Text("Quick Add", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Spacer(modifier = Modifier.height(6.dp))
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        presets.filter { preset -> itemsInCategory.none { it.name.equals(preset, ignoreCase = true) } }
                            .forEach { preset ->
                                AssistChip(onClick = { onAddItem(preset, category) }, label = { Text(preset) })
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
                OutlinedTextField(value = customTech, onValueChange = { customTech = it }, label = { Text("Technology Name") }, singleLine = true, modifier = Modifier.fillMaxWidth())
            },
            confirmButton = {
                Button(onClick = { onAddItem(customTech, category); addDialogCategory = null }, enabled = customTech.trim().isNotEmpty()) { Text("Add") }
            },
            dismissButton = { TextButton(onClick = { addDialogCategory = null }) { Text("Cancel") } }
        )
    }
}

@Composable
private fun DevNotesTab(
    markdown: String,
    onMarkdownChange: (String) -> Unit
) {
    var previewMode by remember { mutableStateOf(false) }

    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                FilterChip(selected = !previewMode, onClick = { previewMode = false }, label = { Text("Write") }, leadingIcon = { Icon(Icons.Rounded.Edit, null, modifier = Modifier.size(16.dp)) })
                FilterChip(selected = previewMode, onClick = { previewMode = true }, label = { Text("Preview") }, leadingIcon = { Icon(Icons.Rounded.Visibility, null, modifier = Modifier.size(16.dp)) })
            }
            Text("${markdown.length} chars", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }

        if (!previewMode) {
            Spacer(modifier = Modifier.height(8.dp))
            Row(modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                MarkdownActionChip(Icons.Rounded.Title, "H1") { onMarkdownChange(appendSnippet(markdown, "# Heading")) }
                MarkdownActionChip(Icons.Rounded.Title, "H2") { onMarkdownChange(appendSnippet(markdown, "## Section")) }
                MarkdownActionChip(Icons.Rounded.FormatBold, "Bold") { onMarkdownChange(appendSnippet(markdown, "**important**")) }
                MarkdownActionChip(Icons.Rounded.FormatListBulleted, "Bullet") { onMarkdownChange(appendSnippet(markdown, "- Item")) }
                MarkdownActionChip(Icons.Rounded.CheckBox, "Task") { onMarkdownChange(appendSnippet(markdown, "- [ ] Task item")) }
                MarkdownActionChip(Icons.Rounded.Code, "Code") { onMarkdownChange(appendSnippet(markdown, "```kotlin\n// code\n```")) }
            }
            Spacer(modifier = Modifier.height(10.dp))
            OutlinedTextField(
                value = markdown,
                onValueChange = onMarkdownChange,
                modifier = Modifier.fillMaxWidth().weight(1f),
                placeholder = { Text("# Architecture & Engineering Notes") },
                textStyle = MaterialTheme.typography.bodyMedium.copy(fontFamily = FontFamily.Monospace)
            )
        } else {
            Spacer(modifier = Modifier.height(10.dp))
            Surface(
                modifier = Modifier.fillMaxWidth().weight(1f),
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.45f))
            ) {
                MarkdownPreview(markdown = markdown, modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp))
            }
        }
    }
}

@Composable
private fun MarkdownActionChip(icon: ImageVector, label: String, onClick: () -> Unit) {
    AssistChip(onClick = onClick, label = { Text(label) }, leadingIcon = { Icon(icon, contentDescription = null, modifier = Modifier.size(16.dp)) })
}

private fun appendSnippet(current: String, snippet: String): String =
    if (current.isBlank()) snippet else "$current\n$snippet"

@Composable
private fun MarkdownPreview(markdown: String, modifier: Modifier = Modifier) {
    if (markdown.isBlank()) {
        Text("No notes written yet.", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = modifier)
        return
    }
    val lines = remember(markdown) { markdown.lines() }
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(6.dp)) {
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
                    trimmed.startsWith("### ") -> Text(trimmed.removePrefix("### "), style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.secondary)
                    trimmed.startsWith("## ") -> Text(trimmed.removePrefix("## "), style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.primary)
                    trimmed.startsWith("# ") -> Text(trimmed.removePrefix("# "), style = MaterialTheme.typography.headlineMedium)
                    trimmed.startsWith("- [x] ") || trimmed.startsWith("- [X] ") -> Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.Check, null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(trimmed.substring(6), style = MaterialTheme.typography.bodyMedium)
                    }
                    trimmed.startsWith("- [ ] ") -> Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.CheckBox, null, tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(trimmed.removePrefix("- [ ] "), style = MaterialTheme.typography.bodyMedium)
                    }
                    trimmed.startsWith("- ") -> Text("• ${trimmed.removePrefix("- ").replace("**", "")}", style = MaterialTheme.typography.bodyMedium)
                    trimmed.isNotEmpty() -> Text(trimmed.replace("**", ""), style = MaterialTheme.typography.bodyMedium)
                }
            }
        }
        if (inCodeBlock && codeBuffer.isNotEmpty()) CodeBlockCard(codeBuffer.toString().trimEnd())
    }
}

@Composable
private fun CodeBlockCard(code: String) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.surfaceVariant, RoundedCornerShape(10.dp))
            .padding(12.dp)
    ) {
        Text(code, style = MaterialTheme.typography.bodyMedium.copy(fontFamily = FontFamily.Monospace))
    }
}

@Composable
private fun SectionTitle(title: String) {
    Text(title, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant, fontWeight = FontWeight.SemiBold)
}
