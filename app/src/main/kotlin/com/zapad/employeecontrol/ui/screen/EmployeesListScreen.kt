package com.zapad.employeecontrol.ui.screen

import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.Button
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.zapad.employeecontrol.R
import com.zapad.employeecontrol.ui.component.EmployeeCard
import com.zapad.employeecontrol.viewmodel.AppViewModel

@Composable
fun EmployeesListScreen(
    viewModel: AppViewModel,
    groupId: Int,
    paddingValues: PaddingValues
) {
    val employeesFlow = viewModel.getEmployeesByGroup(groupId)
    val employees by employeesFlow.collectAsState()
    var showAddEmployeeDialog by remember { mutableStateOf(false) }
    val editingEmployee by viewModel.editingEmployee.collectAsState()
    val context = LocalContext.current
    val allGroups by viewModel.allGroups.collectAsState()
    val currentGroup = allGroups.find { it.id == groupId }

    Scaffold(
        modifier = Modifier.padding(paddingValues),
        floatingActionButton = {
            androidx.compose.foundation.layout.Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                horizontalArrangement = Arrangement.End,
                verticalAlignment = Alignment.CenterVertically
            ) {
                FloatingActionButton(
                    onClick = { 
                        if (currentGroup != null) {
                            exportAndShareGroup(context, viewModel, currentGroup, employees)
                        }
                    },
                    modifier = Modifier.padding(end = 16.dp)
                ) {
                    Icon(Icons.Default.Share, contentDescription = stringResource(R.string.export_data))
                }
                FloatingActionButton(onClick = { showAddEmployeeDialog = true }) {
                    Icon(Icons.Default.Add, contentDescription = stringResource(R.string.add_employee))
                }
            }
        }
    ) { innerPadding ->
        if (employees.isEmpty()) {
            androidx.compose.foundation.layout.Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = stringResource(R.string.no_employees),
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(16.dp)
                )
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(employees) { employee ->
                    EmployeeCard(
                        employee = employee,
                        onDelete = { viewModel.deleteEmployee(employee) },
                        onEdit = { viewModel.setEditingEmployee(employee) }
                    )
                }
            }
        }
    }

    if (showAddEmployeeDialog) {
        AddEmployeeDialog(
            onDismiss = { showAddEmployeeDialog = false },
            onAdd = { name, position, isWorking, reason ->
                viewModel.addEmployee(groupId, name, position, isWorking, reason)
                showAddEmployeeDialog = false
            }
        )
    }

    if (editingEmployee != null) {
        EditEmployeeDialog(
            employee = editingEmployee!!,
            onDismiss = { viewModel.setEditingEmployee(null) },
            onSave = { employee ->
                viewModel.updateEmployee(employee)
            }
        )
    }
}

private fun exportAndShareGroup(context: Context, viewModel: AppViewModel, group: com.zapad.employeecontrol.model.Group, employees: List<com.zapad.employeecontrol.model.Employee>) {
    val tableData = viewModel.exportGroupToTable(group, employees)
    
    // Показать диалог с выбором способа отправки
    val intent = Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(Intent.EXTRA_TEXT, tableData)
        putExtra(Intent.EXTRA_SUBJECT, "Информация о группе: ${group.name}")
    }
    
    val chooserIntent = Intent.createChooser(intent, "Поделиться информацией")
    context.startActivity(chooserIntent)
}
