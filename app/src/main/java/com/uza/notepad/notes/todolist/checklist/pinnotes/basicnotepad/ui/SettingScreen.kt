package com.uza.notepad.notes.todolist.checklist.pinnotes.basicnotepad.ui

import android.content.ActivityNotFoundException
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.uza.notepad.notes.todolist.checklist.pinnotes.R
import com.uza.notepad.notes.todolist.checklist.pinnotes.databinding.ActivitySettingScreenBinding

class SettingScreen : AppCompatActivity() {

    private lateinit var binding: ActivitySettingScreenBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        enableEdgeToEdge()

        binding = ActivitySettingScreenBinding.inflate(layoutInflater)

        setContentView(binding.root)

        ViewCompat.setOnApplyWindowInsetsListener(binding.main) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())

            v.setPadding(
                systemBars.left,
                systemBars.top,
                systemBars.right,
                systemBars.bottom
            )

            insets
        }

        initClicks()
    }

    private fun initClicks() {

        binding.backBtn.setOnClickListener {
            onBackPressedDispatcher.onBackPressed()
        }
        binding.shareCard.setOnClickListener {
            shareApp()
        }

        binding.rateUsCard.setOnClickListener {

            try {

                startActivity(
                    Intent(
                        Intent.ACTION_VIEW,
                        Uri.parse("market://details?id=$packageName")
                    )
                )

            } catch (anfe: ActivityNotFoundException) {

                try {

                    startActivity(
                        Intent(
                            Intent.ACTION_VIEW,
                            Uri.parse(
                                "http://play.google.com/store/apps/details?id=$packageName"
                            )
                        )
                    )

                } catch (e: Exception) {
                    e.printStackTrace()
                }
            }
        }

        binding.privacyCard.setOnClickListener {

            val intent = Intent(
                Intent.ACTION_VIEW,
                Uri.parse("https://sites.google.com/view/notepadpinnotes/home")
            )

            startActivity(intent)
        }

        binding.feedbackCard.setOnClickListener {

            val intent = Intent(Intent.ACTION_SENDTO).apply {

                data = Uri.parse("mailto:")

                putExtra(
                    Intent.EXTRA_EMAIL,
                    arrayOf("Mirzausman1993@gmail.com")
                )

                putExtra(
                    Intent.EXTRA_SUBJECT,
                    "App Feedback"
                )
            }

            startActivity(intent)
        }
    }

    private fun shareApp() {

        try {

            val shareIntent = Intent(Intent.ACTION_SEND).apply {

                type = "text/plain"

                putExtra(
                    Intent.EXTRA_SUBJECT,
                    getString(R.string.app_name) + " App"
                )

                var shareMessage =
                    "\nLet me recommend you this application\n\n"

                shareMessage +=
                    "https://play.google.com/store/apps/details?id=$packageName\n\n"

                putExtra(Intent.EXTRA_TEXT, shareMessage)
            }

            startActivity(
                Intent.createChooser(
                    shareIntent,
                    "choose one"
                )
            )

        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

}