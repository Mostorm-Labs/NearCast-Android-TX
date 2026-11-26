package com.auditoryworks.nearcast.updates

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue

internal abstract class AppUpdates(private val onError: (String) -> Unit) {
    open val availableVersion: String? get() = null
    open val isChecking: Boolean get() = false
    open val isDownloading: Boolean get() = false
    open val isDownloadProgressVisible: Boolean get() = false
    open val isUpdateDialogVisible: Boolean get() = false
    var message by mutableStateOf("")
        protected set

    abstract fun checkFromSettings()

    open fun checkOnStartup() = Unit

    open fun showDownloadProgress() = Unit

    protected fun showError(error: String) {
        message = error
        onError(error)
    }

    @Composable
    open fun Dialogs() = Unit
}
