package com.finpulse.feature.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.finpulse.core.data.repository.AccountRepository
import com.finpulse.core.data.repository.AuthRepository
import com.finpulse.core.data.repository.SyncOutcome
import com.finpulse.core.data.repository.SyncRepository
import com.finpulse.core.datastore.PinHasher
import com.finpulse.core.datastore.SettingsStore
import com.finpulse.core.datastore.UserSettings
import com.finpulse.core.model.Account
import com.finpulse.core.model.Currency
import com.finpulse.core.model.MoneyFormatter
import com.finpulse.core.model.ThemeMode
import com.finpulse.feature.settings.domain.ExportCsvUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class SettingsUiState(
    val settings: UserSettings = UserSettings(),
    val accounts: List<Account> = emptyList(),
    val isLoggedIn: Boolean = false,
    val userEmail: String? = null,
    val message: String? = null,
    val pendingCsv: String? = null,
    val isSyncing: Boolean = false,
)

@HiltViewModel
class SettingsViewModel @Inject constructor(
    private val settingsStore: SettingsStore,
    private val accountRepository: AccountRepository,
    private val authRepository: AuthRepository,
    private val syncRepository: SyncRepository,
    private val exportCsv: ExportCsvUseCase,
) : ViewModel() {

    private val localState = MutableStateFlow(SettingsUiState())

    val uiState: StateFlow<SettingsUiState> = combine(
        localState,
        settingsStore.settings,
        accountRepository.observeAccounts(),
    ) { local, settings, accounts ->
        local.copy(
            settings = settings,
            accounts = accounts,
            isLoggedIn = settings.isLoggedIn,
            userEmail = settings.userEmail,
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), SettingsUiState())

    private fun postMessage(message: String) {
        localState.update { it.copy(message = message) }
    }

    fun consumeMessage() {
        localState.update { it.copy(message = null) }
    }

    fun setTheme(mode: ThemeMode) {
        viewModelScope.launch { settingsStore.setThemeMode(mode) }
    }

    fun setDefaultCurrency(currency: Currency) {
        viewModelScope.launch { settingsStore.setDefaultCurrency(currency) }
    }

    fun saveAccount(
        existingId: Long?,
        name: String,
        currency: Currency,
        colorHex: String,
        initialBalanceInput: String?,
    ) {
        viewModelScope.launch {
            try {
                if (existingId == null) {
                    val balance = if (initialBalanceInput.isNullOrBlank()) {
                        0L
                    } else {
                        MoneyFormatter.parseToMinor(initialBalanceInput)
                            ?: throw IllegalArgumentException("Некорректный начальный баланс")
                    }
                    accountRepository.createAccount(name, balance, currency, colorHex)
                } else {
                    accountRepository.updateAccount(existingId, name, currency, colorHex)
                }
            } catch (e: Exception) {
                postMessage(e.message ?: "Не удалось сохранить счёт")
            }
        }
    }

    fun deleteAccount(id: Long) {
        viewModelScope.launch {
            try {
                accountRepository.deleteAccount(id)
            } catch (e: Exception) {
                postMessage(e.message ?: "Не удалось удалить счёт")
            }
        }
    }

    fun setAppLock(enabled: Boolean) {
        viewModelScope.launch {
            if (enabled && uiState.value.settings.pinHash == null) {
                postMessage("Сначала установите PIN-код")
                return@launch
            }
            settingsStore.setAppLockEnabled(enabled)
        }
    }

    fun setPin(pin: String) {
        viewModelScope.launch {
            settingsStore.setPinHash(PinHasher.hash(pin))
            settingsStore.setAppLockEnabled(true)
            postMessage("PIN-код установлен, блокировка включена")
        }
    }

    fun setBiometric(enabled: Boolean) {
        viewModelScope.launch {
            if (enabled && uiState.value.settings.pinHash == null) {
                postMessage("Сначала установите PIN-код")
                return@launch
            }
            settingsStore.setBiometricEnabled(enabled)
        }
    }

    fun logout() {
        viewModelScope.launch {
            authRepository.logout()
            postMessage("Вы вышли из аккаунта")
        }
    }

    fun syncNow() {
        viewModelScope.launch {
            localState.update { it.copy(isSyncing = true) }
            val result = syncRepository.sync()
            localState.update { it.copy(isSyncing = false) }
            postMessage(
                when (result) {
                    is SyncOutcome.Success -> "Синхронизация завершена: отправлено ${result.pushed}, получено ${result.pulled}"
                    SyncOutcome.NotAuthorized -> "Требуется вход в аккаунт"
                    is SyncOutcome.Failure -> "Ошибка синхронизации: ${result.message}"
                },
            )
        }
    }

    fun prepareExport() {
        viewModelScope.launch {
            try {
                val csv = exportCsv()
                localState.update { it.copy(pendingCsv = csv) }
            } catch (e: Exception) {
                postMessage(e.message ?: "Не удалось подготовить выписку")
            }
        }
    }

    fun consumePendingCsv() {
        localState.update { it.copy(pendingCsv = null) }
    }
}
