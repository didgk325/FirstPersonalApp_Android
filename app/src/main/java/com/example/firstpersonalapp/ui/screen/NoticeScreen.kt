package com.example.firstpersonalapp.ui.screen

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.example.firstpersonalapp.data.PersonalNoticeEntity
import com.example.firstpersonalapp.ui.SupabaseManager
import kotlinx.coroutines.launch

@Composable
fun NoticeScreen(navController: NavController, paddingValues: PaddingValues) {
    val personalNotices by SupabaseManager.personalNoticesStateFlow.collectAsState()
    val scope = rememberCoroutineScope()
    var showAddDialog by remember { mutableStateOf(false) }
    var showEditDialog by remember { mutableStateOf(false) }
    var editingNotice by remember { mutableStateOf<PersonalNoticeEntity?>(null) }
    var showDeleteConfirmDialog by remember { mutableStateOf(false) }
    var deletingNotice by remember { mutableStateOf<PersonalNoticeEntity?>(null) }

    Box(modifier = Modifier.fillMaxSize().padding(paddingValues)) {
        Column(
            modifier = Modifier
                .fillMaxSize()
        ) {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize(),
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(personalNotices) { notice ->
                    NoticeItem(
                        notice = notice,
                        onDelete = {
                            deletingNotice = notice
                            showDeleteConfirmDialog = true
                        },
                        onEdit = {
                            editingNotice = notice
                            showEditDialog = true
                        }
                    )
                }
            }
        }

        FloatingActionButton(
            onClick = { showAddDialog = true },
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(16.dp)
        ) {
            Icon(Icons.Default.Add, contentDescription = "Add Notice")
        }
    }

    if (showAddDialog) {
        AddNoticeDialog(
            onDismiss = { showAddDialog = false },
            onConfirm = {
                    title, content ->
                scope.launch {
                    SupabaseManager.addNewPersonalNotice(title, content)
                    showAddDialog = false
                }
            }
        )
    }

    if (showEditDialog && editingNotice != null) {
        EditNoticeDialog(
            notice = editingNotice!!,
            onDismiss = { showEditDialog = false },
            onConfirm = { title, content ->
                scope.launch {
                    SupabaseManager.updatePersonalNotice(editingNotice!!.id, title, content)
                    showEditDialog = false
                }
            }
        )
    }

    if (showDeleteConfirmDialog && deletingNotice != null) {
        AlertDialog(
            onDismissRequest = { showDeleteConfirmDialog = false },
            title = { Text("삭제 확인") },
            text = { Text("'${deletingNotice!!.title}' 항목을 정말 삭제하시겠습니까?") },
            confirmButton = {
                Button(
                    onClick = {
                        scope.launch {
                            SupabaseManager.deletePersonalNotice(deletingNotice!!.id)
                            showDeleteConfirmDialog = false
                        }
                    }
                ) {
                    Text("삭제")
                }
            },
            dismissButton = {
                Button(onClick = { showDeleteConfirmDialog = false }) {
                    Text("취소")
                }
            }
        )
    }
}

@Composable
fun NoticeItem(notice: PersonalNoticeEntity, onDelete: () -> Unit, onEdit: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(text = notice.title, style = MaterialTheme.typography.headlineSmall)
            Spacer(modifier = Modifier.height(8.dp))
            Text(text = notice.content)
            Spacer(modifier = Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Button(onClick = onEdit) {
                    Text("수정")
                }
                Spacer(modifier = Modifier.width(8.dp))
                Button(onClick = onDelete) {
                    Text("삭제")
                }
            }
        }
    }
}

@Composable
fun AddNoticeDialog(onDismiss: () -> Unit, onConfirm: (String, String) -> Unit) {
    var title by remember { mutableStateOf("") }
    var content by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("공지사항 추가") },
        text = {
            Column {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("제목") }
                )
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(
                    value = content,
                    onValueChange = { content = it },
                    label = { Text("내용") }
                )
            }
        },
        confirmButton = {
            Button(onClick = { onConfirm(title, content) }) {
                Text("추가")
            }
        },
        dismissButton = {
            Button(onClick = onDismiss) {
                Text("취소")
            }
        }
    )
}

@Composable
fun EditNoticeDialog(notice: PersonalNoticeEntity, onDismiss: () -> Unit, onConfirm: (String, String) -> Unit) {
    var title by remember { mutableStateOf(notice.title) }
    var content by remember { mutableStateOf(notice.content) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("공지사항 수정") },
        text = {
            Column {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("제목") }
                )
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(
                    value = content,
                    onValueChange = { content = it },
                    label = { Text("내용") }
                )
            }
        },
        confirmButton = {
            Button(onClick = { onConfirm(title, content) }) {
                Text("저장")
            }
        },
        dismissButton = {
            Button(onClick = onDismiss) {
                Text("취소")
            }
        }
    )
}

