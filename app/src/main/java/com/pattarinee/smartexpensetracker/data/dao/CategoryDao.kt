package com.pattarinee.smartexpensetracker.data.dao

import androidx.room.*
import com.pattarinee.smartexpensetracker.data.entity.CategoryEntity

@Dao
interface CategoryDao {

    @Query("SELECT * FROM categories WHERE type = :type")
    suspend fun getByType(type: String): List<CategoryEntity>

    @Insert
    suspend fun insert(category: CategoryEntity)
}