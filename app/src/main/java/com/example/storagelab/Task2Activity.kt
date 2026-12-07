package com.example.storagelab

import android.os.Bundle
import android.os.Environment
import android.util.Log
import androidx.appcompat.app.AppCompatActivity
import com.example.storagelab.databinding.ActivityTask2Binding
import java.io.File
import java.io.FileNotFoundException
import java.util.Scanner

class Task2Activity : AppCompatActivity() {

    private lateinit var b: ActivityTask2Binding

    private fun show(msg: String) {
        b.tvOutput.append(msg + "\n")
        Log.d("LAB", msg)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        b = ActivityTask2Binding.inflate(layoutInflater)
        setContentView(b.root)

        // MODIFICATION A: Write using MODE_APPEND + timestamp
        b.btnWrite.setOnClickListener {
            val text = b.etInput.text.toString()

            openFileOutput("note.txt", MODE_APPEND).use {
                it.write(
                    ("${System.currentTimeMillis()}: $text\n").toByteArray()
                )
            }

            show("Written successfully!")
            show("File path: ${File(filesDir, "note.txt").absolutePath}")
        }

        // MODIFICATION B: Read line by line with numbering
        b.btnRead.setOnClickListener {
            try {
                openFileInput("note.txt").bufferedReader().use { br ->
                    var n = 1
                    br.forEachLine {
                        show("${n++}. $it")
                    }
                }
            } catch (e: FileNotFoundException) {
                show("note.txt does not exist yet")
            }
        }

        // INFO: Show internal storage information
        b.btnInfo.setOnClickListener {
            val f = File(filesDir, "note.txt")

            show("filesDir = ${filesDir.absolutePath}")
            show("cacheDir = ${cacheDir.absolutePath}")
            show("exists = ${f.exists()}")
            show("length = ${f.length()} bytes")
        }

        // CACHE: Write temporary file
        b.btnCache.setOnClickListener {
            File(cacheDir, "temp.txt").writeText("temporary data")
            show("Written to cacheDir")
            show("Path: ${cacheDir.absolutePath}/temp.txt")
        }

        // EXTERNAL: Write to external app-specific storage
        b.btnExternal.setOnClickListener {
            if (Environment.getExternalStorageState() ==
                Environment.MEDIA_MOUNTED
            ) {
                val dir = getExternalFilesDir(null)

                if (dir != null) {
                    File(dir, "ext.txt").writeText(
                        "external app-specific data"
                    )
                    show("Written to: ${dir.absolutePath}/ext.txt")
                } else {
                    show("External directory is not available")
                }
            } else {
                show("External storage is not available")
            }
        }

        // MODIFICATION C: Read file from res/raw
        b.btnRaw.setOnClickListener {
            Scanner(resources.openRawResource(R.raw.sample)).use { sc ->
                while (sc.hasNextLine()) {
                    show(sc.nextLine())
                }
            }
        }

        // MAKE PHASE: Save a note using a custom filename
        b.btnSaveNote.setOnClickListener {
            val fileName = b.etFileName.text.toString().trim()
            val content = b.etInput.text.toString()

            if (fileName.isBlank()) {
                show("Error: File name cannot be blank!")
            } else if (fileName.contains("/") ||
                fileName.contains("\\")
            ) {
                show("Error: Invalid file name!")
            } else {
                openFileOutput(fileName, MODE_PRIVATE).use {
                    it.write(content.toByteArray())
                }
                show("File saved: $fileName")
            }
        }

        // MAKE PHASE: List all files
        b.btnList.setOnClickListener {
            val files = fileList()

            if (files.isEmpty()) {
                show("No files found.")
            } else {
                show("Files in filesDir:")
                files.forEach {
                    show("- $it")
                }
            }
        }

        // MAKE PHASE: Delete a file
        b.btnDelete.setOnClickListener {
            val fileName = b.etFileName.text.toString().trim()

            if (fileName.isBlank()) {
                show("Error: File name cannot be blank!")
            } else if (fileName.contains("/") ||
                fileName.contains("\\")
            ) {
                show("Error: Invalid file name!")
            } else {
                val deleted = deleteFile(fileName)

                if (deleted) {
                    show("File deleted successfully: $fileName")
                } else {
                    show("Failed to delete file: $fileName")
                }
            }
        }
    }
}