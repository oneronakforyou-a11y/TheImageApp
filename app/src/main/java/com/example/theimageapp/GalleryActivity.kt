package com.example.theimageapp

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.BaseAdapter
import android.widget.GridView
import android.widget.ImageView
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.documentfile.provider.DocumentFile

class GalleryActivity : AppCompatActivity() {

    private lateinit var gridView: GridView
    private lateinit var tvFolderPath: TextView
    private var imageList = mutableListOf<DocumentFile>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_gallery)

        gridView = findViewById(R.id.gridView)
        tvFolderPath = findViewById(R.id.tvFolderPath)

        val folderUriString = intent.getStringExtra("folder_uri")
        if (folderUriString != null) {
            val folderUri = Uri.parse(folderUriString)
            tvFolderPath.text = "Folder: ${folderUri.path}"
            loadImagesFromFolder(folderUri)
        }

        gridView.setOnItemClickListener { _, _, position, _ ->
            val intent = Intent(this, ImageDetailActivity::class.java)
            intent.putExtra("image_uri", imageList[position].uri.toString())
            startActivity(intent)
        }
    }

    override fun onResume() {
        super.onResume()
        // Refresh gallery in case an image was deleted
        val folderUriString = intent.getStringExtra("folder_uri")
        if (folderUriString != null) {
            loadImagesFromFolder(Uri.parse(folderUriString))
        }
    }

    private fun loadImagesFromFolder(folderUri: Uri) {
        imageList.clear()
        val root = DocumentFile.fromTreeUri(this, folderUri)
        root?.listFiles()?.forEach { file ->
            if (file.type?.startsWith("image/") == true) {
                imageList.add(file)
            }
        }
        gridView.adapter = ImageAdapter(this, imageList)
    }

    private class ImageAdapter(val context: Context, val images: List<DocumentFile>) : BaseAdapter() {
        override fun getCount(): Int = images.size
        override fun getItem(position: Int): Any = images[position]
        override fun getItemId(position: Int): Long = position.toLong()

        override fun getView(position: Int, convertView: View?, parent: ViewGroup?): View {
            val imageView: ImageView = if (convertView == null) {
                LayoutInflater.from(context).inflate(R.layout.item_image, parent, false) as ImageView
            } else {
                convertView as ImageView
            }
            imageView.setImageURI(images[position].uri)
            return imageView
        }
    }
}