package com.example.aplicatie2

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.aplicatie2.data.*
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class BookViewModel(private val api: GoogleBooksApi, private val dao: ReviewDao) : ViewModel() {

    private val _books = MutableStateFlow<List<BookItem>>(emptyList())
    val books: StateFlow<List<BookItem>> = _books

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading

    fun searchBooks(query: String) {
        viewModelScope.launch {
            _isLoading.value = true
            try {
                val response = api.searchBooks(query)
                _books.value = response.items ?: emptyList()
            } catch (e: Exception) {
                _books.value = emptyList()
            }
            _isLoading.value = false
        }
    }

    suspend fun getReview(bookId: String): Review? {
        return dao.getReview(bookId)
    }

    fun saveReview(bookId: String, reviewText: String) {
        viewModelScope.launch {
            dao.insertReview(Review(bookId, reviewText))
        }
    }
}

