package com.archstudio.free.ui.dashboard

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.archstudio.free.domain.model.ProjectBlueprint
import com.archstudio.free.domain.model.ProjectStatus
import com.archstudio.free.domain.model.StarterTemplate
import com.archstudio.free.domain.repository.ProjectRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.serialization.json.Json
import javax.inject.Inject

data class DashboardUiState(
    val projects: List<ProjectBlueprint> = emptyList(),
    val totalCount: Int = 0,
    val planningCount: Int = 0,
    val buildingCount: Int = 0,
    val shippedCount: Int = 0,
    val searchQuery: String = "",
    val selectedStatus: ProjectStatus? = null,
    val isLoading: Boolean = true
)

@HiltViewModel
class DashboardViewModel @Inject constructor(
    private val repository: ProjectRepository,
    private val json: Json
) : ViewModel() {

    private val searchQuery = MutableStateFlow("")
    private val selectedStatus = MutableStateFlow<ProjectStatus?>(null)

    val uiState: StateFlow<DashboardUiState> = combine(
        repository.observeAllProjects(),
        searchQuery,
        selectedStatus
    ) { allProjects, query, statusFilter ->
        val trimmed = query.trim().lowercase()
        val filtered = allProjects.filter { project ->
            val matchesStatus = statusFilter == null || project.status == statusFilter
            val matchesQuery = trimmed.isEmpty() ||
                project.title.lowercase().contains(trimmed) ||
                project.tagline.lowercase().contains(trimmed) ||
                project.notesMarkdown.lowercase().contains(trimmed) ||
                project.platforms.any { it.lowercase().contains(trimmed) } ||
                project.techStack.any { it.name.lowercase().contains(trimmed) } ||
                project.dbTables.any { it.name.lowercase().contains(trimmed) } ||
                project.apiEndpoints.any { it.path.lowercase().contains(trimmed) || it.summary.lowercase().contains(trimmed) } ||
                project.kanbanTasks.any { it.title.lowercase().contains(trimmed) }
            matchesStatus && matchesQuery
        }

        DashboardUiState(
            projects = filtered,
            totalCount = allProjects.size,
            planningCount = allProjects.count { it.status == ProjectStatus.PLANNING },
            buildingCount = allProjects.count { it.status == ProjectStatus.BUILDING },
            shippedCount = allProjects.count { it.status == ProjectStatus.SHIPPED },
            searchQuery = query,
            selectedStatus = statusFilter,
            isLoading = false
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = DashboardUiState()
    )

    fun onSearchQueryChange(query: String) {
        searchQuery.value = query
    }

    fun onStatusFilterChange(status: ProjectStatus?) {
        selectedStatus.value = status
    }

    fun createBlankProject(title: String, onCreated: (Long) -> Unit) {
        val cleanTitle = title.trim().ifEmpty { "New App Blueprint" }
        viewModelScope.launch {
            val now = System.currentTimeMillis()
            val id = repository.insertProject(
                ProjectBlueprint(
                    title = cleanTitle,
                    status = ProjectStatus.IDEA,
                    createdAt = now,
                    updatedAt = now
                )
            )
            onCreated(id)
        }
    }

    fun createFromTemplate(template: StarterTemplate, customTitle: String, onCreated: (Long) -> Unit) {
        val cleanTitle = customTitle.trim().ifEmpty { template.blueprint.title }
        viewModelScope.launch {
            val now = System.currentTimeMillis()
            val id = repository.insertProject(
                template.blueprint.copy(
                    id = 0L,
                    title = cleanTitle,
                    createdAt = now,
                    updatedAt = now
                )
            )
            onCreated(id)
        }
    }

    fun importBlueprintJson(rawJson: String, onResult: (Boolean, String) -> Unit) {
        viewModelScope.launch {
            val parsed = runCatching { json.decodeFromString<ProjectBlueprint>(rawJson) }.getOrNull()
            if (parsed == null) {
                onResult(false, "Invalid ArchStudio JSON blueprint")
            } else {
                val now = System.currentTimeMillis()
                repository.insertProject(parsed.copy(id = 0L, createdAt = now, updatedAt = now))
                onResult(true, "Imported \"${parsed.title}\"")
            }
        }
    }

    fun togglePin(project: ProjectBlueprint) {
        viewModelScope.launch {
            repository.togglePin(project.id, !project.isPinned)
        }
    }
}
