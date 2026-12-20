package com.archstudio.free.ui.workspace

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.archstudio.free.domain.model.ApiEndpoint
import com.archstudio.free.domain.model.ArchEdge
import com.archstudio.free.domain.model.ArchNode
import com.archstudio.free.domain.model.DbColumn
import com.archstudio.free.domain.model.DbTable
import com.archstudio.free.domain.model.KanbanColumn
import com.archstudio.free.domain.model.KanbanTask
import com.archstudio.free.domain.model.NodeType
import com.archstudio.free.domain.model.ProjectBlueprint
import com.archstudio.free.domain.model.ProjectPriority
import com.archstudio.free.domain.model.ProjectStatus
import com.archstudio.free.domain.model.TechCategory
import com.archstudio.free.domain.model.TechStackItem
import com.archstudio.free.domain.repository.ProjectRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import javax.inject.Inject

data class WorkspaceUiState(
    val project: ProjectBlueprint? = null,
    val isLoading: Boolean = true,
    val hasUnsavedChanges: Boolean = false,
    val saveBannerMessage: String? = null
)

@HiltViewModel
class ProjectWorkspaceViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val repository: ProjectRepository,
    private val json: Json
) : ViewModel() {

    private val projectId: Long = checkNotNull(savedStateHandle["projectId"])

    private val _uiState = MutableStateFlow(WorkspaceUiState())
    val uiState: StateFlow<WorkspaceUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            val loaded = repository.getProjectById(projectId)
            _uiState.update { it.copy(project = loaded, isLoading = false) }
        }
    }

    private fun updateDraft(autoSave: Boolean = false, transform: (ProjectBlueprint) -> ProjectBlueprint) {
        var updatedProject: ProjectBlueprint? = null
        _uiState.update { state ->
            val current = state.project ?: return@update state
            val next = transform(current)
            updatedProject = next
            state.copy(
                project = next,
                hasUnsavedChanges = !autoSave,
                saveBannerMessage = null
            )
        }
        if (autoSave) {
            updatedProject?.let { proj ->
                viewModelScope.launch { repository.updateProject(proj) }
            }
        }
    }

    fun updateTitle(value: String) = updateDraft { it.copy(title = value) }
    fun updateTagline(value: String) = updateDraft { it.copy(tagline = value) }
    fun updateProblemStatement(value: String) = updateDraft { it.copy(problemStatement = value) }
    fun updateTargetAudience(value: String) = updateDraft { it.copy(targetAudience = value) }
    fun updateMonetizationNotes(value: String) = updateDraft { it.copy(monetizationNotes = value) }
    fun updateStatus(status: ProjectStatus) = updateDraft(autoSave = true) { it.copy(status = status) }
    fun updatePriority(priority: ProjectPriority) = updateDraft(autoSave = true) { it.copy(priority = priority) }
    fun updateNotesMarkdown(value: String) = updateDraft { it.copy(notesMarkdown = value) }

    fun togglePlatform(platform: String) = updateDraft(autoSave = true) { project ->
        val updated = if (platform in project.platforms) project.platforms - platform else project.platforms + platform
        project.copy(platforms = updated)
    }

    fun addTechStackItem(name: String, category: TechCategory) {
        val clean = name.trim()
        if (clean.isEmpty()) return
        updateDraft(autoSave = true) { project ->
            val item = TechStackItem(name = clean, category = category.name)
            if (project.techStack.any { it.name.equals(clean, ignoreCase = true) && it.category == category.name }) {
                project
            } else {
                project.copy(techStack = project.techStack + item)
            }
        }
    }

    fun removeTechStackItem(item: TechStackItem) = updateDraft(autoSave = true) { project ->
        project.copy(techStack = project.techStack - item)
    }

    fun addDbTable(name: String, description: String) {
        val clean = name.trim()
        if (clean.isEmpty()) return
        val newTable = DbTable(
            name = clean,
            description = description.trim(),
            columns = listOf(DbColumn(name = "id", dataType = "UUID", isPrimaryKey = true))
        )
        updateDraft(autoSave = true) { it.copy(dbTables = it.dbTables + newTable) }
    }

    fun deleteDbTable(tableId: String) = updateDraft(autoSave = true) { project ->
        project.copy(dbTables = project.dbTables.filterNot { it.id == tableId })
    }

    fun addDbColumn(tableId: String, column: DbColumn) = updateDraft(autoSave = true) { project ->
        project.copy(
            dbTables = project.dbTables.map { table ->
                if (table.id == tableId) table.copy(columns = table.columns + column) else table
            }
        )
    }

    fun deleteDbColumn(tableId: String, columnId: String) = updateDraft(autoSave = true) { project ->
        project.copy(
            dbTables = project.dbTables.map { table ->
                if (table.id == tableId) {
                    table.copy(columns = table.columns.filterNot { it.id == columnId })
                } else {
                    table
                }
            }
        )
    }

    fun addApiEndpoint(endpoint: ApiEndpoint) = updateDraft(autoSave = true) { project ->
        project.copy(apiEndpoints = project.apiEndpoints + endpoint)
    }

    fun deleteApiEndpoint(endpointId: String) = updateDraft(autoSave = true) { project ->
        project.copy(apiEndpoints = project.apiEndpoints.filterNot { it.id == endpointId })
    }

    fun addCanvasNode(title: String, subtitle: String, type: NodeType) {
        val count = _uiState.value.project?.canvasNodes?.size ?: 0
        val node = ArchNode(
            title = title.trim().ifEmpty { type.label },
            subtitle = subtitle.trim(),
            type = type.name,
            x = 60f + ((count % 3) * 180f),
            y = 60f + ((count / 3) * 160f)
        )
        updateDraft(autoSave = true) { it.copy(canvasNodes = it.canvasNodes + node) }
    }

    fun moveCanvasNode(nodeId: String, dx: Float, dy: Float) = updateDraft { project ->
        project.copy(
            canvasNodes = project.canvasNodes.map { node ->
                if (node.id == nodeId) {
                    node.copy(
                        x = (node.x + dx).coerceIn(0f, 1800f),
                        y = (node.y + dy).coerceIn(0f, 1800f)
                    )
                } else {
                    node
                }
            }
        )
    }

    fun commitCanvasPositions() = saveChanges(silent = true)

    fun deleteCanvasNode(nodeId: String) = updateDraft(autoSave = true) { project ->
        project.copy(
            canvasNodes = project.canvasNodes.filterNot { it.id == nodeId },
            canvasEdges = project.canvasEdges.filterNot { it.fromNodeId == nodeId || it.toNodeId == nodeId }
        )
    }

    fun addCanvasEdge(fromId: String, toId: String, label: String) {
        if (fromId == toId) return
        val edge = ArchEdge(fromNodeId = fromId, toNodeId = toId, label = label.trim().ifEmpty { "HTTPS" })
        updateDraft(autoSave = true) { project ->
            if (project.canvasEdges.any { it.fromNodeId == fromId && it.toNodeId == toId }) {
                project
            } else {
                project.copy(canvasEdges = project.canvasEdges + edge)
            }
        }
    }

    fun deleteCanvasEdge(edgeId: String) = updateDraft(autoSave = true) { project ->
        project.copy(canvasEdges = project.canvasEdges.filterNot { it.id == edgeId })
    }

    fun addKanbanTask(task: KanbanTask) = updateDraft(autoSave = true) { project ->
        project.copy(kanbanTasks = project.kanbanTasks + task)
    }

    fun moveKanbanTask(taskId: String, targetColumn: KanbanColumn) = updateDraft(autoSave = true) { project ->
        project.copy(
            kanbanTasks = project.kanbanTasks.map { task ->
                if (task.id == taskId) task.copy(column = targetColumn.name) else task
            }
        )
    }

    fun deleteKanbanTask(taskId: String) = updateDraft(autoSave = true) { project ->
        project.copy(kanbanTasks = project.kanbanTasks.filterNot { it.id == taskId })
    }

    fun exportProjectJson(): String {
        val current = _uiState.value.project ?: return "{}"
        return json.encodeToString(current)
    }

    fun showMessage(msg: String) {
        _uiState.update { it.copy(saveBannerMessage = msg) }
    }

    fun saveChanges(silent: Boolean = false) {
        val current = _uiState.value.project ?: return
        val sanitized = current.copy(title = current.title.trim().ifEmpty { "Untitled Blueprint" })
        viewModelScope.launch {
            repository.updateProject(sanitized)
            _uiState.update {
                it.copy(
                    project = sanitized,
                    hasUnsavedChanges = false,
                    saveBannerMessage = if (silent) null else "Blueprint saved offline"
                )
            }
        }
    }

    fun clearBanner() {
        _uiState.update { it.copy(saveBannerMessage = null) }
    }

    fun deleteProject(onDeleted: () -> Unit) {
        viewModelScope.launch {
            repository.deleteProject(projectId)
            onDeleted()
        }
    }
}
