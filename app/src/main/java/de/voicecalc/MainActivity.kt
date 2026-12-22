package de.voicecalc

import android.Manifest
import android.content.pm.PackageManager
import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.ContextCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import de.voicecalc.ui.CalculatorScreen
import de.voicecalc.ui.CalculatorViewModel
import de.voicecalc.ui.LocalUiStrings
import de.voicecalc.ui.UiStrings
import de.voicecalc.ui.components.SplashOverlay
import de.voicecalc.ui.components.UpdateDialog
import de.voicecalc.ui.components.UpdateIndicator
import de.voicecalc.ui.theme.RetroCalcTheme
import de.voicecalc.update.UpdateViewModel
import de.voicecalc.voice.VoiceController

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(Color.TRANSPARENT)
        )
        val showSplash = savedInstanceState == null && !splashShown
        splashShown = true
        setContent {
            RetroCalcTheme {
                var splashVisible by remember { mutableStateOf(showSplash) }
                VoiceCalcApp(
                    splashVisible = splashVisible,
                    onSplashFinished = { splashVisible = false }
                )
            }
        }
    }

    private companion object {
        var splashShown = false
    }
}

@Composable
private fun VoiceCalcApp(
    splashVisible: Boolean,
    onSplashFinished: () -> Unit,
    viewModel: CalculatorViewModel = viewModel()
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val updateVm: UpdateViewModel = viewModel()
    val updateState by updateVm.state.collectAsStateWithLifecycle()
    val dialogVisible by updateVm.dialogVisible.collectAsStateWithLifecycle()

    var pendingAction by remember { mutableStateOf<(() -> Unit)?>(null) }

    val voiceController = remember(context.applicationContext) {
        VoiceController(
            context = context,
            onPartialResult = viewModel::onVoicePartial,
            onFinalResult = viewModel::onVoiceFinal,
            onListeningChanged = viewModel::onVoiceListeningChanged,
            onHandsFreeStopped = { viewModel.setHandsFree(false) },
            onError = viewModel::onVoiceError
        )
    }

    // Sprache synchron mit dem VoiceController halten (vor dem Hands-Free-Effekt)
    LaunchedEffect(state.language) {
        voiceController.setLanguage(state.language)
    }

    // Hands-Free-Status synchron mit dem VoiceController halten
    LaunchedEffect(state.isHandsFree) {
        voiceController.setHandsFree(state.isHandsFree)
    }

    // Android 12+ Lifecycle-Sicherheit: Mikrofon bei Hintergrundwechsel pausieren
    DisposableEffect(lifecycleOwner, voiceController) {
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_PAUSE -> voiceController.onHostPause()
                Lifecycle.Event.ON_RESUME -> voiceController.onHostResume()
                else -> Unit
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
            voiceController.destroy()
        }
    }

    // Nach Erlaubnis „Unbekannte Apps“ den Download fortsetzen
    DisposableEffect(lifecycleOwner, updateVm) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                updateVm.retryAfterPermission()
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            pendingAction?.invoke()
        } else {
            viewModel.setHandsFree(false)
            viewModel.onVoiceError(
                UiStrings.of(viewModel.uiState.value.language).micPermissionDenied
            )
        }
        pendingAction = null
    }

    fun hasAudioPermission(): Boolean =
        ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.RECORD_AUDIO
        ) == PackageManager.PERMISSION_GRANTED

    fun requestAudioPermission(onGranted: () -> Unit) {
        if (hasAudioPermission()) {
            onGranted()
        } else {
            pendingAction = onGranted
            permissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
        }
    }

    CompositionLocalProvider(LocalUiStrings provides UiStrings.of(state.language)) {
        Box(modifier = Modifier.fillMaxSize()) {
            CalculatorScreen(
                state = state,
                onModeSelect = viewModel::selectMode,
                onToggleLanguage = viewModel::onToggleLanguage,
                onToggleHandsFree = {
                    if (state.isHandsFree) {
                        viewModel.setHandsFree(false)
                    } else {
                        requestAudioPermission {
                            viewModel.setHandsFree(true)
                        }
                    }
                },
                onKeyInput = viewModel::onKeyInput,
                onToggleFraction = viewModel::onToggleFraction,
                onConvertBaseShortcut = viewModel::onConvertBaseShortcut,
                onConvertUnitShortcut = viewModel::onConvertUnitShortcut,
                onStoreVariable = viewModel::onStoreVariable,
                onClear = viewModel::onClear,
                onClearAll = viewModel::onClearAll,
                onBackspace = viewModel::onBackspace,
                onEvaluate = viewModel::onEvaluate,
                onUseAns = viewModel::onUseAns,
                onHistoryClick = viewModel::onHistoryClick,
                onPttStart = {
                    if (hasAudioPermission()) {
                        if (state.isHandsFree) viewModel.setHandsFree(false)
                        voiceController.startPushToTalk()
                    } else {
                        // Kein hängendes startPushToTalk() nach Dialog-Release; stattdessen klarer Hinweis
                        requestAudioPermission {
                            viewModel.onVoicePartial(
                                UiStrings.of(viewModel.uiState.value.language).micReadyHoldToSpeak
                            )
                        }
                    }
                },
                onPttEnd = {
                    voiceController.stopPushToTalk()
                },
                updateIndicator = if (updateState !is UpdateViewModel.UpdateState.Idle) {
                    { UpdateIndicator(onClick = updateVm::showDialog) }
                } else {
                    null
                }
            )

            if (splashVisible) {
                SplashOverlay(onFinished = onSplashFinished)
            }
        }

        if (!splashVisible && updateState !is UpdateViewModel.UpdateState.Idle && dialogVisible) {
            UpdateDialog(
                state = updateState,
                onUpdate = updateVm::startUpdate,
                onDismiss = updateVm::dismiss
            )
        }
    }
}
