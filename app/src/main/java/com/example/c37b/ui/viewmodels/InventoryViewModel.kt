package com.example.c37b.ui.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.c37b.data.models.Product
import com.example.c37b.data.models.Transaction
import com.example.c37b.data.repository.InventoryRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class InventoryViewModel(private val repository: InventoryRepository = InventoryRepository()) : ViewModel() {

    val products: StateFlow<List<Product>> = repository.getProducts()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val transactions: StateFlow<List<Transaction>> = repository.getTransactions()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _uiState = MutableStateFlow<InventoryUiState>(InventoryUiState.Idle)
    val uiState: StateFlow<InventoryUiState> = _uiState

    fun addProduct(name: String, category: String, price: String, quantity: String, description: String) {
        viewModelScope.launch {
            _uiState.value = InventoryUiState.Loading
            val product = Product(
                name = name,
                category = category,
                price = price.toDoubleOrNull() ?: 0.0,
                quantity = quantity.toIntOrNull() ?: 0,
                description = description
            )
            val result = repository.addProduct(product)
            _uiState.value = if (result.isSuccess) InventoryUiState.Success("Product added") else InventoryUiState.Error(result.exceptionOrNull()?.message ?: "Error")
        }
    }

    fun updateProduct(product: Product) {
        viewModelScope.launch {
            _uiState.value = InventoryUiState.Loading
            val result = repository.updateProduct(product)
            _uiState.value = if (result.isSuccess) InventoryUiState.Success("Product updated") else InventoryUiState.Error(result.exceptionOrNull()?.message ?: "Error")
        }
    }

    fun deleteProduct(productId: String) {
        viewModelScope.launch {
            repository.deleteProduct(productId)
        }
    }

    fun adjustStock(product: Product, change: Int, type: String) {
        viewModelScope.launch {
            repository.updateStock(product.id, product.name, product.quantity, change, type)
        }
    }
    
    fun clearState() {
        _uiState.value = InventoryUiState.Idle
    }
}

sealed class InventoryUiState {
    object Idle : InventoryUiState()
    object Loading : InventoryUiState()
    data class Success(val message: String) : InventoryUiState()
    data class Error(val message: String) : InventoryUiState()
}
