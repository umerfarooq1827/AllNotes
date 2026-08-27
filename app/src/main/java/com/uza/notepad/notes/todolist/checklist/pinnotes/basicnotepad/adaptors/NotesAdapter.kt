package com.uza.notepad.notes.todolist.checklist.pinnotes.basicnotepad.adaptors

import android.graphics.Color
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.uza.notepad.notes.todolist.checklist.pinnotes.databinding.ItemNoteBinding
import com.uza.notepad.notes.todolist.checklist.pinnotes.basicnotepad.models.NoteModel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
class NotesAdapter(
private val list: MutableList<NoteModel>,
private val onClick: (Int) -> Unit,
private val onMenuClick: (View, Int) -> Unit,
private val onPinToggle: (Int) -> Unit
) : RecyclerView.Adapter<NotesAdapter.NoteViewHolder>() {

    inner class NoteViewHolder(val binding: ItemNoteBinding) :
        RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): NoteViewHolder {
        val binding = ItemNoteBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return NoteViewHolder(binding)
    }

    override fun onBindViewHolder(holder: NoteViewHolder, position: Int) {
        val item = list[position]

        holder.binding.tvTitle.text = item.title
        holder.binding.tvDescription.text = item.description

        val dateFormat = SimpleDateFormat("dd MMM, hh:mm a", Locale.getDefault())
        holder.binding.tvDate.text = dateFormat.format(Date(item.date))

        holder.binding.ivPin.visibility =
            if (item.isPinned) View.VISIBLE else View.GONE

        holder.binding.root.setCardBackgroundColor(
            if (item.colorTag != 0) item.colorTag else Color.WHITE
        )

        holder.itemView.setOnClickListener {
            onClick(holder.adapterPosition)
        }

        holder.binding.ivMore.setOnClickListener {
            onMenuClick(it, holder.adapterPosition)
        }

        holder.binding.ivPin.setOnClickListener {
            onPinToggle(holder.adapterPosition)
        }
    }

    override fun getItemCount(): Int = list.size
}