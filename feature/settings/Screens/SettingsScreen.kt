package com.finpulse.feature.settings

import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.finpulse.core.datastore.UserSettings
import com.finpulse.core.model.Account
import com.finpulse.core.model.Currency
import com.finpulse.core.model.MoneyFormatter
import com.finpulse.core.model.ThemeMode
import com.finpulse.core.ui.component.FinPulseCard
import com.finpulse.core.ui.component.FinPulsePalette
import com.finpulse.core.ui.component.hexToColor

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    onBack: () -> Unit,
    onOpenAuth: () -> Unit,
    viewModel: SettingsViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val message = state.message
    val snackbarHostState = remember { SnackbarHostState() }
    val context = LocalContext.current

    var showAccountDialog by remember { mutableStateOf(false) }
    var accountToEdit by remember { mutableStateOf<Account?>(null) }
    var showPinDialog by remember { mutableStateOf(false) }

    LaunchedEffect(message) {
        val text = message
        if (text != null) {
            snackbarHostState.showSnackbar(text)
            viewModel.consumeMessage()
        }
    }

    val pendingCsv = state.pendingCsv
    val csvLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("text/csv"),
    ) { uri ->
        val content = pendingCsv
        if (uri != null && content != null) {
            val saved = runCatching {
                context.contentResolver.openOutputStream(uri)?.use { stream ->
                    stream.write(content.toByteArray(Charsets.UTF_8))
                } ?: error("Не удалось открыть файл")
            }.isSuccess
            Toast.makeText(
                context,
                if (saved) "Выписка сохранена" else "Не удалось сохранить файл",
                Toast.LENGTH_SHORT,
            ).show()
        }
        viewModel.consumePendingCsv()
    }
    LaunchedEffect(pendingCsv) {
        if (pendingCsv != null) csvLauncher.launch("finpulse_export.csv")
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Настройки") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Назад")
                    }
                },
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) },
    ) { padding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(padding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            item { CloudCard(state = state, onOpenAuth = onOpenAuth, viewModel = viewModel) }
            item {
                AccountsSection(
                    accounts = state.accounts,
                    onAdd = {
                        accountToEdit = null
                        showAccountDialog = true
                    },
                    onEdit = { account ->
                        accountToEdit = account
                        showAccountDialog = true
                    },
                    onDelete = viewModel::deleteAccount,
                )
            }
            item { AppearanceSection(settings = state.settings, viewModel = viewModel) }
            item {
                SecuritySection(
                    settings = state.settings,
                    viewModel = viewModel,
                    onSetPin = { showPinDialog = true },
                )
            }
            item { DataSection(onExport = viewModel::prepareExport) }
            item { AboutSection() }
        }
    }

    if (showAccountDialog) {
        AccountDialog(
            existing = accountToEdit,
            onDismiss = { showAccountDialog = false },
            onSave = { name, currency, colorHex, initialBalance ->
                viewModel.saveAccount(accountToEdit?.id, name, currency, colorHex, initialBalance)
                showAccountDialog = false
            },
        )
    }

    if (showPinDialog) {
        PinDialog(
            onDismiss = { showPinDialog = false },
            onSave = { pin ->
                viewModel.setPin(pin)
                showPinDialog = false
            },
        )
    }
}

@Composable
private fun CloudCard(state: SettingsUiState, onOpenAuth: () -> Unit, viewModel: SettingsViewModel) {
    FinPulseCard(Modifier.fillMaxWidth()) {
        Column(Modifier.fillMaxWidth().padding(16.dp)) {
            Text("Облачная синхронизация", style = MaterialTheme.typography.titleMedium)
            Spacer(Modifier.height(6.dp))
            if (state.isLoggedIn) {
                Text(
                    text = state.userEmail ?: "Аккаунт подключён",
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.SemiBold,
                )
                Text(
                    text = "Изменения синхронизируются автоматически при появлении сети и по кнопке ниже",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Spacer(Modifier.height(10.dp))
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Button(onClick = viewModel::syncNow, enabled = !state.isSyncing) {
                        if (state.isSyncing) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(16.dp),
                                strokeWidth = 2.dp,
                                color = MaterialTheme.colorScheme.onPrimary,
                            )
                            Spacer(Modifier.width(8.dp))
                            Text("Синхронизация…")
                        } else {
                            Text("Синхронизировать")
                        }
                    }
                    TextButton(onClick = viewModel::logout) { Text("Выйти") }
                }
            } else {
                Text(
                    text = "Войдите в аккаунт, чтобы включить резервное копирование и синхронизацию между устройствами",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Spacer(Modifier.height(10.dp))
                Button(onClick = onOpenAuth) { Text("Войти или зарегистрироваться") }
            }
        }
    }
}

