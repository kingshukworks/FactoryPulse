package app.rork.s243685zipvgq3o24cize.ui.screens

import androidx.compose.material.icons.outlined.LockReset
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.foundation.text.KeyboardOptions
import android.widget.Toast
import androidx.activity.compose.BackHandler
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
import androidx.compose.material3.Button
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.rork.s243685zipvgq3o24cize.BuildConfig
import app.rork.s243685zipvgq3o24cize.R
import app.rork.s243685zipvgq3o24cize.data.Profile
import app.rork.s243685zipvgq3o24cize.data.Product
import app.rork.s243685zipvgq3o24cize.data.ProductCategory
import app.rork.s243685zipvgq3o24cize.ui.AppViewModel
import app.rork.s243685zipvgq3o24cize.ui.UiState

@Composable
internal fun SettingsTab(state: UiState, viewModel: AppViewModel, onLanguageChanged: () -> Unit) {
    val context = LocalContext.current
    var confirmDemo by remember { mutableStateOf(false) }
    var showAddSupervisor by remember { mutableStateOf(false) }
    var showProducts by remember { mutableStateOf(false) }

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

        Card(shape = MaterialTheme.shapes.large) {
            Column(Modifier.fillMaxWidth().padding(18.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    stringResource(R.string.data_status_title),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                )
                val syncedText = state.lastSyncAt?.let { raw ->
                    runCatching { java.time.LocalDateTime.parse(raw) }.getOrNull()?.let { t ->
                        t.format(java.time.format.DateTimeFormatter.ofPattern("d MMM, h:mm a"))
                    } ?: raw
                }
                Text(
                    if (syncedText != null) stringResource(R.string.last_synced_at, syncedText)
                    else stringResource(R.string.not_synced_yet),
                    style = MaterialTheme.typography.bodyMedium,
                    color = if (syncedText != null) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.error,
                    fontWeight = if (syncedText != null) FontWeight.Normal else FontWeight.SemiBold,
                )
                if (state.pendingSyncCount > 0) {
                    Text(
                        stringResource(R.string.waiting_to_sync, state.pendingSyncCount),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.tertiary,
                        fontWeight = FontWeight.SemiBold,
                    )
                    state.lastSyncError?.let {
                        Text(
                            stringResource(R.string.sync_problem, it),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.error,
                        )
                    }
                    TextButton(onClick = { viewModel.refresh() }, modifier = Modifier.height(44.dp)) {
                        Text(stringResource(R.string.retry_now), fontWeight = FontWeight.SemiBold)
                    }
                }
            }
        }

        if (state.isManager) {
            Card(shape = MaterialTheme.shapes.large) {
                Column(Modifier.fillMaxWidth().padding(18.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        stringResource(R.string.products_title),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                    )
                    Text(
                        stringResource(R.string.products_hint),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Button(onClick = { showProducts = true }) {
                        Text(stringResource(R.string.manage_products), fontWeight = FontWeight.SemiBold)
                    }
                }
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
                    if (state.isOwner) {
                        Spacer(Modifier.height(8.dp))
                        OutlinedButton(
                            onClick = { showAddSupervisor = true },
                            modifier = Modifier.fillMaxWidth().height(52.dp),
                        ) {
                            Text(stringResource(R.string.add_supervisor), fontWeight = FontWeight.SemiBold)
                        }
                    }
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

    if (showProducts) {
        BackHandler { showProducts = false }
        ProductManagerCard(state, viewModel) { showProducts = false }
    }

    if (showAddSupervisor) {
        AddSupervisorDialog(state, viewModel) { showAddSupervisor = false }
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
    var showReset by remember { mutableStateOf(false) }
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
                    TextButton(onClick = { showReset = true }, modifier = Modifier.height(44.dp)) {
                        Icon(Icons.Outlined.LockReset, contentDescription = stringResource(R.string.reset_password), tint = MaterialTheme.colorScheme.primary)
                    }
                    TextButton(onClick = { confirmRemove = true }, modifier = Modifier.height(44.dp)) {
                        Icon(Icons.Filled.Delete, contentDescription = null, tint = MaterialTheme.colorScheme.error)
                    }
                }
            }
        }
    }

    if (showReset) {
        ResetPasswordDialog(member, viewModel) { showReset = false }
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

/** Owner sets a member's password directly (phone accounts have no email to reset). */
@Composable
private fun ResetPasswordDialog(member: Profile, viewModel: AppViewModel, onClose: () -> Unit) {
    val context = LocalContext.current
    var password by remember { mutableStateOf(tempPassword()) }
    var done by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }
    var busy by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = { if (!busy) onClose() },
        title = { Text(stringResource(R.string.reset_password), fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                if (done) {
                    Text(
                        stringResource(R.string.reset_member_share, password),
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.SemiBold,
                    )
                } else {
                    Text(
                        member.fullName.ifEmpty { stringResource(R.string.team) },
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    OutlinedTextField(
                        value = password,
                        onValueChange = { password = it },
                        label = { Text(stringResource(R.string.new_password)) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                        shape = MaterialTheme.shapes.medium,
                    )
                }
                error?.let {
                    Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodyMedium)
                }
            }
        },
        confirmButton = {
            if (done) {
                TextButton(onClick = onClose) {
                    Text(stringResource(R.string.done), color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
                }
            } else {
                TextButton(
                    enabled = !busy,
                    onClick = {
                        if (password.length < 6) {
                            error = context.getString(R.string.password_hint)
                            return@TextButton
                        }
                        busy = true
                        viewModel.resetMemberPassword(member.id, password) { err ->
                            busy = false
                            if (err == null) done = true else error = err
                        }
                    },
                ) {
                    Text(stringResource(R.string.reset_password), color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
                }
            }
        },
        dismissButton = {
            if (!done) TextButton(onClick = { if (!busy) onClose() }) { Text(stringResource(R.string.cancel)) }
        },
    )
}

/** A shareable temporary password. */
private fun tempPassword(): String {
    val chars = "ABCDEFGHJKLMNPQRSTUVWXYZabcdefghjkmnpqrstuvwxyz23456789"
    return "Fp#" + (1..7).map { chars.random() }.joinToString("")
}

/** Owner creates a supervisor account outright: name, mobile number, temporary password, department. */
@Composable
private fun AddSupervisorDialog(state: UiState, viewModel: AppViewModel, onClose: () -> Unit) {
    val context = LocalContext.current
    var name by remember { mutableStateOf("") }
    var contact by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var departmentId by remember { mutableStateOf<String?>(null) }
    var error by remember { mutableStateOf<String?>(null) }
    var busy by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = { if (!busy) onClose() },
        title = { Text(stringResource(R.string.add_supervisor), fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    stringResource(R.string.supervisor_hint),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text(stringResource(R.string.supervisor_name)) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    shape = MaterialTheme.shapes.medium,
                )
                OutlinedTextField(
                    value = contact,
                    onValueChange = { contact = it },
                    label = { Text(stringResource(R.string.mobile_number)) },
                    supportingText = { Text(stringResource(R.string.mobile_number_hint)) },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                    modifier = Modifier.fillMaxWidth(),
                    shape = MaterialTheme.shapes.medium,
                )
                OutlinedTextField(
                    value = password,
                    onValueChange = { password = it },
                    label = { Text(stringResource(R.string.temp_password)) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    shape = MaterialTheme.shapes.medium,
                )
                Text(
                    stringResource(R.string.department),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    state.departments.forEach { dept ->
                        FilterChip(
                            selected = departmentId == dept.id,
                            onClick = { departmentId = if (departmentId == dept.id) null else dept.id },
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
            TextButton(
                enabled = !busy,
                onClick = {
                    if (name.isBlank() || contact.isBlank() || password.length < 6) {
                        error = context.getString(R.string.err_supervisor_fields)
                        return@TextButton
                    }
                    busy = true
                    viewModel.createSupervisor(name, contact, password, departmentId) { err ->
                        busy = false
                        if (err == null) {
                            onClose()
                            Toast.makeText(context, context.getString(R.string.supervisor_created), Toast.LENGTH_LONG).show()
                        } else {
                            error = err
                        }
                    }
                },
            ) {
                Text(stringResource(R.string.add_supervisor), color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = { if (!busy) onClose() }) { Text(stringResource(R.string.cancel)) }
        },
    )
}

/** Full-screen product catalog editor for owners and admins. */
@Composable
private fun ProductManagerCard(state: UiState, viewModel: AppViewModel, onClose: () -> Unit) {
    val context = LocalContext.current
    var newName by remember { mutableStateOf("") }
    var newCategory by remember { mutableStateOf("Plywood") }
    var editing by remember { mutableStateOf<Product?>(null) }
    var editName by remember { mutableStateOf("") }
    var editCategory by remember { mutableStateOf("Plywood") }
    var confirmDelete by remember { mutableStateOf<Product?>(null) }
    var error by remember { mutableStateOf<String?>(null) }
    var editingCategory by remember { mutableStateOf<ProductCategory?>(null) }
    var editCatName by remember { mutableStateOf("") }
    var confirmDeleteCategory by remember { mutableStateOf<ProductCategory?>(null) }
    var newCatName by remember { mutableStateOf("") }

    val categories = state.categories.map { it.name }.ifEmpty { listOf("Plywood", "Blockboard") }
    val catErrorText: (String) -> String = { err ->
        when (err) {
            "in_use" -> context.getString(R.string.err_category_in_use)
            "duplicate" -> context.getString(R.string.err_category_duplicate)
            "empty" -> context.getString(R.string.err_product_name)
            else -> err
        }
    }

    Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
        Column(Modifier.fillMaxSize()) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(start = 16.dp, end = 8.dp, top = 12.dp, bottom = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    stringResource(R.string.products_title),
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.weight(1f),
                )
                TextButton(onClick = onClose, modifier = Modifier.height(48.dp)) {
                    Text(stringResource(R.string.cancel), fontWeight = FontWeight.SemiBold)
                }
            }
            Column(
                Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Card(shape = MaterialTheme.shapes.large) {
                    Column(Modifier.fillMaxWidth().padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(stringResource(R.string.categories_title), style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                        state.categories.forEach { c ->
                            Row(
                                Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Column(Modifier.weight(1f)) {
                                    Text(c.name, style = MaterialTheme.typography.titleMedium)
                                    if (c.clientId in state.pendingCategoryIds) {
                                        Text(
                                            stringResource(R.string.pending_sync),
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.tertiary,
                                            fontWeight = FontWeight.SemiBold,
                                        )
                                    }
                                }
                                TextButton(onClick = {
                                    editingCategory = c
                                    editCatName = c.name
                                }, modifier = Modifier.height(44.dp)) {
                                    Icon(Icons.Filled.Edit, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                                }
                                TextButton(onClick = { confirmDeleteCategory = c }, modifier = Modifier.height(44.dp)) {
                                    Icon(Icons.Filled.Delete, contentDescription = null, tint = MaterialTheme.colorScheme.error)
                                }
                            }
                        }
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedTextField(
                                value = newCatName,
                                onValueChange = { newCatName = it },
                                label = { Text(stringResource(R.string.add_category)) },
                                singleLine = true,
                                modifier = Modifier.weight(1f),
                                shape = MaterialTheme.shapes.medium,
                            )
                            Button(
                                onClick = {
                                    if (newCatName.isBlank()) {
                                        error = context.getString(R.string.err_category_duplicate)
                                    } else {
                                        viewModel.addCategory(newCatName) { err ->
                                            if (err == null) newCatName = "" else error = catErrorText(err)
                                        }
                                    }
                                },
                                modifier = Modifier.height(52.dp),
                            ) {
                                Text(stringResource(R.string.add_category), fontWeight = FontWeight.SemiBold)
                            }
                        }
                    }
                }
                Card(shape = MaterialTheme.shapes.large) {
                    Column(Modifier.fillMaxWidth().padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(stringResource(R.string.add_product), style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                        OutlinedTextField(
                            value = newName,
                            onValueChange = { newName = it },
                            label = { Text(stringResource(R.string.product_name)) },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth(),
                            shape = MaterialTheme.shapes.medium,
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            categories.forEach { cat ->
                                FilterChip(
                                    selected = newCategory == cat,
                                    onClick = { newCategory = cat },
                                    label = { Text(cat) },
                                    modifier = Modifier.height(40.dp),
                                )
                            }
                        }
                        Button(
                            onClick = {
                                if (newName.isBlank()) {
                                    error = context.getString(R.string.err_product_name)
                                } else {
                                    viewModel.addProduct(newName, newCategory) { err ->
                                        if (err == null) newName = "" else error = err
                                    }
                                }
                            },
                            modifier = Modifier.fillMaxWidth().height(52.dp),
                        ) {
                            Text(stringResource(R.string.add_product), fontWeight = FontWeight.SemiBold)
                        }
                    }
                }
                state.productCatalog().forEach { (cat, items) ->
                    Text(
                        cat,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary,
                    )
                    items.forEach { p ->
                        Card(shape = MaterialTheme.shapes.medium) {
                            Row(
                                Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Column(Modifier.weight(1f)) {
                                    Text(p.name, style = MaterialTheme.typography.titleMedium)
                                    if (p.clientId in state.pendingProductIds) {
                                        Text(
                                            stringResource(R.string.pending_sync),
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.tertiary,
                                            fontWeight = FontWeight.SemiBold,
                                        )
                                    }
                                }
                                TextButton(onClick = {
                                    editing = p
                                    editName = p.name
                                    editCategory = p.category
                                }, modifier = Modifier.height(44.dp)) {
                                    Icon(Icons.Filled.Edit, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                                }
                                TextButton(onClick = { confirmDelete = p }, modifier = Modifier.height(44.dp)) {
                                    Icon(Icons.Filled.Delete, contentDescription = null, tint = MaterialTheme.colorScheme.error)
                                }
                            }
                        }
                    }
                }
                error?.let {
                    Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodyMedium)
                }
            }
        }
    }

    editing?.let { p ->
        AlertDialog(
            onDismissRequest = { editing = null },
            title = { Text(stringResource(R.string.edit_product), fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = editName,
                        onValueChange = { editName = it },
                        label = { Text(stringResource(R.string.product_name)) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                        shape = MaterialTheme.shapes.medium,
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        categories.forEach { cat ->
                            FilterChip(
                                selected = editCategory == cat,
                                onClick = { editCategory = cat },
                                label = { Text(cat) },
                            )
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    val n = editName.trim()
                    if (n.isEmpty()) {
                        error = context.getString(R.string.err_product_name)
                    } else {
                        viewModel.updateProduct(p.copy(name = n, category = editCategory)) { err ->
                            if (err == null) editing = null else error = err
                        }
                    }
                }) {
                    Text(stringResource(R.string.save_entry), fontWeight = FontWeight.SemiBold)
                }
            },
            dismissButton = {
                TextButton(onClick = { editing = null }) { Text(stringResource(R.string.cancel)) }
            },
        )
    }

    confirmDelete?.let { p ->
        AlertDialog(
            onDismissRequest = { confirmDelete = null },
            title = { Text(stringResource(R.string.delete_confirm_title), fontWeight = FontWeight.Bold) },
            text = { Text(stringResource(R.string.delete_confirm_body)) },
            confirmButton = {
                TextButton(onClick = {
                    confirmDelete = null
                    viewModel.deleteProduct(p.clientId)
                }) {
                    Text(stringResource(R.string.delete), color = MaterialTheme.colorScheme.error, fontWeight = FontWeight.SemiBold)
                }
            },
            dismissButton = {
                TextButton(onClick = { confirmDelete = null }) { Text(stringResource(R.string.cancel)) }
            },
        )
    }

    editingCategory?.let { c ->
        AlertDialog(
            onDismissRequest = { editingCategory = null },
            title = { Text(stringResource(R.string.edit_category), fontWeight = FontWeight.Bold) },
            text = {
                OutlinedTextField(
                    value = editCatName,
                    onValueChange = { editCatName = it },
                    label = { Text(stringResource(R.string.categories_title)) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    shape = MaterialTheme.shapes.medium,
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    viewModel.updateCategory(c.clientId, editCatName) { err ->
                        if (err == null) editingCategory = null else error = catErrorText(err)
                    }
                }) {
                    Text(stringResource(R.string.save_entry), fontWeight = FontWeight.SemiBold)
                }
            },
            dismissButton = {
                TextButton(onClick = { editingCategory = null }) { Text(stringResource(R.string.cancel)) }
            },
        )
    }

    confirmDeleteCategory?.let { c ->
        AlertDialog(
            onDismissRequest = { confirmDeleteCategory = null },
            title = { Text(stringResource(R.string.delete_confirm_title), fontWeight = FontWeight.Bold) },
            text = { Text(stringResource(R.string.delete_confirm_body)) },
            confirmButton = {
                TextButton(onClick = {
                    val target = c
                    confirmDeleteCategory = null
                    viewModel.deleteCategory(target.clientId) { err ->
                        if (err != null) error = catErrorText(err)
                    }
                }) {
                    Text(stringResource(R.string.delete), color = MaterialTheme.colorScheme.error, fontWeight = FontWeight.SemiBold)
                }
            },
            dismissButton = {
                TextButton(onClick = { confirmDeleteCategory = null }) { Text(stringResource(R.string.cancel)) }
            },
        )
    }
}
