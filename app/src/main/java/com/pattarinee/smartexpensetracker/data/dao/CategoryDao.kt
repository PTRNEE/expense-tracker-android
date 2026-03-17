package com.pattarinee.smartexpensetracker.data.dao

import androidx.room.*
import com.pattarinee.smartexpensetracker.data.entity.CategoryEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface CategoryDao {

    /**
     * ดึง category ตาม type ("income" / "expense")
     * คืนค่าเป็น Flow เพื่อให้ UI อัปเดตอัตโนมัติเมื่อข้อมูลเปลี่ยน
     */
    @Query("SELECT * FROM categories WHERE type = :type")
    fun getCategoriesByType(type: String): Flow<List<CategoryEntity>>

    /**
     * Insert category ใหม่
     * ใช้ IGNORE เพื่อป้องกัน duplicate ถ้า name+type ซ้ำ
     */
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertCategory(category: CategoryEntity)

    @Delete
    suspend fun deleteCategory(category: CategoryEntity)

    /** ใส่ default categories ครั้งแรก — เรียกจาก DatabaseProvider */
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertAll(categories: List<CategoryEntity>)

}