package com.example.firstpersonalapp.ui.screen

import android.widget.Toast
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.*
import androidx.compose.material3.MenuAnchorType
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.navigation.NavController
import com.example.firstpersonalapp.data.AdsMainTypeEntity
import com.example.firstpersonalapp.data.MaintenanceEntity
import com.example.firstpersonalapp.data.StatusEntity
import com.example.firstpersonalapp.ui.SupabaseManager
import kotlinx.coroutines.launch

@Composable
fun MaintenanceScreen(navController: NavController, paddingValues: PaddingValues) {
    val maintenanceItems by SupabaseManager.maintenanceItemsStateFlow.collectAsState()
    val adsTypes by SupabaseManager.adsTypesStateFlow.collectAsState()
    val statuses by SupabaseManager.statusesStateFlow.collectAsState()
    val scope = rememberCoroutineScope()
    val context = LocalContext.current
    var showAddDialog by remember { mutableStateOf(false) }
    var showDeleteDialog by remember { mutableStateOf<MaintenanceEntity?>(null) }
    var showEditDialog by remember { mutableStateOf<MaintenanceEntity?>(null) }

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
                items(maintenanceItems) { item ->
                    MaintenanceItem(
                        item = item,
                        adsTypes = adsTypes,
                        statuses = statuses,
                        onDelete = { showDeleteDialog = item },
                        onEdit = { showEditDialog = item }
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
            Icon(Icons.Default.Add, contentDescription = "추가")
        }
    }

    if (showAddDialog) {
        AddMaintenanceItemDialog(
            adsTypes = adsTypes,
            statuses = statuses,
            onDismiss = { showAddDialog = false },
            onConfirm = {
                    title, content, typeId, statusId ->
                scope.launch {
                    try {
                        SupabaseManager.addMaintenanceItem(title, content, typeId, statusId)
                        showAddDialog = false
                    } catch (e: Exception) {
                        Toast.makeText(context, "항목 추가 실패: ${e.localizedMessage}", Toast.LENGTH_LONG).show()
                    }
                }
            }
        )
    }

    showDeleteDialog?.let { item ->
        ConfirmDeleteDialog(
            item = item,
            onDismiss = { showDeleteDialog = null },
            onConfirm = {
                scope.launch {
                    try {
                        SupabaseManager.deleteMaintenanceItem(item.id)
                    } catch (e: Exception) {
                        Toast.makeText(context, "삭제 실패: ${e.localizedMessage}", Toast.LENGTH_LONG).show()
                    }
                }
                showDeleteDialog = null
            }
        )
    }

    showEditDialog?.let { item ->
        EditMaintenanceItemDialog(
            item = item,
            adsTypes = adsTypes,
            statuses = statuses,
            onDismiss = { showEditDialog = null },
            onConfirm = { id, title, content, typeId, statusId ->
                scope.launch {
                    try {
                        SupabaseManager.updateMaintenanceItem(id, title, content, typeId, statusId)
                        showEditDialog = null
                    } catch (e: Exception) {
                        Toast.makeText(context, "수정 실패: ${e.localizedMessage}", Toast.LENGTH_LONG).show()
                    }
                }
            }
        )
    }
}

