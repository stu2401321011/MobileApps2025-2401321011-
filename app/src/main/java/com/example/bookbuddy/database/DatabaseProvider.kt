package com.example.bookbuddy.database

import android.content.Context
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import com.example.bookbuddy.database.entity.Author
import com.example.bookbuddy.database.entity.Book
import com.example.bookbuddy.database.entity.BookGenre
import com.example.bookbuddy.database.entity.BookStatus
import com.example.bookbuddy.database.entity.Genre
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

object DatabaseProvider {
    @Volatile
    private var INSTANCE: BookDatabase? = null

    fun getDatabase(context: Context): BookDatabase {
        return INSTANCE ?: synchronized(this) {
            val instance = Room.databaseBuilder(
                context.applicationContext,
                BookDatabase::class.java,
                "book_buddy_database"
            )
                .fallbackToDestructiveMigration(true)
                .addCallback(object : RoomDatabase.Callback() {
                    override fun onCreate(db: SupportSQLiteDatabase) {
                        super.onCreate(db)
                        populateDemoDataIfEmpty()
                    }

                    override fun onOpen(db: SupportSQLiteDatabase) {
                        super.onOpen(db)
                        populateDemoDataIfEmpty()
                    }
                })
                .build()
            INSTANCE = instance
            instance
        }
    }

    private fun populateDemoDataIfEmpty() {
        CoroutineScope(Dispatchers.IO).launch {
            INSTANCE?.let { database ->
                val count = database.book.getBooksCount()
                if (count == 0) {
                    // 1. Genres
                    val unassigned = Genre(subId = -1, mainId = null, name = "Unassigned")
                    val horror = Genre(subId = 1, mainId = null, name = "Horror")
                    val psychHorror = Genre(subId = 2, mainId = 1, name = "Psychological Horror")

                    database.genre.insertGenre(unassigned)
                    database.genre.insertGenre(horror)
                    database.genre.insertGenre(psychHorror)

                    // 2. Authors
                    val unknownAuthor = Author(name = "Unknown", genre = -1, magnum = null)
                    val stephenKing = Author(name = "Stephen King", genre = 1, magnum = null)
                    val shirleyJackson = Author(name = "Shirley Jackson", genre = 2, magnum = null)

                    database.author.insertAuthor(unknownAuthor)
                    database.author.insertAuthor(stephenKing)
                    database.author.insertAuthor(shirleyJackson)

                    // 3. Books
                    val b1 = Book(
                        id = 0,
                        title = "The Shining",
                        author = "Stephen King",
                        rating = 4.8,
                        review = "Chilling masterpiece of horror.",
                        status = BookStatus.READING,
                        date = System.currentTimeMillis() / (1000 * 60 * 60 * 24),
                        favourite = true,
                        imgpath = ""
                    )
                    val b2 = Book(
                        id = 0,
                        title = "IT",
                        author = "Stephen King",
                        rating = 4.9,
                        review = "Terrifying and iconic novel.",
                        status = BookStatus.FINISHED,
                        date = System.currentTimeMillis() / (1000 * 60 * 60 * 24),
                        favourite = true,
                        imgpath = ""
                    )
                    val b3 = Book(
                        id = 0,
                        title = "The Haunting of Hill House",
                        author = "Shirley Jackson",
                        rating = 4.7,
                        review = "Classic atmospheric psychological ghost story.",
                        status = BookStatus.DOWNLOADED,
                        date = System.currentTimeMillis() / (1000 * 60 * 60 * 24),
                        favourite = true,
                        imgpath = ""
                    )
                    val b4 = Book(
                        id = 0,
                        title = "We Have Always Lived in the Castle",
                        author = "Shirley Jackson",
                        rating = 4.6,
                        review = "Unsettling and brilliant gothic mystery.",
                        status = BookStatus.TBR,
                        date = System.currentTimeMillis() / (1000 * 60 * 60 * 24),
                        favourite = false,
                        imgpath = ""
                    )
                    val b5 = Book(
                        id = 0,
                        title = "Anonymous Chronicles",
                        author = "Unknown",
                        rating = 3.5,
                        review = "Mysterious manuscript.",
                        status = BookStatus.DNF,
                        date = System.currentTimeMillis() / (1000 * 60 * 60 * 24),
                        favourite = false,
                        imgpath = ""
                    )

                    val id1 = database.book.insertBook(b1).toInt()
                    database.bookGenre.insertBookGenre(BookGenre(bookId = id1, genreId = 2))

                    val id2 = database.book.insertBook(b2).toInt()
                    database.bookGenre.insertBookGenre(BookGenre(bookId = id2, genreId = 1))

                    val id3 = database.book.insertBook(b3).toInt()
                    database.bookGenre.insertBookGenre(BookGenre(bookId = id3, genreId = 2))

                    val id4 = database.book.insertBook(b4).toInt()
                    database.bookGenre.insertBookGenre(BookGenre(bookId = id4, genreId = 2))

                    val id5 = database.book.insertBook(b5).toInt()
                    database.bookGenre.insertBookGenre(BookGenre(bookId = id5, genreId = -1))
                }
            }
        }
    }
}
