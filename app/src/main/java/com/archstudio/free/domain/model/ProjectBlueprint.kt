package com.archstudio.free.domain.model

import kotlinx.serialization.Serializable
import java.util.UUID

enum class ProjectStatus(val label: String) {
    IDEA("Idea"),
    PLANNING("Planning"),
    BUILDING("Building"),
    SHIPPED("Shipped")
}

enum class ProjectPriority(val label: String) {
    LOW("Low"),
    MEDIUM("Medium"),
    HIGH("High"),
    CRITICAL("Critical")
}

enum class TechCategory(val label: String) {
    FRONTEND("Frontend"),
    BACKEND("Backend"),
    DATABASE("Database"),
    AUTH("Auth"),
    DEVOPS("DevOps & CI"),
    APIS("APIs & SDKs")
}

enum class ThemeMode(val label: String) {
    SYSTEM("System Default"),
    LIGHT("Clean Light"),
    AMOLED_DARK("AMOLED Dark")
}

enum class HttpMethod(val label: String) {
    GET("GET"),
    POST("POST"),
    PUT("PUT"),
    PATCH("PATCH"),
    DELETE("DELETE")
}

enum class NodeType(val label: String) {
    CLIENT("Client App"),
    GATEWAY("API Gateway"),
    SERVICE("Backend Service"),
    DATABASE("Database"),
    CACHE("Cache / Redis"),
    AUTH("Auth / IAM"),
    QUEUE("Queue / Worker"),
    EXTERNAL("External API")
}

enum class KanbanColumn(val label: String) {
    BACKLOG("Backlog"),
    MVP("MVP"),
    IN_PROGRESS("In Progress"),
    DONE("Done")
}

@Serializable
data class TechStackItem(
    val name: String,
    val category: String
)

@Serializable
data class DbColumn(
    val id: String = UUID.randomUUID().toString(),
    val name: String,
    val dataType: String = "VARCHAR",
    val isPrimaryKey: Boolean = false,
    val isNullable: Boolean = false,
    val isUnique: Boolean = false,
    val foreignKeyRef: String = ""
)

@Serializable
data class DbTable(
    val id: String = UUID.randomUUID().toString(),
    val name: String,
    val description: String = "",
    val columns: List<DbColumn> = emptyList()
)

@Serializable
data class ApiEndpoint(
    val id: String = UUID.randomUUID().toString(),
    val method: String = HttpMethod.GET.name,
    val path: String,
    val summary: String = "",
    val authType: String = "Bearer JWT",
    val requestBody: String = "",
    val responseBody: String = "",
    val statusCode: Int = 200
)

@Serializable
data class ArchNode(
    val id: String = UUID.randomUUID().toString(),
    val title: String,
    val subtitle: String = "",
    val type: String = NodeType.SERVICE.name,
    val x: Float = 120f,
    val y: Float = 120f
)

@Serializable
data class ArchEdge(
    val id: String = UUID.randomUUID().toString(),
    val fromNodeId: String,
    val toNodeId: String,
    val label: String = "HTTPS"
)

@Serializable
data class KanbanTask(
    val id: String = UUID.randomUUID().toString(),
    val title: String,
    val description: String = "",
    val column: String = KanbanColumn.MVP.name,
    val priority: String = ProjectPriority.MEDIUM.name,
    val effort: String = "M"
)

@Serializable
data class ProjectBlueprint(
    val id: Long = 0L,
    val title: String,
    val tagline: String = "",
    val problemStatement: String = "",
    val targetAudience: String = "",
    val monetizationNotes: String = "",
    val platforms: List<String> = emptyList(),
    val status: ProjectStatus = ProjectStatus.IDEA,
    val priority: ProjectPriority = ProjectPriority.MEDIUM,
    val techStack: List<TechStackItem> = emptyList(),
    val dbTables: List<DbTable> = emptyList(),
    val apiEndpoints: List<ApiEndpoint> = emptyList(),
    val canvasNodes: List<ArchNode> = emptyList(),
    val canvasEdges: List<ArchEdge> = emptyList(),
    val kanbanTasks: List<KanbanTask> = emptyList(),
    val notesMarkdown: String = "",
    val isPinned: Boolean = false,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
) {
    val mvpProgressPercent: Int
        get() {
            if (kanbanTasks.isEmpty()) return 0
            val done = kanbanTasks.count { it.column == KanbanColumn.DONE.name }
            return (done * 100) / kanbanTasks.size
        }
}

object BlueprintDefaults {
    val availablePlatforms = listOf(
        "Android", "Web", "Full-Stack", "Backend API", "iOS", "Desktop", "CLI"
    )

    val columnTypes = listOf(
        "UUID", "BIGINT", "INT", "VARCHAR", "TEXT", "BOOLEAN", "DECIMAL", "TIMESTAMP", "JSONB"
    )

    val authTypes = listOf("None", "Bearer JWT", "API Key", "OAuth 2.0", "Session Cookie")

    val effortSizes = listOf("XS", "S", "M", "L", "XL")

    val stackPresets: Map<TechCategory, List<String>> = mapOf(
        TechCategory.FRONTEND to listOf("Jetpack Compose", "React", "Next.js", "Tailwind CSS", "Flutter", "TypeScript"),
        TechCategory.BACKEND to listOf("Node.js", "Spring Boot", "FastAPI", "Go Fiber", "Ktor", "Express"),
        TechCategory.DATABASE to listOf("Room DB", "PostgreSQL", "MongoDB", "Supabase", "Redis", "SQLite"),
        TechCategory.AUTH to listOf("JWT", "OAuth 2.0", "Firebase Auth", "Passkeys", "Clerk", "Biometric"),
        TechCategory.DEVOPS to listOf("GitHub Actions", "Docker", "Vercel", "Cloudflare", "Nginx", "Linux VPS"),
        TechCategory.APIS to listOf("REST", "GraphQL", "WebSockets", "gRPC", "Stripe", "WebRTC")
    )
}