@Composable
fun MaintenanceItem(
    item: MaintenanceEntity,
    adsTypes: List<AdsMainTypeEntity>,
    statuses: List<StatusEntity>,
    onDelete: () -> Unit,
    onEdit: () -> Unit
) {
    val adTypeName = adsTypes.find { it.id == item.type }?.name ?: "알 수 없음"
    val statusName = statuses.find { it.id == item.statusType }?.title ?: "알 수 없음"

    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(text = item.title, style = MaterialTheme.typography.headlineSmall)
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(text = item.content)
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(text = "광고 타입: $adTypeName", style = MaterialTheme.typography.bodySmall)
                    Text(text = "상태: $statusName", style = MaterialTheme.typography.bodySmall)
                }
                IconButton(onClick = onEdit) {
                    Icon(Icons.Default.Edit, contentDescription = "수정")
                }
                IconButton(onClick = onDelete) {
                    Icon(Icons.Default.Delete, contentDescription = "삭제")
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditMaintenanceItemDialog(
    item: MaintenanceEntity,
    adsTypes: List<AdsMainTypeEntity>,
    statuses: List<StatusEntity>,
    onDismiss: () -> Unit,
    onConfirm: (id: Int, title: String, content: String, typeId: Int, statusTypeId: Int) -> Unit
) {
    var title by remember { mutableStateOf(item.title) }
    var content by remember { mutableStateOf(item.content) }
    var isAdsTypeExpanded by remember { mutableStateOf(false) }
    var selectedAdsType by remember { mutableStateOf(adsTypes.find { it.id == item.type }) }
    var isStatusExpanded by remember { mutableStateOf(false) } // Re-add
    var selectedStatus by remember { mutableStateOf(statuses.find { it.id == item.statusType }) }

    Dialog(onDismissRequest = onDismiss) {
        Card {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Text("보수 항목 수정", style = MaterialTheme.typography.headlineSmall)
                OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("제목") })
                OutlinedTextField(value = content, onValueChange = { content = it }, label = { Text("내용") })

                ExposedDropdownMenuBox(expanded = isAdsTypeExpanded, onExpandedChange = { isAdsTypeExpanded = it }) {
                    OutlinedTextField(
                        value = selectedAdsType?.name ?: "",
                        onValueChange = { },
                        readOnly = true,
                        label = { Text("공정") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = isAdsTypeExpanded) },
                        modifier = Modifier.menuAnchor(MenuAnchorType.PrimaryNotEditable)
                    )
                    ExposedDropdownMenu(expanded = isAdsTypeExpanded, onDismissRequest = { isAdsTypeExpanded = false }) {
                        adsTypes.forEach { type ->
                            DropdownMenuItem(
                                text = { Text(type.name) },
                                onClick = {
                                    selectedAdsType = type
                                    isAdsTypeExpanded = false
                                }
                            )
                        }
                    }
                }

                ExposedDropdownMenuBox(expanded = isStatusExpanded, onExpandedChange = { isStatusExpanded = it }) { // Re-add
                    OutlinedTextField(
                        value = selectedStatus?.title ?: "",
                        onValueChange = { },
                        readOnly = true,
                        label = { Text("상태") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = isStatusExpanded) },
                        modifier = Modifier.menuAnchor(MenuAnchorType.PrimaryNotEditable)
                    )
                    ExposedDropdownMenu(expanded = isStatusExpanded, onDismissRequest = { isStatusExpanded = false }) {
                        statuses.forEach { status ->
                            DropdownMenuItem(
                                text = { Text(status.title) },
                                onClick = {
                                    selectedStatus = status
                                    isStatusExpanded = false
                                }
                            )
                        }
                    }
                }

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                    TextButton(onClick = onDismiss) {
                        Text("취소")
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Button(
                        onClick = {
                            val typeId = selectedAdsType?.id
                            val statusId = selectedStatus?.id
                            if (title.isNotBlank() && content.isNotBlank() && typeId != null && statusId != null) {
                                onConfirm(item.id, title, content, typeId, statusId)
                            }
                        },
                        enabled = title.isNotBlank() && content.isNotBlank() && selectedAdsType != null && selectedStatus != null
                    ) {
                        Text("수정")
                    }
                }
            }
        }
    }
}


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddMaintenanceItemDialog(
    adsTypes: List<AdsMainTypeEntity>,
    statuses: List<StatusEntity>,
    onDismiss: () -> Unit,
    onConfirm: (title: String, content: String, typeId: Int, statusTypeId: Int) -> Unit
) {
    var title by remember { mutableStateOf("") }
    var content by remember { mutableStateOf("") }
    var isAdsTypeExpanded by remember { mutableStateOf(false) }
    var selectedAdsType by remember { mutableStateOf<AdsMainTypeEntity?>(null) }
    var isStatusExpanded by remember { mutableStateOf(false) }
    var selectedStatus by remember { mutableStateOf<StatusEntity?>(null) }

    Dialog(onDismissRequest = onDismiss) {
        Card {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Text("새 보수 항목 추가", style = MaterialTheme.typography.headlineSmall)
                OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("제목") })
                OutlinedTextField(value = content, onValueChange = { content = it }, label = { Text("내용") })

                ExposedDropdownMenuBox(expanded = isAdsTypeExpanded, onExpandedChange = { isAdsTypeExpanded = it }) {
                    OutlinedTextField(
                        value = selectedAdsType?.name ?: "",
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("공정") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = isAdsTypeExpanded) },
                        modifier = Modifier.menuAnchor(MenuAnchorType.PrimaryNotEditable)
                    )
                    ExposedDropdownMenu(expanded = isAdsTypeExpanded, onDismissRequest = { isAdsTypeExpanded = false }) {
                        adsTypes.forEach { type ->
                            DropdownMenuItem(
                                text = { Text(type.name) },
                                onClick = {
                                    selectedAdsType = type
                                    isAdsTypeExpanded = false
                                }
                            )
                        }
                    }
                }

                ExposedDropdownMenuBox(expanded = isStatusExpanded, onExpandedChange = { isStatusExpanded = it }) { // Re-add
                    OutlinedTextField(
                        value = selectedStatus?.title ?: "",
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("상태") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = isStatusExpanded) },
                        modifier = Modifier.menuAnchor(MenuAnchorType.PrimaryNotEditable)
                    )
                    ExposedDropdownMenu(expanded = isStatusExpanded, onDismissRequest = { isStatusExpanded = false }) {
                        statuses.forEach { status ->
                            DropdownMenuItem(
                                text = { Text(status.title) },
                                onClick = {
                                    selectedStatus = status
                                    isStatusExpanded = false
                                }
                            )
                        }
                    }
                }

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                    TextButton(onClick = onDismiss) {
                        Text("취소")
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Button(
                        onClick = {
                            val typeId = selectedAdsType?.id
                            val statusId = selectedStatus?.id
                            if (title.isNotBlank() && content.isNotBlank() && typeId != null && statusId != null) {
                                onConfirm(title, content, typeId, statusId)
                            }
                        },
                        enabled = title.isNotBlank() && content.isNotBlank() && selectedAdsType != null && selectedStatus != null
                    ) {
                        Text("추가")
                    }
                }
            }
        }
    }
}

@Composable
fun ConfirmDeleteDialog(
    item: MaintenanceEntity,
    onDismiss: () -> Unit,
    onConfirm: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("삭제 확인") },
        text = { Text("'${item.title}' 항목을 정말 삭제하시겠습니까?") },
        confirmButton = {
            Button(onClick = onConfirm) {
                Text("삭제")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("취소")
            }
        }
    )
}