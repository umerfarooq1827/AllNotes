package com.uza.notepad.notes.todolist.checklist.pinnotes.basicnotepad.helpers

import android.content.Context
import com.uza.notepad.notes.todolist.checklist.pinnotes.basicnotepad.models.CheckItem
import com.uza.notepad.notes.todolist.checklist.pinnotes.basicnotepad.models.NoteModel
import org.json.JSONArray
import org.json.JSONObject
object NoteStorage {

    private const val FILE_NAME = "notes.json"

    fun saveNote(context: Context, note: NoteModel) {
        val notes = getNotes(context).toMutableList()
        notes.add(0, note)
        saveAll(context, notes)
    }

    fun getNotes(context: Context): List<NoteModel> {

        val file = context.getFileStreamPath(FILE_NAME)
        if (!file.exists()) return emptyList()

        val json = context.openFileInput(FILE_NAME).bufferedReader().use { it.readText() }
        val array = JSONArray(json)

        val list = mutableListOf<NoteModel>()

        for (i in 0 until array.length()) {

            val obj = array.getJSONObject(i)

            val checklistArray = obj.optJSONArray("checklist") ?: JSONArray()
            val checklist = mutableListOf<CheckItem>()

            for (j in 0 until checklistArray.length()) {
                val item = checklistArray.getJSONObject(j)
                checklist.add(
                    CheckItem(
                        item.getString("text"),
                        item.getBoolean("isChecked")
                    )
                )
            }

            list.add(
                NoteModel(
                    title = obj.getString("title"),
                    description = obj.getString("description"),
                    date = obj.getLong("date"),
                    isTodo = obj.optBoolean("isTodo", false),
                    isPinned = obj.optBoolean("isPinned"),
                    colorTag = obj.optInt("colorTag"),
                    checklist = checklist
                )
            )
        }

        return list
    }

    fun updateAll(context: Context, list: List<NoteModel>) {
        saveAll(context, list)
    }

    fun deleteAll(context: Context) {
        context.deleteFile(FILE_NAME)
    }

    private fun saveAll(context: Context, list: List<NoteModel>) {

        val array = JSONArray()

        list.forEach {

            val obj = JSONObject()

            obj.put("title", it.title)
            obj.put("description", it.description)
            obj.put("date", it.date)
            obj.put("isTodo", it.isTodo)
            obj.put("isPinned", it.isPinned)
            obj.put("colorTag", it.colorTag)

            val checklistArray = JSONArray()
            it.checklist.forEach { item ->
                val c = JSONObject()
                c.put("text", item.text)
                c.put("isChecked", item.isChecked)
                checklistArray.put(c)
            }

            obj.put("checklist", checklistArray)

            array.put(obj)
        }

        context.openFileOutput(FILE_NAME, Context.MODE_PRIVATE).use {
            it.write(array.toString().toByteArray())
        }
    }
}