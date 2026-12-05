package com.nabil.ahmed.waterfilter.util

import android.content.Context
import androidx.activity.ComponentActivity
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.IntentSenderRequest
import com.google.android.play.core.appupdate.AppUpdateInfo
import com.google.android.play.core.appupdate.AppUpdateManager
import com.google.android.play.core.appupdate.AppUpdateManagerFactory
import com.google.android.play.core.appupdate.AppUpdateOptions
import com.google.android.play.core.install.InstallStateUpdatedListener
import com.google.android.play.core.install.model.AppUpdateType
import com.google.android.play.core.install.model.InstallStatus
import com.google.android.play.core.install.model.UpdateAvailability
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject
import javax.inject.Singleton

sealed class UpdateStatus {
    object Idle : UpdateStatus()
    object Checking : UpdateStatus()
    data class Available(val appUpdateInfo: AppUpdateInfo) : UpdateStatus()
    data class Downloading(val bytesDownloaded: Long, val totalBytes: Long) : UpdateStatus()
    object Downloaded : UpdateStatus()
    object NotAvailable : UpdateStatus()
    data class Failed(val error: String) : UpdateStatus()
}

@Singleton
class InAppUpdateManager @Inject constructor(
    @ApplicationContext private val context: Context
) {
    private val appUpdateManager: AppUpdateManager by lazy {
        AppUpdateManagerFactory.create(context)
    }

    private val _updateStatus = MutableStateFlow<UpdateStatus>(UpdateStatus.Idle)
    val updateStatus: StateFlow<UpdateStatus> = _updateStatus.asStateFlow()

    private val installStateUpdatedListener = InstallStateUpdatedListener { state ->
        when (state.installStatus()) {
            InstallStatus.DOWNLOADING -> {
                _updateStatus.value = UpdateStatus.Downloading(
                    bytesDownloaded = state.bytesDownloaded(),
                    totalBytes = state.totalBytesToDownload()
                )
            }
            InstallStatus.DOWNLOADED -> {
                _updateStatus.value = UpdateStatus.Downloaded
            }
            InstallStatus.FAILED -> {
                _updateStatus.value = UpdateStatus.Failed("Update installation failed")
            }
            InstallStatus.CANCELED -> {
                _updateStatus.value = UpdateStatus.Idle
            }
            else -> {}
        }
    }

    init {
        appUpdateManager.registerListener(installStateUpdatedListener)
    }

    fun checkForUpdate(
        activity: ComponentActivity? = null,
        launcher: ActivityResultLauncher<IntentSenderRequest>? = null,
        updateType: Int = AppUpdateType.FLEXIBLE,
        autoStartFlow: Boolean = true,
        onResult: ((Boolean, String?) -> Unit)? = null
    ) {
        _updateStatus.value = UpdateStatus.Checking

        appUpdateManager.appUpdateInfo.addOnSuccessListener { appUpdateInfo ->
            val availability = appUpdateInfo.updateAvailability()
            if (availability == UpdateAvailability.UPDATE_AVAILABLE &&
                appUpdateInfo.isUpdateTypeAllowed(updateType)
            ) {
                _updateStatus.value = UpdateStatus.Available(appUpdateInfo)
                onResult?.invoke(true, null)

                if (autoStartFlow && launcher != null) {
                    startUpdateFlow(appUpdateInfo, launcher, updateType)
                }
            } else if (appUpdateInfo.installStatus() == InstallStatus.DOWNLOADED) {
                _updateStatus.value = UpdateStatus.Downloaded
                onResult?.invoke(true, null)
            } else {
                _updateStatus.value = UpdateStatus.NotAvailable
                onResult?.invoke(false, null)
            }
        }.addOnFailureListener { e ->
            val errorMessage = e.message ?: "Failed to check for updates"
            _updateStatus.value = UpdateStatus.Failed(errorMessage)
            onResult?.invoke(false, errorMessage)
        }
    }

    fun startUpdateFlow(
        appUpdateInfo: AppUpdateInfo,
        launcher: ActivityResultLauncher<IntentSenderRequest>,
        updateType: Int = AppUpdateType.FLEXIBLE
    ) {
        try {
            val options = AppUpdateOptions.defaultOptions(updateType)
            appUpdateManager.startUpdateFlowForResult(
                appUpdateInfo,
                launcher,
                options
            )
        } catch (e: Exception) {
            _updateStatus.value = UpdateStatus.Failed(e.message ?: "Failed to start update flow")
        }
    }

    fun resumeUpdateCheck(
        launcher: ActivityResultLauncher<IntentSenderRequest>
    ) {
        appUpdateManager.appUpdateInfo.addOnSuccessListener { appUpdateInfo ->
            if (appUpdateInfo.installStatus() == InstallStatus.DOWNLOADED) {
                _updateStatus.value = UpdateStatus.Downloaded
            } else if (appUpdateInfo.updateAvailability() == UpdateAvailability.DEVELOPER_TRIGGERED_UPDATE_IN_PROGRESS) {
                try {
                    val options = AppUpdateOptions.defaultOptions(AppUpdateType.IMMEDIATE)
                    appUpdateManager.startUpdateFlowForResult(
                        appUpdateInfo,
                        launcher,
                        options
                    )
                } catch (_: Exception) {}
            }
        }
    }

    fun completeUpdate() {
        appUpdateManager.completeUpdate()
    }

    fun unregisterListener() {
        try {
            appUpdateManager.unregisterListener(installStateUpdatedListener)
        } catch (_: Exception) {}
    }
}
