package com.example.petshop.model

data class Pet(
    val id: Int,
    val name: String,
    val price: Double,
    val description: String,
    val imageUrl: String,  // Название ресурса или URL
    val category: String,  // Категория: "Млекопитающие", "Птицы", "Рыбки" и т.д.
    val type: String       // Тип: "Домашние", "Экзотические" и т.д.
)