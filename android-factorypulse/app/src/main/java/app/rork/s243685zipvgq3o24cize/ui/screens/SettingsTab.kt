package app.rork.s243685zipvgq3o24cize.ui.screens

import android.widget.Toast
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.outlined.Logout
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.rork.s243685zipvgq3o24cize.BuildConfig
import app.rork.s243685zipvgq3o24cize.R
import app.rork.s243685zipvgq3o24cize.data.Profile
import app.rork.s243685zipvgq3o24cize.ui.AppViewModel
import app.rork.s243685zipvgq3o24cize.ui.UiState

@Composable
internal fun SettingsTab(state: UiState, viewModel: AppViewModel, onLanguageChanged: () -> Unit) {
    val context = LocalContext.current
    var confirmDemo by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(start = 16.dp, end = 16.dp, top = 24.dp, bottom = 120.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Card(shape = MaterialTheme.shapes.large) {
            Column(Modifier.fillMaxWidth().padding(18.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    state.factory?.name ?: stringResource(R.string.factory),
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary,
                )
                Text(
                    stringResource(
                        when (state.profile?.role) {
                            "owner" -> R.string.role_owner
                            "admin" -> R.string.role_admin
                            else -> R.string.role_supervisor
                        }
                    ),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    stringResource(R.string.factory_code_label),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Text(
                    state.factory?.code ?: "—",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 4.sp,
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    state.session?.email ?: "",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }

        if (state.isManager) {
            Card(shape = MaterialTheme.shapes.large) {
                Column(Modifier.fillMaxWidth().padding(18.dp)) {
                    Text(
                        stringResource(R.string.team),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        stringResource(R.string.team_hint),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Spacer(Modifier.height(8.dp))
                    if (state.team.isEmpty()) {
                        Text(
                            stringResource(R.string.team_empty),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    state.team.forEach { member ->
                        HorizontalDivider()
                        TeamMemberRow(member, state, viewModel)
                    }
                }
            }
        }

        if (state.isManager) {
            Card(shape = MaterialTheme.shapes.large) {
                Column(Modifier.fillMaxWidth().padding(18.dp)) {
                    Text(
                        stringResource(R.string.employees),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        stringResource(R.string.employees_hint),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Spacer(Modifier.height(8.dp))
                    if (state.employees.isEmpty()) {
                        Text(
                            stringResource(R.string.no_employees),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    state.employees.forEach { emp ->
                        HorizontalDivider()
                        EmployeeRow(emp, state) { viewModel.deleteEmployee(emp.id) }
                    }
                    Spacer(Modifier.height(8.dp))
                    var showAdd by remember { mutableStateOf(false) }
                    OutlinedButton(
                        onClick = { showAdd = true },
                        modifier = Modifier.fillMaxWidth().height(52.dp),
                    ) {
                        Text(stringResource(R.string.add_employee), fontWeight = FontWeight.SemiBold)
                    }
                    if (showAdd) {
                        EmployeeDialog(state, viewModel) { showAdd = false }
                    }
                }
            }
        }

        Card(shape = MaterialTheme.shapes.large) {
            Column(Modifier.fillMaxWidth().padding(18.dp)) {
                Text(
                    stringResource(R.string.language),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                )
                Spacer(Modifier.height(8.dp))
                listOf(
                    "en" to "English",
                    "hi" to "हिन्दी",
                    "bn" to "বাংলা",
                ).forEach { (code, label) ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                viewModel.setLanguage(code)
                                onLanguageChanged()
                            }
                            .padding(vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        RadioButton(
                            selected = state.language == code,
                            onClick = {
                                viewModel.setLanguage(code)
                                onLanguageChanged()
                            },
                        )
                        Text(label, style = MaterialTheme.typography.bodyLarge)
                    }
                }
            }
        }

        if (state.hasDemoData) {
            Card(
                shape = MaterialTheme.shapes.large,
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.tertiaryContainer),
            ) {
                Column(Modifier.fillMaxWidth().padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        stringResource(R.string.demo_data),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onTertiaryContainer,
                    )
                    Text(
                        stringResource(R.string.demo_data_note),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onTertiaryContainer,
                    )
                    OutlinedButton(
                        onClick = { confirmDemo = true },
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.error),
                    ) {
                        Text(stringResource(R.string.clear_demo_data), fontWeight = FontWeight.SemiBold)
                    }
                }
            }
        }

        OutlinedButton(
            onClick = { viewModel.signOut() },
            modifier = Modifier.fillMaxWidth().height(56.dp),
        ) {
            Icon(Icons.Outlined.Logout, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
            Text(
                stringResource(R.string.sign_out),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.padding(start = 8.dp),
            )
        }

        Text(
            "${stringResource(R.string.version)} ${BuildConfig.VERSION_NAME}",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }

    if (confirmDemo) {
        AlertDialog(
            onDismissRequest = { confirmDemo = false },
            title = { Text(stringResource(R.string.clear_demo_data)) },
            text = { Text(stringResource(R.string.remove_department_confirm)) },
            confirmButton = {
                TextButton(onClick = {
                    viewModel.clearDemoData { }
                    confirmDemo = false
                }) {
                    Text(stringResource(R.string.ok))
                }
            },
            dismissButton = {
                TextButton(onClick = { confirmDemo = false }) {
                    Text(stringResource(R.string.cancel))
                }
            },
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun TeamMemberRow(member: Profile, state: UiState, viewModel: AppViewModel) {
    val context = LocalContext.current
    var showEdit by remember { mutableStateOf(false) }
    var confirmRemove by remember { mutableStateOf(false) }
    val deptNames = state.departments.associate { it.id to it.name }

    Column(Modifier.fillMaxWidth().padding(vertical = 10.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text(
                    member.fullName.ifEmpty { "—" },
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    stringResource(
                        when (member.role) {
                            "owner" -> R.string.role_owner
                            "admin" -> R.string.role_admin
                            else -> R.string.role_supervisor
                        }
                    ) + "  ·  " + (member.departmentId?.let { deptNames[it] }
                        ?: stringResource(R.string.all_departments)),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            if (state.canManage(member)) {
                TextButton(onClick = { showEdit = true }, modifier = Modifier.height(44.dp)) {
                    Icon(Icons.Filled.Edit, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                }
                if (member.role != "owner") {
                    TextButton(onClick = { confirmRemove = true }, modifier = Modifier.height(44.dp)) {
                        Icon(Icons.Filled.Delete, contentDescription = null, tint = MaterialTheme.colorScheme.error)
                    }
                }
            }
        }
    }

    if (showEdit) {
        var role by remember { mutableStateOf(member.role) }
        var deptId by remember { mutableStateOf(member.departmentId) }
        AlertDialog(
            onDismissRequest = { showEdit = false },
            title = { Text(member.fullName.ifEmpty { stringResource(R.string.team) }, fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        stringResource(R.string.role_question),
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold,
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FilterChip(
                            selected = role == "supervisor",
                            onClick = { role = "supervisor" },
                            label = { Text(stringResource(R.string.role_supervisor)) },
                        )
                        if (state.isOwner) {
                            FilterChip(
                                selected = role == "admin",
                                onClick = { role = "admin" },
                                label = { Text(stringResource(R.string.role_admin)) },
                            )
                        }
                    }
                    Text(
                        stringResource(R.string.assign_department),
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold,
                    )
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FilterChip(
                            selected = deptId == null,
                            onClick = { deptId = null },
                            label = { Text(stringResource(R.string.all_departments)) },
                        )
                        state.departments.forEach { dept ->
                            FilterChip(
                                selected = deptId == dept.id,
                                onClick = { deptId = dept.id },
                                label = { Text(dept.name, maxLines = 1) },
                            )
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    showEdit = false
                    viewModel.updateTeamMember(member.id, role, deptId) { err ->
                        Toast.makeText(
                            context,
                            context.getString(if (err == null) R.string.member_updated else R.string.err_generic),
                            Toast.LENGTH_LONG,
                        ).show()
                    }
                }) {
                    Text(stringResource(R.string.ok), color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showEdit = false }) {
                    Text(stringResource(R.string.cancel))
                }
            },
        )
    }

    if (confirmRemove) {
        AlertDialog(
            onDismissRequest = { confirmRemove = false },
            title = { Text(stringResource(R.string.remove), fontWeight = FontWeight.Bold) },
            text = { Text(stringResource(R.string.remove_member_confirm)) },
            confirmButton = {
                TextButton(onClick = {
                    confirmRemove = false
                    viewModel.removeTeamMember(member.id) { err ->
                        Toast.makeText(
                            context,
                            context.getString(if (err == null) R.string.member_removed else R.string.err_generic),
                            Toast.LENGTH_LONG,
                        ).show()
                    }
                }) {
                    Text(stringResource(R.string.remove), color = MaterialTheme.colorScheme.error, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { confirmRemove = false }) {
                    Text(stringResource(R.string.cancel))
                }
            },
        )
    }
}

@Composable
private fun EmployeeRow(emp: app.rork.s243685zipvgq3o24cize.data.Employee, state: UiState, onDelete: () -> Unit) {
    var confirm by remember { mutableStateOf(false) }
    val context = LocalContext.current
    val deptNames = state.departments.associate { it.id to it.name }
    Column(Modifier.fillMaxWidth().padding(vertical = 10.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text(
                    emp.fullName,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    listOfNotNull(
                        emp.departmentId?.let { deptNames[it] } ?: stringResource(R.string.no_department),
                        emp.phone,
                    ).joinToString("  ·  "),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            TextButton(onClick = { confirm = true }, modifier = Modifier.height(44.dp)) {
                Icon(Icons.Filled.Delete, contentDescription = null, tint = MaterialTheme.colorScheme.error)
            }
        }
    }
    if (confirm) {
        AlertDialog(
            onDismissRequest = { confirm = false },
            title = { Text(stringResource(R.string.remove), fontWeight = FontWeight.Bold) },
            text = { Text(emp.fullName) },
            confirmButton = {
                TextButton(onClick = {
                    confirm = false
                    onDelete()
                    Toast.makeText(context, context.getString(R.string.employee_removed), Toast.LENGTH_LONG).show()
                }) {
                    Text(stringResource(R.string.remove), color = MaterialTheme.colorScheme.error, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { confirm = false }) {
                    Text(stringResource(R.string.cancel))
                }
            },
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun EmployeeDialog(state: UiState, viewModel: AppViewModel, onClose: () -> Unit) {
    val context = LocalContext.current
    var name by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var deptId by remember { mutableStateOf<String?>(null) }
    var error by remember { mutableStateOf<String?>(null) }
    AlertDialog(
        onDismissRequest = onClose,
        title = { Text(stringResource(R.string.add_employee), fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text(stringResource(R.string.employee_name)) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    shape = MaterialTheme.shapes.medium,
                )
                OutlinedTextField(
                    value = phone,
                    onValueChange = { phone = it },
                    label = { Text(stringResource(R.string.phone_optional)) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    shape = MaterialTheme.shapes.medium,
                )
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(
                        selected = deptId == null,
                        onClick = { deptId = null },
                        label = { Text(stringResource(R.string.no_department)) },
                    )
                    state.departments.forEach { dept ->
                        FilterChip(
                            selected = deptId == dept.id,
                            onClick = { deptId = dept.id },
                            label = { Text(dept.name, maxLines = 1) },
                        )
                    }
                }
                error?.let {
                    Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodyMedium)
                }
            }
        },
        confirmButton = {
            TextButton(onClick = {
                if (name.isBlank()) {
                    error = context.getString(R.string.err_required)
                } else {
                    viewModel.addEmployee(name, deptId, phone) { err ->
                        if (err == null) {
                            Toast.makeText(context, context.getString(R.string.employee_added), Toast.LENGTH_LONG).show()
                        } else {
                            Toast.makeText(context, err, Toast.LENGTH_LONG).show()
                        }
                    }
                    onClose()
                }
            }) {
                Text(stringResource(R.string.ok), color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onClose) {
                Text(stringResource(R.string.cancel))
            }
        },
    )
}
