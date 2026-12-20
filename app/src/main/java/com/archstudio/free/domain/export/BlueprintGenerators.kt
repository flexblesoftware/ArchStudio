package com.archstudio.free.domain.export

import com.archstudio.free.domain.model.ApiEndpoint
import com.archstudio.free.domain.model.DbTable
import com.archstudio.free.domain.model.KanbanColumn
import com.archstudio.free.domain.model.ProjectBlueprint
import com.archstudio.free.domain.model.TechCategory

enum class SchemaCodeFormat(val label: String) {
    SQL("SQL"),
    PRISMA("Prisma"),
    ROOM_KOTLIN("Room Kotlin"),
    TYPESCRIPT("TypeScript")
}

object BlueprintGenerators {

    fun generateSchemaCode(tables: List<DbTable>, format: SchemaCodeFormat): String {
        if (tables.isEmpty()) return "// Add database tables to generate code automatically."
        return when (format) {
            SchemaCodeFormat.SQL -> generateSql(tables)
            SchemaCodeFormat.PRISMA -> generatePrisma(tables)
            SchemaCodeFormat.ROOM_KOTLIN -> generateRoomKotlin(tables)
            SchemaCodeFormat.TYPESCRIPT -> generateTypeScript(tables)
        }
    }

    private fun generateSql(tables: List<DbTable>): String = buildString {
        tables.forEach { table ->
            val tableName = table.name.trim().lowercase().replace(" ", "_")
            appendLine("CREATE TABLE $tableName (")
            table.columns.forEachIndexed { idx, col ->
                val comma = if (idx < table.columns.lastIndex) "," else ""
                val pk = if (col.isPrimaryKey) " PRIMARY KEY" else ""
                val unique = if (col.isUnique && !col.isPrimaryKey) " UNIQUE" else ""
                val notNull = if (!col.isNullable && !col.isPrimaryKey) " NOT NULL" else ""
                val fk = if (col.foreignKeyRef.isNotBlank()) " REFERENCES ${col.foreignKeyRef}" else ""
                appendLine("    ${col.name} ${col.dataType}$pk$unique$notNull$fk$comma")
            }
            appendLine(");")
            appendLine()
        }
    }.trimEnd()

    private fun generatePrisma(tables: List<DbTable>): String = buildString {
        tables.forEach { table ->
            val modelName = toPascalCase(table.name)
            appendLine("model $modelName {")
            table.columns.forEach { col ->
                val pType = when (col.dataType.uppercase()) {
                    "UUID", "VARCHAR", "TEXT" -> "String"
                    "INT" -> "Int"
                    "BIGINT" -> "BigInt"
                    "BOOLEAN" -> "Boolean"
                    "DECIMAL" -> "Decimal"
                    "TIMESTAMP" -> "DateTime"
                    "JSONB" -> "Json"
                    else -> "String"
                }
                val opt = if (col.isNullable) "?" else ""
                val attrs = buildList {
                    if (col.isPrimaryKey) add("@id")
                    if (col.isUnique && !col.isPrimaryKey) add("@unique")
                }.joinToString(" ")
                val attrSuffix = if (attrs.isNotEmpty()) " $attrs" else ""
                appendLine("  ${col.name} $pType$opt$attrSuffix")
            }
            appendLine("}")
            appendLine()
        }
    }.trimEnd()

    private fun generateRoomKotlin(tables: List<DbTable>): String = buildString {
        tables.forEach { table ->
            val tableName = table.name.trim().lowercase().replace(" ", "_")
            val className = "${toPascalCase(table.name)}Entity"
            appendLine("@Entity(tableName = \"$tableName\")")
            appendLine("data class $className(")
            table.columns.forEachIndexed { idx, col ->
                val comma = if (idx < table.columns.lastIndex) "," else ""
                val kType = when (col.dataType.uppercase()) {
                    "BIGINT", "TIMESTAMP" -> "Long"
                    "INT" -> "Int"
                    "BOOLEAN" -> "Boolean"
                    "DECIMAL" -> "Double"
                    else -> "String"
                }
                val opt = if (col.isNullable) "?" else ""
                if (col.isPrimaryKey) appendLine("    @PrimaryKey")
                appendLine("    val ${toCamelCase(col.name)}: $kType$opt$comma")
            }
            appendLine(")")
            appendLine()
        }
    }.trimEnd()

    private fun generateTypeScript(tables: List<DbTable>): String = buildString {
        tables.forEach { table ->
            val ifaceName = toPascalCase(table.name)
            appendLine("export interface $ifaceName {")
            table.columns.forEach { col ->
                val tsType = when (col.dataType.uppercase()) {
                    "INT", "BIGINT", "DECIMAL" -> "number"
                    "BOOLEAN" -> "boolean"
                    "JSONB" -> "Record<string, unknown>"
                    else -> "string"
                }
                val opt = if (col.isNullable) "?" else ""
                appendLine("  ${col.name}$opt: $tsType;")
            }
            appendLine("}")
            appendLine()
        }
    }.trimEnd()

    fun generateCurl(endpoint: ApiEndpoint): String = buildString {
        append("curl -X ${endpoint.method} \"https://api.example.com${endpoint.path}\"")
        if (endpoint.authType == "Bearer JWT") {
            append(" \\\n  -H \"Authorization: Bearer <TOKEN>\"")
        } else if (endpoint.authType == "API Key") {
            append(" \\\n  -H \"X-API-Key: <KEY>\"")
        }
        if (endpoint.requestBody.isNotBlank()) {
            append(" \\\n  -H \"Content-Type: application/json\"")
            val flatBody = endpoint.requestBody.replace("\n", " ")
            append(" \\\n  -d '$flatBody'")
        }
    }

