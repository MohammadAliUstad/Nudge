/*
 * Copyright (C) 2026  Shubham Gorai
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program.  If not, see <https://www.gnu.org/licenses/>.
 */
package com.yugentech.nudge.app

import android.content.Context
import android.graphics.Color
import android.os.Bundle
import android.widget.Toast
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.biometric.BiometricPrompt
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.ComposeRuntimeFlags
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.ExperimentalComposeApi
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.core.content.ContextCompat
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.fragment.app.FragmentActivity
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.lifecycleScope
import androidx.navigation.compose.rememberNavController
import com.yugentech.nudge.billing.PaywallPage
import com.yugentech.nudge.core.interfaces.BiometricUtils
import com.yugentech.nudge.shared.ui.LocalBiometricAuth
import com.yugentech.nudge.shared.ui.localization.AppLocale
import com.yugentech.nudge.shared.ui.navigation.host.AppNavHost
import com.yugentech.nudge.shared.ui.theme.NudgeTheme
import com.yugentech.nudge.shared.ui.theme.isDark
import com.yugentech.nudge.shared.ui.viewmodel.MainViewModel
import io.github.vinceglb.filekit.FileKit
import io.github.vinceglb.filekit.dialogs.init
import kotlin.coroutines.resume
import kotlin.time.Duration.Companion.milliseconds
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.suspendCancellableCoroutine
import org.koin.android.ext.android.inject
import org.koin.androidx.viewmodel.ext.android.viewModel

class MainActivity : FragmentActivity() {
    private val mainViewModel: MainViewModel by viewModel()

    override fun attachBaseContext(newBase: Context) {
        super.attachBaseContext(AppLocale.wrap(newBase))
    }

    @OptIn(ExperimentalComposeApi::class)
    override fun onCreate(savedInstanceState: Bundle?) {
        val splashScreen = installSplashScreen()

        val isRecreation = savedInstanceState != null
        val animationReady = MutableStateFlow(isRecreation)
        if (!isRecreation) {
            lifecycleScope.launch {
                delay(1000.milliseconds)
                animationReady.value = true
            }
        }

        super.onCreate(savedInstanceState)

        splashScreen.setKeepOnScreenCondition {
            !animationReady.value || mainViewModel.state.value.isBiometricLockOn == null
        }

        ComposeRuntimeFlags.isLinkBufferComposerEnabled = true

        FileKit.init(this)

        setContent {
            val navController = rememberNavController()
            val state by mainViewModel.state.collectAsStateWithLifecycle()

            val darkTheme = state.theme.isDark(isSystemInDarkTheme())
            enableEdgeToEdge(
                statusBarStyle =
                    if (darkTheme) {
                        SystemBarStyle.dark(scrim = Color.TRANSPARENT)
                    } else {
                        SystemBarStyle.light(
                            scrim = Color.TRANSPARENT,
                            darkScrim = Color.TRANSPARENT,
                        )
                    },
                navigationBarStyle =
                    if (darkTheme) {
                        SystemBarStyle.dark(scrim = Color.TRANSPARENT)
                    } else {
                        SystemBarStyle.light(
                            scrim = Color.TRANSPARENT,
                            darkScrim = Color.TRANSPARENT,
                        )
                    },
            )

            var showContent by remember { mutableStateOf(false) }

            LaunchedEffect(state.isAppUnlocked, state.isBiometricLockOn) {
                state.isBiometricLockOn?.let {
                    when {
                        !it || state.isAppUnlocked -> showContent = true
                        else -> {
                            showBiometricPrompt(
                                onSuccess = {
                                    mainViewModel.setAppUnlocked(true)
                                    showContent = true
                                },
                                onError = { errorCode, errString ->
                                    handleBiometricError(errorCode, errString) {
                                        showContent = true
                                    }
                                },
                            )
                        }
                    }
                }
            }

            val biometricAuthenticator: suspend () -> Boolean = remember { ::authenticateBiometric }

            CompositionLocalProvider(LocalBiometricAuth provides biometricAuthenticator) {
                if (showContent) {
                    AppNavHost(navController = navController) { isPlusUser, onDismissRequest ->
                        PaywallPage(isPlusUser = isPlusUser, onDismissRequest = onDismissRequest)
                    }
                } else {
                    NudgeTheme(theme = state.theme) {
                        Surface(
                            modifier = Modifier.fillMaxSize(),
                            color = MaterialTheme.colorScheme.background,
                        ) {}
                    }
                }
            }
        }
    }

    private fun showBiometricPrompt(onSuccess: () -> Unit, onError: (Int, CharSequence) -> Unit) {
        val executor = ContextCompat.getMainExecutor(this)
        val biometricPrompt =
            BiometricPrompt(
                this,
                executor,
                object : BiometricPrompt.AuthenticationCallback() {
                    override fun onAuthenticationSucceeded(
                        result: BiometricPrompt.AuthenticationResult
                    ) {
                        super.onAuthenticationSucceeded(result)
                        onSuccess()
                    }

                    override fun onAuthenticationError(errorCode: Int, errString: CharSequence) {
                        super.onAuthenticationError(errorCode, errString)
                        onError(errorCode, errString)
                    }
                },
            )

        val biometricUtils by inject<BiometricUtils>()
        val promptInfo =
            BiometricPrompt.PromptInfo.Builder()
                .setTitle("Biometric Lock")
                .setAllowedAuthenticators(biometricUtils.getAuthenticators())
                .build()

        biometricPrompt.authenticate(promptInfo)
    }

    private suspend fun authenticateBiometric(): Boolean =
        suspendCancellableCoroutine { continuation ->
            showBiometricPrompt(
                onSuccess = {
                    mainViewModel.setAppUnlocked(true)
                    continuation.resume(true)
                },
                onError = { errorCode, _ ->
                    if (errorCode.isUserCancellation()) {
                        Toast.makeText(
                                this,
                                "Biometric authentication required",
                                Toast.LENGTH_SHORT,
                            )
                            .show()
                    }
                    continuation.resume(false)
                },
            )
        }

    private fun Int.isUserCancellation(): Boolean =
        this == BiometricPrompt.ERROR_USER_CANCELED ||
            this == BiometricPrompt.ERROR_NEGATIVE_BUTTON ||
            this == BiometricPrompt.ERROR_CANCELED

    private fun handleBiometricError(
        errorCode: Int,
        errString: CharSequence,
        onComplete: () -> Unit,
    ) {
        when (errorCode) {
            BiometricPrompt.ERROR_USER_CANCELED,
            BiometricPrompt.ERROR_NEGATIVE_BUTTON,
            BiometricPrompt.ERROR_CANCELED -> {
                Toast.makeText(this, "Biometric Authentication Failed", Toast.LENGTH_SHORT).show()
                finish()
            }

            BiometricPrompt.ERROR_NO_BIOMETRICS,
            BiometricPrompt.ERROR_HW_NOT_PRESENT,
            BiometricPrompt.ERROR_HW_UNAVAILABLE -> {
                mainViewModel.setAppUnlocked(true)
                mainViewModel.setBiometricLock(false)

                Toast.makeText(this, "Biometric Authentication Failed", Toast.LENGTH_LONG).show()
                onComplete()
            }

            else -> {
                Toast.makeText(this, "Authentication error: $errString", Toast.LENGTH_SHORT).show()
                finish()
            }
        }
    }
}
