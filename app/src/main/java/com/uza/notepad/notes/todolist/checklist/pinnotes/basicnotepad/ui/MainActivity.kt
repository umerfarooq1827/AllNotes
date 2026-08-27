package com.uza.notepad.notes.todolist.checklist.pinnotes.basicnotepad.ui

import com.uza.notepad.notes.todolist.checklist.pinnotes.R
import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.SearchView
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.recyclerview.widget.LinearLayoutManager
import com.uza.notepad.notes.todolist.checklist.pinnotes.basicnotepad.adaptors.NotesAdapter
import com.uza.notepad.notes.todolist.checklist.pinnotes.databinding.ActivityMainBinding
import com.uza.notepad.notes.todolist.checklist.pinnotes.databinding.DialogSortBinding
import com.uza.notepad.notes.todolist.checklist.pinnotes.basicnotepad.helpers.NoteStorage
import com.uza.notepad.notes.todolist.checklist.pinnotes.basicnotepad.models.FilterType
import com.uza.notepad.notes.todolist.checklist.pinnotes.basicnotepad.models.NoteModel
import com.google.android.material.card.MaterialCardView
import com.google.android.material.dialog.MaterialAlertDialogBuilder

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding

    // 🔥 Simple in-memory notes list (replace with Room later)
    private val notesList = mutableListOf<NoteModel>()
    private lateinit var adapter: NotesAdapter
    private var currentFilter = FilterType.ALL
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        enableEdgeToEdge()

        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // ================= EDGE TO EDGE =================
        ViewCompat.setOnApplyWindowInsetsListener(binding.root) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        setupRecyclerView()
        setupClicks()
        setupMenu()
        checkEmptyState()
        setupQuickActions()

    }
    private fun applyFilter() {

        val allNotes = NoteStorage.getNotes(this)

        val filtered = when (currentFilter) {

            FilterType.ALL -> allNotes

            FilterType.TODO -> allNotes.filter {
                it.isTodo
            }

            FilterType.CHECKLIST -> allNotes.filter {
                it.checklist.isNotEmpty()
            }

            FilterType.PINNED -> allNotes.filter {
                it.isPinned
            }

            FilterType.COLOR -> allNotes.filter {
                it.colorTag != 0
            }
        }

        notesList.clear()
        notesList.addAll(filtered)

        sortWithPin()
        updateTabUI()

        adapter.notifyDataSetChanged()
        checkEmptyState()
    }
    private fun updateTabUI() {

        resetTabs()

        val activeColor = getColor(R.color.holo_blue_light)
        val inactiveColor = getColor(R.color.darker_gray)

        fun setActive(card: MaterialCardView) {
            card.setCardBackgroundColor(activeColor)
        }

        when (currentFilter) {

            FilterType.ALL -> setActive(binding.cardTextNote)
            FilterType.TODO -> setActive(binding.cardTodo)
            FilterType.PINNED -> setActive(binding.cardPinned)
            FilterType.CHECKLIST -> setActive(binding.cardChecklist)
            FilterType.COLOR -> setActive(binding.cardColors)
        }
    }

    private fun resetTabs() {

        val gray = getColor(R.color.white)

        binding.cardTextNote.setCardBackgroundColor(gray)
        binding.cardPinned.setCardBackgroundColor(gray)
        binding.cardTodo.setCardBackgroundColor(gray)
        binding.cardChecklist.setCardBackgroundColor(gray)
        binding.cardColors.setCardBackgroundColor(gray)
    }


    private fun setupQuickActions() {

        binding.cardTextNote.setOnClickListener {
            currentFilter = FilterType.ALL
            applyFilter()
        }

        binding.cardTodo.setOnClickListener {
            currentFilter = FilterType.TODO
            applyFilter()
        }

        binding.cardPinned.setOnClickListener {
            currentFilter = FilterType.PINNED
            applyFilter()
        }

        binding.cardChecklist.setOnClickListener {
            currentFilter = FilterType.CHECKLIST
            applyFilter()
        }

        binding.cardColors.setOnClickListener {
            currentFilter = FilterType.COLOR
            applyFilter()
        }
    }
    override fun onResume() {
        super.onResume()
        applyFilter()
    }
    // ================= SETUP RECYCLER =================
    private fun setupRecyclerView() {

        adapter = NotesAdapter(
            notesList,
            onClick = { position ->
                openEditScreen(position)
            },
            onMenuClick = { anchor, position ->
                showNoteOptions(anchor, position)
            },
            onPinToggle = { position ->
                togglePin(position)
            }
        )

        binding.rvNotes.layoutManager = LinearLayoutManager(this)
        binding.rvNotes.adapter = adapter
    }

    private fun showNoteOptions(anchor: View, position: Int) {
        val popup = androidx.appcompat.widget.PopupMenu(this, anchor)
        val note = notesList[position]

        if (currentFilter != FilterType.ALL) {
            val removeText = when (currentFilter) {
                FilterType.TODO -> "Remove from To-Do list"
                FilterType.PINNED -> "Remove from Pinned"
                FilterType.CHECKLIST -> "Remove from Checklist"
                FilterType.COLOR -> "Remove from Colors"
                else -> ""
            }

            if (removeText.isNotEmpty()) {
                popup.menu.add(removeText)
            }
        }

        if (!note.isTodo) {
            popup.menu.add("Add to To-Do list")
        }

        popup.menu.add(if (note.isPinned) "Unpin" else "Pin")
        popup.menu.add("Change Color")
        popup.menu.add("Delete")

        popup.setOnMenuItemClickListener { item ->
            when (item.title.toString()) {
                "Remove from To-Do list",
                "Remove from Pinned",
                "Remove from Checklist",
                "Remove from Colors" -> removeFromCurrentTab(position)

                "Add to To-Do list" -> addToTodoList(position)
                "Pin", "Unpin" -> togglePin(position)
                "Change Color" -> showColorDialog(position)
                "Delete" -> deleteSingleNote(position)
            }
            true
        }

        popup.show()
    }
    private fun removeFromCurrentTab(position: Int) {
        updateStoredNote(position) {
            when (currentFilter) {
                FilterType.TODO -> {
                    it.isTodo = false
                }

                FilterType.PINNED -> {
                    it.isPinned = false
                }

                FilterType.CHECKLIST -> {
                    it.checklist.clear()
                }

                FilterType.COLOR -> {
                    it.colorTag = 0
                }

                FilterType.ALL -> {
                    // No remove option in All tab
                }
            }

            it.date = System.currentTimeMillis()
        }

        Toast.makeText(this, "Removed from selected tab", Toast.LENGTH_SHORT).show()
    }
    private fun getStorageIndex(note: NoteModel): Int {
        val allNotes = NoteStorage.getNotes(this)
        return allNotes.indexOfFirst {
            it.date == note.date &&
                    it.title == note.title &&
                    it.description == note.description
        }
    }

    private fun updateStoredNote(position: Int, update: (NoteModel) -> Unit) {
        val selectedNote = notesList[position]
        val allNotes = NoteStorage.getNotes(this).toMutableList()
        val realIndex = allNotes.indexOfFirst {
            it.date == selectedNote.date &&
                    it.title == selectedNote.title &&
                    it.description == selectedNote.description
        }

        if (realIndex != -1) {
            update(allNotes[realIndex])
            NoteStorage.updateAll(this, allNotes)
            applyFilter()
        }
    }
    private fun addToTodoList(position: Int) {
        updateStoredNote(position) {
            it.isTodo = true
            it.date = System.currentTimeMillis()
        }

        Toast.makeText(this, "Added to To-Do list", Toast.LENGTH_SHORT).show()
    }

    private fun togglePin(position: Int) {
        updateStoredNote(position) {
            it.isPinned = !it.isPinned
            it.date = System.currentTimeMillis()
        }
    }

    private fun showColorDialog(position: Int) {
        val colors = arrayOf(
            0,
            0xFFFFCDD2.toInt(),
            0xFFC8E6C9.toInt(),
            0xFFBBDEFB.toInt(),
            0xFFFFF9C4.toInt()
        )

        val names = arrayOf("Default", "Red", "Green", "Blue", "Yellow")

        AlertDialog.Builder(this)
            .setTitle("Select Color")
            .setItems(names) { _, which ->
                updateStoredNote(position) {
                    it.colorTag = colors[which]
                    it.date = System.currentTimeMillis()
                }
            }
            .show()
    }

    private fun deleteSingleNote(position: Int) {
        val selectedNote = notesList[position]
        val allNotes = NoteStorage.getNotes(this).toMutableList()

        val realIndex = allNotes.indexOfFirst {
            it.date == selectedNote.date &&
                    it.title == selectedNote.title &&
                    it.description == selectedNote.description
        }

        if (realIndex != -1) {
            allNotes.removeAt(realIndex)
            NoteStorage.updateAll(this, allNotes)
            applyFilter()
        }
    }
    private fun openEditScreen(position: Int) {
        val note = notesList[position]
        val realIndex = getStorageIndex(note)

        val intent = Intent(this, AddEditNoteActivity::class.java)
        intent.putExtra("title", note.title)
        intent.putExtra("desc", note.description)
        intent.putExtra("pos", realIndex)
        startActivity(intent)
    }

    // ================= CLICK EVENTS =================
    private fun setupClicks() {

        // FAB → Open Add Note Screen
        binding.fabAddNote.setOnClickListener {
            startActivity(Intent(this, AddEditNoteActivity::class.java))
        }
    }


    private fun sortWithPin() {

        notesList.sortWith(
            compareByDescending<NoteModel> { it.isPinned }
                .thenByDescending { it.date }
        )
    }


    // ================= MENU ACTIONS =================
    private fun setupMenu() {

        binding.topAppBar.setOnMenuItemClickListener { menuItem ->

            when (menuItem.itemId) {

                R.id.action_setting -> {
                    startActivity(
                        Intent(this, SettingScreen::class.java)
                    )
                    true
                }
                R.id.action_search -> {
                    val searchView = menuItem.actionView as SearchView

                    searchView.queryHint = "Search notes..."

                    searchView.setOnQueryTextListener(object : SearchView.OnQueryTextListener {

                        override fun onQueryTextSubmit(query: String?): Boolean {
                            return false
                        }

                        override fun onQueryTextChange(newText: String?): Boolean {

                            filterNotes(newText.orEmpty())
                            return true
                        }
                    })

                    true
                }

                R.id.action_sort -> {
                    showSortDialog()

                    true
                }

                R.id.action_delete_all -> {


                    NoteStorage.deleteAll(this)   // ✅ clear storage
                    notesList.clear()
                    adapter.notifyDataSetChanged()
                    checkEmptyState()

                    true
                }

                else -> false
            }
        }
    }

    private fun filterNotes(query: String) {

        val allNotes = NoteStorage.getNotes(this)

        val filtered = if (query.isEmpty()) {
            allNotes
        } else {
            allNotes.filter {
                it.title.contains(query, true) ||
                        it.description.contains(query, true)
            }
        }

        notesList.clear()
        notesList.addAll(filtered)

        sortWithPin()

        adapter.notifyDataSetChanged()
        checkEmptyState()
    }

    private fun showSortDialog() {

        val dialogBinding = DialogSortBinding.inflate(layoutInflater)

        val dialog = MaterialAlertDialogBuilder(this)
            .setView(dialogBinding.root)
            .create()

        dialog.window?.setBackgroundDrawableResource(R.color.transparent)

        dialogBinding.optNewest.setOnClickListener {
            notesList.sortByDescending { it.date }
            adapter.notifyDataSetChanged()
            dialog.dismiss()
        }

        dialogBinding.optOldest.setOnClickListener {
            notesList.sortBy { it.date }
            adapter.notifyDataSetChanged()
            dialog.dismiss()
        }

        dialogBinding.optAZ.setOnClickListener {
            notesList.sortBy { it.title.lowercase() }
            adapter.notifyDataSetChanged()
            dialog.dismiss()
        }

        dialogBinding.optZA.setOnClickListener {
            notesList.sortByDescending { it.title.lowercase() }
            adapter.notifyDataSetChanged()
            dialog.dismiss()
        }

        dialog.show()
    }


    private fun sortByNewest() {
        notesList.sortByDescending { it.date }
        adapter.notifyDataSetChanged()
    }

    private fun sortByOldest() {
        notesList.sortBy { it.date }
        adapter.notifyDataSetChanged()
    }

    private fun sortByTitleAsc() {
        notesList.sortBy { it.title.lowercase() }
        adapter.notifyDataSetChanged()
    }

    private fun sortByTitleDesc() {
        notesList.sortByDescending { it.title.lowercase() }
        adapter.notifyDataSetChanged()
    }

    // ================= EMPTY STATE =================
    private fun checkEmptyState() {
        if (notesList.isEmpty()) {
            binding.layoutEmpty.visibility = View.VISIBLE
            binding.rvNotes.visibility = View.GONE
        } else {
            binding.layoutEmpty.visibility = View.GONE
            binding.rvNotes.visibility = View.VISIBLE
        }
    }

    // ================= ADD NOTE (CALL THIS LATER) =================
    private fun addNote(title: String, description: String) {

        val note = NoteModel(
            title = title,
            description = description,
            date = System.currentTimeMillis(),

            // 🟢 default normal note = TODO
            isTodo = true,

            // ☑ no checklist in simple note
            checklist = mutableListOf()
        )

        notesList.add(0, note)
        adapter.notifyItemInserted(0)

        checkEmptyState()
    }
}