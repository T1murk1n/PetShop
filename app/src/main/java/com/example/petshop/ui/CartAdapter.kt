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

class CartAdapter(
    private val cartItems: List<Pet>,
    private val onRemoveClick: (Pet) -> Unit,
    private val onItemClick: (Pet) -> Unit
) : RecyclerView.Adapter<CartAdapter.CartViewHolder>() {

    class CartViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val cardView: CardView = itemView.findViewById(R.id.cardView)
        val imageView: ImageView = itemView.findViewById(R.id.petImage)
        val nameText: TextView = itemView.findViewById(R.id.petName)
        val priceText: TextView = itemView.findViewById(R.id.petPrice)
        val removeButton: ImageView = itemView.findViewById(R.id.removeButton)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): CartViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_cart, parent, false)
        return CartViewHolder(view)
    }

    override fun onBindViewHolder(holder: CartViewHolder, position: Int) {
        val pet = cartItems[position]

        // Загрузка изображения (заглушка)
        val imageResource = holder.itemView.context.resources.getIdentifier(
            pet.imageUrl, "drawable", holder.itemView.context.packageName
        )
        if (imageResource != 0) {
            holder.imageView.setImageResource(imageResource)
        } else {
            holder.imageView.setImageResource(android.R.drawable.ic_menu_gallery)
        }

        holder.nameText.text = pet.name
        holder.priceText.text = "${String.format("%,.0f", pet.price)} ₽".replace(",", " ")

        holder.cardView.setOnClickListener {
            onItemClick(pet)
        }

        holder.removeButton.setOnClickListener {
            onRemoveClick(pet)
        }
    }

    override fun getItemCount() = cartItems.size
}