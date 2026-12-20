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
            subtitle = "Offline-first Kotlin, Room schema, Canvas & MVP board",
            blueprint = ProjectBlueprint(
                title = "Untitled Android App",
                tagline = "Offline-first Kotlin & Jetpack Compose mobile app with Room DB",
                problemStatement = "Users need a fast, zero-lag mobile workflow that works seamlessly without internet.",
                targetAudience = "Android power users and developers",
                monetizationNotes = "100% Free & Open Source (MIT) — GitHub Releases APK distribution",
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
                dbTables = listOf(
                    DbTable(
                        name = "items",
                        description = "Primary local records",
                        columns = listOf(
                            DbColumn(name = "id", dataType = "BIGINT", isPrimaryKey = true),
                            DbColumn(name = "title", dataType = "VARCHAR"),
                            DbColumn(name = "content", dataType = "TEXT"),
                            DbColumn(name = "is_pinned", dataType = "BOOLEAN"),
                            DbColumn(name = "updated_at", dataType = "TIMESTAMP")
                        )
                    )
                ),
                canvasNodes = listOf(
                    ArchNode(id = "n1", title = "Compose UI", subtitle = "Material 3", type = NodeType.CLIENT.name, x = 80f, y = 80f),
                    ArchNode(id = "n2", title = "ViewModel + Domain", subtitle = "StateFlow", type = NodeType.SERVICE.name, x = 80f, y = 260f),
                    ArchNode(id = "n3", title = "Room SQLite", subtitle = "Offline DB", type = NodeType.DATABASE.name, x = 80f, y = 440f)
                ),
                canvasEdges = listOf(
                    ArchEdge(fromNodeId = "n1", toNodeId = "n2", label = "Events / State"),
                    ArchEdge(fromNodeId = "n2", toNodeId = "n3", label = "Coroutines DAO")
                ),
                kanbanTasks = listOf(
                    KanbanTask(title = "Setup Hilt + Room + Navigation", column = KanbanColumn.DONE.name, priority = ProjectPriority.HIGH.name, effort = "S"),
                    KanbanTask(title = "Build Dashboard & Search UI", column = KanbanColumn.MVP.name, priority = ProjectPriority.HIGH.name, effort = "M"),
                    KanbanTask(title = "Add Export & Backup Engine", column = KanbanColumn.BACKLOG.name, priority = ProjectPriority.MEDIUM.name, effort = "M")
                ),
                notesMarkdown = """# Architecture Notes
- **Pattern:** MVVM + Clean Layers (`ui`, `domain`, `data`)
- **Theme:** AMOLED Dark & Clean Light Material 3

## Release Checklist
- [x] Gradle Kotlin DSL + Version Catalog
- [ ] GitHub Actions APK CI green build
- [ ] Release tag & changelog"""
            )
        ),
        StarterTemplate(
            id = "fullstack_saas",
            name = "Full-Stack SaaS Web App",
            subtitle = "Next.js, PostgreSQL schema, REST APIs & System Graph",
            blueprint = ProjectBlueprint(
                title = "Untitled SaaS Platform",
                tagline = "Multi-tenant web platform with team workspaces and billing",
                problemStatement = "Teams waste hours juggling spreadsheets and disconnected tools.",
                targetAudience = "Indie founders, agencies, and remote teams",
                monetizationNotes = "Freemium: Free Hobby tier + Pro ($15/mo) with team seats",
                platforms = listOf("Web", "Full-Stack"),
                status = ProjectStatus.PLANNING,
                priority = ProjectPriority.HIGH,
                techStack = listOf(
                    TechStackItem("Next.js", TechCategory.FRONTEND.name),
                    TechStackItem("Tailwind CSS", TechCategory.FRONTEND.name),
                    TechStackItem("Node.js", TechCategory.BACKEND.name),
                    TechStackItem("PostgreSQL", TechCategory.DATABASE.name),
                    TechStackItem("Redis", TechCategory.DATABASE.name),
                    TechStackItem("OAuth 2.0", TechCategory.AUTH.name),
                    TechStackItem("Vercel", TechCategory.DEVOPS.name)
                ),
                dbTables = listOf(
                    DbTable(
                        name = "users",
                        columns = listOf(
                            DbColumn(name = "id", dataType = "UUID", isPrimaryKey = true),
                            DbColumn(name = "email", dataType = "VARCHAR", isUnique = true),
                            DbColumn(name = "plan", dataType = "VARCHAR"),
                            DbColumn(name = "created_at", dataType = "TIMESTAMP")
                        )
                    ),
                    DbTable(
                        name = "workspaces",
                        columns = listOf(
                            DbColumn(name = "id", dataType = "UUID", isPrimaryKey = true),
                            DbColumn(name = "owner_id", dataType = "UUID", foreignKeyRef = "users(id)"),
                            DbColumn(name = "name", dataType = "VARCHAR")
                        )
                    )
                ),
                apiEndpoints = listOf(
                    ApiEndpoint(
                        method = HttpMethod.GET.name,
                        path = "/api/v1/workspaces",
                        summary = "List user workspaces",
                        authType = "Bearer JWT",
                        responseBody = "{\"workspaces\": [{\"id\": \"uuid\", \"name\": \"Core\"}]}",
                        statusCode = 200
                    ),
                    ApiEndpoint(
                        method = HttpMethod.POST.name,
                        path = "/api/v1/workspaces",
                        summary = "Create new workspace",
                        authType = "Bearer JWT",
                        requestBody = "{\"name\": \"Design Team\"}",
                        responseBody = "{\"id\": \"uuid\", \"created\": true}",
                        statusCode = 201
                    )
                ),
                canvasNodes = listOf(
                    ArchNode(id = "s1", title = "Next.js Web", subtitle = "SSR + Client", type = NodeType.CLIENT.name, x = 70f, y = 60f),
                    ArchNode(id = "s2", title = "API Gateway", subtitle = "Rate Limit", type = NodeType.GATEWAY.name, x = 70f, y = 220f),
                    ArchNode(id = "s3", title = "Node.js API", subtitle = "Core Logic", type = NodeType.SERVICE.name, x = 70f, y = 380f),
                    ArchNode(id = "s4", title = "PostgreSQL", subtitle = "Primary DB", type = NodeType.DATABASE.name, x = 320f, y = 380f)
                ),
                canvasEdges = listOf(
                    ArchEdge(fromNodeId = "s1", toNodeId = "s2", label = "HTTPS"),
                    ArchEdge(fromNodeId = "s2", toNodeId = "s3", label = "REST"),
                    ArchEdge(fromNodeId = "s3", toNodeId = "s4", label = "Prisma SQL")
                ),
                kanbanTasks = listOf(
                    KanbanTask(title = "Auth & Workspace Onboarding", column = KanbanColumn.MVP.name, priority = ProjectPriority.CRITICAL.name, effort = "M"),
                    KanbanTask(title = "Core CRUD Dashboard", column = KanbanColumn.MVP.name, priority = ProjectPriority.HIGH.name, effort = "L"),
                    KanbanTask(title = "Stripe Billing Webhooks", column = KanbanColumn.BACKLOG.name, priority = ProjectPriority.MEDIUM.name, effort = "M")
                ),
                notesMarkdown = "# SaaS Notes\n- Focus on sub-200ms API response times.\n- Keep onboarding under 30 seconds."
            )
        ),
        StarterTemplate(
            id = "rest_api",
            name = "REST API Microservice",
            subtitle = "FastAPI / Go backend, Redis cache, JWT & Docker",
            blueprint = ProjectBlueprint(
                title = "Untitled API Service",
                tagline = "Stateless high-throughput REST microservice",
                problemStatement = "Centralize core domain logic behind a clean, documented API.",
                targetAudience = "Mobile apps, web clients, and developer integrations",
                platforms = listOf("Backend API"),
                status = ProjectStatus.PLANNING,
                priority = ProjectPriority.MEDIUM,
                techStack = listOf(
                    TechStackItem("FastAPI", TechCategory.BACKEND.name),
                    TechStackItem("PostgreSQL", TechCategory.DATABASE.name),
                    TechStackItem("Redis", TechCategory.DATABASE.name),
                    TechStackItem("JWT", TechCategory.AUTH.name),
                    TechStackItem("Docker", TechCategory.DEVOPS.name)
                ),
                apiEndpoints = listOf(
                    ApiEndpoint(
                        method = HttpMethod.GET.name,
                        path = "/health",
                        summary = "Service health check",
                        authType = "None",
                        responseBody = "{\"status\": \"ok\"}",
                        statusCode = 200
                    )
                ),
                kanbanTasks = listOf(
                    KanbanTask(title = "OpenAPI spec & JWT middleware", column = KanbanColumn.MVP.name, priority = ProjectPriority.HIGH.name, effort = "S"),
                    KanbanTask(title = "Docker Compose + CI pipeline", column = KanbanColumn.BACKLOG.name, priority = ProjectPriority.MEDIUM.name, effort = "S")
                ),
                notesMarkdown = "# Service SLAs\n- P95 latency < 100ms\n- Structured JSON logs"
            )
        ),
        StarterTemplate(
            id = "offline_ai",
            name = "Offline-First AI Workspace",
            subtitle = "Local-first AI client with prompt workflows & memory",
            blueprint = ProjectBlueprint(
                title = "Untitled AI Workspace",
                tagline = "Privacy-first AI companion with local memory and multi-provider BYOK",
                problemStatement = "Users want full control over prompts, keys, and local chat history.",
                targetAudience = "Developers, students, and privacy-focused creators",
                platforms = listOf("Android", "Full-Stack"),
                status = ProjectStatus.IDEA,
                priority = ProjectPriority.CRITICAL,
                techStack = listOf(
                    TechStackItem("Jetpack Compose", TechCategory.FRONTEND.name),
                    TechStackItem("Room DB", TechCategory.DATABASE.name),
                    TechStackItem("REST", TechCategory.APIS.name),
                    TechStackItem("GitHub Actions", TechCategory.DEVOPS.name)
                ),
                kanbanTasks = listOf(
                    KanbanTask(title = "Streaming SSE response parser", column = KanbanColumn.MVP.name, priority = ProjectPriority.CRITICAL.name, effort = "M"),
                    KanbanTask(title = "Prompt template library", column = KanbanColumn.BACKLOG.name, priority = ProjectPriority.MEDIUM.name, effort = "S")
                ),
                notesMarkdown = "# AI Engineering Notes\n- Store keys locally with Android Keystore.\n- Support Markdown + code highlighting."
            )
        )
    )
}
