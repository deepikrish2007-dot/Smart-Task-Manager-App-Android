package com.example.list_app.frontend.adapter

import android.graphics.Paint
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.CheckBox
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.list_app.R
import com.example.list_app.backend.model.Task

class TaskAdapter(
    private val taskList: MutableList<Task>,
    private val onDeleteClick: (Int) -> Unit,
    private val onEditClick: (Int) -> Unit,
    private val onTaskStatusChanged: () -> Unit
) : RecyclerView.Adapter<TaskAdapter.TaskViewHolder>() {


    class TaskViewHolder(itemView: View) :
        RecyclerView.ViewHolder(itemView) {

        val title: TextView =
            itemView.findViewById(R.id.taskTitle)

        val description: TextView =
            itemView.findViewById(R.id.taskDescription)

        val priority: TextView =
            itemView.findViewById(R.id.taskPriority)

        val dueDate: TextView =
            itemView.findViewById(R.id.taskDate)

        val completed: CheckBox =
            itemView.findViewById(R.id.taskCompleted)

        val deleteButton: Button =
            itemView.findViewById(R.id.btnDelete)

        val editButton: Button =
            itemView.findViewById(R.id.btnEdit)
    }

    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int
    ): TaskViewHolder {

        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.task_item, parent, false)

        return TaskViewHolder(view)
    }

    override fun onBindViewHolder(
        holder: TaskViewHolder,
        position: Int
    ) {

        val task = taskList[position]

        holder.title.text = task.title
        holder.description.text = task.description
        holder.priority.text = "Priority: ${task.priority}"
        holder.dueDate.text = "Due: ${task.dueDate}"

        when (task.priority) {

            "High" ->
                holder.priority.setTextColor(
                    android.graphics.Color.RED
                )

            "Medium" ->
                holder.priority.setTextColor(
                    android.graphics.Color.parseColor("#FFA500")
                )

            "Low" ->
                holder.priority.setTextColor(
                    android.graphics.Color.GREEN
                )
        }

        holder.completed.setOnCheckedChangeListener(null)

        holder.completed.isChecked =
            task.completed

        if (task.completed) {

            holder.title.paintFlags =
                holder.title.paintFlags or Paint.STRIKE_THRU_TEXT_FLAG

        } else {

            holder.title.paintFlags =
                holder.title.paintFlags and Paint.STRIKE_THRU_TEXT_FLAG.inv()
        }

        holder.completed.setOnCheckedChangeListener { _, isChecked ->

            task.completed = isChecked

            if (isChecked) {

                holder.title.paintFlags =
                    holder.title.paintFlags or Paint.STRIKE_THRU_TEXT_FLAG

            } else {

                holder.title.paintFlags =
                    holder.title.paintFlags and Paint.STRIKE_THRU_TEXT_FLAG.inv()
            }

            onTaskStatusChanged()
        }

        holder.deleteButton.setOnClickListener {

            val currentPosition =
                holder.adapterPosition

            if (currentPosition != RecyclerView.NO_POSITION) {
                onDeleteClick(currentPosition)
            }
        }

        holder.editButton.setOnClickListener {

            val currentPosition =
                holder.adapterPosition

            if (currentPosition != RecyclerView.NO_POSITION) {
                onEditClick(currentPosition)
            }
        }
    }

    override fun getItemCount(): Int {
        return taskList.size
    }
}



