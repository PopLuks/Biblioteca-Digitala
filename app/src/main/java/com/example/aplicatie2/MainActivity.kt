package com.example.aplicatie2

import android.content.Context
import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.room.Room
import coil.compose.rememberAsyncImagePainter
import com.example.aplicatie2.data.*
import com.example.aplicatie2.ui.theme.BibliotecaDigitalaTheme
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val database = Room.databaseBuilder(
            applicationContext,
            AppDatabase::class.java, "app-database"
        ).fallbackToDestructiveMigration().build()

        val api = GoogleBooksApi.create()

        startService(Intent(this, BookService::class.java))

        setContent {
            BibliotecaDigitalaTheme {
                BookApp(api, database.reviewDao())
            }
        }
    }
}

@Composable
fun BookApp(api: GoogleBooksApi, dao: ReviewDao) {
    val viewModel: BookViewModel = viewModel(factory = BookViewModelFactory(api, dao))
    val books by viewModel.books.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()
    var query by remember { mutableStateOf("") }
    val scope = rememberCoroutineScope()
    val context = LocalContext.current

    Column(modifier = Modifier.fillMaxSize().windowInsetsPadding(WindowInsets.safeDrawing).padding(16.dp)) {
        TextField(
            value = query,
            onValueChange = { query = it },
            label = { Text("Search Books") },
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(modifier = Modifier.height(8.dp))
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Button(onClick = { viewModel.searchBooks(query) }, modifier = Modifier.weight(1f)) {
                Text("Search")
            }
            Spacer(modifier = Modifier.width(8.dp))
            Button(onClick = {
                context.getSharedPreferences("app_prefs", Context.MODE_PRIVATE).edit().putBoolean("logged_in", false).apply()
                context.startActivity(Intent(context, LoginActivity::class.java))
                (context as? ComponentActivity)?.finish()
            }) {
                Text("Logout")
            }
        }
        Spacer(modifier = Modifier.height(16.dp))
        if (isLoading) {
            CircularProgressIndicator()
        } else {
            LazyColumn {
                items(books) { book ->
                    BookItemComposable(book, viewModel, scope)
                }
            }
        }
    }
}


@Composable
fun BookItemComposable(book: BookItem, viewModel: BookViewModel, scope: kotlinx.coroutines.CoroutineScope) {
    var review by remember { mutableStateOf("") }
    var showDialog by remember { mutableStateOf(false) }
    var expanded by remember { mutableStateOf(false) }

    LaunchedEffect(book.id) {
        val rev = viewModel.getReview(book.id)
        review = rev?.reviewText ?: ""
    }

    Card(modifier = Modifier.fillMaxWidth().padding(8.dp).clickable { expanded = !expanded }) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row {
                book.volumeInfo.imageLinks?.thumbnail?.let { url ->
                    Image(
                        painter = rememberAsyncImagePainter(url),
                        contentDescription = null,
                        modifier = Modifier.size(64.dp),
                        contentScale = ContentScale.Crop
                    )
                }
                Spacer(modifier = Modifier.width(16.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(text = book.volumeInfo.title, style = MaterialTheme.typography.headlineSmall)
                    book.volumeInfo.authors?.let { Text(text = "Authors: ${it.joinToString()}") }
                    book.volumeInfo.averageRating?.let { Text(text = "Rating: $it") }
                }
            }
            if (expanded) {
                Spacer(modifier = Modifier.height(8.dp))
                book.volumeInfo.description?.let { Text(text = it) }
                if (review.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(text = "Review: $review")
                }
                Spacer(modifier = Modifier.height(8.dp))
                Button(onClick = { showDialog = true }) {
                    Text("Edit Review")
                }
            } else {
                book.volumeInfo.description?.let { Text(text = it.take(100) + "...") }
            }
        }
    }

    if (showDialog) {
        AlertDialog(
            onDismissRequest = { showDialog = false },
            title = { Text("Edit Review") },
            text = {
                TextField(
                    value = review,
                    onValueChange = { review = it },
                    label = { Text("Review") }
                )
            },
            confirmButton = {
                Button(onClick = {
                    scope.launch {
                        viewModel.saveReview(book.id, review)
                    }
                    showDialog = false
                }) {
                    Text("Save")
                }
            },
            dismissButton = {
                Button(onClick = { showDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }
}

class BookViewModelFactory(private val api: GoogleBooksApi, private val dao: ReviewDao) : androidx.lifecycle.ViewModelProvider.Factory {
    override fun <T : androidx.lifecycle.ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(BookViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return BookViewModel(api, dao) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}