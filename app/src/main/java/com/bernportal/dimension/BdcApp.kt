package com.bernportal.dimension

import android.Manifest
import android.app.Application
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.biometric.BiometricManager
import androidx.biometric.BiometricPrompt
import androidx.compose.runtime.mutableStateOf
import androidx.core.content.ContextCompat
import androidx.fragment.app.FragmentActivity
import com.bernportal.dimension.data.Store
import com.bernportal.dimension.engine.Bible
import com.bernportal.dimension.engine.Reminders
import com.bernportal.dimension.engine.SoundEngine
import com.bernportal.dimension.engine.Speaker
import com.bernportal.dimension.ui.AppRoot

class BdcApp : Application() {
    override fun onCreate() {
        super.onCreate()
        Store.init(this)
        Reminders.createChannels(this)
        Reminders.rescheduleAll(this)
        SoundEngine.appCtx = this
        Speaker.init(this)
        Thread { Bible.load(this) }.start()
    }
}

class MainActivity : FragmentActivity() {
    val unlocked = mutableStateOf(false)

    private val notifPerm = registerForActivityResult(ActivityResultContracts.RequestPermission()) { }

    var onExportUri: ((Uri?) -> Unit)? = null
    var onImportUri: ((Uri?) -> Unit)? = null
    val exportLauncher = registerForActivityResult(ActivityResultContracts.CreateDocument("application/json")) { onExportUri?.invoke(it) }
    val importLauncher = registerForActivityResult(ActivityResultContracts.OpenDocument()) { onImportUri?.invoke(it) }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        if (Build.VERSION.SDK_INT >= 33 &&
            ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS) != android.content.pm.PackageManager.PERMISSION_GRANTED
        ) notifPerm.launch(Manifest.permission.POST_NOTIFICATIONS)
        unlocked.value = !Store.settings.appLock
        setContent { AppRoot(this) }
        if (!unlocked.value) authenticate()
    }

    fun authenticate() {
        val bm = BiometricManager.from(this)
        val auth = BiometricManager.Authenticators.BIOMETRIC_WEAK or BiometricManager.Authenticators.DEVICE_CREDENTIAL
        if (bm.canAuthenticate(auth) != BiometricManager.BIOMETRIC_SUCCESS) { unlocked.value = true; return }
        val prompt = BiometricPrompt(this, ContextCompat.getMainExecutor(this), object : BiometricPrompt.AuthenticationCallback() {
            override fun onAuthenticationSucceeded(result: BiometricPrompt.AuthenticationResult) { unlocked.value = true }
        })
        prompt.authenticate(
            BiometricPrompt.PromptInfo.Builder().setTitle("Unlock Bernportal Dimension Companion")
                .setSubtitle("Your journal and prayer requests are protected").setAllowedAuthenticators(auth).build()
        )
    }

    fun openExactAlarmSettings() {
        if (Build.VERSION.SDK_INT >= 31) runCatching {
            startActivity(Intent(Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM, Uri.parse("package:$packageName")))
        }
    }

    fun share(text: String) {
        startActivity(Intent.createChooser(Intent(Intent.ACTION_SEND).setType("text/plain").putExtra(Intent.EXTRA_TEXT, text), "Share"))
    }
}
