package com.example.petshop.data

import android.provider.BaseColumns

object PetContract {
    object PetEntry : BaseColumns {
        const val TABLE_NAME = "pets"
        const val COLUMN_NAME = "name"
        const val COLUMN_PRICE = "price"
        const val COLUMN_DESCRIPTION = "description"
        const val COLUMN_IMAGE = "image"
        const val COLUMN_CATEGORY = "category"
        const val COLUMN_TYPE = "type"
    }

    object CartEntry : BaseColumns {
        const val TABLE_NAME = "cart"
        const val COLUMN_PET_ID = "pet_id"
    }
}