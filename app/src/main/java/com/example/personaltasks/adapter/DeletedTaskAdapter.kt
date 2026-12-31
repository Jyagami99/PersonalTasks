package com.example.personaltasks.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.personaltasks.databinding.ItemTaskBinding
import com.example.personaltasks.model.Task

class DeletedTaskAdapter(
    private val onItemClick: (Task) -> Unit,
    private val onItemLongClick: (View, Task) -> Unit
) : ListAdapter<Task, DeletedTaskAdapter.ViewHolder>(DeletedTaskDiffCallback()) {

    inner class ViewHolder(private val binding: ItemTaskBinding) :
        RecyclerView.ViewHolder(binding.root) {
        fun bind(task: Task) {
            binding.taskTitle.text = task.title
            binding.taskDeadline.text = task.deadline
            binding.taskStatus.text = task.status
            binding.root.setOnClickListener { onItemClick(task) }
            binding.root.setOnLongClickListener {
                onItemLongClick(it, task)
                true
            }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int) =
        ViewHolder(ItemTaskBinding.inflate(LayoutInflater.from(parent.context), parent, false))

    override fun onBindViewHolder(holder: ViewHolder, position: Int) =
        holder.bind(getItem(position))
}

private class DeletedTaskDiffCallback : DiffUtil.ItemCallback<Task>() {
    override fun areItemsTheSame(oldItem: Task, newItem: Task) = oldItem.id == newItem.id
    override fun areContentsTheSame(oldItem: Task, newItem: Task) = oldItem == newItem
}
