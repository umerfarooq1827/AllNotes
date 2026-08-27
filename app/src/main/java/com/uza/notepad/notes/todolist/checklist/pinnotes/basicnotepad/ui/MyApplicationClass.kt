package com.uza.notepad.notes.todolist.checklist.pinnotes.basicnotepad.ui

import android.app.Application
import androidx.appcompat.app.AppCompatDelegate

class MyApplicationClass : Application() {

    override fun onCreate() {
        super.onCreate()

        AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO)


    }

}