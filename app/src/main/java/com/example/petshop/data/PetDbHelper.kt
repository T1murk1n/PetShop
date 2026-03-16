package com.example.petshop.data

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import android.provider.BaseColumns
import com.example.petshop.model.Pet

class PetDbHelper(context: Context) : SQLiteOpenHelper(context, "PetShop.db", null, 2) { // Изменили версию на 2

    override fun onCreate(db: SQLiteDatabase) {
        // Создание таблицы товаров с новыми полями
        db.execSQL("CREATE TABLE ${PetContract.PetEntry.TABLE_NAME} (" +
                "${BaseColumns._ID} INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "${PetContract.PetEntry.COLUMN_NAME} TEXT, " +
                "${PetContract.PetEntry.COLUMN_PRICE} REAL, " +
                "${PetContract.PetEntry.COLUMN_DESCRIPTION} TEXT, " +
                "${PetContract.PetEntry.COLUMN_IMAGE} TEXT, " +
                "${PetContract.PetEntry.COLUMN_CATEGORY} TEXT, " +
                "${PetContract.PetEntry.COLUMN_TYPE} TEXT)")

        // Создание таблицы корзины
        db.execSQL("CREATE TABLE ${PetContract.CartEntry.TABLE_NAME} (" +
                "${BaseColumns._ID} INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "${PetContract.CartEntry.COLUMN_PET_ID} INTEGER)")

        // Добавление тестовых данных
        addSamplePets(db)
    }

    private fun addSamplePets(db: SQLiteDatabase) {
        val pets = listOf(
            arrayOf("Золотая рыбка", 500.0, "Красивая золотая рыбка для аквариума", "fish", "Рыбки", "Аквариумные"),
            arrayOf("Попугай волнистый", 3000.0, "Веселый говорящий попугай", "parrot", "Птицы", "Домашние"),
            arrayOf("Хомяк сирийский", 800.0, "Пушистый домашний хомячок", "hamster", "Млекопитающие", "Грызуны"),
            arrayOf("Котенок британский", 15000.0, "Маленький пушистый котенок", "cat", "Млекопитающие", "Кошки"),
            arrayOf("Щенок таксы", 20000.0, "Игривый щенок таксы", "dog", "Млекопитающие", "Собаки"),
            arrayOf("Морская свинка", 1200.0, "Дружелюбная морская свинка", "guinea", "Млекопитающие", "Грызуны"),
            arrayOf("Кролик", 2500.0, "Пушистый домашний кролик", "rabbit", "Млекопитающие", "Грызуны"),
            arrayOf("Шиншилла", 5000.0, "Милый пушистый зверек", "chinchilla", "Млекопитающие", "Грызуны"),
            arrayOf("Попугай Ара", 50000.0, "Крупный яркий попугай", "ara", "Птицы", "Экзотические"),
            arrayOf("Хамелеон", 8000.0, "Умеет менять цвет", "chameleon", "Рептилии", "Экзотические"),
            arrayOf("Красноухая черепаха", 3500.0, "Маленькая водная черепаха", "turtle", "Рептилии", "Водные"),
            arrayOf("Енот", 45000.0, "Очень активный и любопытный", "raccoon", "Млекопитающие", "Экзотические"),
            arrayOf("Аквариумные креветки", 300.0, "Чистильщики аквариума", "shrimp", "Рыбки", "Беспозвоночные"),
            arrayOf("Неон", 150.0, "Маленькая яркая рыбка", "neon", "Рыбки", "Аквариумные"),
            arrayOf("Гуппи", 200.0, "Неприхотливая рыбка", "guppy", "Рыбки", "Аквариумные")
        )

        pets.forEach { pet ->
            val values = ContentValues().apply {
                put(PetContract.PetEntry.COLUMN_NAME, pet[0] as String)
                put(PetContract.PetEntry.COLUMN_PRICE, pet[1] as Double)
                put(PetContract.PetEntry.COLUMN_DESCRIPTION, pet[2] as String)
                put(PetContract.PetEntry.COLUMN_IMAGE, pet[3] as String)
                put(PetContract.PetEntry.COLUMN_CATEGORY, pet[4] as String)
                put(PetContract.PetEntry.COLUMN_TYPE, pet[5] as String)
            }
            db.insert(PetContract.PetEntry.TABLE_NAME, null, values)
        }
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        db.execSQL("DROP TABLE IF EXISTS ${PetContract.PetEntry.TABLE_NAME}")
        db.execSQL("DROP TABLE IF EXISTS ${PetContract.CartEntry.TABLE_NAME}")
        onCreate(db)
    }

