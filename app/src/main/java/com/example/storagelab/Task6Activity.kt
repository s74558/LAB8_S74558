
package com.example.storagelab

import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteException
import android.os.Bundle
import android.util.Log
import androidx.appcompat.app.AppCompatActivity
import com.example.storagelab.databinding.ActivityTask6Binding

class Task6Activity : AppCompatActivity() {

    private lateinit var b: ActivityTask6Binding
    private lateinit var db: SQLiteDatabase

    private fun show(msg: String) {
        b.tvOutput.append("$msg\n")
        Log.d("LAB", msg)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        b = ActivityTask6Binding.inflate(layoutInflater)
        setContentView(b.root)

        db = openOrCreateDatabase("school.db", MODE_PRIVATE, null)

        // CREATE TABLE
        b.btnCreate.setOnClickListener {
            db.execSQL(
                "CREATE TABLE IF NOT EXISTS students (" +
                        "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                        "name TEXT, " +
                        "email TEXT)"
            )

            show("Table students is ready")
        }

        // INSERT DATA
        b.btnInsert.setOnClickListener {
            try {
                db.execSQL("INSERT INTO students (name, email) VALUES ('Bart', 'bart@fox.com')")
                db.execSQL("INSERT INTO students (name, email) VALUES ('Milhouse', 'milhouse@fox.com')")
                db.execSQL("INSERT INTO students (name, email) VALUES ('Lisa', 'lisa@fox.com')")
                db.execSQL("INSERT INTO students (name, email) VALUES ('Ralph', 'ralph@fox.com')")

                show("4 rows inserted")

            } catch (e: SQLiteException) {
                show("Error: ${e.message}")
            }
        }

        // COUNT ROWS
        b.btnCount.setOnClickListener {
            try {
                db.rawQuery("SELECT COUNT(*) FROM students", null).use { c ->
                    if (c.moveToFirst()) {
                        show("Row count: ${c.getInt(0)}")
                    }
                }
            } catch (e: SQLiteException) {
                show("Error: ${e.message}")
            }
        }

        // BAD SQL
        b.btnBad.setOnClickListener {
            try {
                db.execSQL("CREATE TABLE x (id INTEGER)")
            } catch (e: SQLiteException) {
                show("SQLite Error: ${e.message}")
            }
        }

        // DROP TABLE
        b.btnDrop.setOnClickListener {
            try {
                db.execSQL("DROP TABLE IF EXISTS students")
                show("Table students deleted")
            } catch (e: SQLiteException) {
                show("Error: ${e.message}")
            }
        }
    }

    override fun onDestroy() {
        db.close()
        super.onDestroy()
    }
}
