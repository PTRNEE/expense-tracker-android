package com.pattarinee.smartexpensetracker.data.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.Index

/**
 * ตาราง category ใน Room
 * แทนที่ FakeDatabase.incomeCategories / expenseCategories
 *
 * [type] = "income" หรือ "expense"
 */
@Entity(
    tableName = "categories",
    indices = [Index(value = ["name", "type"], unique = true)]
)
data class CategoryEntity(

    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val name: String,
    val type: String    // income / expense
)