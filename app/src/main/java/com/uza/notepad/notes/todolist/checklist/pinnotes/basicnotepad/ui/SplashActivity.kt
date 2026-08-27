package com.uza.notepad.notes.todolist.checklist.pinnotes.basicnotepad.ui

import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.uza.notepad.notes.todolist.checklist.pinnotes.databinding.ActivitySplashBinding

import android.app.Activity
import android.util.Log
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.IntentSenderRequest
import androidx.activity.result.contract.ActivityResultContracts
import com.google.android.play.core.appupdate.AppUpdateInfo
import com.google.android.play.core.appupdate.AppUpdateManagerFactory
import com.google.android.play.core.appupdate.AppUpdateOptions
import com.google.android.play.core.install.model.AppUpdateType
import com.google.android.play.core.install.model.UpdateAvailability

class SplashActivity : AppCompatActivity() {

    private lateinit var binding: ActivitySplashBinding

    private val updateLauncher =
        registerForActivityResult(
            ActivityResultContracts.StartIntentSenderForResult()
        ) {
            // Handle update result if needed
        }


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivitySplashBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // ================= EDGE TO EDGE =================
        ViewCompat.setOnApplyWindowInsetsListener(binding.root) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        binding.imgLogo.alpha = 0f
        binding.tvAppName.alpha = 0f

        binding.imgLogo.animate().alpha(1f).setDuration(1000).start()
        binding.tvAppName.animate().alpha(1f).setDuration(1500).start()


        // Navigate after 3 seconds
        Handler(Looper.getMainLooper()).postDelayed({

            startActivity(Intent(this, MainActivity::class.java))
            finish()

        }, 3000)
    }

    override fun onResume() {
        super.onResume()
        checkImmediateUpdate(
            activity = this,
            launcher = updateLauncher
        )

    }


    fun checkImmediateUpdate(
        activity: Activity,
        launcher: ActivityResultLauncher<IntentSenderRequest>,
        tag: String = "ImmediateUpdate"
    ) {

        val updateManager = AppUpdateManagerFactory.create(activity)

        updateManager.appUpdateInfo
            .addOnSuccessListener { updateInfo ->

                val availability = updateInfo.updateAvailability()
                val isImmediateAllowed =
                    updateInfo.isUpdateTypeAllowed(AppUpdateType.IMMEDIATE)

                Log.d(
                    tag,
                    "availability=$availability immediateAllowed=$isImmediateAllowed"
                )

                when (availability) {

                    UpdateAvailability.DEVELOPER_TRIGGERED_UPDATE_IN_PROGRESS -> {
                        Log.d(tag, "Resuming immediate update")
                        launchImmediateUpdate(
                            updateManager = updateManager,
                            launcher = launcher,
                            updateInfo = updateInfo,
                            tag = tag
                        )
                    }

                    UpdateAvailability.UPDATE_AVAILABLE -> {

                        if (isImmediateAllowed) {

                            Log.d(tag, "Starting immediate update")

                            launchImmediateUpdate(
                                updateManager = updateManager,
                                launcher = launcher,
                                updateInfo = updateInfo,
                                tag = tag
                            )

                        } else {
                            Log.d(tag, "Immediate update not allowed")
                        }
                    }

                    else -> {
                        Log.d(tag, "No update available")
                    }
                }
            }

            .addOnFailureListener { error ->
                Log.e(tag, "Update check failed : ${error.message}", error)
            }
    }

    private fun launchImmediateUpdate(
        updateManager: com.google.android.play.core.appupdate.AppUpdateManager,
        launcher: ActivityResultLauncher<IntentSenderRequest>,
        updateInfo: AppUpdateInfo,
        tag: String
    ) {

        try {

            val updateOptions =
                AppUpdateOptions.newBuilder(AppUpdateType.IMMEDIATE).build()

            updateManager.startUpdateFlowForResult(
                updateInfo,
                launcher,
                updateOptions
            )

        } catch (error: Exception) {

            Log.e(
                tag,
                "Failed to launch immediate update : ${error.message}",
                error
            )
        }
    }
}