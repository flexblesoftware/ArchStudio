package com.archstudio.free.data.repository

import com.archstudio.free.data.local.dao.ProjectDao
import com.archstudio.free.data.local.entity.ProjectEntity
import com.archstudio.free.domain.model.ProjectBlueprint
import com.archstudio.free.domain.model.ProjectPriority
import com.archstudio.free.domain.model.ProjectStatus
import com.archstudio.free.domain.model.TechStackItem
import com.archstudio.free.domain.repository.ProjectRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ProjectRepositoryImpl @Inject constructor(
    private val projectDao: ProjectDao,
    private val json: Json
) : ProjectRepository {

    override fun observeAllProjects(): Flow<List<ProjectBlueprint>> =
        projectDao.observeAll().map { entities -> entities.map { it.toDomain() } }

    override fun observeProject(id: Long): Flow<ProjectBlueprint?> =
        projectDao.observeById(id).map { it?.toDomain() }

    override suspend fun getProjectById(id: Long): ProjectBlueprint? =
        projectDao.getById(id)?.toDomain()

    override suspend fun insertProject(project: ProjectBlueprint): Long =
        projectDao.insert(project.toEntity())

    override suspend fun updateProject(project: ProjectBlueprint) {
        projectDao.update(project.copy(updatedAt = System.currentTimeMillis()).toEntity())
    }

    override suspend fun togglePin(id: Long, isPinned: Boolean) {
        projectDao.updatePinned(id = id, isPinned = isPinned, updatedAt = System.currentTimeMillis())
    }

    override suspend fun deleteProject(id: Long) {
        projectDao.deleteById(id)
    }

    private fun ProjectEntity.toDomain(): ProjectBlueprint {
        val decodedPlatforms = runCatching {
            json.decodeFromString<List<String>>(platformsJson)
        }.getOrDefault(emptyList())

        val decodedStack = runCatching {
            json.decodeFromString<List<TechStackItem>>(techStackJson)
        }.getOrDefault(emptyList())

        val parsedStatus = runCatching { ProjectStatus.valueOf(status) }
            .getOrDefault(ProjectStatus.IDEA)

        val parsedPriority = runCatching { ProjectPriority.valueOf(priority) }
            .getOrDefault(ProjectPriority.MEDIUM)

        return ProjectBlueprint(
            id = id,
            title = title,
            tagline = tagline,
            problemStatement = problemStatement,
            targetAudience = targetAudience,
            platforms = decodedPlatforms,
            status = parsedStatus,
            priority = parsedPriority,
            techStack = decodedStack,
            notesMarkdown = notesMarkdown,
            isPinned = isPinned,
            createdAt = createdAt,
            updatedAt = updatedAt
        )
    }

    private fun ProjectBlueprint.toEntity(): ProjectEntity = ProjectEntity(
        id = id,
        title = title,
        tagline = tagline,
        problemStatement = problemStatement,
        targetAudience = targetAudience,
        platformsJson = json.encodeToString(platforms),
        status = status.name,
        priority = priority.name,
        techStackJson = json.encodeToString(techStack),
        notesMarkdown = notesMarkdown,
        isPinned = isPinned,
        createdAt = createdAt,
        updatedAt = updatedAt
    )
}
