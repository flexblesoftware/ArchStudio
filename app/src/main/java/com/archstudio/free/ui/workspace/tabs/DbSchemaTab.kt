package com.archstudio.free.ui.workspace.tabs

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.material.icons.rounded.Code
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Storage
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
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
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.archstudio.free.domain.export.BlueprintGenerators
import com.archstudio.free.domain.export.SchemaCodeFormat
import com.archstudio.free.domain.model.BlueprintDefaults
import com.archstudio.free.domain.model.DbColumn
import com.archstudio.free.domain.model.DbTable

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun DbSchemaTab(
    tables: List<DbTable>,
    onAddTable: (String, String) -> Unit,
    onDeleteTable: (String) -> Unit,
    onAddColumn: (String, DbColumn) -> Unit,
    onDeleteColumn: (String, String) -> Unit,
    onNotify: (String) -> Unit
) {
    val clipboard = LocalClipboardManager.current
    var showAddTableDialog by remember { mutableStateOf(false) }
    var addColumnForTableId by remember { mutableStateOf<String?>(null) }
    var showCodeGenerator by remember { mutableStateOf(false) }
    var selectedFormat by remember { mutableStateOf(SchemaCodeFormat.SQL) }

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
            Button(
                onClick = { showAddTableDialog = true },
                modifier = Modifier.weight(1f)
            ) {
                Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Add Table")
            }
            OutlinedButton(
                onClick = { showCodeGenerator = !showCodeGenerator },
                modifier = Modifier.weight(1f)
            ) {
                Icon(Icons.Rounded.Code, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text(if (showCodeGenerator) "Hide Code" else "Generate Code")
            }
        }

        if (showCodeGenerator) {
            val generated = remember(tables, selectedFormat) {
                BlueprintGenerators.generateSchemaCode(tables, selectedFormat)
            }
            Card(
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.5f))
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Auto-Generated Code", style = MaterialTheme.typography.titleMedium)
                        TextButton(onClick = {
                            clipboard.setText(AnnotatedString(generated))
                            onNotify("${selectedFormat.label} schema copied")
                        }) {
                            Icon(Icons.Rounded.ContentCopy, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Copy")
                        }
                    }
                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        SchemaCodeFormat.entries.forEach { fmt ->
                            FilterChip(
                                selected = selectedFormat == fmt,
                                onClick = { selectedFormat = fmt },
                                label = { Text(fmt.label) }
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(MaterialTheme.colorScheme.surfaceVariant, RoundedCornerShape(10.dp))
                            .horizontalScroll(rememberScrollState())
                            .padding(12.dp)
                    ) {
                        Text(
                            text = generated,
                            style = MaterialTheme.typography.bodyMedium.copy(fontFamily = FontFamily.Monospace)
                        )
                    }
                }
            }
        }

        if (tables.isEmpty()) {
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
                    Icon(Icons.Rounded.Storage, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(36.dp))
                    Spacer(modifier = Modifier.height(8.dp))
                    Text("No database tables yet", style = MaterialTheme.typography.titleMedium)
                    Text(
                        "Add tables & columns to auto-generate SQL, Prisma, Room, and TypeScript models.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        } else {
            tables.forEach { table ->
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
                            Icon(Icons.Rounded.Storage, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(20.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(table.name, style = MaterialTheme.typography.titleMedium, fontFamily = FontFamily.Monospace)
                                if (table.description.isNotBlank()) {
                                    Text(table.description, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                            }
                            TextButton(onClick = { addColumnForTableId = table.id }) {
                                Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                                Text("Col")
                            }
                            IconButton(onClick = { onDeleteTable(table.id) }) {
                                Icon(Icons.Rounded.Delete, contentDescription = "Delete table", tint = MaterialTheme.colorScheme.error, modifier = Modifier.size(18.dp))
                            }
                        }

                        Spacer(modifier = Modifier.height(8.dp))
                        table.columns.forEach { col ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = col.name,
                                    style = MaterialTheme.typography.bodyMedium.copy(fontFamily = FontFamily.Monospace, fontWeight = FontWeight.SemiBold),
                                    modifier = Modifier.weight(1f)
                                )
                                Surface(
                                    shape = RoundedCornerShape(6.dp),
                                    color = MaterialTheme.colorScheme.secondaryContainer
                                ) {
                                    Text(
                                        text = col.dataType,
                                        style = MaterialTheme.typography.labelMedium,
                                        color = MaterialTheme.colorScheme.onSecondaryContainer,
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                    )
                                }
                                if (col.isPrimaryKey) {
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Surface(shape = RoundedCornerShape(6.dp), color = MaterialTheme.colorScheme.primaryContainer) {
                                        Text("PK", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onPrimaryContainer, modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp))
                                    }
                                }
                                if (col.foreignKeyRef.isNotBlank()) {
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Surface(shape = RoundedCornerShape(6.dp), color = MaterialTheme.colorScheme.surfaceVariant) {
                                        Text("FK", style = MaterialTheme.typography.labelMedium, modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp))
                                    }
                                }
                                IconButton(
                                    onClick = { onDeleteColumn(table.id, col.id) },
                                    modifier = Modifier.size(28.dp)
                                ) {
                                    Icon(Icons.Rounded.Delete, contentDescription = "Remove column", modifier = Modifier.size(15.dp), tint = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                            }
                        }
                    }
                }
            }
        }
        Spacer(modifier = Modifier.height(32.dp))
    }

    if (showAddTableDialog) {
        var name by remember { mutableStateOf("") }
        var desc by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showAddTableDialog = false },
            title = { Text("New Database Table") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Table Name") }, placeholder = { Text("e.g., orders") }, singleLine = true)
                    OutlinedTextField(value = desc, onValueChange = { desc = it }, label = { Text("Description (optional)") }, singleLine = true)
                }
            },
            confirmButton = {
                Button(onClick = { onAddTable(name, desc); showAddTableDialog = false }, enabled = name.trim().isNotEmpty()) {
                    Text("Create")
                }
            },
            dismissButton = { TextButton(onClick = { showAddTableDialog = false }) { Text("Cancel") } }
        )
    }

    addColumnForTableId?.let { tableId ->
        var colName by remember { mutableStateOf("") }
        var selectedType by remember { mutableStateOf("VARCHAR") }
        var isPk by remember { mutableStateOf(false) }
        var isUnique by remember { mutableStateOf(false) }
        var isNullable by remember { mutableStateOf(false) }
        var fkRef by remember { mutableStateOf("") }

        AlertDialog(
            onDismissRequest = { addColumnForTableId = null },
            title = { Text("Add Column") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = colName, onValueChange = { colName = it }, label = { Text("Column Name") }, placeholder = { Text("e.g., user_id") }, singleLine = true)
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        BlueprintDefaults.columnTypes.forEach { t ->
                            FilterChip(selected = selectedType == t, onClick = { selectedType = t }, label = { Text(t) })
                        }
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Checkbox(checked = isPk, onCheckedChange = { isPk = it })
                        Text("PK", style = MaterialTheme.typography.labelMedium)
                        Checkbox(checked = isUnique, onCheckedChange = { isUnique = it })
                        Text("Unique", style = MaterialTheme.typography.labelMedium)
                        Checkbox(checked = isNullable, onCheckedChange = { isNullable = it })
                        Text("Null", style = MaterialTheme.typography.labelMedium)
                    }
                    OutlinedTextField(value = fkRef, onValueChange = { fkRef = it }, label = { Text("Foreign Key (optional)") }, placeholder = { Text("e.g., users(id)") }, singleLine = true)
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        onAddColumn(
                            tableId,
                            DbColumn(
                                name = colName.trim(),
                                dataType = selectedType,
                                isPrimaryKey = isPk,
                                isUnique = isUnique,
                                isNullable = isNullable,
                                foreignKeyRef = fkRef.trim()
                            )
                        )
                        addColumnForTableId = null
                    },
                    enabled = colName.trim().isNotEmpty()
                ) { Text("Add") }
            },
            dismissButton = { TextButton(onClick = { addColumnForTableId = null }) { Text("Cancel") } }
        )
    }
}
