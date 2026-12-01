package com.k34.toolbox

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.Modifier
import com.k34.toolbox.core.designsystem.K34Theme
import com.k34.toolbox.core.di.getAppModule
import com.k34.toolbox.core.i18n.AppLanguage
import com.k34.toolbox.core.i18n.LocalAppLanguage
import com.k34.toolbox.core.navigation.AppNavigator
import com.k34.toolbox.core.onboarding.OnboardingScreen
import com.k34.toolbox.core.settings.AppSettingsRepository
import org.koin.compose.koinInject
import org.koin.core.context.GlobalContext

@Composable
fun App() {
    // Initialize Koin if not already done
    if (GlobalContext.getOrNull() == null) {
        GlobalContext.startKoin {
            modules(getAppModule())
        }
    }

    AppContent()
}

@Composable
private fun AppContent() {
    val settingsRepository = koinInject<AppSettingsRepository>()
    val settings = settingsRepository.observeSettings().collectAsState(initial = null)

    CompositionLocalProvider(LocalAppLanguage provides AppLanguage.fromCode(settings.value?.language)) {
        K34Theme(themeMode = settings.value?.theme ?: com.k34.toolbox.core.designsystem.K34ThemeMode.SYSTEM) {
            Surface(modifier = Modifier.fillMaxSize()) {
                when {
                    settings.value == null -> CircularProgressIndicator()
                    settings.value!!.dataFolderPath == null -> OnboardingScreen()
                    else -> AppNavigator(settings.value!!)
                }
            }
        }
    }
}
