package com.example.list_app.backend.model

data class Task(

    var title: String,

    var description: String,

    var priority: String,

    var dueDate: String,

    var completed: Boolean

)