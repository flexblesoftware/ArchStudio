package com.archstudio.free.ui.workspace.tabs

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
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
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Link
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.archstudio.free.domain.model.ArchEdge
import com.archstudio.free.domain.model.ArchNode
import com.archstudio.free.domain.model.NodeType
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ArchitectureCanvasTab(
    nodes: List<ArchNode>,
    edges: List<ArchEdge>,
    onAddNode: (String, String, NodeType) -> Unit,
    onMoveNode: (String, Float, Float) -> Unit,
    onCommitPositions: () -> Unit,
    onDeleteNode: (String) -> Unit,
    onAddEdge: (String, String, String) -> Unit,
    onDeleteEdge: (String) -> Unit
) {
    var showAddNodeDialog by remember { mutableStateOf(false) }
    var connectSourceNodeId by remember { mutableStateOf<String?>(null) }
    var pendingEdgePair by remember { mutableStateOf<Pair<String, String>?>(null) }

    val gridColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.25f)
    val arrowColor = MaterialTheme.colorScheme.secondary

    Column(modifier = Modifier.fillMaxSize()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Button(onClick = { showAddNodeDialog = true }) {
                Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Add Node")
            }
            OutlinedButton(
                onClick = {
                    connectSourceNodeId = if (connectSourceNodeId != null) null else ""
                }
            ) {
                Icon(Icons.Rounded.Link, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text(if (connectSourceNodeId != null) "Cancel Link" else "Connect")
            }
        }

        if (connectSourceNodeId != null) {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 2.dp),
                color = MaterialTheme.colorScheme.secondaryContainer,
                shape = RoundedCornerShape(10.dp)
            ) {
                Text(
                    text = if (connectSourceNodeId.isNullOrEmpty()) {
                        "Tap the SOURCE node first, then tap the TARGET node."
                    } else {
                        "Source selected. Now tap the TARGET node to connect."
                    },
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSecondaryContainer,
                    modifier = Modifier.padding(10.dp)
                )
            }
        }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .padding(12.dp)
                .background(MaterialTheme.colorScheme.surface, RoundedCornerShape(16.dp))
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val step = 48f
                var gx = 0f
                while (gx < size.width) {
                    drawLine(gridColor, Offset(gx, 0f), Offset(gx, size.height), strokeWidth = 1f)
                    gx += step
                }
                var gy = 0f
                while (gy < size.height) {
                    drawLine(gridColor, Offset(0f, gy), Offset(size.width, gy), strokeWidth = 1f)
                    gy += step
                }

                val nodeMap = nodes.associateBy { it.id }
                edges.forEach { edge ->
                    val from = nodeMap[edge.fromNodeId] ?: return@forEach
                    val to = nodeMap[edge.toNodeId] ?: return@forEach
                    val start = Offset(from.x + 150f, from.y + 65f)
                    val end = Offset(to.x + 150f, to.y + 65f)

                    drawLine(color = arrowColor, start = start, end = end, strokeWidth = 4f)

                    val angle = atan2((end.y - start.y).toDouble(), (end.x - start.x).toDouble())
                    val arrowLen = 22f
                    val mid = Offset((start.x + end.x) / 2f, (start.y + end.y) / 2f)
                    val p1 = Offset(
                        (mid.x - arrowLen * cos(angle - 0.5)).toFloat(),
                        (mid.y - arrowLen * sin(angle - 0.5)).toFloat()
                    )
                    val p2 = Offset(
                        (mid.x - arrowLen * cos(angle + 0.5)).toFloat(),
                        (mid.y - arrowLen * sin(angle + 0.5)).toFloat()
                    )
                    val arrowPath = Path().apply {
                        moveTo(mid.x, mid.y)
                        lineTo(p1.x, p1.y)
                        lineTo(p2.x, p2.y)
                        close()
                    }
                    drawPath(arrowPath, color = arrowColor)
                }
            }

            nodes.forEach { node ->
                val accent = nodeColorForType(node.type)
                val isSelectedSource = connectSourceNodeId == node.id

                Surface(
                    modifier = Modifier
                        .offset { IntOffset(node.x.roundToInt(), node.y.roundToInt()) }
                        .width(156.dp)
                        .pointerInput(node.id) {
                            detectDragGestures(
                                onDragEnd = { onCommitPositions() }
                            ) { change, dragAmount ->
                                change.consume()
                                onMoveNode(node.id, dragAmount.x, dragAmount.y)
                            }
                        }
                        .clickable {
                            when {
                                connectSourceNodeId == null -> Unit
                                connectSourceNodeId.isNullOrEmpty() -> connectSourceNodeId = node.id
                                connectSourceNodeId != node.id -> {
                                    pendingEdgePair = connectSourceNodeId!! to node.id
                                    connectSourceNodeId = null
                                }
                            }
                        },
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant,
                    border = BorderStroke(
                        width = if (isSelectedSource) 2.5.dp else 1.5.dp,
                        color = if (isSelectedSource) MaterialTheme.colorScheme.primary else accent
                    ),
                    shadowElevation = 4.dp
                ) {
                    Column(modifier = Modifier.padding(10.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = runCatching { NodeType.valueOf(node.type).label }.getOrDefault(node.type),
                                style = MaterialTheme.typography.labelMedium,
                                color = accent,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f)
                            )
                            IconButton(
                                onClick = { onDeleteNode(node.id) },
                                modifier = Modifier.size(20.dp)
                            ) {
                                Icon(Icons.Rounded.Close, contentDescription = "Delete node", modifier = Modifier.size(14.dp))
                            }
                        }
                        Text(
                            text = node.title,
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        if (node.subtitle.isNotBlank()) {
                            Text(
                                text = node.subtitle,
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }
        }

        if (edges.isNotEmpty()) {
            val nodeMap = nodes.associateBy { it.id }
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                edges.forEach { edge ->
                    val fromName = nodeMap[edge.fromNodeId]?.title ?: "?"
                    val toName = nodeMap[edge.toNodeId]?.title ?: "?"
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("$fromName -> $toName (${edge.label})", style = MaterialTheme.typography.labelMedium)
                            Spacer(modifier = Modifier.width(6.dp))
                            Icon(
                                imageVector = Icons.Rounded.Close,
                                contentDescription = "Remove link",
                                modifier = Modifier
                                    .size(14.dp)
                                    .clickable { onDeleteEdge(edge.id) }
                            )
                        }
                    }
                }
            }
        }
    }

    if (showAddNodeDialog) {
        var title by remember { mutableStateOf("") }
        var subtitle by remember { mutableStateOf("") }
        var type by remember { mutableStateOf(NodeType.SERVICE) }

        AlertDialog(
            onDismissRequest = { showAddNodeDialog = false },
            title = { Text("Add Architecture Node") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Node Title") }, placeholder = { Text("e.g., Auth Service") }, singleLine = true)
                    OutlinedTextField(value = subtitle, onValueChange = { subtitle = it }, label = { Text("Tech / Detail (optional)") }, placeholder = { Text("e.g., JWT + Redis") }, singleLine = true)
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        NodeType.entries.forEach { t ->
                            FilterChip(selected = type == t, onClick = { type = t }, label = { Text(t.label) })
                        }
                    }
                }
            },
            confirmButton = {
                Button(onClick = { onAddNode(title, subtitle, type); showAddNodeDialog = false }) { Text("Add") }
            },
            dismissButton = { TextButton(onClick = { showAddNodeDialog = false }) { Text("Cancel") } }
        )
    }

    pendingEdgePair?.let { (fromId, toId) ->
        var label by remember { mutableStateOf("HTTPS") }
        AlertDialog(
            onDismissRequest = { pendingEdgePair = null },
            title = { Text("Connection Protocol / Label") },
            text = {
                OutlinedTextField(value = label, onValueChange = { label = it }, label = { Text("Label") }, placeholder = { Text("HTTPS, gRPC, SQL, Pub/Sub") }, singleLine = true)
            },
            confirmButton = {
                Button(onClick = { onAddEdge(fromId, toId, label); pendingEdgePair = null }) { Text("Connect") }
            },
            dismissButton = { TextButton(onClick = { pendingEdgePair = null }) { Text("Cancel") } }
        )
    }
}

private fun nodeColorForType(type: String): Color = when (type) {
    NodeType.CLIENT.name -> Color(0xFF38BDF8)
    NodeType.GATEWAY.name -> Color(0xFFA78BFA)
    NodeType.SERVICE.name -> Color(0xFF10B981)
    NodeType.DATABASE.name -> Color(0xFFF59E0B)
    NodeType.CACHE.name -> Color(0xFFF43F5E)
    NodeType.AUTH.name -> Color(0xFFEC4899)
    NodeType.QUEUE.name -> Color(0xFF14B8A6)
    else -> Color(0xFF94A3B8)
}
