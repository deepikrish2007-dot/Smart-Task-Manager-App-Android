package com.example.list_app

import android.content.Intent
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.ProgressBar
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.list_app.backend.model.Task
import com.example.list_app.frontend.activities.AddTaskActivity
import com.example.list_app.frontend.adapter.TaskAdapter
import com.google.android.material.floatingactionbutton.FloatingActionButton
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import android.widget.Button
import java.text.SimpleDateFormat
import java.util.Locale

class MainActivity : AppCompatActivity() {

    private lateinit var recyclerView: RecyclerView
    private lateinit var adapter: TaskAdapter

    private lateinit var tvTotal: TextView
    private lateinit var tvCompleted: TextView
    private lateinit var tvPending: TextView
    private lateinit var tvProgress: TextView
    private lateinit var progressBar: ProgressBar

    private val taskList = mutableListOf<Task>()

    private val addTaskLauncher =
        registerForActivityResult(
            ActivityResultContracts.StartActivityForResult()
        ) { result ->

            if (result.resultCode == RESULT_OK) {

                val data = result.data

                val title =
                    data?.getStringExtra("title") ?: ""

                val description =
                    data?.getStringExtra("description") ?: ""

                val priority =
                    data?.getStringExtra("priority") ?: "Medium"

                val dueDate =
                    data?.getStringExtra("dueDate") ?: "Today"

                taskList.add(
                    Task(
                        title,
                        description,
                        priority,
                        dueDate,
                        false
                    )
                )

                adapter.notifyItemInserted(
                    taskList.size - 1
                )

                updateStats()
                val btnSortPriority =
                    findViewById<Button>(
                        R.id.btnSortPriority
                    )

                val btnSortDate =
                    findViewById<Button>(
                        R.id.btnSortDate
                    )

                btnSortPriority.setOnClickListener {

                    taskList.sortBy {

                        when (it.priority) {

                            "High" -> 1

                            "Medium" -> 2

                            else -> 3
                        }
                    }

                    setupAdapter(taskList)

                    recyclerView.adapter = adapter

                    saveTasks()
                }

                btnSortDate.setOnClickListener {

                    val formatter =
                        SimpleDateFormat(
                            "d/M/yyyy",
                            Locale.getDefault()
                        )

                    taskList.sortBy {

                        formatter.parse(
                            it.dueDate
                        )
                    }

                    setupAdapter(taskList)

                    recyclerView.adapter = adapter

                    saveTasks()
                }
                saveTasks()
            }
        }

    override fun onCreate(savedInstanceState: Bundle?) {

        super.onCreate(savedInstanceState)

        enableEdgeToEdge()

        setContentView(R.layout.activity_main)

        tvTotal = findViewById(R.id.tvTotal)
        tvCompleted = findViewById(R.id.tvCompleted)
        tvPending = findViewById(R.id.tvPending)
        tvProgress = findViewById(R.id.tvProgress)
        progressBar = findViewById(R.id.progressBar)

        ViewCompat.setOnApplyWindowInsetsListener(
            findViewById(R.id.main)
        ) { v, insets ->

            val systemBars =
                insets.getInsets(
                    WindowInsetsCompat.Type.systemBars()
                )

            v.setPadding(
                systemBars.left,
                systemBars.top,
                systemBars.right,
                systemBars.bottom
            )

            insets
        }

        recyclerView =
            findViewById(R.id.recyclerView)

        recyclerView.layoutManager =
            LinearLayoutManager(this)

        loadTasks()

        setupAdapter(taskList)

        recyclerView.adapter = adapter

        updateStats()

        val searchBox =
            findViewById<EditText>(R.id.etSearch)

        searchBox.addTextChangedListener(
            object : TextWatcher {

                override fun beforeTextChanged(
                    s: CharSequence?,
                    start: Int,
                    count: Int,
                    after: Int
                ) {}

                override fun onTextChanged(
                    s: CharSequence?,
                    start: Int,
                    before: Int,
                    count: Int
                ) {

                    val query =
                        s.toString().lowercase()

                    val filteredList =
                        taskList.filter {
                            it.title.lowercase()
                                .contains(query)
                        }

                    setupAdapter(
                        filteredList.toMutableList()
                    )

                    recyclerView.adapter = adapter
                }

                override fun afterTextChanged(
                    s: Editable?
                ) {}
            }
        )

        val addButton =
            findViewById<FloatingActionButton>(
                R.id.addTaskButton
            )

        addButton.setOnClickListener {

            val intent =
                Intent(
                    this,
                    AddTaskActivity::class.java
                )

            addTaskLauncher.launch(intent)
        }
    }

    private fun setupAdapter(
        list: MutableList<Task>
    ) {

        adapter = TaskAdapter(

            list,

            { position ->

                list.removeAt(position)

                adapter.notifyItemRemoved(position)

                updateStats()
                saveTasks()
            },

            { position ->

                if (position >= list.size) return@TaskAdapter

                val task =
                    list[position]

                val layout =
                    LinearLayout(this)

                layout.orientation =
                    LinearLayout.VERTICAL

                val titleInput =
                    EditText(this)

                titleInput.setText(task.title)

                val descriptionInput =
                    EditText(this)

                descriptionInput.setText(
                    task.description
                )

                layout.addView(titleInput)
                layout.addView(descriptionInput)

                AlertDialog.Builder(this)
                    .setTitle("Edit Task")
                    .setView(layout)

                    .setPositiveButton(
                        "Update"
                    ) { _, _ ->

                        task.title =
                            titleInput.text.toString()

                        task.description =
                            descriptionInput.text.toString()

                        adapter.notifyItemChanged(
                            position
                        )

                        updateStats()
                        saveTasks()
                    }

                    .setNegativeButton(
                        "Cancel",
                        null
                    )

                    .show()
            },

            {
                updateStats()
                saveTasks()
            }
        )
    }

    private fun updateStats() {

        val total =
            taskList.size

        val completed =
            taskList.count {
                it.completed
            }

        val pending =
            total - completed

        tvTotal.text =
            "Total Tasks: $total"

        tvCompleted.text =
            "Completed: $completed"

        tvPending.text =
            "Pending: $pending"

        val percentage =
            if (total == 0) {
                0
            } else {
                (completed * 100) / total
            }

        tvProgress.text =
            "Progress: $percentage%"

        progressBar.progress =
            percentage
    }

    private fun saveTasks() {

        val sharedPreferences =
            getSharedPreferences(
                "TASK_PREF",
                MODE_PRIVATE
            )

        val json =
            Gson().toJson(taskList)

        sharedPreferences
            .edit()
            .putString(
                "TASK_LIST",
                json
            )
            .apply()
    }

    private fun loadTasks() {

        val sharedPreferences =
            getSharedPreferences(
                "TASK_PREF",
                MODE_PRIVATE
            )

        val json =
            sharedPreferences.getString(
                "TASK_LIST",
                null
            )

        if (json != null) {

            val type =
                object :
                    TypeToken<MutableList<Task>>() {}
                    .type

            val savedTasks:
                    MutableList<Task> =
                Gson().fromJson(
                    json,
                    type
                )

            taskList.clear()

            taskList.addAll(
                savedTasks
            )
        }
    }
}