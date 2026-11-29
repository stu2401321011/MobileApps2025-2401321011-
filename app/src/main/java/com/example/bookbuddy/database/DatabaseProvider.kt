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
                    // 1. Modern Genres
                    val unassigned = Genre(subId = -1, mainId = null, name = "Unassigned")
                    val scifi = Genre(subId = 1, mainId = null, name = "Sci-Fi")
                    val spaceOpera = Genre(subId = 2, mainId = 1, name = "Space Opera")
                    val thriller = Genre(subId = 3, mainId = null, name = "Thriller")
                    val psychThriller = Genre(subId = 4, mainId = 3, name = "Psychological Thriller")
                    val nonFiction = Genre(subId = 5, mainId = null, name = "Non-Fiction")
                    val selfHelp = Genre(subId = 6, mainId = 5, name = "Self-Help")
                    val fiction = Genre(subId = 7, mainId = null, name = "Fiction")

                    database.genre.insertGenre(unassigned)
                    database.genre.insertGenre(scifi)
                    database.genre.insertGenre(spaceOpera)
                    database.genre.insertGenre(thriller)
                    database.genre.insertGenre(psychThriller)
                    database.genre.insertGenre(nonFiction)
                    database.genre.insertGenre(selfHelp)
                    database.genre.insertGenre(fiction)

                    // 2. Modern Authors
                    val andyWeir = Author(name = "Andy Weir", genre = 1, magnum = null)
                    val frankHerbert = Author(name = "Frank Herbert", genre = 2, magnum = null)
                    val alexMichaelides = Author(name = "Alex Michaelides", genre = 4, magnum = null)
                    val jamesClear = Author(name = "James Clear", genre = 6, magnum = null)
                    val gabrielleZevin = Author(name = "Gabrielle Zevin", genre = 7, magnum = null)

                    database.author.insertAuthor(andyWeir)
                    database.author.insertAuthor(frankHerbert)
                    database.author.insertAuthor(alexMichaelides)
                    database.author.insertAuthor(jamesClear)
                    database.author.insertAuthor(gabrielleZevin)

                    // 3. Modern Demo Books
                    val b1 = Book(
                        id = 0,
                        title = "Project Hail Mary",
                        author = "Andy Weir",
                        rating = 4.9,
                        review = "An extraordinary interstellar survival story filled with science and heart.",
                        pages = 496,
                        status = BookStatus.READING,
                        date = System.currentTimeMillis(),
                        favourite = true,
                        imgpath = ""
                    )
                    val b2 = Book(
                        id = 0,
                        title = "Dune",
                        author = "Frank Herbert",
                        rating = 4.8,
                        review = "A sweeping masterpiece of political intrigue, ecology, and epic worldbuilding.",
                        pages = 688,
                        status = BookStatus.FINISHED,
                        date = System.currentTimeMillis(),
                        favourite = true,
                        imgpath = ""
                    )
                    val b3 = Book(
                        id = 0,
                        title = "The Silent Patient",
                        author = "Alex Michaelides",
                        rating = 4.5,
                        review = "Shocking psychological thriller with an unforgettable twist.",
                        pages = 336,
                        status = BookStatus.FINISHED,
                        date = System.currentTimeMillis(),
                        favourite = true,
                        imgpath = ""
                    )
                    val b4 = Book(
                        id = 0,
                        title = "Atomic Habits",
                        author = "James Clear",
                        rating = 4.9,
                        review = "Practical guide on building good habits and breaking bad ones.",
                        pages = 320,
                        status = BookStatus.DOWNLOADED,
                        date = System.currentTimeMillis(),
                        favourite = true,
                        imgpath = ""
                    )
                    val b5 = Book(
                        id = 0,
                        title = "Tomorrow, and Tomorrow, and Tomorrow",
                        author = "Gabrielle Zevin",
                        rating = 4.7,
                        review = "A magnificent novel about identity, creativity, love, and video game design.",
                        pages = 416,
                        status = BookStatus.TBR,
                        date = System.currentTimeMillis(),
                        favourite = false,
                        imgpath = ""
                    )

                    // Insert Books & Cross-Reference Multi-Genres
                    val id1 = database.book.insertBook(b1).toInt()
                    database.bookGenre.insertBookGenre(BookGenre(bookId = id1, genreId = 1))
                    database.bookGenre.insertBookGenre(BookGenre(bookId = id1, genreId = 2))

                    val id2 = database.book.insertBook(b2).toInt()
                    database.bookGenre.insertBookGenre(BookGenre(bookId = id2, genreId = 1))
                    database.bookGenre.insertBookGenre(BookGenre(bookId = id2, genreId = 2))

                    val id3 = database.book.insertBook(b3).toInt()
                    database.bookGenre.insertBookGenre(BookGenre(bookId = id3, genreId = 3))
                    database.bookGenre.insertBookGenre(BookGenre(bookId = id3, genreId = 4))

                    val id4 = database.book.insertBook(b4).toInt()
                    database.bookGenre.insertBookGenre(BookGenre(bookId = id4, genreId = 5))
                    database.bookGenre.insertBookGenre(BookGenre(bookId = id4, genreId = 6))

                    val id5 = database.book.insertBook(b5).toInt()
                    database.bookGenre.insertBookGenre(BookGenre(bookId = id5, genreId = 7))
                }
            }
        }
    }
}
