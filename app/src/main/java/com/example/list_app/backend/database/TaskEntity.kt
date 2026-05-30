package com.example.list_app.backend.database

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "tasks")
data class TaskEntity(

    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,

    var title: String,

    var description: String,

    var priority: String,

    var dueDate: String,

    var completed: Boolean

)