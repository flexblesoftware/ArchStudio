package com.archstudio.free.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "projects")
data class ProjectEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0L,
    val title: String,
    val tagline: String,
    val problemStatement: String,
    val targetAudience: String,
    val monetizationNotes: String,
    val platformsJson: String,
    val status: String,
    val priority: String,
    val techStackJson: String,
    val dbTablesJson: String,
    val apiEndpointsJson: String,
    val canvasNodesJson: String,
    val canvasEdgesJson: String,
    val kanbanTasksJson: String,
    val notesMarkdown: String,
    val isPinned: Boolean,
    val createdAt: Long,
    val updatedAt: Long
)
