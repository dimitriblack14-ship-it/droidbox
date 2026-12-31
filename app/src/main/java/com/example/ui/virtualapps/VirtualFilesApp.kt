package com.example.ui.virtualapps

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CreateNewFolder
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.VfsNode
import com.example.ui.theme.CyanSecondary
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.MintPrimary
import com.example.ui.theme.SpaceGroteskFontFamily

@Composable
fun VirtualFilesApp(
    darkMode: Boolean,
    vfs: Map<String, VfsNode>,
    onCreateFolder: (parent: String, name: String) -> Unit,
    onSaveFile: (parent: String, name: String, content: String) -> Unit,
    onDeleteNode: (path: String) -> Unit,
    modifier: Modifier = Modifier
) {
    var currentPath by remember { mutableStateOf("/sdcard") }
    var viewingNode by remember { mutableStateOf<VfsNode?>(null) }
    var editContent by remember { mutableStateOf("") }
    var showNewFolderDialog by remember { mutableStateOf(false) }
    var showNewFileDialog by remember { mutableStateOf(false) }
    var newName by remember { mutableStateOf("") }

    val bg = if (darkMode) Color(0xFF0E141B) else Color(0xFFF4F7FA)
    val cardBg = if (darkMode) Color(0xFF17212C) else Color.White
    val fg = if (darkMode) Color.White else Color(0xFF111820)
    val sub = if (darkMode) Color(0xFF93A6BC) else Color(0xFF56677B)

    val prefix = if (currentPath == "/") "/" else "$currentPath/"
    val children = remember(vfs, currentPath) {
        vfs.values.filter {
            it.path != currentPath && it.path.startsWith(prefix) &&
                !it.path.removePrefix(prefix).contains("/")
        }.sortedWith(compareBy({ !it.isDirectory }, { it.path }))
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(bg)
            .padding(top = 30.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(if (darkMode) Color(0xFF121A24) else Color(0xFFE7EEF5))
                .padding(horizontal = 6.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f)
            ) {
                if (currentPath != "/" || viewingNode != null) {
                    IconButton(onClick = {
                        if (viewingNode != null) {
                            viewingNode = null
                        } else {
                            currentPath = currentPath.substringBeforeLast("/", "").ifEmpty { "/" }
                        }
                    }) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Voltar pasta",
                            tint = fg,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
                Column(modifier = Modifier.padding(start = 6.dp)) {
                    Text(
                        text = if (viewingNode != null) viewingNode!!.path.substringAfterLast('/') else "Arquivos",
                        color = fg,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                        fontFamily = SpaceGroteskFontFamily,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = currentPath,
                        color = CyanSecondary,
                        fontSize = 9.sp,
                        fontFamily = JetBrainsMonoFontFamily,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
            if (viewingNode == null) {
                Row {
                    IconButton(onClick = {
                        newName = ""
                        showNewFolderDialog = true
                    }) {
                        Icon(
                            imageVector = Icons.Filled.CreateNewFolder,
                            contentDescription = "Nova pasta",
                            tint = MintPrimary,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    IconButton(onClick = {
                        newName = ""
                        showNewFileDialog = true
                    }) {
                        Icon(
                            imageVector = Icons.Filled.Add,
                            contentDescription = "Novo arquivo",
                            tint = CyanSecondary,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
        }

        if (viewingNode != null) {
            val file = viewingNode!!
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(10.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = editContent,
                    onValueChange = { editContent = it },
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    label = { Text("Conteúdo", fontSize = 11.sp) }
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    TextButton(onClick = { viewingNode = null }) {
                        Text("Fechar")
                    }
                    TextButton(onClick = {
                        val parent = file.path.substringBeforeLast("/", "").ifEmpty { "/" }
                        val fileName = file.path.substringAfterLast('/')
                        onSaveFile(parent, fileName, editContent)
                        viewingNode = null
                    }) {
                        Text("Salvar", color = MintPrimary, fontWeight = FontWeight.Bold)
                    }
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 10.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                if (children.isEmpty()) {
                    item {
                        Text(
                            text = "Pasta vazia. Use + para criar arquivos.",
                            color = sub,
                            fontSize = 11.sp,
                            modifier = Modifier.padding(16.dp)
                        )
                    }
                }
                items(children, key = { it.path }) { node ->
                    val name = node.path.substringAfterLast('/')
                    val isProtected = node.path in setOf("/sdcard", "/system", "/data")
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = cardBg,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                if (node.isDirectory) {
                                    currentPath = node.path
                                } else {
                                    viewingNode = node
                                    editContent = node.content
                                }
                            }
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(
                                    imageVector = if (node.isDirectory) Icons.Filled.Folder else Icons.Filled.Description,
                                    contentDescription = null,
                                    tint = if (node.isDirectory) Color(0xFFFFB703) else CyanSecondary,
                                    modifier = Modifier.size(18.dp)
                                )
                                Column {
                                    Text(
                                        text = name,
                                        color = fg,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Medium,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = if (node.isDirectory) "Pasta" else "${node.sizeBytes} bytes",
                                        color = sub,
                                        fontSize = 9.sp,
                                        fontFamily = JetBrainsMonoFontFamily
                                    )
                                }
                            }
                            if (!isProtected) {
                                IconButton(onClick = { onDeleteNode(node.path) }) {
                                    Icon(
                                        imageVector = Icons.Filled.Delete,
                                        contentDescription = "Apagar $name",
                                        tint = Color(0xFFFF5C72),
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showNewFolderDialog) {
        AlertDialog(
            onDismissRequest = { showNewFolderDialog = false },
            title = { Text("Nova pasta") },
            text = {
                OutlinedTextField(
                    value = newName,
                    onValueChange = { newName = it },
                    singleLine = true,
                    label = { Text("Nome da pasta") }
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    if (newName.isNotBlank()) onCreateFolder(currentPath, newName)
                    showNewFolderDialog = false
                }) { Text("Criar") }
            },
            dismissButton = {
                TextButton(onClick = { showNewFolderDialog = false }) { Text("Cancelar") }
            }
        )
    }

    if (showNewFileDialog) {
        AlertDialog(
            onDismissRequest = { showNewFileDialog = false },
            title = { Text("Novo arquivo") },
            text = {
                OutlinedTextField(
                    value = newName,
                    onValueChange = { newName = it },
                    singleLine = true,
                    label = { Text("Nome (ex: teste.txt)") }
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    if (newName.isNotBlank()) onSaveFile(currentPath, newName, "")
                    showNewFileDialog = false
                }) { Text("Criar") }
            },
            dismissButton = {
                TextButton(onClick = { showNewFileDialog = false }) { Text("Cancelar") }
            }
        )
    }
}
