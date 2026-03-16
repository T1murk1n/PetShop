package com.example.petshop

import android.content.Intent
import android.os.Bundle
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import com.example.petshop.data.PetDbHelper
import com.example.petshop.model.Pet

class ItemActivity : AppCompatActivity() {

    private lateinit var dbHelper: PetDbHelper
    private var pet: Pet? = null  // Убрали lateinit!

    // Элементы UI
    private lateinit var backButton: ImageView
    private lateinit var petImage: ImageView
    private lateinit var petName: TextView
    private lateinit var petPrice: TextView
    private lateinit var petCategory: TextView
    private lateinit var petDescription: TextView
    private lateinit var addToCartButton: TextView

    // Нижняя навигация
    private lateinit var homeTab: TextView
    private lateinit var cartTab: TextView
    private lateinit var homeIcon: ImageView
    private lateinit var cartIcon: ImageView
    private lateinit var cartCount: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_item)

        dbHelper = PetDbHelper(this)

        val petId = intent.getIntExtra("pet_id", -1)
        pet = dbHelper.getPetById(petId)

        initViews()
        setupBottomNavigation()
        setupClickListeners()
        displayPetInfo()
        updateCartCounter()
    }

    override fun onResume() {
        super.onResume()
        updateCartCounter()
    }

    private fun initViews() {
        // Верхняя панель
        backButton = findViewById(R.id.backButton)

        // Информация о товаре
        petImage = findViewById(R.id.petImage)
        petName = findViewById(R.id.petName)
        petPrice = findViewById(R.id.petPrice)
        petCategory = findViewById(R.id.petCategory)
        petDescription = findViewById(R.id.petDescription)
        addToCartButton = findViewById(R.id.addToCartButton)

        // Нижняя навигация
        homeTab = findViewById(R.id.homeTab)
        cartTab = findViewById(R.id.cartTab)
        homeIcon = findViewById(R.id.homeIcon)
        cartIcon = findViewById(R.id.cartIcon)
        cartCount = findViewById(R.id.cartCount)
    }

    private fun setupBottomNavigation() {
        val homeContainer = findViewById<LinearLayout>(R.id.homeTabContainer)
        val cartContainer = findViewById<LinearLayout>(R.id.cartTabContainer)

        // В Activity товара обе иконки неактивны (серые)
        updateBottomNavColors()

        homeContainer.setOnClickListener {
            val intent = Intent(this, MainActivity::class.java)
            intent.flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
            startActivity(intent)
            finish()
        }

        cartContainer.setOnClickListener {
            startActivity(Intent(this, CartActivity::class.java))
        }
    }

    private fun updateBottomNavColors() {
        val grayColor = ContextCompat.getColor(this, android.R.color.darker_gray)

        // В Activity товара обе иконки серые
        homeTab.setTextColor(grayColor)
        homeIcon.setColorFilter(grayColor)
        cartTab.setTextColor(grayColor)
        cartIcon.setColorFilter(grayColor)
    }

    private fun setupClickListeners() {
        backButton.setOnClickListener {
            finish()
        }

        addToCartButton.setOnClickListener {
            if (pet != null) {
                dbHelper.addToCart(pet!!.id)
                Toast.makeText(this, "${pet!!.name} добавлен в корзину", Toast.LENGTH_SHORT).show()
                updateCartCounter()
            }
        }
    }

    private fun displayPetInfo() {
        if (pet != null) {
            // Загрузка изображения (заглушка)
            val imageResource = resources.getIdentifier(
                pet!!.imageUrl, "drawable", packageName
            )
            if (imageResource != 0) {
                petImage.setImageResource(imageResource)
            } else {
                petImage.setImageResource(android.R.drawable.ic_menu_gallery)
            }

            petName.text = pet!!.name
            petPrice.text = "${String.format("%,.0f", pet!!.price)} ₽".replace(",", " ")
            petCategory.text = "${pet!!.category} • ${pet!!.type}"
            petDescription.text = pet!!.description
        } else {
            Toast.makeText(this, "Товар не найден", Toast.LENGTH_SHORT).show()
            finish()
        }
    }

    private fun updateCartCounter() {
        val cartItems = dbHelper.getCartItems()
        if (cartItems.isNotEmpty()) {
            cartCount.visibility = TextView.VISIBLE
            cartCount.text = cartItems.size.toString()
        } else {
            cartCount.visibility = TextView.GONE
        }
    }
}