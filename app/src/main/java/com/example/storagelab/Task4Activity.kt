
package com.example.storagelab

import android.content.Context
import android.os.Bundle
import android.util.Log
import androidx.appcompat.app.AppCompatActivity
import com.example.storagelab.databinding.ActivityTask4Binding

class Task4Activity : AppCompatActivity() {

    private lateinit var b: ActivityTask4Binding

    private val prefs by lazy {
        getSharedPreferences("app_prefs", Context.MODE_PRIVATE)
    }

    private fun show(msg: String) {
        b.tvOutput.append(msg + "\n")
        Log.d("LAB", msg)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        b = ActivityTask4Binding.inflate(layoutInflater)
        setContentView(b.root)

        // Count screen openings
        val count = prefs.getInt("open_count", 0) + 1
        prefs.edit().putInt("open_count", count).apply()

        b.tvOpenCount.text = "Screen opened: $count times"

        // Load remembered username
        val savedUsername = prefs.getString("remembered_username", "")
        b.etName.setText(savedUsername)

        // Save using apply()
        b.btnSave.setOnClickListener {
            val name = b.etName.text.toString()
            val age = b.etAge.text.toString().toIntOrNull() ?: 0

            prefs.edit()
                .putString("name", name)
                .putInt("age", age)
                .putBoolean("dark", true)
                .apply()

            show("Saved (apply): $name, $age")
        }

        // Save using commit()
        b.btnCommit.setOnClickListener {
            val name = b.etName.text.toString()

            val ok = prefs.edit()
                .putString("name", name)
                .commit()

            show("commit succeeded = $ok")
        }

        // Load data
        b.btnLoad.setOnClickListener {
            val name = prefs.getString("name", "")
            val age = prefs.getInt("age", 0)
            val city = prefs.getString("city", "None")
            val dark = prefs.getBoolean("dark", false)

            show("Loaded: name=$name, age=$age")
            show("City=$city")
            show("Dark mode=$dark")

            prefs.all.forEach { (key, value) ->
                show("$key = $value (${value?.javaClass?.simpleName})")
            }
        }

        // Clear all preferences
        b.btnClear.setOnClickListener {
            prefs.edit().clear().apply()
            b.tvOutput.text = ""
            b.etName.text.clear()
            b.etAge.text.clear()
            show("All preferences cleared")
        }

        // Remove age
        b.btnRemoveAge.setOnClickListener {
            prefs.edit().remove("age").apply()
            show("Age removed")
        }

        // Remember Me
        b.btnRememberSave.setOnClickListener {
            val username = b.etName.text.toString()

            if (b.cbRemember.isChecked) {
                prefs.edit()
                    .putString("remembered_username", username)
                    .apply()

                show("Username remembered")
            } else {
                prefs.edit()
                    .remove("remembered_username")
                    .apply()

                show("Remembered username removed")
            }
        }
    }
}
