package com.uza.notepad.notes.todolist.checklist.pinnotes.basicnotepad.models

data class NoteModel(
    var title: String,
    var description: String,
    var date: Long,

    // types
    var isTodo: Boolean = false,

    // features
    var isPinned: Boolean = false,
    var colorTag: Int = 0,

    // checklist
    var checklist: MutableList<CheckItem> = mutableListOf()
)

data class CheckItem(
    var text: String,
    var isChecked: Boolean = false
)