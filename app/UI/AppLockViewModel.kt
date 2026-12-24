package com.finpulse.app.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.finpulse.core.datastore.PinHasher
import com.finpulse.core.datastore.SettingsStore
import com.finpulse.core.datastore.UserSettings
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class AppLockViewModel @Inject constructor(
    private val settingsStore: SettingsStore,
) : ViewModel() {

    val settings: StateFlow<UserSettings?> = settingsStore.settings
        .stateIn(viewModelScope, SharingStarted.Eagerly, null)

    private val _unlocked = MutableStateFlow(false)
    val unlocked: StateFlow<Boolean> = _unlocked.asStateFlow()

    private val _error = MutableStateFlow(false)
    val error: StateFlow<Boolean> = _error.asStateFlow()

    init {
        viewModelScope.launch {
            val current = settingsStore.settings.first()
            if (!isLockActive(current)) {
                _unlocked.value = true
            }
        }
    }

    fun unlockWithPin(pin: String): Boolean {
        val hash = settings.value?.pinHash ?: return false
        val ok = PinHasher.verify(pin, hash)
        if (ok) {
            _unlocked.value = true
            _error.value = false
        } else {
            _error.value = true
        }
        return ok
    }

    fun unlockWithBiometric() {
        _unlocked.value = true
        _error.value = false
    }

    fun lockIfEnabled() {
        val current = settings.value ?: return
        if (isLockActive(current)) {
            _unlocked.value = false
        }
    }

    fun consumeError() {
        _error.value = false
    }

    private fun isLockActive(settings: UserSettings): Boolean =
        settings.appLockEnabled && (settings.pinHash != null || settings.biometricEnabled)
}
