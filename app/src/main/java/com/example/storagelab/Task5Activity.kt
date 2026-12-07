
package com.example.storagelab

import android.os.Bundle
import android.util.Log
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.app.AppCompatDelegate
import androidx.datastore.preferences.core.edit
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.example.storagelab.databinding.ActivityTask5Binding
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.launch
import androidx.datastore.preferences.core.emptyPreferences
import java.io.IOException

class Task5Activity : AppCompatActivity() {

    private lateinit var b: ActivityTask5Binding

    private val dataStore by lazy {
        applicationContext.dataStore
    }

    private var updatingSwitch = false

    private fun show(msg: String) {
        b.tvOutput.append(msg + "\n")
        Log.d("LAB", msg)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        b = ActivityTask5Binding.inflate(layoutInflater)
        setContentView(b.root)

        // SAVE DATA
        b.btnSave.setOnClickListener {

            val name = b.etName.text.toString()
            val age = b.etAge.text.toString().toIntOrNull() ?: 0

            lifecycleScope.launch {
                dataStore.edit { prefs ->
                    prefs[Keys.NAME] = name
                    prefs[Keys.AGE] = age
                }

                show("Saved: $name, $age")
            }
        }

        // READ DATA ONCE
        b.btnRead.setOnClickListener {

            lifecycleScope.launch {
                val prefs = dataStore.data
                    .catch { e ->
                        if (e is IOException) {
                            emit(emptyPreferences())
                        } else {
                            throw e
                        }
                    }
                    .first()

                val name = prefs[Keys.NAME] ?: ""
                val age = prefs[Keys.AGE] ?: 0
                val dark = prefs[Keys.DARK] ?: false

                b.etName.setText(name)
                b.etAge.setText(age.toString())
                b.swDark.isChecked = dark

                show("Read: $name, $age")
                show("Dark mode: $dark")
            }
        }

        // MODIFICATION A: SAVE DARK MODE
        b.swDark.setOnCheckedChangeListener { _, isChecked ->

            if (!updatingSwitch) {
                lifecycleScope.launch {
                    dataStore.edit { prefs ->
                        prefs[Keys.DARK] = isChecked
                    }

                    show("Dark mode saved: $isChecked")
                }
            }
        }

        // OBSERVE DATA LIVE + HANDLE IO ERROR
        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {

                dataStore.data
                    .catch { e ->
                        if (e is IOException) {
                            emit(emptyPreferences())
                        } else {
                            throw e
                        }
                    }
                    .collect { prefs ->

                        val name = prefs[Keys.NAME] ?: "(none yet)"
                        val dark = prefs[Keys.DARK] ?: false

                        b.tvLive.text = "Current name: $name"

                        updatingSwitch = true
                        b.swDark.isChecked = dark
                        updatingSwitch = false

                        val mode = if (dark) {
                            AppCompatDelegate.MODE_NIGHT_YES
                        } else {
                            AppCompatDelegate.MODE_NIGHT_NO
                        }

                        if (AppCompatDelegate.getDefaultNightMode() != mode) {
                            AppCompatDelegate.setDefaultNightMode(mode)
                        }
                    }
            }
        }
    }
}
