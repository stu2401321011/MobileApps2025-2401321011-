package com.example.bookbuddy.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.bookbuddy.database.DatabaseProvider
import com.example.bookbuddy.database.entity.Author
import com.example.bookbuddy.database.entity.Book
import com.example.bookbuddy.database.entity.BookGenre
import com.example.bookbuddy.database.entity.Genre
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class BookViewModel(application: Application) : AndroidViewModel(application) {
    private val database = DatabaseProvider.getDatabase(application)
    private val bookDao = database.book
    private val authorDao = database.author
    private val genreDao = database.genre
    private val bookGenreDao = database.bookGenre

    val allBooks: StateFlow<List<Book>> = bookDao.getAllBooks()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allAuthors: StateFlow<List<Author>> = authorDao.getAllAuthors()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allGenres: StateFlow<List<Genre>> = genreDao.getAllGenres()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allBookGenres: StateFlow<List<BookGenre>> = bookGenreDao.getAllBookGenres()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun insertBook(book: Book, genreId: Int) {
        viewModelScope.launch {
            val authorName = book.author?.ifBlank { "Unknown" } ?: "Unknown"
            val existingAuthor = authorDao.getAuthorByName(authorName).firstOrNull()
            if (existingAuthor == null) {
                authorDao.insertAuthor(Author(name = authorName, genre = genreId, magnum = null))
            }
            val bookId = bookDao.insertBook(book.copy(author = authorName)).toInt()
            if (genreId != -1) {
                bookGenreDao.insertBookGenre(BookGenre(bookId = bookId, genreId = genreId))
            }
        }
    }

    fun updateBook(book: Book, genreId: Int) {
        viewModelScope.launch {
            val authorName = book.author?.ifBlank { "Unknown" } ?: "Unknown"
            val existingAuthor = authorDao.getAuthorByName(authorName).firstOrNull()
            if (existingAuthor == null) {
                authorDao.insertAuthor(Author(name = authorName, genre = genreId, magnum = null))
            }
            bookDao.updateBook(book.copy(author = authorName))
            if (genreId != -1) {
                bookGenreDao.insertBookGenre(BookGenre(bookId = book.id, genreId = genreId))
            }
        }
    }

    fun deleteBook(book: Book) {
        viewModelScope.launch {
            bookDao.deleteBook(book)
        }
    }

    fun insertAuthor(author: Author) {
        viewModelScope.launch {
            authorDao.insertAuthor(author)
        }
    }

    fun insertGenre(genre: Genre) {
        viewModelScope.launch {
            genreDao.insertGenre(genre)
        }
    }

    fun updateGenre(genre: Genre) {
        viewModelScope.launch {
            genreDao.updateGenre(genre)
        }
    }

    fun deleteGenre(genre: Genre) {
        viewModelScope.launch {
            genreDao.deleteGenre(genre)
        }
    }
}
