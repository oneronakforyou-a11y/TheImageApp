package com.example.theimageapp

import android.app.AlertDialog
import android.net.Uri
import android.os.Bundle
import android.provider.OpenableColumns
import android.widget.Button
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.documentfile.provider.DocumentFile
import java.text.SimpleDateFormat
import java.util.*

class ImageDetailActivity : AppCompatActivity() {

    private lateinit var imageUri: Uri

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_image_detail)

        val uriString = intent.getStringExtra("image_uri")
        if (uriString == null) {
            finish()
            return
        }
        imageUri = Uri.parse(uriString)

        val ivDetail = findViewById<ImageView>(R.id.ivDetail)
        val tvName = findViewById<TextView>(R.id.tvName)
        val tvPath = findViewById<TextView>(R.id.tvPath)
        val tvSize = findViewById<TextView>(R.id.tvSize)
        val tvDate = findViewById<TextView>(R.id.tvDate)
        val btnDelete = findViewById<Button>(R.id.btnDelete)

        ivDetail.setImageURI(imageUri)

        val documentFile = DocumentFile.fromSingleUri(this, imageUri)
        if (documentFile != null) {
            tvName.text = "Name: ${documentFile.name}"
            tvPath.text = "Path: ${imageUri.path}"
            tvSize.text = "Size: ${formatFileSize(documentFile.length())}"
            tvDate.text = "Date: ${formatDate(documentFile.lastModified())}"
        }

        btnDelete.setOnClickListener {
            showDeleteConfirmation()
        }
    }

    private fun showDeleteConfirmation() {
        AlertDialog.Builder(this)
            .setTitle("Delete Image")
            .setMessage("Are you sure you want to delete this image?")
            .setPositiveButton("Delete") { _, _ ->
                deleteImage()
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    private fun deleteImage() {
        val documentFile = DocumentFile.fromSingleUri(this, imageUri)
        if (documentFile?.delete() == true) {
            Toast.makeText(this, "Image deleted", Toast.LENGTH_SHORT).show()
            finish()
        } else {
            Toast.makeText(this, "Failed to delete image", Toast.LENGTH_SHORT).show()
        }
    }

    private fun formatFileSize(size: Long): String {
        if (size <= 0) return "0 B"
        val units = arrayOf("B", "KB", "MB", "GB")
        val digitGroups = (Math.log10(size.toDouble()) / Math.log10(1024.0)).toInt()
        return String.format("%.1f %s", size / Math.pow(1024.0, digitGroups.toDouble()), units[digitGroups])
    }

    private fun formatDate(milliseconds: Long): String {
        val sdf = SimpleDateFormat("dd/MM/yyyy HH:mm:ss", Locale.getDefault())
        return sdf.format(Date(milliseconds))
    }
}