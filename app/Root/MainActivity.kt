package com.finpulse.app

import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.fragment.app.FragmentActivity
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.finpulse.app.security.BiometricAuthManager
import com.finpulse.app.ui.AppLockViewModel
import com.finpulse.app.ui.FinPulseRoot
import com.finpulse.app.ui.LockScreen
import com.finpulse.core.model.ThemeMode
import com.finpulse.core.ui.theme.FinPulseTheme
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : FragmentActivity() {

    private val lockViewModel: AppLockViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val settings by lockViewModel.settings.collectAsStateWithLifecycle()
            val unlocked by lockViewModel.unlocked.collectAsStateWithLifecycle()
            val error by lockViewModel.error.collectAsStateWithLifecycle()

            val darkTheme = when (settings?.themeMode ?: ThemeMode.SYSTEM) {
                ThemeMode.SYSTEM -> isSystemInDarkTheme()
                ThemeMode.LIGHT -> false
                ThemeMode.DARK -> true
            }

            FinPulseTheme(darkTheme = darkTheme) {
                val current = settings
                val lockActive = current != null && current.appLockEnabled &&
                    (current.pinHash != null || current.biometricEnabled)
                when {
                    current == null -> {

                        Surface(modifier = Modifier.fillMaxSize()) {}
                    }

                    lockActive && !unlocked -> {
                        LockScreen(
                            hasPin = current.pinHash != null,
                            biometricEnabled = current.biometricEnabled,
                            biometricAvailable = BiometricAuthManager.isAvailable(this),
                            error = error,
                            onPinEntered = lockViewModel::unlockWithPin,
                            onBiometricClick = {
                                BiometricAuthManager.authenticate(
                                    activity = this,
                                    onSuccess = lockViewModel::unlockWithBiometric,
                                    onError = {},
                                )
                            },
                            onErrorConsumed = lockViewModel::consumeError,
                        )
                    }

                    else -> FinPulseRoot()
                }
            }
        }
    }

    override fun onStop() {
        super.onStop()
        if (!isChangingConfigurations) {
            lockViewModel.lockIfEnabled()
        }
    }
}