    fun generateOpenApiYaml(project: ProjectBlueprint): String = buildString {
        appendLine("openapi: 3.0.3")
        appendLine("info:")
        appendLine("  title: \"${project.title}\"")
        appendLine("  version: \"1.0.0\"")
        if (project.tagline.isNotBlank()) {
            appendLine("  description: \"${project.tagline}\"")
        }
        appendLine("paths:")
        if (project.apiEndpoints.isEmpty()) {
            appendLine("  {}")
        } else {
            project.apiEndpoints.groupBy { it.path }.forEach { (path, eps) ->
                appendLine("  $path:")
                eps.forEach { ep ->
                    appendLine("    ${ep.method.lowercase()}:")
                    appendLine("      summary: \"${ep.summary.ifBlank { ep.path }}\"")
                    appendLine("      responses:")
                    appendLine("        \"${ep.statusCode}\":")
                    appendLine("          description: \"Success\"")
                }
            }
        }
    }.trimEnd()

    fun generatePrdMarkdown(project: ProjectBlueprint): String = buildString {
        appendLine("# ${project.title}")
        if (project.tagline.isNotBlank()) appendLine("> ${project.tagline}")
        appendLine()
        appendLine("- **Status:** ${project.status.label}")
        appendLine("- **Priority:** ${project.priority.label}")
        appendLine("- **Platforms:** ${project.platforms.joinToString(", ").ifBlank { "Unspecified" }}")
        appendLine("- **MVP Progress:** ${project.mvpProgressPercent}%")
        appendLine()

        if (project.problemStatement.isNotBlank()) {
            appendLine("## Problem Statement")
            appendLine(project.problemStatement)
            appendLine()
        }
        if (project.targetAudience.isNotBlank()) {
            appendLine("## Target Audience")
            appendLine(project.targetAudience)
            appendLine()
        }
        if (project.monetizationNotes.isNotBlank()) {
            appendLine("## Monetization & Distribution")
            appendLine(project.monetizationNotes)
            appendLine()
        }

        if (project.techStack.isNotEmpty()) {
            appendLine("## Tech Stack")
            TechCategory.entries.forEach { cat ->
                val items = project.techStack.filter { it.category == cat.name }
                if (items.isNotEmpty()) {
                    appendLine("- **${cat.label}:** ${items.joinToString(", ") { it.name }}")
                }
            }
            appendLine()
        }

        if (project.canvasNodes.isNotEmpty()) {
            appendLine("## System Architecture")
            project.canvasNodes.forEach { node ->
                appendLine("- **${node.title}** (${node.type})${if (node.subtitle.isNotBlank()) " — ${node.subtitle}" else ""}")
            }
            if (project.canvasEdges.isNotEmpty()) {
                appendLine()
                appendLine("### Data Flows")
                val nodeMap = project.canvasNodes.associateBy { it.id }
                project.canvasEdges.forEach { edge ->
                    val from = nodeMap[edge.fromNodeId]?.title ?: "?"
                    val to = nodeMap[edge.toNodeId]?.title ?: "?"
                    appendLine("- $from --[${edge.label}]--> $to")
                }
            }
            appendLine()
        }

        if (project.dbTables.isNotEmpty()) {
            appendLine("## Database Schema (SQL)")
            appendLine("```sql")
            appendLine(generateSchemaCode(project.dbTables, SchemaCodeFormat.SQL))
            appendLine("```")
            appendLine()
        }

        if (project.apiEndpoints.isNotEmpty()) {
            appendLine("## API Endpoints")
            project.apiEndpoints.forEach { ep ->
                appendLine("- `${ep.method} ${ep.path}` (${ep.authType}, ${ep.statusCode}) — ${ep.summary}")
            }
            appendLine()
        }

        if (project.kanbanTasks.isNotEmpty()) {
            appendLine("## Roadmap & Kanban")
            KanbanColumn.entries.forEach { col ->
                val tasks = project.kanbanTasks.filter { it.column == col.name }
                if (tasks.isNotEmpty()) {
                    appendLine("### ${col.label}")
                    tasks.forEach { task ->
                        val check = if (col == KanbanColumn.DONE) "x" else " "
                        appendLine("- [$check] **${task.title}** [${task.priority} | ${task.effort}]")
                    }
                }
            }
            appendLine()
        }

        if (project.notesMarkdown.isNotBlank()) {
            appendLine("## Engineering Notes")
            appendLine(project.notesMarkdown)
        }
    }.trimEnd()

    fun generateAiMasterPrompt(project: ProjectBlueprint): String = buildString {
        appendLine("Act as a Principal Full-Stack Software Engineer. Build the following production-ready application strictly based on this architecture blueprint:")
        appendLine()
        appendLine(generatePrdMarkdown(project))
        appendLine()
        appendLine("## Implementation Directives")
        appendLine("1. Follow clean modular architecture matching the exact Tech Stack and Database Schema above.")
        appendLine("2. Implement all MVP Kanban tasks first with complete error handling and zero placeholders.")
        appendLine("3. Provide complete, compilable source files and CI/CD setup.")
    }.trimEnd()

    private fun toPascalCase(raw: String): String =
        raw.trim().split("_", "-", " ").filter { it.isNotBlank() }
            .joinToString("") { it.replaceFirstChar { c -> c.uppercase() } }
            .ifBlank { "Model" }

    private fun toCamelCase(raw: String): String {
        val pascal = toPascalCase(raw)
        return pascal.replaceFirstChar { it.lowercase() }
    }
}
