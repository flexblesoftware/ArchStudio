package com.archstudio.free.ui.workspace.tabs

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Api
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.archstudio.free.domain.export.BlueprintGenerators
import com.archstudio.free.domain.model.ApiEndpoint
import com.archstudio.free.domain.model.BlueprintDefaults
import com.archstudio.free.domain.model.HttpMethod
import com.archstudio.free.domain.model.ProjectBlueprint

@Composable
fun ApiContractTab(
    project: ProjectBlueprint,
    onAddEndpoint: (ApiEndpoint) -> Unit,
    onDeleteEndpoint: (String) -> Unit,
    onNotify: (String) -> Unit
) {
    val clipboard = LocalClipboardManager.current
    var showAddDialog by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Button(onClick = { showAddDialog = true }, modifier = Modifier.weight(1f)) {
                Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Add Endpoint")
            }
            OutlinedButton(
                onClick = {
                    val yaml = BlueprintGenerators.generateOpenApiYaml(project)
                    clipboard.setText(AnnotatedString(yaml))
                    onNotify("OpenAPI 3.0 YAML copied")
                },
                modifier = Modifier.weight(1f)
            ) {
                Icon(Icons.Rounded.ContentCopy, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("OpenAPI YAML")
            }
        }

        if (project.apiEndpoints.isEmpty()) {
            Card(
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Icon(Icons.Rounded.Api, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(36.dp))
                    Spacer(modifier = Modifier.height(8.dp))
                    Text("No API endpoints designed yet", style = MaterialTheme.typography.titleMedium)
                    Text(
                        "Plan REST/GraphQL endpoints with JSON payloads and copy cURL or OpenAPI specs in 1 tap.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        } else {
            project.apiEndpoints.forEach { ep ->
                val methodColor = when (ep.method) {
                    "GET" -> Color(0xFF10B981)
                    "POST" -> Color(0xFF38BDF8)
                    "PUT", "PATCH" -> Color(0xFFF59E0B)
                    "DELETE" -> Color(0xFFF43F5E)
                    else -> MaterialTheme.colorScheme.primary
                }
                Card(
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.5f))
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(
                                shape = RoundedCornerShape(6.dp),
                                color = methodColor.copy(alpha = 0.18f)
                            ) {
                                Text(
                                    text = ep.method,
                                    color = methodColor,
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = ep.path,
                                style = MaterialTheme.typography.bodyMedium.copy(fontFamily = FontFamily.Monospace, fontWeight = FontWeight.SemiBold),
                                modifier = Modifier.weight(1f)
                            )
                            IconButton(onClick = {
                                clipboard.setText(AnnotatedString(BlueprintGenerators.generateCurl(ep)))
                                onNotify("cURL copied")
                            }) {
                                Icon(Icons.Rounded.ContentCopy, contentDescription = "Copy cURL", modifier = Modifier.size(18.dp))
                            }
                            IconButton(onClick = { onDeleteEndpoint(ep.id) }) {
                                Icon(Icons.Rounded.Delete, contentDescription = "Delete endpoint", tint = MaterialTheme.colorScheme.error, modifier = Modifier.size(18.dp))
                            }
                        }

                        if (ep.summary.isNotBlank()) {
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(ep.summary, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }

                        Spacer(modifier = Modifier.height(6.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text("Auth: ${ep.authType}", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.secondary)
                            Text("Status: ${ep.statusCode}", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }

                        if (ep.requestBody.isNotBlank()) {
                            Spacer(modifier = Modifier.height(8.dp))
                            Text("Request JSON", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(top = 4.dp)
                                    .background(MaterialTheme.colorScheme.surfaceVariant, RoundedCornerShape(8.dp))
                                    .padding(8.dp)
                            ) {
                                Text(ep.requestBody, style = MaterialTheme.typography.labelMedium.copy(fontFamily = FontFamily.Monospace))
                            }
                        }
                        if (ep.responseBody.isNotBlank()) {
                            Spacer(modifier = Modifier.height(6.dp))
                            Text("Response JSON", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(top = 4.dp)
                                    .background(MaterialTheme.colorScheme.surfaceVariant, RoundedCornerShape(8.dp))
                                    .padding(8.dp)
                            ) {
                                Text(ep.responseBody, style = MaterialTheme.typography.labelMedium.copy(fontFamily = FontFamily.Monospace))
                            }
                        }
                    }
                }
            }
        }
        Spacer(modifier = Modifier.height(32.dp))
    }

    if (showAddDialog) {
        var method by remember { mutableStateOf(HttpMethod.GET) }
        var path by remember { mutableStateOf("/api/v1/") }
        var summary by remember { mutableStateOf("") }
        var authType by remember { mutableStateOf("Bearer JWT") }
        var reqBody by remember { mutableStateOf("") }
        var resBody by remember { mutableStateOf("") }
        var statusCode by remember { mutableStateOf("200") }

        AlertDialog(
            onDismissRequest = { showAddDialog = false },
            title = { Text("New API Endpoint") },
            text = {
                Column(
                    modifier = Modifier.verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        HttpMethod.entries.forEach { m ->
                            FilterChip(selected = method == m, onClick = { method = m }, label = { Text(m.label) })
                        }
                    }
                    OutlinedTextField(value = path, onValueChange = { path = it }, label = { Text("Path") }, singleLine = true)
                    OutlinedTextField(value = summary, onValueChange = { summary = it }, label = { Text("Summary") }, singleLine = true)
                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        BlueprintDefaults.authTypes.forEach { a ->
                            FilterChip(selected = authType == a, onClick = { authType = a }, label = { Text(a) })
                        }
                    }
                    OutlinedTextField(value = statusCode, onValueChange = { statusCode = it.filter(Char::isDigit) }, label = { Text("Status Code") }, singleLine = true)
                    OutlinedTextField(value = reqBody, onValueChange = { reqBody = it }, label = { Text("Request JSON (optional)") }, minLines = 2)
                    OutlinedTextField(value = resBody, onValueChange = { resBody = it }, label = { Text("Response JSON (optional)") }, minLines = 2)
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        onAddEndpoint(
                            ApiEndpoint(
                                method = method.name,
                                path = path.trim(),
                                summary = summary.trim(),
                                authType = authType,
                                requestBody = reqBody.trim(),
                                responseBody = resBody.trim(),
                                statusCode = statusCode.toIntOrNull() ?: 200
                            )
                        )
                        showAddDialog = false
                    },
                    enabled = path.trim().isNotEmpty()
                ) { Text("Save") }
            },
            dismissButton = { TextButton(onClick = { showAddDialog = false }) { Text("Cancel") } }
        )
    }
}
