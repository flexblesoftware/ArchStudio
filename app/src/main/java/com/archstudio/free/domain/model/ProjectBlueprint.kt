package com.archstudio.free.domain.model

import kotlinx.serialization.Serializable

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

@Serializable
data class TechStackItem(
    val name: String,
    val category: String
)

data class ProjectBlueprint(
    val id: Long = 0L,
    val title: String,
    val tagline: String = "",
    val problemStatement: String = "",
    val targetAudience: String = "",
    val platforms: List<String> = emptyList(),
    val status: ProjectStatus = ProjectStatus.IDEA,
    val priority: ProjectPriority = ProjectPriority.MEDIUM,
    val techStack: List<TechStackItem> = emptyList(),
    val notesMarkdown: String = "",
    val isPinned: Boolean = false,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
)

object BlueprintDefaults {
    val availablePlatforms = listOf(
        "Android", "Web", "Full-Stack", "Backend API", "iOS", "Desktop", "CLI"
    )

    val stackPresets: Map<TechCategory, List<String>> = mapOf(
        TechCategory.FRONTEND to listOf("Jetpack Compose", "React", "Next.js", "Tailwind CSS", "Flutter", "TypeScript"),
        TechCategory.BACKEND to listOf("Node.js", "Spring Boot", "FastAPI", "Go Fiber", "Ktor", "Express"),
        TechCategory.DATABASE to listOf("Room DB", "PostgreSQL", "MongoDB", "Supabase", "Redis", "SQLite"),
        TechCategory.AUTH to listOf("JWT", "OAuth 2.0", "Firebase Auth", "Passkeys", "Clerk", "Biometric"),
        TechCategory.DEVOPS to listOf("GitHub Actions", "Docker", "Vercel", "Cloudflare", "Nginx", "Linux VPS"),
        TechCategory.APIS to listOf("REST", "GraphQL", "WebSockets", "gRPC", "Stripe", "WebRTC")
    )
}
