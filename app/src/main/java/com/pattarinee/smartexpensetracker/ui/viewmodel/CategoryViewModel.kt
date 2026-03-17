package com.pattarinee.smartexpensetracker.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.pattarinee.smartexpensetracker.data.repository.CategoryRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.launch
import com.pattarinee.smartexpensetracker.data.entity.CategoryEntity

class CategoryViewModel(private val repository: CategoryRepository) : ViewModel() {

    /** คืน Flow เพื่อให้ Compose collect ได้โดยตรง */
    fun getCategoriesByType(type: String): Flow<List<CategoryEntity>> =
        repository.getCategoriesByType(type)

    fun addCategory(name: String, type: String) {
        viewModelScope.launch {
            repository.addCategory(name, type)
        }
    }

    fun deleteCategory(category: CategoryEntity) {
        viewModelScope.launch {
            repository.deleteCategory(category)
        }
    }
}