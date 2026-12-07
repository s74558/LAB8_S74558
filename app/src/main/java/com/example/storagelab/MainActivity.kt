
package com.example.storagelab

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import androidx.appcompat.app.AppCompatActivity

class MainActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        val btnTask1 = findViewById<Button>(R.id.btnTask1)
        val btnTask2 = findViewById<Button>(R.id.btnTask2)
        val btnTask3 = findViewById<Button>(R.id.btnTask3)
        val btnTask4 = findViewById<Button>(R.id.btnTask4)
        val btnTask5 = findViewById<Button>(R.id.btnTask5)
        val btnTask6 = findViewById<Button>(R.id.btnTask6)
        val btnTask7 = findViewById<Button>(R.id.btnTask7)
        val btnTask8 = findViewById<Button>(R.id.btnTask8)
        val btnTask9 = findViewById<Button>(R.id.btnTask9)



        btnTask1.setOnClickListener {
            startActivity(Intent(this, Task1Activity::class.java))
        }

        btnTask2.setOnClickListener {
            startActivity(Intent(this, Task2Activity::class.java))
        }

        btnTask3.setOnClickListener {
            startActivity(Intent(this, Task3Activity::class.java))
        }

        btnTask4.setOnClickListener {
            startActivity(Intent(this, Task4Activity::class.java))
        }

        btnTask5.setOnClickListener {
            startActivity(Intent(this, Task5Activity::class.java))
        }

        btnTask6.setOnClickListener {
            startActivity(Intent(this, Task6Activity::class.java))
        }

        btnTask7.setOnClickListener {
            startActivity(Intent(this, Task7Activity::class.java))
        }

        btnTask8.setOnClickListener {
            startActivity(Intent(this, Task8Activity::class.java))
        }

        btnTask9.setOnClickListener {
            startActivity(Intent(this, Task9Activity::class.java))
        }
    }
}
