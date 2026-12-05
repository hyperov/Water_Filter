package com.nabil.ahmed.waterfilter

import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.IntentSenderRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation3.runtime.NavBackStack
import androidx.navigation3.runtime.rememberNavBackStack
import com.nabil.ahmed.waterfilter.ui.components.InAppUpdateBanner
import com.nabil.ahmed.waterfilter.ui.navigation.AppNavigation
import com.nabil.ahmed.waterfilter.ui.navigation.Route
import com.nabil.ahmed.waterfilter.ui.theme.WaterFilterTheme
import com.nabil.ahmed.waterfilter.ui.viewmodel.NotificationsViewModel
import com.nabil.ahmed.waterfilter.util.InAppUpdateManager
import com.nabil.ahmed.waterfilter.util.UpdateStatus
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    @Inject
    lateinit var inAppUpdateManager: InAppUpdateManager

    private val updateLauncher: ActivityResultLauncher<IntentSenderRequest> =
        registerForActivityResult(ActivityResultContracts.StartIntentSenderForResult()) { _ ->
            // Result handled by Play Services In-App Update SDK
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        // Automatically check for flexible update on launch
        inAppUpdateManager.checkForUpdate(
            launcher = updateLauncher,
            autoStartFlow = true
        )

        setContent {
            WaterFilterTheme {
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                    val notificationsViewModel: NotificationsViewModel = hiltViewModel()
                    val settings by notificationsViewModel.settings.collectAsState()
                    val updateStatus by inAppUpdateManager.updateStatus.collectAsState()

                    if (settings.isLoaded) {
                        val initialRoute = if (settings.onboardingCompleted) Route.Dashboard else Route.Onboarding
                        val backStack = rememberNavBackStack(initialRoute)

                        Box(modifier = Modifier.fillMaxSize()) {
                            @Suppress("UNCHECKED_CAST")
                            AppNavigation(
                                backStack = backStack as NavBackStack<Route>,
                                onCheckForUpdates = {
                                    Toast.makeText(this@MainActivity, R.string.checking_for_updates, Toast.LENGTH_SHORT).show()
                                    inAppUpdateManager.checkForUpdate(
                                        launcher = updateLauncher,
                                        autoStartFlow = true,
                                        onResult = { available, error ->
                                            if (!available && error == null) {
                                                Toast.makeText(this@MainActivity, R.string.no_update_available, Toast.LENGTH_SHORT).show()
                                            } else if (error != null) {
                                                Toast.makeText(this@MainActivity, R.string.update_failed, Toast.LENGTH_SHORT).show()
                                            }
                                        }
                                    )
                                }
                            )

                            if (updateStatus is UpdateStatus.Downloaded) {
                                InAppUpdateBanner(
                                    onCompleteUpdate = { inAppUpdateManager.completeUpdate() },
                                    modifier = Modifier.align(Alignment.BottomCenter)
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    override fun onResume() {
        super.onResume()
        inAppUpdateManager.resumeUpdateCheck(updateLauncher)
    }

    override fun onDestroy() {
        super.onDestroy()
        inAppUpdateManager.unregisterListener()
    }
}
