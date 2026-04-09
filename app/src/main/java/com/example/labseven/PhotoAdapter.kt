package com.example.labseven

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.BaseAdapter
import android.widget.CheckBox
import android.widget.ImageView
import android.widget.TextView

class PhotoAdapter(private val context: Context, private var photos: List<Photo>) : BaseAdapter() {

    private var isSelectionMode = false

    fun setSelectionMode(enabled: Boolean) {
        isSelectionMode = enabled
        notifyDataSetChanged()
    }

    fun updateData(newPhotos: List<Photo>) {
        photos = newPhotos
        notifyDataSetChanged()
    }

    override fun getCount(): Int = photos.size

    override fun getItem(position: Int): Any = photos[position]

    override fun getItemId(position: Int): Long = photos[position].id.toLong()

    override fun getView(position: Int, convertView: View?, parent: ViewGroup?): View {
        val view: View = convertView ?: LayoutInflater.from(context).inflate(R.layout.item_photo, parent, false)
        val photo = photos[position]

        val ivPhoto = view.findViewById<ImageView>(R.id.ivPhoto)
        val tvTitle = view.findViewById<TextView>(R.id.tvTitle)
        val cbSelect = view.findViewById<CheckBox>(R.id.cbSelect)

        ivPhoto.setImageResource(photo.resourceId)
        tvTitle.text = photo.title
        
        cbSelect.visibility = if (isSelectionMode) View.VISIBLE else View.GONE
        
        // Remove listener before setting checked state to avoid recursion/incorrect updates during recycling
        cbSelect.setOnCheckedChangeListener(null)
        cbSelect.isChecked = photo.isSelected

        // If we want the checkbox itself to be clickable and update the state:
        cbSelect.setOnCheckedChangeListener { _, isChecked ->
            photo.isSelected = isChecked
            // Note: MainActivity's UI (selection count) might not update immediately if 
            // the checkbox is clicked directly unless we have a callback.
            // But since MainActivity also handles onItemClick, it's consistent.
        }

        return view
    }
}
