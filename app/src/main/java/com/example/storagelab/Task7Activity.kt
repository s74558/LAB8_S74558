
package com.example.storagelab

import android.content.ContentValues
import android.database.sqlite.SQLiteException
import android.os.Bundle
import android.util.Log
import androidx.appcompat.app.AppCompatActivity
import com.example.storagelab.databinding.ActivityTask7Binding

class Task7Activity : AppCompatActivity() {

    private lateinit var b: ActivityTask7Binding

    private val helper by lazy { DbHelper(this) }
    private val db by lazy { helper.writableDatabase }

    private fun show(message: String) {
        b.tvOutput.append("$message\n")
        Log.d("LAB", message)
    }

    private fun clearOutput() {
        b.tvOutput.text = ""
    }

    // INSERT
    private fun insertStudent() {
        val name = b.etName.text.toString().trim()
        val email = b.etEmail.text.toString().trim()

        if (name.isEmpty() || !email.contains("@")) {
            show("Please enter valid name and email")
            return
        }

        val values = ContentValues().apply {
            put("name", name)
            put("email", email)
        }

        val rowId = db.insert("students", null, values)

        show(if (rowId == -1L) {
            "Insert failed"
        } else {
            "New row, id = $rowId"
        })
    }

    // LIST
    private fun listStudents() {
        clearOutput()

        db.rawQuery(
            "SELECT id, name, email FROM students ORDER BY id",
            null
        ).use { cursor ->

            show("--- ${cursor.count} rows ---")

            while (cursor.moveToNext()) {
                show(
                    "${cursor.getInt(0)} | " +
                            "${cursor.getString(1)} | " +
                            "${cursor.getString(2)}"
                )
            }
        }
    }

    // UPDATE
    private fun updateStudent() {
        val id = b.etId.text.toString().trim()
        val email = b.etEmail.text.toString().trim()

        if (id.isEmpty() || !email.contains("@")) {
            show("Enter valid ID and email")
            return
        }

        val values = ContentValues().apply {
            put("email", email)
        }

        val rows = db.update(
            "students",
            values,
            "id = ?",
            arrayOf(id)
        )

        show("$rows rows updated")
    }

    // DELETE
    private fun deleteStudent() {
        val id = b.etId.text.toString().trim()

        if (id.isEmpty()) {
            show("Please enter student ID")
            return
        }

        val rows = db.delete(
            "students",
            "id = ?",
            arrayOf(id)
        )

        show("$rows rows deleted")
    }

    // UNSAFE SEARCH
    private fun searchUnsafe() {
        val query = b.etName.text.toString()

        try {
            db.rawQuery(
                "SELECT id, name FROM students WHERE name = '$query'",
                null
            ).use { cursor ->
                show("[unsafe] ${cursor.count} results")
            }
        } catch (e: SQLiteException) {
            show("Error: ${e.message}")
        }
    }

    // SAFE SEARCH
    private fun searchSafe() {
        val query = b.etName.text.toString()

        db.rawQuery(
            "SELECT id, name FROM students WHERE name = ?",
            arrayOf(query)
        ).use { cursor ->
            show("[safe] ${cursor.count} results")
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        b = ActivityTask7Binding.inflate(layoutInflater)
        setContentView(b.root)

        b.btnInsert.setOnClickListener {
            insertStudent()
        }

        b.btnUpdate.setOnClickListener {
            updateStudent()
        }

        b.btnDelete.setOnClickListener {
            deleteStudent()
        }

        b.btnList.setOnClickListener {
            listStudents()
        }

        b.btnSearchUnsafe.setOnClickListener {
            searchUnsafe()
        }

        b.btnSearchSafe.setOnClickListener {
            searchSafe()
        }
    }

    override fun onDestroy() {
        helper.close()
        super.onDestroy()
    }
}
