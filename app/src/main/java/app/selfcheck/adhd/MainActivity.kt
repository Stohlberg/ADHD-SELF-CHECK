package app.selfcheck.adhd

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import app.selfcheck.adhd.data.ThemeMode
import app.selfcheck.adhd.ui.AppViewModel
import app.selfcheck.adhd.ui.HistoryScreen
import app.selfcheck.adhd.ui.LifestyleScreen
import app.selfcheck.adhd.ui.QuickCheckScreen
import app.selfcheck.adhd.ui.QuickResultScreen
import app.selfcheck.adhd.ui.ResultsScreen
import app.selfcheck.adhd.ui.SelfCheckScreen
import app.selfcheck.adhd.ui.SettingsScreen
import app.selfcheck.adhd.ui.StrategiesScreen
import app.selfcheck.adhd.ui.StrategyDetailScreen
import app.selfcheck.adhd.ui.WelcomeScreen
import app.selfcheck.adhd.ui.rememberNotificationRequest
import app.selfcheck.adhd.ui.theme.SelfCheckTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val vm: AppViewModel = viewModel()
            val settings by vm.settings.collectAsStateWithLifecycle()
            val dark = when (settings.themeMode) {
                ThemeMode.SYSTEM -> isSystemInDarkTheme()
                ThemeMode.LIGHT -> false
                ThemeMode.DARK -> true
            }
            SelfCheckTheme(dark = dark) { AppNav(vm) }
        }
    }
}

private object Routes {
    const val WELCOME = "welcome"
    const val QUICK = "quick"
    const val QUICK_RESULT = "quick_result"
    const val SELF = "self"
    const val LIFESTYLE = "lifestyle"
    const val RESULTS = "results"
    const val STRATEGIES = "strategies"
    const val STRATEGY = "strategy/{id}"
    const val HISTORY = "history"
    const val SETTINGS = "settings"
}

private fun NavHostController.home() = popBackStack(Routes.WELCOME, inclusive = false)

@Composable
private fun AppNav(vm: AppViewModel) {
    val nav = rememberNavController()
    val results by vm.results.collectAsStateWithLifecycle()
    val settings by vm.settings.collectAsStateWithLifecycle()

    NavHost(nav, startDestination = Routes.WELCOME) {
        composable(Routes.WELCOME) {
            WelcomeScreen(
                hasHistory = results.isNotEmpty(),
                onQuick = { vm.resetQuick(); nav.navigate(Routes.QUICK) },
                onFull = { vm.startSelfCheck(); nav.navigate(Routes.SELF) },
                onHistory = { nav.navigate(Routes.HISTORY) },
                onSettings = { nav.navigate(Routes.SETTINGS) },
            )
        }
        composable(Routes.QUICK) {
            QuickCheckScreen(
                vm,
                onDone = { nav.navigate(Routes.QUICK_RESULT) },
                onSkip = { vm.startSelfCheck(); nav.navigate(Routes.SELF) { popUpTo(Routes.WELCOME) } },
                onExit = { nav.popBackStack() },
            )
        }
        composable(Routes.QUICK_RESULT) {
            QuickResultScreen(
                vm,
                onFull = { vm.startSelfCheck(); nav.navigate(Routes.SELF) { popUpTo(Routes.WELCOME) } },
                onBack = { nav.popBackStack() },
            )
        }
        composable(Routes.SELF) {
            SelfCheckScreen(vm, onDone = { nav.navigate(Routes.LIFESTYLE) }, onExit = { nav.popBackStack() })
        }
        composable(Routes.LIFESTYLE) {
            LifestyleScreen(
                vm,
                onDone = {
                    vm.finish {}
                    nav.navigate(Routes.RESULTS) { popUpTo(Routes.WELCOME) }
                },
                onBackToCheck = { nav.popBackStack() },
            )
        }
        composable(Routes.RESULTS) {
            val result = vm.viewing
            if (result == null) {
                LaunchedEffect(Unit) { nav.home() }
            } else {
                val ask = rememberNotificationRequest()
                LaunchedEffect(Unit) {
                    if (settings.reminderOn && !settings.askedNotificationPermission) {
                        vm.markAskedNotification()
                        ask()
                    }
                }
                ResultsScreen(
                    result,
                    onStrategies = { nav.navigate(Routes.STRATEGIES) },
                    onDone = { nav.home() },
                    onBack = { nav.popBackStack() },
                )
            }
        }
        composable(Routes.STRATEGIES) {
            val result = vm.viewing
            if (result == null) LaunchedEffect(Unit) { nav.home() }
            else StrategiesScreen(result, onOpen = { nav.navigate("strategy/$it") }, onBack = { nav.popBackStack() })
        }
        composable(Routes.STRATEGY) { entry ->
            StrategyDetailScreen(entry.arguments?.getString("id").orEmpty(), vm.viewing, onBack = { nav.popBackStack() })
        }
        composable(Routes.HISTORY) {
            HistoryScreen(
                results, settings,
                onReminder = { vm.setReminder(it) },
                onOpen = { vm.open(it); nav.navigate(Routes.RESULTS) },
                onRetake = { vm.startSelfCheck(); nav.navigate(Routes.SELF) { popUpTo(Routes.WELCOME) } },
                onBack = { nav.popBackStack() },
            )
        }
        composable(Routes.SETTINGS) {
            SettingsScreen(
                settings,
                onReminder = { vm.setReminder(it) },
                onTheme = { vm.setTheme(it) },
                onDeleteAll = { vm.deleteAll() },
                onBack = { nav.popBackStack() },
            )
        }
    }
}
