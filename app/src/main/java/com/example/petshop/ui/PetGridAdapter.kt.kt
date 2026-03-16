package com.example.petshop.ui

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.cardview.widget.CardView
import androidx.recyclerview.widget.RecyclerView
import com.example.petshop.R
import com.example.petshop.model.Pet

class PetGridAdapter(
    private val pets: List<Pet>,
    private val onItemClick: (Pet) -> Unit
) : RecyclerView.Adapter<PetGridAdapter.PetViewHolder>() {

    class PetViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val cardView: CardView = itemView.findViewById(R.id.cardView)
        val imageView: ImageView = itemView.findViewById(R.id.petImage)
        val nameText: TextView = itemView.findViewById(R.id.petName)
        val priceText: TextView = itemView.findViewById(R.id.petPrice)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): PetViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_pet_grid, parent, false)
        return PetViewHolder(view)
    }

    override fun onBindViewHolder(holder: PetViewHolder, position: Int) {
        val pet = pets[position]

        // Здесь можно установить изображение (пока заглушка)
        // В реальном проекте используйте Glide или Picasso для загрузки изображений
        val imageResource = holder.itemView.context.resources.getIdentifier(
            pet.imageUrl, "drawable", holder.itemView.context.packageName
        )
        if (imageResource != 0) {
            holder.imageView.setImageResource(imageResource)
        } else {
            holder.imageView.setImageResource(android.R.drawable.ic_menu_gallery)
        }

        holder.nameText.text = pet.name
        holder.priceText.text = "${pet.price} ₽"

        holder.cardView.setOnClickListener {
            onItemClick(pet)
        }
    }

    override fun getItemCount() = pets.size
}