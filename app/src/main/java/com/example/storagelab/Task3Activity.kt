
package com.example.storagelab

import android.Manifest
import android.content.ContentValues
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.os.Build
import android.os.Bundle
import android.os.Environment
import android.provider.MediaStore
import android.util.Log
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.annotation.RequiresApi
import androidx.appcompat.app.AppCompatActivity
import com.example.storagelab.databinding.ActivityTask3Binding

class Task3Activity : AppCompatActivity() {

    private lateinit var b: ActivityTask3Binding

    private fun show(msg: String) {
        b.tvOutput.append(msg + "\n")
        Log.d("TASK3", msg)
    }

    private val pickImage = registerForActivityResult(
        ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            b.ivPreview.setImageURI(uri)
            show("Picked: $uri")
        } else {
            show("No image picked")
        }
    }

    private val createDoc = registerForActivityResult(
        ActivityResultContracts.CreateDocument("text/plain")
    ) { uri ->
        if (uri != null) {
            try {
                contentResolver.openOutputStream(uri)?.use { output ->
                    output.write("Receipt #001\nTotal: RM25.00\n".toByteArray())
                }
                show("Saved: $uri")
            } catch (e: Exception) {
                show("Error: ${e.message}")
            }
        } else {
            show("Save cancelled")
        }
    }

    private val openDoc = registerForActivityResult(
        ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            try {
                val text = contentResolver.openInputStream(uri)
                    ?.bufferedReader()
                    ?.use { it.readText() }

                show(text ?: "Could not be read")
            } catch (e: Exception) {
                show("Error: ${e.message}")
            }
        } else {
            show("Open cancelled")
        }
    }

    private val askPerm = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        show("READ_MEDIA_IMAGES granted = $granted")
        listImages()
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        b = ActivityTask3Binding.inflate(layoutInflater)
        setContentView(b.root)

        b.btnPick.setOnClickListener {
            pickImage.launch(
                PickVisualMediaRequest(
                    ActivityResultContracts.PickVisualMedia.ImageOnly
                )
            )
        }

        b.btnSaveDoc.setOnClickListener {
            createDoc.launch("receipt.txt")
        }

        b.btnOpenDoc.setOnClickListener {
            openDoc.launch(arrayOf("text/plain"))
        }

        b.btnSaveMedia.setOnClickListener {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                saveBitmapToPictures()
            } else {
                show("Requires Android 10 or higher")
            }
        }

        b.btnQueryMedia.setOnClickListener {
            listImages()
        }

        b.btnPermission.setOnClickListener {
            if (Build.VERSION.SDK_INT >= 33) {
                askPerm.launch(Manifest.permission.READ_MEDIA_IMAGES)
            } else {
                show("Requires Android 13 or higher")
            }
        }
    }

    @RequiresApi(Build.VERSION_CODES.Q)
    private fun saveBitmapToPictures() {
        val bmp = Bitmap.createBitmap(400, 400, Bitmap.Config.ARGB_8888)
        Canvas(bmp).drawColor(Color.CYAN)

        val values = ContentValues().apply {
            put(MediaStore.Images.Media.DISPLAY_NAME, "task3_${System.currentTimeMillis()}.png")
            put(MediaStore.Images.Media.MIME_TYPE, "image/png")
            put(MediaStore.Images.Media.RELATIVE_PATH, Environment.DIRECTORY_PICTURES + "/StorageLab")
            put(MediaStore.Images.Media.IS_PENDING, 1)
        }

        val uri = contentResolver.insert(
            MediaStore.Images.Media.EXTERNAL_CONTENT_URI,
            values
        )

        if (uri == null) {
            show("Failed to create MediaStore entry")
            bmp.recycle()
            return
        }

        try {
            contentResolver.openOutputStream(uri)?.use { output ->
                bmp.compress(Bitmap.CompressFormat.PNG, 100, output)
            }

            values.clear()
            values.put(MediaStore.Images.Media.IS_PENDING, 0)
            contentResolver.update(uri, values, null, null)

            show("Saved: $uri")
        } catch (e: Exception) {
            show("Error: ${e.message}")
        } finally {
            bmp.recycle()
        }
    }

    private fun listImages() {
        val projection = arrayOf(
            MediaStore.Images.Media._ID,
            MediaStore.Images.Media.DISPLAY_NAME
        )

        try {
            contentResolver.query(
                MediaStore.Images.Media.EXTERNAL_CONTENT_URI,
                projection,
                null,
                null,
                "${MediaStore.Images.Media.DATE_ADDED} DESC"
            )?.use { cursor ->

                show("Visible images: ${cursor.count}")

                val nameIdx = cursor.getColumnIndexOrThrow(
                    MediaStore.Images.Media.DISPLAY_NAME
                )

                var n = 0

                while (cursor.moveToNext() && n < 5) {
                    show(" - ${cursor.getString(nameIdx)}")
                    n++
                }
            } ?: show("Could not query images")

        } catch (e: Exception) {
            show("Query error: ${e.message}")
        }
    }
}
