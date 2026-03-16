package com.example.petshop

import android.content.Intent
import android.os.Bundle
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.petshop.data.PetDbHelper
import com.example.petshop.model.Pet
import com.example.petshop.ui.CartAdapter

class CartActivity : AppCompatActivity() {

    private lateinit var dbHelper: PetDbHelper
    private lateinit var recyclerView: RecyclerView
    private lateinit var totalPrice: TextView
    private lateinit var checkoutButton: TextView
    private lateinit var emptyCartView: LinearLayout
    private lateinit var emptyCartIcon: ImageView
    private lateinit var homeTab: TextView
    private lateinit var cartTab: TextView
    private lateinit var homeIcon: ImageView
    private lateinit var cartIcon: ImageView
    private lateinit var cartCount: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_cart)

        dbHelper = PetDbHelper(this)

        initViews()
        setupBottomNavigation()
        loadCartItems()
    }

    private fun initViews() {
        recyclerView = findViewById(R.id.cartRecyclerView)
        totalPrice = findViewById(R.id.totalPrice)
        checkoutButton = findViewById(R.id.checkoutButton)
        emptyCartView = findViewById(R.id.emptyCartView)
        emptyCartIcon = findViewById(R.id.emptyCartIcon)
        homeTab = findViewById(R.id.homeTab)
        cartTab = findViewById(R.id.cartTab)
        homeIcon = findViewById(R.id.homeIcon)
        cartIcon = findViewById(R.id.cartIcon)
        cartCount = findViewById(R.id.cartCount)

        recyclerView.layoutManager = LinearLayoutManager(this)
        recyclerView.setHasFixedSize(true)

        // Устанавливаем серый цвет для иконки пустой корзины
        emptyCartIcon.setColorFilter(ContextCompat.getColor(this, android.R.color.darker_gray))

        // Устанавливаем активной корзину
        updateBottomNavColors(isCartSelected = true)
    }

    private fun setupBottomNavigation() {
        val homeContainer = findViewById<LinearLayout>(R.id.homeTabContainer)
        val cartContainer = findViewById<LinearLayout>(R.id.cartTabContainer)

        homeContainer.setOnClickListener {
            updateBottomNavColors(isCartSelected = false)
            finish() // Возвращаемся на главную
        }

        cartContainer.setOnClickListener {
            updateBottomNavColors(isCartSelected = true)
            // Остаемся в корзине
        }
    }

    private fun updateBottomNavColors(isCartSelected: Boolean) {
        val purpleColor = ContextCompat.getColor(this, R.color.purple_500)
        val grayColor = ContextCompat.getColor(this, android.R.color.darker_gray)

        if (isCartSelected) {
            // Корзина активна
            homeTab.setTextColor(grayColor)
            homeIcon.setColorFilter(grayColor)
            cartTab.setTextColor(purpleColor)
            cartIcon.setColorFilter(purpleColor)
        } else {
            // Главная активна
            homeTab.setTextColor(purpleColor)
            homeIcon.setColorFilter(purpleColor)
            cartTab.setTextColor(grayColor)
            cartIcon.setColorFilter(grayColor)
        }
    }

    private fun loadCartItems() {
        val cartItems = dbHelper.getCartItems()

        if (cartItems.isEmpty()) {
            showEmptyCart()
        } else {
            showCartItems(cartItems)
        }

        // Обновляем счетчик
        updateCartCounter(cartItems.size)
    }

    private fun showEmptyCart() {
        recyclerView.visibility = RecyclerView.GONE
        emptyCartView.visibility = LinearLayout.VISIBLE
        totalPrice.text = "Итого: 0 ₽"
        checkoutButton.isEnabled = false
        checkoutButton.alpha = 0.5f
    }

    private fun showCartItems(cartItems: List<Pet>) {
        recyclerView.visibility = RecyclerView.VISIBLE
        emptyCartView.visibility = LinearLayout.GONE
        checkoutButton.isEnabled = true
        checkoutButton.alpha = 1.0f

        val adapter = CartAdapter(cartItems,
            onRemoveClick = { pet ->
                removeFromCart(pet)
            },
            onItemClick = { pet ->
                val intent = Intent(this, ItemActivity::class.java)
                intent.putExtra("pet_id", pet.id)
                startActivity(intent)
            }
        )

        recyclerView.adapter = adapter

        // Подсчет общей суммы
        val total = cartItems.sumOf { it.price }
        totalPrice.text = "Итого: ${String.format("%,.0f", total)} ₽".replace(",", " ")
    }

    private fun removeFromCart(pet: Pet) {
        dbHelper.removeFromCart(pet.id)
        Toast.makeText(this, "${pet.name} удален из корзины", Toast.LENGTH_SHORT).show()
        loadCartItems() // Перезагружаем список
    }

    private fun updateCartCounter(count: Int) {
        if (count > 0) {
            cartCount.visibility = TextView.VISIBLE
            cartCount.text = count.toString()
        } else {
            cartCount.visibility = TextView.GONE
        }
    }
}