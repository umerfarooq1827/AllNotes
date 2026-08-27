package com.uza.notepad.notes.todolist.checklist.pinnotes.basicnotepad.ui

import android.os.Bundle
import android.view.View
import android.widget.CheckBox
import android.widget.EditText
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.uza.notepad.notes.todolist.checklist.pinnotes.R
import com.uza.notepad.notes.todolist.checklist.pinnotes.databinding.ActivityAddEditNoteBinding
import com.uza.notepad.notes.todolist.checklist.pinnotes.basicnotepad.helpers.NoteStorage
import com.uza.notepad.notes.todolist.checklist.pinnotes.basicnotepad.models.CheckItem
import com.uza.notepad.notes.todolist.checklist.pinnotes.basicnotepad.models.NoteModel

class AddEditNoteActivity : AppCompatActivity() {

    private lateinit var binding: ActivityAddEditNoteBinding
    private val checklistViews = mutableListOf<View>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityAddEditNoteBinding.inflate(layoutInflater)
        setContentView(binding.root)
        // ================= EDGE TO EDGE =================
        ViewCompat.setOnApplyWindowInsetsListener(binding.root) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        setupToolbar()
        val pos = intent.getIntExtra("pos", -1)

        val note = NoteStorage.getNotes(this).getOrNull(pos)

        note?.checklist?.let {
            setupChecklist(it)
        }

        intent.getStringExtra("title")?.let {
            binding.etTitle.setText(it)
        }

        intent.getStringExtra("desc")?.let {
            binding.etDescription.setText(it)
        }
    }

    private fun setupChecklist(items: List<CheckItem>) {

        checklistViews.clear()
        binding.checklistContainer.removeAllViews()

        items.forEach {
            addChecklistItem(it.text, it.isChecked)
        }
    }
    private fun setupToolbar() {

        binding.backPress.setOnClickListener { finish() }
        binding.addCheck.setOnClickListener { saveNote() }

        binding.btnAddChecklist.setOnClickListener {
            addChecklistItem()
        }
    }

    // ➕ ADD CHECKLIST ROW
    private fun addChecklistItem(text: String = "", checked: Boolean = false) {

        val view = layoutInflater.inflate(
            R.layout.item_checklist,
            binding.checklistContainer,
            false
        )

        val cb = view.findViewById<CheckBox>(R.id.cbItem)
        val et = view.findViewById<EditText>(R.id.etItem)

        cb.isChecked = checked
        et.setText(text)

        binding.checklistContainer.addView(view)
        checklistViews.add(view)
    }

    // 💾 SAVE NOTE
    private fun saveNote() {

        val title = binding.etTitle.text.toString()
        val desc = binding.etDescription.text.toString()

        if (title.isBlank() || desc.isBlank()) return

        val checklist = checklistViews.map { view ->

            val cb = view.findViewById<CheckBox>(R.id.cbItem)
            val et = view.findViewById<EditText>(R.id.etItem)

            CheckItem(
                text = et.text.toString(),
                isChecked = cb.isChecked
            )
        }.toMutableList()

        val notes = NoteStorage.getNotes(this).toMutableList()
        val pos = intent.getIntExtra("pos", -1)

        if (pos != -1 && pos < notes.size) {

            notes[pos].title = title
            notes[pos].description = desc
            notes[pos].checklist = checklist
            notes[pos].date = System.currentTimeMillis()

        } else {

            notes.add(
                0,
                NoteModel(
                    title = title,
                    description = desc,
                    date = System.currentTimeMillis(),

                    // ☑ THIS IS CHECKLIST NOTE
                    isTodo = false,

                    checklist = checklist
                )
            )
        }

        NoteStorage.updateAll(this, notes)

        Toast.makeText(this, "Saved", Toast.LENGTH_SHORT).show()
        finish()
    }
}