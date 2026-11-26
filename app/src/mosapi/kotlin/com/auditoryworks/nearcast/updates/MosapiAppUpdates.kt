package com.auditoryworks.nearcast.updates

import androidx.activity.ComponentActivity
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.lifecycleScope
import com.auditoryworks.nearcast.R
import com.auditoryworks.nearcast.readableMessage
import com.auditoryworks.nearcast.ui.components.CastDialogBars
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch

internal fun createAppUpdates(activity: ComponentActivity, onError: (String) -> Unit): AppUpdates =
    MosapiAppUpdates(activity, onError)

private class MosapiAppUpdates(
    private val activity: ComponentActivity,
    onError: (String) -> Unit
) : AppUpdates(onError) {
    private var updateInfo by mutableStateOf<AppUpdateInfo?>(null)
    override val availableVersion: String? get() = updateInfo?.version
    override var isChecking by mutableStateOf(false)
        private set
    override var isDownloading by mutableStateOf(false)
        private set
    override var isDownloadProgressVisible by mutableStateOf(false)
        private set
    override var isUpdateDialogVisible by mutableStateOf(false)
        private set
    private var downloadProgress by mutableFloatStateOf(0f)
    private var checkJob: Job? = null

    override fun checkOnStartup() {
        refreshUpdate()
    }

    override fun checkFromSettings() {
        if (isChecking || isDownloading) return
        if (updateInfo != null) {
            isUpdateDialogVisible = true
            return
        }

        isChecking = true
        message = ""
        if (checkJob?.isActive != true) refreshUpdate()
    }

    private fun refreshUpdate() {
        checkJob = activity.lifecycleScope.launch {
            try {
                updateInfo = UpdateManager.checkUpdate()
                if (isChecking) {
                    if (updateInfo != null) isUpdateDialogVisible = true
                    else message = activity.getString(R.string.ui_update_none)
                }
            } finally {
                isChecking = false
            }
        }
    }

    override fun showDownloadProgress() {
        isDownloadProgressVisible = true
    }

    @Composable
    override fun Dialogs() {
        if (isUpdateDialogVisible) updateInfo?.let { info ->
            UpdateDialog(
                updateInfo = info,
                onDismiss = { isUpdateDialogVisible = false },
                onUpdate = { downloadUpdate(info) }
            )
        }

        if (isDownloading && isDownloadProgressVisible) {
            DownloadProgressDialog(
                progress = downloadProgress,
                onHide = { isDownloadProgressVisible = false }
            )
        }
    }

    private fun downloadUpdate(info: AppUpdateInfo) {
        updateInfo = null
        isUpdateDialogVisible = false
        isDownloading = true
        isDownloadProgressVisible = true
        downloadProgress = 0f
        activity.lifecycleScope.launch {
            try {
                UpdateManager.downloadAndInstall(activity, info) { progress ->
                    downloadProgress = progress
                }
            } catch (error: CancellationException) {
                throw error
            } catch (error: Exception) {
                showError(activity.getString(R.string.update_failed, error.readableMessage()))
            } finally {
                isDownloading = false
                isDownloadProgressVisible = false
            }
        }
    }
}

@Composable
private fun UpdateDialog(
    updateInfo: AppUpdateInfo,
    onDismiss: () -> Unit,
    onUpdate: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.update_title, updateInfo.version)) },
        text = {
            Column {
                CastDialogBars()
                if (updateInfo.changelog?.isNotBlank() == true) {
                    Text(updateInfo.changelog)
                    Spacer(modifier = Modifier.height(8.dp))
                }
                Text(stringResource(R.string.update_body))
            }
        },
        confirmButton = {
            Button(onClick = onUpdate) {
                Text(stringResource(R.string.update_now))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(R.string.ui_not_now))
            }
        }
    )
}

@Composable
private fun DownloadProgressDialog(progress: Float, onHide: () -> Unit) {
    AlertDialog(
        onDismissRequest = onHide,
        title = { Text(stringResource(R.string.update_downloading)) },
        text = {
            Column(modifier = Modifier.fillMaxWidth()) {
                CastDialogBars()
                LinearProgressIndicator(
                    progress = { progress },
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text("${(progress * 100).toInt()}%")
                Spacer(modifier = Modifier.height(8.dp))
                Text(stringResource(R.string.update_background))
            }
        },
        confirmButton = {},
        dismissButton = {
            TextButton(onClick = onHide) {
                Text(stringResource(R.string.update_hide))
            }
        }
    )
}
