package com.example.list_app.frontend.activities

import android.app.DatePickerDialog
import android.content.Intent
import android.os.Bundle
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.EditText
import android.widget.Spinner
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.list_app.R
import java.util.Calendar

class AddTaskActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContentView(R.layout.activity_add_task)

        val title =
            findViewById<EditText>(R.id.etTitle)

        val description =
            findViewById<EditText>(R.id.etDescription)

        val spinnerPriority =
            findViewById<Spinner>(R.id.spinnerPriority)

        val dueDate =
            findViewById<EditText>(R.id.etDueDate)

        val saveButton =
            findViewById<Button>(R.id.btnSave)

        val priorities = arrayOf(
            "High",
            "Medium",
            "Low"
        )

        val priorityAdapter = ArrayAdapter(
            this,
            android.R.layout.simple_spinner_item,
            priorities
        )

        priorityAdapter.setDropDownViewResource(
            android.R.layout.simple_spinner_dropdown_item
        )

        spinnerPriority.adapter = priorityAdapter

        // Date Picker
        dueDate.setOnClickListener {

            val calendar =
                Calendar.getInstance()

            val year =
                calendar.get(Calendar.YEAR)

            val month =
                calendar.get(Calendar.MONTH)

            val day =
                calendar.get(Calendar.DAY_OF_MONTH)

            DatePickerDialog(
                this,
                { _, selectedYear,
                  selectedMonth,
                  selectedDay ->

                    val selectedDate =
                        "$selectedDay/${selectedMonth + 1}/$selectedYear"

                    dueDate.setText(
                        selectedDate
                    )
                },
                year,
                month,
                day
            ).show()
        }

        saveButton.setOnClickListener {

            val taskTitle =
                title.text.toString().trim()

            val taskDescription =
                description.text.toString().trim()

            val priority =
                spinnerPriority.selectedItem.toString()

            val selectedDate =
                dueDate.text.toString()

            if (taskTitle.isEmpty()) {

                Toast.makeText(
                    this,
                    "Enter Task Title",
                    Toast.LENGTH_SHORT
                ).show()

            } else {

                val resultIntent =
                    Intent()

                resultIntent.putExtra(
                    "title",
                    taskTitle
                )

                resultIntent.putExtra(
                    "description",
                    taskDescription
                )

                resultIntent.putExtra(
                    "priority",
                    priority
                )

                resultIntent.putExtra(
                    "dueDate",
                    selectedDate
                )

                setResult(
                    RESULT_OK,
                    resultIntent
                )

                Toast.makeText(
                    this,
                    "Task Saved Successfully",
                    Toast.LENGTH_SHORT
                ).show()

                finish()
            }
        }
    }
}