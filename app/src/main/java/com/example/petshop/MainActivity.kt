package com.example.petshop

import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.text.Editable
import android.text.TextWatcher
import android.widget.EditText
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.petshop.data.PetDbHelper
import com.example.petshop.model.Pet
import com.example.petshop.ui.PetGridAdapter
import com.google.android.material.tabs.TabLayout
import java.util.Locale

class MainActivity : AppCompatActivity() {

    private lateinit var dbHelper: PetDbHelper
    private lateinit var recyclerView: RecyclerView
    private lateinit var searchEditText: EditText
    private lateinit var tabLayout: TabLayout
    private lateinit var homeTab: TextView
    private lateinit var cartTab: TextView
    private lateinit var homeIcon: ImageView
    private lateinit var cartIcon: ImageView
    private lateinit var emptyView: TextView
    private lateinit var cartCount: TextView  // Добавлено!

    private var allPets: List<Pet> = listOf()
    private var currentCategory = "Все"

    private val searchHandler = Handler(Looper.getMainLooper())
    private var searchRunnable: Runnable? = null
    private val searchDelayMs: Long = 500  // Переименовано без подчеркиваний

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        dbHelper = PetDbHelper(this)

        initViews()
        setupTabs()
        setupSearch()
        loadPets()

        // При возврате в MainActivity всегда показываем главную как активную
        updateBottomNavColors(isHomeSelected = true)
        updateCartCounter()
    }

    override fun onResume() {
        super.onResume()
        // При возврате в активность обновляем цвета
        updateBottomNavColors(isHomeSelected = true)
        // Обновляем счетчик корзины
        updateCartCounter()
    }

    private fun initViews() {
        recyclerView = findViewById(R.id.recyclerView)
        searchEditText = findViewById(R.id.searchEditText)
        tabLayout = findViewById(R.id.tabLayout)
        homeTab = findViewById(R.id.homeTab)
        cartTab = findViewById(R.id.cartTab)
        homeIcon = findViewById(R.id.homeIcon)
        cartIcon = findViewById(R.id.cartIcon)
        emptyView = findViewById(R.id.emptyView)
        cartCount = findViewById(R.id.cartCount)  // Инициализация!

        val layoutManager = GridLayoutManager(this, 2)
        recyclerView.layoutManager = layoutManager

        recyclerView.isScrollbarFadingEnabled = false
        recyclerView.isVerticalScrollBarEnabled = true
        recyclerView.setHasFixedSize(true)

        // Устанавливаем главную как активную
        updateBottomNavColors(isHomeSelected = true)
        updateCartCounter()
    }

    private fun setupTabs() {
        val categories = dbHelper.getCategories()

        tabLayout.addTab(tabLayout.newTab().setText("Все"))

        categories.forEach { category ->
            tabLayout.addTab(tabLayout.newTab().setText(category))
        }

        tabLayout.addOnTabSelectedListener(object : TabLayout.OnTabSelectedListener {
            override fun onTabSelected(tab: TabLayout.Tab?) {
                currentCategory = tab?.text.toString()
                filterPets()
            }
            override fun onTabUnselected(tab: TabLayout.Tab?) {}
            override fun onTabReselected(tab: TabLayout.Tab?) {}
        })

        val homeContainer = findViewById<LinearLayout>(R.id.homeTabContainer)
        val cartContainer = findViewById<LinearLayout>(R.id.cartTabContainer)

        homeContainer.setOnClickListener {
            updateBottomNavColors(isHomeSelected = true)
            // Уже на главной
        }

        cartContainer.setOnClickListener {
            updateBottomNavColors(isHomeSelected = false)
            startActivity(Intent(this, CartActivity::class.java))
        }
    }

    private fun updateBottomNavColors(isHomeSelected: Boolean) {
        val purpleColor = ContextCompat.getColor(this, R.color.purple_500)
        val grayColor = ContextCompat.getColor(this, android.R.color.darker_gray)

        if (isHomeSelected) {
            homeTab.setTextColor(purpleColor)
            homeIcon.setColorFilter(purpleColor)
            cartTab.setTextColor(grayColor)
            cartIcon.setColorFilter(grayColor)
        } else {
            homeTab.setTextColor(grayColor)
            homeIcon.setColorFilter(grayColor)
            cartTab.setTextColor(purpleColor)
            cartIcon.setColorFilter(purpleColor)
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

    private fun setupSearch() {
        searchEditText.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}

            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                searchRunnable?.let { searchHandler.removeCallbacks(it) }
            }

            override fun afterTextChanged(s: Editable?) {
                searchRunnable = Runnable {
                    filterPets()
                }
                searchHandler.postDelayed(searchRunnable!!, searchDelayMs)
            }
        })
    }

    private fun loadPets() {
        allPets = dbHelper.getAllPets()
        filterPets()
    }

    private fun filterPets() {
        val searchQuery = searchEditText.text.toString().trim().lowercase(Locale.getDefault())

        val filtered = allPets.filter { pet ->
            val matchesCategory = if (currentCategory == "Все") true
            else pet.category == currentCategory

            val matchesSearch = if (searchQuery.isEmpty()) {
                true
            } else {
                val searchWords = searchQuery.split("\\s+".toRegex()).filter { it.isNotEmpty() }

                val searchableText = (pet.name + " " + pet.description + " " +
                        pet.category + " " + pet.type).lowercase(Locale.getDefault())

                searchWords.all { word ->
                    searchableText.contains(word)
                }
            }

            matchesCategory && matchesSearch
        }

        updateRecyclerView(filtered)

        if (filtered.isEmpty()) {
            emptyView.visibility = TextView.VISIBLE
            recyclerView.visibility = RecyclerView.GONE
            emptyView.text = if (searchQuery.isNotEmpty())
                "По запросу \"$searchQuery\" ничего не найдено"
            else
                "В этой категории нет товаров"
        } else {
            emptyView.visibility = TextView.GONE
            recyclerView.visibility = RecyclerView.VISIBLE
        }
    }

    private fun updateRecyclerView(pets: List<Pet>) {
        val adapter = PetGridAdapter(pets) { pet ->
            val intent = Intent(this, ItemActivity::class.java)
            intent.putExtra("pet_id", pet.id)
            startActivity(intent)
        }
        recyclerView.adapter = adapter
    }
}