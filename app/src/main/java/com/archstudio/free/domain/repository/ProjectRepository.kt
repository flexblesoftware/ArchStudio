package com.archstudio.free.domain.repository

import com.archstudio.free.domain.model.ProjectBlueprint
import kotlinx.coroutines.flow.Flow

interface ProjectRepository {
    fun observeAllProjects(): Flow<List<ProjectBlueprint>>
    fun observeProject(id: Long): Flow<ProjectBlueprint?>
    suspend fun getProjectById(id: Long): ProjectBlueprint?
    suspend fun insertProject(project: ProjectBlueprint): Long
    suspend fun updateProject(project: ProjectBlueprint)
    suspend fun togglePin(id: Long, isPinned: Boolean)
    suspend fun deleteProject(id: Long)
}
