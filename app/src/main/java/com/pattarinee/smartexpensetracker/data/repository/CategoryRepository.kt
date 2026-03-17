package com.pattarinee.smartexpensetracker.data.repository

import com.pattarinee.smartexpensetracker.data.dao.CategoryDao
import com.pattarinee.smartexpensetracker.data.entity.CategoryEntity
import kotlinx.coroutines.flow.Flow

/**
 * Repository ทำหน้าที่เป็นตัวกลางระหว่าง ViewModel กับ Dao
 * ถ้าในอนาคตเพิ่ม remote data source (Retrofit) ก็แก้ที่นี่จุดเดียว
 */
class CategoryRepository(private val categoryDao: CategoryDao) {

    fun getCategoriesByType(type: String): Flow<List<CategoryEntity>> =
        categoryDao.getCategoriesByType(type)

    suspend fun addCategory(name: String, type: String) {
        categoryDao.insertCategory(CategoryEntity(name = name, type = type))
    }

    suspend fun deleteCategory(category: CategoryEntity) {
        categoryDao.deleteCategory(category)
    }

    /** เรียกครั้งแรกเพื่อ seed default categories */
    suspend fun seedDefaults() {
        val defaults = listOf(
            // income
            CategoryEntity(name = "Salary",     type = "income"),
            CategoryEntity(name = "Freelance",  type = "income"),
            CategoryEntity(name = "Investment", type = "income"),
            CategoryEntity(name = "Gift",       type = "income"),
            // expense
            CategoryEntity(name = "Food",       type = "expense"),
            CategoryEntity(name = "Transport",  type = "expense"),
            CategoryEntity(name = "Shopping",   type = "expense"),
            CategoryEntity(name = "Health",     type = "expense"),
            CategoryEntity(name = "Education",  type = "expense"),
            CategoryEntity(name = "Entertainment", type = "expense"),
        )
        categoryDao.insertAll(defaults)
    }
}