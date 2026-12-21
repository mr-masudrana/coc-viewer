package com.example.cocviewer

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.BarChart
import androidx.compose.material.icons.outlined.Build
import androidx.compose.material.icons.outlined.HourglassBottom
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Shield
import androidx.compose.material.icons.rounded.BarChart
import androidx.compose.material.icons.rounded.Build
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.HourglassBottom
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.ContextCompat
import androidx.lifecycle.viewmodel.compose.viewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        GameData.init(this)
        setContent { CocTheme { CocApp() } }
    }
}

private class NavTab(val filled: ImageVector, val outlined: ImageVector, val label: String)

private val TABS = listOf(
    NavTab(Icons.Rounded.Home, Icons.Outlined.Home, "হোম"),
    NavTab(Icons.Rounded.BarChart, Icons.Outlined.BarChart, "অগ্রগতি"),
    NavTab(Icons.Rounded.HourglassBottom, Icons.Outlined.HourglassBottom, "আপগ্রেড"),
    NavTab(Icons.Rounded.Shield, Icons.Outlined.Shield, "ক্ল্যান"),
    NavTab(Icons.Rounded.Build, Icons.Outlined.Build, "বিল্ডার বেস")
)

@Composable
fun CocApp(vm: MainViewModel = viewModel()) {
    val ctx = LocalContext.current
    val clipboard = LocalClipboardManager.current
    var tab by rememberSaveable { mutableIntStateOf(0) }
    var showSettings by rememberSaveable { mutableStateOf(false) }
    var showAccount by rememberSaveable { mutableStateOf(false) }
    BackHandler(enabled = showSettings || showAccount) {
        if (showAccount) { showAccount = false; showSettings = true } else { showSettings = false }
    }
    val snack = remember { SnackbarHostState() }

    val fileLauncher = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) vm.importFromUri(uri)
    }
    val permLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { }
    LaunchedEffect(Unit) {
        if (Build.VERSION.SDK_INT >= 33 &&
            ContextCompat.checkSelfPermission(ctx, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
        ) permLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
    }
    LaunchedEffect(vm.toast) {
        vm.toast?.let {
            snack.showSnackbar(it)
            vm.toast = null
        }
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        snackbarHost = { SnackbarHost(snack) },
        bottomBar = {
            NavigationBar(containerColor = MaterialTheme.colorScheme.surface) {
                TABS.forEachIndexed { i, item ->
                    NavigationBarItem(
                        selected = tab == i,
                        onClick = { tab = i },
                        icon = { NavIcon(tab == i, item.filled, item.outlined) },
                        label = { Text(item.label) }
                    )
                }
            }
        }
    ) { pad ->
        Column(Modifier.fillMaxSize().padding(pad)) {
            if (vm.busy) LinearProgressIndicator(Modifier.fillMaxWidth())
            if (showAccount) {
                AccountScreen(vm, onBack = { showAccount = false; showSettings = true })
            } else if (showSettings) {
                SettingsScreen(vm, onBack = { showSettings = false }, onOpenAccount = { showSettings = false; showAccount = true })
            } else AnimatedContent(
                targetState = tab,
                transitionSpec = {
                    val dir = if (targetState > initialState) 1 else -1
                    (slideInHorizontally(tween(280)) { dir * it / 6 } + fadeIn(tween(280))) togetherWith
                        (slideOutHorizontally(tween(200)) { -dir * it / 6 } + fadeOut(tween(160)))
                },
                label = "tabs"
            ) { t ->
                when (t) {
                    0 -> HomeScreen(
                        vm,
                        onImport = { vm.importFrom(clipboard.getText()?.text ?: "") },
                        onImportFile = { fileLauncher.launch(arrayOf("*/*")) },
                        onOpenSettings = { showSettings = true }
                    )
                    1 -> ProgressScreen(vm)
                    2 -> UpgradesScreen(vm)
                    3 -> ClanScreen(vm)
                    else -> BuilderBaseScreen(vm)
                }
            }
        }
    }
}
