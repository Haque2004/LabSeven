package com.example.labseven

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.GridView
import android.widget.ImageButton
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.activity.OnBackPressedCallback
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.floatingactionbutton.FloatingActionButton

class MainActivity : AppCompatActivity() {

    private lateinit var gridView: GridView
    private lateinit var adapter: PhotoAdapter
    private lateinit var selectionToolbar: LinearLayout
    private lateinit var tvSelectionCount: TextView
    private lateinit var btnDelete: ImageButton
    private lateinit var btnShare: ImageButton
    private lateinit var fabAdd: FloatingActionButton

    private var allPhotos = mutableListOf<Photo>()
    private var displayedPhotos = mutableListOf<Photo>()
    private var isSelectionMode = false
    private var currentCategory = "All"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        initData()
        initViews()
        setupListeners()
        setupBackPress()
    }

    private fun initData() {
        val categories = listOf("Nature", "City", "Animals", "Food", "Travel")
        val drawables = listOf(
            R.drawable.p1, R.drawable.p2, R.drawable.p3,
            R.drawable.p4, R.drawable.p5, R.drawable.p6
        )
        
        for (i in 1..12) {
            val category = categories[(i - 1) % categories.size]
            allPhotos.add(
                Photo(
                    id = i,
                    resourceId = drawables[(i - 1) % drawables.size],
                    title = "$category Image $i",
                    category = category
                )
            )
        }
        displayedPhotos.addAll(allPhotos)
    }

    private fun initViews() {
        gridView = findViewById(R.id.gridView)
        selectionToolbar = findViewById(R.id.selectionToolbar)
        tvSelectionCount = findViewById(R.id.tvSelectionCount)
        btnDelete = findViewById(R.id.btnDelete)
        btnShare = findViewById(R.id.btnShare)
        fabAdd = findViewById(R.id.fabAdd)

        adapter = PhotoAdapter(this, displayedPhotos)
        gridView.adapter = adapter

        // Category Buttons
        findViewById<Button>(R.id.btnAll).setOnClickListener { filterByCategory("All") }
        findViewById<Button>(R.id.btnNature).setOnClickListener { filterByCategory("Nature") }
        findViewById<Button>(R.id.btnCity).setOnClickListener { filterByCategory("City") }
        findViewById<Button>(R.id.btnAnimals).setOnClickListener { filterByCategory("Animals") }
        findViewById<Button>(R.id.btnFood).setOnClickListener { filterByCategory("Food") }
        findViewById<Button>(R.id.btnTravel).setOnClickListener { filterByCategory("Travel") }
    }

    private fun setupListeners() {
        gridView.setOnItemClickListener { _, _, position, _ ->
            val photo = displayedPhotos[position]
            if (isSelectionMode) {
                photo.isSelected = !photo.isSelected
                updateSelectionUI()
                adapter.notifyDataSetChanged()
            } else {
                val intent = Intent(this, FullscreenActivity::class.java)
                intent.putExtra("IMAGE_RES_ID", photo.resourceId)
                startActivity(intent)
            }
        }

        gridView.setOnItemLongClickListener { _, _, position, _ ->
            if (!isSelectionMode) {
                enterSelectionMode()
                displayedPhotos[position].isSelected = true
                updateSelectionUI()
                adapter.notifyDataSetChanged()
                true
            } else {
                false
            }
        }

        btnDelete.setOnClickListener {
            val selectedPhotos = allPhotos.filter { it.isSelected }
            val count = selectedPhotos.size
            if (count > 0) {
                allPhotos.removeAll(selectedPhotos)
                filterByCategory(currentCategory)
                exitSelectionMode()
                Toast.makeText(this, "$count photos deleted", Toast.LENGTH_SHORT).show()
            }
        }

        btnShare.setOnClickListener {
            val count = allPhotos.count { it.isSelected }
            if (count > 0) {
                Toast.makeText(this, "Sharing $count photos", Toast.LENGTH_SHORT).show()
                exitSelectionMode()
            }
        }

        fabAdd.setOnClickListener {
            val newId = (allPhotos.maxOfOrNull { it.id } ?: 0) + 1
            val categories = listOf("Nature", "City", "Animals", "Food", "Travel")
            val randomCategory = categories.random()
            val drawables = listOf(
                R.drawable.p1, R.drawable.p2, R.drawable.p3,
                R.drawable.p4, R.drawable.p5, R.drawable.p6
            )
            
            val newPhoto = Photo(
                id = newId,
                resourceId = drawables.random(),
                title = "New $randomCategory $newId",
                category = randomCategory
            )
            allPhotos.add(newPhoto)
            filterByCategory(currentCategory)
            Toast.makeText(this, "Photo added to $randomCategory", Toast.LENGTH_SHORT).show()
        }
    }

    private fun setupBackPress() {
        onBackPressedDispatcher.addCallback(this, object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() {
                if (isSelectionMode) {
                    exitSelectionMode()
                } else {
                    isEnabled = false
                    onBackPressedDispatcher.onBackPressed()
                    isEnabled = true
                }
            }
        })
    }

    private fun filterByCategory(category: String) {
        currentCategory = category
        displayedPhotos.clear()
        if (category == "All") {
            displayedPhotos.addAll(allPhotos)
        } else {
            displayedPhotos.addAll(allPhotos.filter { it.category == category })
        }
        adapter.updateData(displayedPhotos)
    }

    private fun enterSelectionMode() {
        isSelectionMode = true
        selectionToolbar.visibility = View.VISIBLE
        adapter.setSelectionMode(true)
    }

    private fun exitSelectionMode() {
        isSelectionMode = false
        selectionToolbar.visibility = View.GONE
        allPhotos.forEach { it.isSelected = false }
        adapter.setSelectionMode(false)
    }

    private fun updateSelectionUI() {
        val count = allPhotos.count { it.isSelected }
        tvSelectionCount.text = "$count selected"
    }
}
