package com.example.storagelab

import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity

class Task1Activity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_task1)

        val etInput = findViewById<EditText>(R.id.etInput)
        val btnA = findViewById<Button>(R.id.btnA)
        val btnB = findViewById<Button>(R.id.btnB)
        val tvOutput = findViewById<TextView>(R.id.tvOutput)

        var savedText = ""

        // Save button
        btnA.setOnClickListener {
            savedText = etInput.text.toString()
            tvOutput.text = "Saved: $savedText"
        }

        // Read button
        btnB.setOnClickListener {
            tvOutput.text = "Read: $savedText"
        }
    }
}