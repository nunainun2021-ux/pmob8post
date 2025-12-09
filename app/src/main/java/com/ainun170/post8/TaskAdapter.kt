package com.ainun170.post8

import android.graphics.Paint
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.CheckBox
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

class TaskAdapter(
    private var taskList: MutableList<Task>,
    private val onDeleteClick: (Task) -> Unit,
    private val onItemClick: (Task) -> Unit,
    private val onTaskCompleted: (Task, Boolean) -> Unit
) : RecyclerView.Adapter<TaskAdapter.TaskViewHolder>() {

    class TaskViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val title: TextView = itemView.findViewById(R.id.tvTaskTitle)
        val description: TextView = itemView.findViewById(R.id.tvTaskDescription)
        val deadline: TextView = itemView.findViewById(R.id.tvTaskDeadline)
        val checkBox: CheckBox = itemView.findViewById(R.id.cbTask)
        val deleteButton: ImageView = itemView.findViewById(R.id.ivDelete)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): TaskViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_task, parent, false)
        return TaskViewHolder(view)
    }

    override fun onBindViewHolder(holder: TaskViewHolder, position: Int) {
        val task = taskList[position]
        holder.title.text = task.title
        holder.description.text = task.description
        holder.deadline.text = task.deadline
        holder.checkBox.isChecked = task.isCompleted

        if (task.isCompleted) {
            holder.title.paintFlags = holder.title.paintFlags or Paint.STRIKE_THRU_TEXT_FLAG
            holder.itemView.alpha = 0.5f
        } else {
            holder.title.paintFlags = holder.title.paintFlags and Paint.STRIKE_THRU_TEXT_FLAG.inv()
            holder.itemView.alpha = 1.0f
        }

        holder.description.visibility = if (task.description.isNullOrEmpty()) View.GONE else View.VISIBLE

        holder.itemView.setOnClickListener {
            onItemClick(task)
        }

        holder.deleteButton.setOnClickListener {
            onDeleteClick(task)
        }

        holder.checkBox.setOnCheckedChangeListener { _, isChecked ->
            if (task.isCompleted != isChecked) {
                onTaskCompleted(task, isChecked)
            }
        }
    }

    override fun getItemCount() = taskList.size

    fun updateList(newList: List<Task>) {
        taskList.clear()
        taskList.addAll(newList)
        notifyDataSetChanged()
    }

    fun addTask(task: Task) {
        taskList.add(task)
        notifyItemInserted(taskList.size - 1)
    }

    fun removeTask(task: Task) {
        val position = taskList.indexOf(task)
        if (position > -1) {
            taskList.removeAt(position)
            notifyItemRemoved(position)
        }
    }

    fun updateTask(updatedTask: Task) {
        val position = taskList.indexOfFirst { it.id == updatedTask.id }
        if (position > -1) {
            taskList[position] = updatedTask
            notifyItemChanged(position)
        }
    }
}

