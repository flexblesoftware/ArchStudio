package com.archstudio.free.domain.model

data class StarterTemplate(
    val id: String,
    val name: String,
    val subtitle: String,
    val blueprint: ProjectBlueprint
)

object StarterTemplates {
    val all: List<StarterTemplate> = listOf(
        StarterTemplate(
            id = "android_compose",
            name = "Android Compose App",
            subtitle = "Offline-first Kotlin, MVVM, Hilt, Room & CI",
            blueprint = ProjectBlueprint(
                title = "Untitled Android App",
                tagline = "Modern offline-first Kotlin & Jetpack Compose mobile application",
                problemStatement = "Describe the core user pain point this Android app solves.",
                targetAudience = "Android power users, developers, and mobile-first audiences",
                platforms = listOf("Android"),
                status = ProjectStatus.PLANNING,
                priority = ProjectPriority.HIGH,
                techStack = listOf(
                    TechStackItem("Jetpack Compose", TechCategory.FRONTEND.name),
                    TechStackItem("Kotlin", TechCategory.FRONTEND.name),
                    TechStackItem("Room DB", TechCategory.DATABASE.name),
                    TechStackItem("DataStore", TechCategory.DATABASE.name),
                    TechStackItem("GitHub Actions", TechCategory.DEVOPS.name)
                ),
                notesMarkdown = """# Architecture Overview
- **Pattern:** MVVM + Clean Layers (`ui`, `domain`, `data`)
- **DI:** Hilt with KSP
- **UI:** Material 3 with Light & AMOLED Dark themes

## Core User Flow
- [ ] Onboarding / First launch setup
- [ ] Main dashboard with instant search
- [ ] Detail workspace with auto-save

## Notes & Snippets
```kotlin
// Define your core repository contract here
interface CoreRepository {
    fun observeItems(): Flow<List<Item>>
}
```"""
            )
        ),
        StarterTemplate(
            id = "fullstack_saas",
            name = "Full-Stack SaaS Web App",
            subtitle = "Next.js, PostgreSQL, Auth, API & Deployment",
            blueprint = ProjectBlueprint(
                title = "Untitled SaaS Platform",
                tagline = "Scalable multi-tenant web application with subscription billing",
                problemStatement = "Outline the workflow bottleneck teams face and how this SaaS automates it.",
                targetAudience = "Indie founders, remote teams, and small businesses",
                platforms = listOf("Web", "Full-Stack"),
                status = ProjectStatus.IDEA,
                priority = ProjectPriority.HIGH,
                techStack = listOf(
                    TechStackItem("Next.js", TechCategory.FRONTEND.name),
                    TechStackItem("Tailwind CSS", TechCategory.FRONTEND.name),
                    TechStackItem("Node.js", TechCategory.BACKEND.name),
                    TechStackItem("PostgreSQL", TechCategory.DATABASE.name),
                    TechStackItem("OAuth 2.0", TechCategory.AUTH.name),
                    TechStackItem("Vercel", TechCategory.DEVOPS.name)
                ),
                notesMarkdown = """# SaaS Product Plan
## MVP Scope
- [ ] Landing page & waitlist
- [ ] Workspace authentication & roles
- [ ] Core dashboard + CRUD API
- [ ] Usage limits & billing hooks

## API Sketch
```http
GET /api/v1/workspaces
POST /api/v1/projects
```"""
            )
        ),
        StarterTemplate(
            id = "rest_api",
            name = "REST API Microservice",
            subtitle = "FastAPI / Node backend, Redis cache & Docker",
            blueprint = ProjectBlueprint(
                title = "Untitled API Service",
                tagline = "High-throughput stateless REST API with caching and rate limits",
                problemStatement = "Define the external integration or backend service responsibility.",
                targetAudience = "Frontend clients, mobile apps, and third-party developers",
                platforms = listOf("Backend API"),
                status = ProjectStatus.PLANNING,
                priority = ProjectPriority.MEDIUM,
                techStack = listOf(
                    TechStackItem("FastAPI", TechCategory.BACKEND.name),
                    TechStackItem("PostgreSQL", TechCategory.DATABASE.name),
                    TechStackItem("Redis", TechCategory.DATABASE.name),
                    TechStackItem("JWT", TechCategory.AUTH.name),
                    TechStackItem("Docker", TechCategory.DEVOPS.name),
                    TechStackItem("REST", TechCategory.APIS.name)
                ),
                notesMarkdown = """# Service Design
## Non-Functional Goals
- P95 latency under 120ms
- Stateless horizontal scaling
- Structured JSON logging

## Security Checklist
- [ ] JWT access + refresh rotation
- [ ] Rate limiting via Redis
- [ ] Input schema validation"""
            )
        ),
        StarterTemplate(
            id = "offline_ai",
            name = "Offline-First AI Tool",
            subtitle = "On-device / BYOK AI workspace with local memory",
            blueprint = ProjectBlueprint(
                title = "Untitled AI Workspace",
                tagline = "Privacy-first AI assistant with local storage and prompt workflows",
                problemStatement = "Solve cloud privacy and latency concerns with local-first AI tooling.",
                targetAudience = "Developers, researchers, and privacy-conscious users",
                platforms = listOf("Android", "Full-Stack"),
                status = ProjectStatus.IDEA,
                priority = ProjectPriority.CRITICAL,
                techStack = listOf(
                    TechStackItem("Jetpack Compose", TechCategory.FRONTEND.name),
                    TechStackItem("Room DB", TechCategory.DATABASE.name),
                    TechStackItem("REST", TechCategory.APIS.name),
                    TechStackItem("GitHub Actions", TechCategory.DEVOPS.name)
                ),
                notesMarkdown = """# AI Architecture Notes
## Key Components
- [ ] Local prompt template library
- [ ] Streaming response parser
- [ ] Encrypted local API key vault
- [ ] Markdown & code block renderer"""
            )
        )
    )
}
