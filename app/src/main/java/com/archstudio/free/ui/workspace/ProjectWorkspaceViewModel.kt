package com.archstudio.free.ui.workspace

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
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
    private val repository: ProjectRepository
) : ViewModel() {

    private val projectId: Long = checkNotNull(savedStateHandle["projectId"])

    private val _uiState = MutableStateFlow(WorkspaceUiState())
    val uiState: StateFlow<WorkspaceUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            val loaded = repository.getProjectById(projectId)
            _uiState.update {
                it.copy(
                    project = loaded,
                    isLoading = false
                )
            }
        }
    }

    private fun updateDraft(transform: (ProjectBlueprint) -> ProjectBlueprint) {
        _uiState.update { state ->
            val current = state.project ?: return@update state
            state.copy(
                project = transform(current),
                hasUnsavedChanges = true,
                saveBannerMessage = null
            )
        }
    }

    fun updateTitle(value: String) = updateDraft { it.copy(title = value) }
    fun updateTagline(value: String) = updateDraft { it.copy(tagline = value) }
    fun updateProblemStatement(value: String) = updateDraft { it.copy(problemStatement = value) }
    fun updateTargetAudience(value: String) = updateDraft { it.copy(targetAudience = value) }
    fun updateStatus(status: ProjectStatus) = updateDraft { it.copy(status = status) }
    fun updatePriority(priority: ProjectPriority) = updateDraft { it.copy(priority = priority) }
    fun updateNotesMarkdown(value: String) = updateDraft { it.copy(notesMarkdown = value) }

    fun togglePlatform(platform: String) = updateDraft { project ->
        val updated = if (platform in project.platforms) {
            project.platforms - platform
        } else {
            project.platforms + platform
        }
        project.copy(platforms = updated)
    }

    fun addTechStackItem(name: String, category: TechCategory) {
        val cleanName = name.trim()
        if (cleanName.isEmpty()) return
        updateDraft { project ->
            val item = TechStackItem(name = cleanName, category = category.name)
            if (project.techStack.any { it.name.equals(cleanName, ignoreCase = true) && it.category == category.name }) {
                project
            } else {
                project.copy(techStack = project.techStack + item)
            }
        }
    }

    fun removeTechStackItem(item: TechStackItem) = updateDraft { project ->
        project.copy(techStack = project.techStack - item)
    }

    fun saveChanges() {
        val current = _uiState.value.project ?: return
        val sanitized = current.copy(
            title = current.title.trim().ifEmpty { "Untitled Blueprint" }
        )
        viewModelScope.launch {
            repository.updateProject(sanitized)
            _uiState.update {
                it.copy(
                    project = sanitized,
                    hasUnsavedChanges = false,
                    saveBannerMessage = "Blueprint saved offline"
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