    fun getAllPets(): List<Pet> {
        val pets = mutableListOf<Pet>()
        val db = readableDatabase
        val cursor = db.query(
            PetContract.PetEntry.TABLE_NAME,
            null, null, null, null, null, null
        )

        while (cursor.moveToNext()) {
            pets.add(Pet(
                cursor.getInt(cursor.getColumnIndexOrThrow(BaseColumns._ID)),
                cursor.getString(cursor.getColumnIndexOrThrow(PetContract.PetEntry.COLUMN_NAME)),
                cursor.getDouble(cursor.getColumnIndexOrThrow(PetContract.PetEntry.COLUMN_PRICE)),
                cursor.getString(cursor.getColumnIndexOrThrow(PetContract.PetEntry.COLUMN_DESCRIPTION)),
                cursor.getString(cursor.getColumnIndexOrThrow(PetContract.PetEntry.COLUMN_IMAGE)),
                cursor.getString(cursor.getColumnIndexOrThrow(PetContract.PetEntry.COLUMN_CATEGORY)),
                cursor.getString(cursor.getColumnIndexOrThrow(PetContract.PetEntry.COLUMN_TYPE))
            ))
        }
        cursor.close()
        return pets
    }

    fun getPetById(id: Int): Pet? {
        val db = readableDatabase
        val cursor = db.query(
            PetContract.PetEntry.TABLE_NAME,
            null,
            "${BaseColumns._ID} = ?",
            arrayOf(id.toString()),
            null, null, null
        )

        return if (cursor.moveToFirst()) {
            Pet(
                cursor.getInt(cursor.getColumnIndexOrThrow(BaseColumns._ID)),
                cursor.getString(cursor.getColumnIndexOrThrow(PetContract.PetEntry.COLUMN_NAME)),
                cursor.getDouble(cursor.getColumnIndexOrThrow(PetContract.PetEntry.COLUMN_PRICE)),
                cursor.getString(cursor.getColumnIndexOrThrow(PetContract.PetEntry.COLUMN_DESCRIPTION)),
                cursor.getString(cursor.getColumnIndexOrThrow(PetContract.PetEntry.COLUMN_IMAGE)),
                cursor.getString(cursor.getColumnIndexOrThrow(PetContract.PetEntry.COLUMN_CATEGORY)),
                cursor.getString(cursor.getColumnIndexOrThrow(PetContract.PetEntry.COLUMN_TYPE))
            )
        } else {
            null
        }.also { cursor.close() }
    }

    fun addToCart(petId: Int) {
        val db = writableDatabase
        val values = ContentValues().apply {
            put(PetContract.CartEntry.COLUMN_PET_ID, petId)
        }
        db.insert(PetContract.CartEntry.TABLE_NAME, null, values)
    }

    fun getCartItems(): List<Pet> {
        val pets = mutableListOf<Pet>()
        val db = readableDatabase
        val query = "SELECT p.* FROM ${PetContract.PetEntry.TABLE_NAME} p " +
                "INNER JOIN ${PetContract.CartEntry.TABLE_NAME} c " +
                "ON p.${BaseColumns._ID} = c.${PetContract.CartEntry.COLUMN_PET_ID}"

        val cursor = db.rawQuery(query, null)
        while (cursor.moveToNext()) {
            pets.add(Pet(
                cursor.getInt(cursor.getColumnIndexOrThrow(BaseColumns._ID)),
                cursor.getString(cursor.getColumnIndexOrThrow(PetContract.PetEntry.COLUMN_NAME)),
                cursor.getDouble(cursor.getColumnIndexOrThrow(PetContract.PetEntry.COLUMN_PRICE)),
                cursor.getString(cursor.getColumnIndexOrThrow(PetContract.PetEntry.COLUMN_DESCRIPTION)),
                cursor.getString(cursor.getColumnIndexOrThrow(PetContract.PetEntry.COLUMN_IMAGE)),
                cursor.getString(cursor.getColumnIndexOrThrow(PetContract.PetEntry.COLUMN_CATEGORY)),
                cursor.getString(cursor.getColumnIndexOrThrow(PetContract.PetEntry.COLUMN_TYPE))
            ))
        }
        cursor.close()
        return pets
    }

    fun clearCart() {
        val db = writableDatabase
        db.delete(PetContract.CartEntry.TABLE_NAME, null, null)
    }

    fun getCategories(): List<String> {
        val categories = mutableSetOf<String>()
        getAllPets().forEach { categories.add(it.category) }
        return categories.toList().sorted()
    }

    fun getTypes(): List<String> {
        val types = mutableSetOf<String>()
        getAllPets().forEach { types.add(it.type) }
        return types.toList().sorted()
    }

    fun removeFromCart(petId: Int) {
        val db = writableDatabase
        db.delete(
            PetContract.CartEntry.TABLE_NAME,
            "${PetContract.CartEntry.COLUMN_PET_ID} = ?",
            arrayOf(petId.toString())
        )
    }
}