@Composable
private fun AccountsSection(
    accounts: List<Account>,
    onAdd: () -> Unit,
    onEdit: (Account) -> Unit,
    onDelete: (Long) -> Unit,
) {
    FinPulseCard(Modifier.fillMaxWidth()) {
        Column(Modifier.fillMaxWidth().padding(16.dp)) {
            Text("Счета", style = MaterialTheme.typography.titleMedium)
            Spacer(Modifier.height(4.dp))
            accounts.forEach { account ->
                Row(
                    modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Box(Modifier.size(12.dp).background(hexToColor(account.colorHex), CircleShape))
                    Column(Modifier.weight(1f)) {
                        Text(
                            text = account.name,
                            style = MaterialTheme.typography.bodyLarge,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Text(
                            text = MoneyFormatter.format(account.balance, account.currency),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    IconButton(onClick = { onEdit(account) }) {
                        Icon(
                            imageVector = Icons.Rounded.Edit,
                            contentDescription = "Изменить счёт",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    if (accounts.size > 1) {
                        IconButton(onClick = { onDelete(account.id) }) {
                            Icon(
                                imageVector = Icons.Rounded.DeleteOutline,
                                contentDescription = "Удалить счёт",
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                }
            }
            TextButton(onClick = onAdd) {
                Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(6.dp))
                Text("Добавить счёт")
            }
        }
    }
}

@Composable
private fun AppearanceSection(settings: UserSettings, viewModel: SettingsViewModel) {
    FinPulseCard(Modifier.fillMaxWidth()) {
        Column(Modifier.fillMaxWidth().padding(16.dp)) {
            Text("Внешний вид", style = MaterialTheme.typography.titleMedium)
            Spacer(Modifier.height(8.dp))
            Text(
                text = "Тема",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                ThemeMode.entries.forEach { mode ->
                    FilterChip(
                        selected = settings.themeMode == mode,
                        onClick = { viewModel.setTheme(mode) },
                        label = { Text(themeLabel(mode)) },
                    )
                }
            }
            Spacer(Modifier.height(8.dp))
            Text(
                text = "Валюта по умолчанию",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Currency.entries.forEach { currency ->
                    FilterChip(
                        selected = settings.defaultCurrency == currency,
                        onClick = { viewModel.setDefaultCurrency(currency) },
                        label = { Text("${currency.isoCode} ${currency.symbol}") },
                    )
                }
            }
        }
    }
}

@Composable
private fun SecuritySection(
    settings: UserSettings,
    viewModel: SettingsViewModel,
    onSetPin: () -> Unit,
) {
    FinPulseCard(Modifier.fillMaxWidth()) {
        Column(Modifier.fillMaxWidth().padding(16.dp)) {
            Text("Безопасность", style = MaterialTheme.typography.titleMedium)
            Spacer(Modifier.height(4.dp))
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text("Блокировка приложения", style = MaterialTheme.typography.bodyLarge)
                    Text(
                        text = "Запрашивать PIN или биометрию при запуске",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                Switch(
                    checked = settings.appLockEnabled,
                    onCheckedChange = viewModel::setAppLock,
                )
            }
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text("Вход по биометрии", style = MaterialTheme.typography.bodyLarge)
                    Text(
                        text = "Использовать отпечаток или лицо вместо PIN",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                Switch(
                    checked = settings.biometricEnabled,
                    onCheckedChange = viewModel::setBiometric,
                    enabled = settings.appLockEnabled,
                )
            }
            TextButton(onClick = onSetPin) {
                Text(if (settings.pinHash == null) "Установить PIN-код" else "Изменить PIN-код")
            }
        }
    }
}

@Composable
private fun DataSection(onExport: () -> Unit) {
    FinPulseCard(Modifier.fillMaxWidth()) {
        Column(Modifier.fillMaxWidth().padding(16.dp)) {
            Text("Данные", style = MaterialTheme.typography.titleMedium)
            Spacer(Modifier.height(6.dp))
            Text(
                text = "Выписка по всем операциям в формате CSV (открывается в Excel и Google Таблицах)",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(Modifier.height(10.dp))
            OutlinedButton(onClick = onExport, shape = RoundedCornerShape(14.dp)) {
                Text("Экспортировать выписку в CSV")
            }
        }
    }
}

@Composable
private fun AboutSection() {
    FinPulseCard(Modifier.fillMaxWidth()) {
        Column(Modifier.fillMaxWidth().padding(16.dp)) {
            Text("О приложении", style = MaterialTheme.typography.titleMedium)
            Spacer(Modifier.height(4.dp))
            Text(
                text = "FinPulse 1.0.0 — персональный трекер финансов и бюджетов",
                style = MaterialTheme.typography.bodyMedium,
            )
            Text(
                text = "Данные хранятся на устройстве. Суммы считаются в копейках, без Float/Double.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun AccountDialog(
    existing: Account?,
    onDismiss: () -> Unit,
    onSave: (name: String, currency: Currency, colorHex: String, initialBalanceInput: String?) -> Unit,
) {
    var name by remember { mutableStateOf(existing?.name ?: "") }
    var currency by remember { mutableStateOf(existing?.currency ?: Currency.RUB) }
    var colorHex by remember { mutableStateOf(existing?.colorHex ?: FinPulsePalette.first()) }
    var balanceInput by remember { mutableStateOf("") }
    var error by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (existing == null) "Новый счёт" else "Изменить счёт") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = name,
                    onValueChange = {
                        name = it.take(40)
                        error = null
                    },
                    label = { Text("Название") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
                if (existing == null) {
                    OutlinedTextField(
                        value = balanceInput,
                        onValueChange = {
                            balanceInput = it.take(16)
                            error = null
                        },
                        label = { Text("Начальный баланс") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
                Text(
                    text = "Валюта",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Currency.entries.forEach { item ->
                        FilterChip(
                            selected = currency == item,
                            onClick = { currency = item },
                            label = { Text("${item.isoCode} ${item.symbol}") },
                        )
                    }
                }
                Text(
                    text = "Цвет",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    FinPulsePalette.forEach { hex ->
                        val selected = colorHex == hex
                        Box(
                            modifier = Modifier
                                .size(30.dp)
                                .background(hexToColor(hex), CircleShape)
                                .then(
                                    if (selected) {
                                        Modifier.border(2.5.dp, MaterialTheme.colorScheme.onSurface, CircleShape)
                                    } else {
                                        Modifier
                                    },
                                )
                                .clickable { colorHex = hex },
                        )
                    }
                }
                error?.let {
                    Text(
                        text = it,
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodySmall,
                    )
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    if (name.isBlank()) {
                        error = "Введите название счёта"
                        return@TextButton
                    }
                    if (existing == null && balanceInput.isNotBlank() && MoneyFormatter.parseToMinor(balanceInput) == null) {
                        error = "Некорректный начальный баланс"
                        return@TextButton
                    }
                    onSave(name, currency, colorHex, balanceInput.takeIf { it.isNotBlank() })
                },
            ) { Text("Сохранить") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Отмена") }
        },
    )
}

@Composable
private fun PinDialog(
    onDismiss: () -> Unit,
    onSave: (String) -> Unit,
) {
    var pin by remember { mutableStateOf("") }
    var confirm by remember { mutableStateOf("") }
    var error by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("PIN-код для входа") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "4 цифры. PIN хранится только в виде хеша на устройстве.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                OutlinedTextField(
                    value = pin,
                    onValueChange = {
                        pin = it.filter(Char::isDigit).take(4)
                        error = null
                    },
                    label = { Text("PIN-код") },
                    singleLine = true,
                    visualTransformation = PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                    modifier = Modifier.fillMaxWidth(),
                )
                OutlinedTextField(
                    value = confirm,
                    onValueChange = {
                        confirm = it.filter(Char::isDigit).take(4)
                        error = null
                    },
                    label = { Text("Повторите PIN-код") },
                    singleLine = true,
                    visualTransformation = PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                    modifier = Modifier.fillMaxWidth(),
                )
                error?.let {
                    Text(
                        text = it,
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodySmall,
                    )
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    when {
                        pin.length != 4 -> error = "PIN должен состоять из 4 цифр"
                        pin != confirm -> error = "PIN-коды не совпадают"
                        else -> {
                            error = null
                            onSave(pin)
                        }
                    }
                },
            ) { Text("Сохранить") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Отмена") }
        },
    )
}

private fun themeLabel(mode: ThemeMode): String = when (mode) {
    ThemeMode.SYSTEM -> "Системная"
    ThemeMode.LIGHT -> "Светлая"
    ThemeMode.DARK -> "Тёмная"
}
