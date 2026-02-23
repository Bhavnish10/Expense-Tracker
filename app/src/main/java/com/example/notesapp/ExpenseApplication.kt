package com.example.notesapp

import android.app.Application
import com.example.notesapp.data.ExpenseDatabase

class ExpenseApplication : Application() {
    val database: ExpenseDatabase by lazy { ExpenseDatabase.getDatabase(this) }
}
