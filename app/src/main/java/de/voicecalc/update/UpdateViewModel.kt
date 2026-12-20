package de.voicecalc.update

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import de.voicecalc.BuildConfig
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class UpdateViewModel(app: Application) : AndroidViewModel(app) {

    sealed interface UpdateState {
        data object Idle : UpdateState
        data class Available(val info: ReleaseInfo) : UpdateState
        data class Downloading(val info: ReleaseInfo, val progress: Float) : UpdateState
        data class NeedsPermission(val info: ReleaseInfo) : UpdateState
        data class Error(val info: ReleaseInfo, val message: String) : UpdateState
    }

    private val _state = MutableStateFlow<UpdateState>(UpdateState.Idle)
    val state: StateFlow<UpdateState> = _state.asStateFlow()

    private val _dialogVisible = MutableStateFlow(true)
    val dialogVisible: StateFlow<Boolean> = _dialogVisible.asStateFlow()

    private var updateJob: Job? = null

    init {
        checkForUpdate()
    }

    private fun checkForUpdate() {
        viewModelScope.launch {
            val info = UpdateChecker.fetchLatest() ?: return@launch
            if (UpdateChecker.isNewer(info.versionName, BuildConfig.VERSION_NAME)) {
                _state.value = UpdateState.Available(info)
            }
        }
    }

    fun dismiss() {
        _dialogVisible.value = false
    }

    fun showDialog() {
        _dialogVisible.value = true
    }

    fun startUpdate() {
        if (updateJob?.isActive == true) return
        val info = currentInfo() ?: return
        val context = getApplication<Application>()
        if (!UpdateInstaller.canInstall(context)) {
            _state.value = UpdateState.NeedsPermission(info)
            UpdateInstaller.openInstallPermissionSettings(context)
            return
        }
        updateJob = viewModelScope.launch {
            _state.value = UpdateState.Downloading(info, 0f)
            try {
                val apk = UpdateInstaller.download(context, info) { progress ->
                    _state.value = UpdateState.Downloading(info, progress)
                }
                UpdateInstaller.startInstall(context, apk)
                _state.value = UpdateState.Available(info)
            } catch (_: Exception) {
                _state.value = UpdateState.Error(info, "Download fehlgeschlagen")
            }
        }
    }

    fun retryAfterPermission() {
        val current = _state.value
        if (current is UpdateState.NeedsPermission &&
            UpdateInstaller.canInstall(getApplication())
        ) {
            startUpdate()
        }
    }

    private fun currentInfo(): ReleaseInfo? = when (val s = _state.value) {
        is UpdateState.Available -> s.info
        is UpdateState.Downloading -> s.info
        is UpdateState.NeedsPermission -> s.info
        is UpdateState.Error -> s.info
        UpdateState.Idle -> null
    }
}
