package app.rork.s243685zipvgq3o24cize.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material.icons.outlined.Business
import androidx.compose.material.icons.outlined.Engineering
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.TextButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.text.input.KeyboardType
import app.rork.s243685zipvgq3o24cize.R
import app.rork.s243685zipvgq3o24cize.ui.AppViewModel
import app.rork.s243685zipvgq3o24cize.ui.components.BigButton
import app.rork.s243685zipvgq3o24cize.ui.theme.Burgundy
import app.rork.s243685zipvgq3o24cize.ui.theme.BurgundyDark

@Composable
fun LoginScreen(viewModel: AppViewModel) {
    val context = LocalContext.current
    var mode by rememberSaveable { mutableStateOf("signin") }
    var email by rememberSaveable { mutableStateOf("") }
    var password by rememberSaveable { mutableStateOf("") }
    var fullName by rememberSaveable { mutableStateOf("") }
    var isOwner by rememberSaveable { mutableStateOf(true) }
    var factoryName by rememberSaveable { mutableStateOf("") }
    var factoryCode by rememberSaveable { mutableStateOf("") }
    var showPassword by remember { mutableStateOf(false) }
    var busy by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }
    var forgotStep by rememberSaveable { mutableStateOf(1) }
    var resetCode by rememberSaveable { mutableStateOf("") }
    var newPassword by rememberSaveable { mutableStateOf("") }

    val isSignUp = mode == "signup"

    fun submit() {
        if (busy) return
        if (email.isBlank() || password.isBlank() || (isSignUp && fullName.isBlank())) {
            error = context.getString(R.string.err_required)
            return
        }
        busy = true
        error = null
        if (isSignUp) {
            viewModel.signUp(
                fullName = fullName,
                role = if (isOwner) "owner" else "supervisor",
                factoryName = factoryName.takeIf { isOwner },
                factoryCode = factoryCode.takeUnless { isOwner },
                email = email,
                password = password,
            ) { err ->
                busy = false
                error = err
            }
        } else {
            viewModel.signIn(email, password) { err ->
                busy = false
                error = err
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .verticalScroll(rememberScrollState())
            .imePadding(),
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(Brush.verticalGradient(listOf(BurgundyDark, Burgundy))),
        ) {
            Column(Modifier.padding(start = 28.dp, end = 28.dp, top = 72.dp, bottom = 40.dp)) {
                Text(
                    "FactoryPulse",
                    style = MaterialTheme.typography.headlineLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onPrimary,
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    stringResource(R.string.auth_subtitle),
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.85f),
                )
            }
        }

        if (mode != "forgot") Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
            shape = MaterialTheme.shapes.large,
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
        ) {
            Column {
                TabRow(
                    selectedTabIndex = if (isSignUp) 1 else 0,
                    containerColor = MaterialTheme.colorScheme.surface,
                ) {
                    Tab(
                        selected = !isSignUp,
                        onClick = { mode = "signin"; error = null },
                        text = { Text(stringResource(R.string.sign_in), fontWeight = FontWeight.SemiBold) },
                    )
                    Tab(
                        selected = isSignUp,
                        onClick = { mode = "signup"; error = null },
                        text = { Text(stringResource(R.string.create_account), fontWeight = FontWeight.SemiBold) },
                    )
                }
                Column(
                    Modifier
                        .fillMaxWidth()
                        .padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp),
                ) {
                    if (isSignUp) {
                        OutlinedTextField(
                            value = fullName,
                            onValueChange = { fullName = it },
                            label = { Text(stringResource(R.string.full_name)) },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth(),
                            shape = MaterialTheme.shapes.medium,
                        )
                        Text(
                            stringResource(R.string.role_question),
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Medium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            RoleButton(
                                label = stringResource(R.string.role_owner),
                                icon = Icons.Outlined.Business,
                                selected = isOwner,
                                modifier = Modifier.weight(1f),
                            ) { isOwner = true }
                            RoleButton(
                                label = stringResource(R.string.role_supervisor),
                                icon = Icons.Outlined.Engineering,
                                selected = !isOwner,
                                modifier = Modifier.weight(1f),
                            ) { isOwner = false }
                        }
                        if (isOwner) {
                            OutlinedTextField(
                                value = factoryName,
                                onValueChange = { factoryName = it },
                                label = { Text(stringResource(R.string.factory_name)) },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth(),
                                shape = MaterialTheme.shapes.medium,
                            )
                        } else {
                            OutlinedTextField(
                                value = factoryCode,
                                onValueChange = { factoryCode = it.uppercase() },
                                label = { Text(stringResource(R.string.factory_code)) },
                                supportingText = { Text(stringResource(R.string.factory_code_hint)) },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth(),
                                shape = MaterialTheme.shapes.medium,
                            )
                        }
                    }
                    OutlinedTextField(
                        value = email,
                        onValueChange = { email = it },
                        label = { Text(stringResource(R.string.mobile_or_email)) },
                        supportingText = { Text(stringResource(R.string.mobile_hint)) },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                        modifier = Modifier.fillMaxWidth(),
                        shape = MaterialTheme.shapes.medium,
                    )
                    OutlinedTextField(
                        value = password,
                        onValueChange = { password = it },
                        label = { Text(stringResource(R.string.password)) },
                        supportingText = { Text(stringResource(R.string.password_hint)) },
                        singleLine = true,
                        visualTransformation = if (showPassword) VisualTransformation.None else PasswordVisualTransformation(),
                        trailingIcon = {
                            IconButton(onClick = { showPassword = !showPassword }) {
                                Icon(
                                    if (showPassword) Icons.Filled.VisibilityOff else Icons.Filled.Visibility,
                                    contentDescription = null,
                                )
                            }
                        },
                        modifier = Modifier.fillMaxWidth(),
                        shape = MaterialTheme.shapes.medium,
                    )
                    error?.let {
                        Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodyMedium)
                    }
                    BigButton(
                        text = stringResource(if (isSignUp) R.string.create_account else R.string.sign_in),
                        onClick = { submit() },
                        enabled = !busy,
                        modifier = Modifier.fillMaxWidth(),
                    )
                    if (busy) {
                        LinearProgressIndicator(
                            modifier = Modifier.fillMaxWidth(),
                            color = MaterialTheme.colorScheme.primary,
                        )
                    }
                    if (!isSignUp) {
                        TextButton(onClick = { mode = "forgot"; error = null }, modifier = Modifier.height(44.dp)) {
                            Text(
                                stringResource(R.string.forgot_password),
                                color = MaterialTheme.colorScheme.primary,
                                fontWeight = FontWeight.SemiBold,
                            )
                        }
                    }
                }
            }
        }

        if (mode == "forgot") {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp),
                shape = MaterialTheme.shapes.large,
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
            ) {
                Column(
                    Modifier.fillMaxWidth().padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp),
                ) {
                    Text(
                        stringResource(R.string.reset_title),
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                    )
                    Text(
                        stringResource(R.string.reset_intro),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Text(
                        stringResource(R.string.forgot_phone_note),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.tertiary,
                        fontWeight = FontWeight.Medium,
                    )
                    OutlinedTextField(
                        value = email,
                        onValueChange = { email = it },
                        label = { Text(stringResource(R.string.email)) },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                        modifier = Modifier.fillMaxWidth(),
                        shape = MaterialTheme.shapes.medium,
                    )
                    if (forgotStep == 2) {
                        Text(
                            stringResource(R.string.code_sent),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.tertiary,
                            fontWeight = FontWeight.SemiBold,
                        )
                        OutlinedTextField(
                            value = resetCode,
                            onValueChange = { resetCode = it.filter { ch -> ch.isDigit() }.take(6) },
                            label = { Text(stringResource(R.string.reset_code)) },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            modifier = Modifier.fillMaxWidth(),
                            shape = MaterialTheme.shapes.medium,
                        )
                        OutlinedTextField(
                            value = newPassword,
                            onValueChange = { newPassword = it },
                            label = { Text(stringResource(R.string.new_password)) },
                            supportingText = { Text(stringResource(R.string.password_hint)) },
                            singleLine = true,
                            visualTransformation = if (showPassword) VisualTransformation.None else PasswordVisualTransformation(),
                            trailingIcon = {
                                IconButton(onClick = { showPassword = !showPassword }) {
                                    Icon(
                                        if (showPassword) Icons.Filled.VisibilityOff else Icons.Filled.Visibility,
                                        contentDescription = null,
                                    )
                                }
                            },
                            modifier = Modifier.fillMaxWidth(),
                            shape = MaterialTheme.shapes.medium,
                        )
                    }
                    error?.let {
                        Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodyMedium)
                    }
                    BigButton(
                        text = stringResource(if (forgotStep == 1) R.string.send_code else R.string.reset_password_btn),
                        onClick = {
                            if (email.isBlank() || (forgotStep == 2 && (resetCode.length != 6 || newPassword.length < 6))) {
                                error = context.getString(R.string.err_required)
                            } else {
                                busy = true
                                error = null
                                if (forgotStep == 1) {
                                    viewModel.sendResetCode(email) { err ->
                                        busy = false
                                        if (err == null) forgotStep = 2 else error = err
                                    }
                                } else {
                                    viewModel.verifyResetCode(email, resetCode, newPassword) { err ->
                                        busy = false
                                        // Success signs the user in; MainScreen switches over.
                                        if (err != null) error = err
                                    }
                                }
                            }
                        },
                        enabled = !busy,
                        modifier = Modifier.fillMaxWidth(),
                    )
                    if (busy) {
                        LinearProgressIndicator(
                            modifier = Modifier.fillMaxWidth(),
                            color = MaterialTheme.colorScheme.primary,
                        )
                    }
                    TextButton(onClick = { mode = "signin"; error = null; forgotStep = 1 }, modifier = Modifier.height(44.dp)) {
                        Text(stringResource(R.string.back_to_sign_in))
                    }
                }
            }
        }
        Spacer(Modifier.height(32.dp))
    }
}

@Composable
private fun RoleButton(
    label: String,
    icon: ImageVector,
    selected: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
) {
    OutlinedButton(
        onClick = onClick,
        modifier = modifier.height(56.dp),
        shape = MaterialTheme.shapes.medium,
        border = BorderStroke(
            width = 1.dp,
            color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline,
        ),
        colors = ButtonDefaults.outlinedButtonColors(
            containerColor = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surface,
            contentColor = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface,
        ),
    ) {
        Icon(icon, contentDescription = null, modifier = Modifier.size(22.dp))
        Spacer(Modifier.size(8.dp))
        Text(label, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, maxLines = 1)
    }
}
