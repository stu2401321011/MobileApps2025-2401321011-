package com.example.bookbuddy

import com.example.bookbuddy.database.entity.Author
import com.example.bookbuddy.database.entity.Book
import com.example.bookbuddy.database.entity.BookGenre
import com.example.bookbuddy.database.entity.BookStatus
import com.example.bookbuddy.database.entity.BookStatusConverter
import com.example.bookbuddy.database.entity.Chapter
import com.example.bookbuddy.database.entity.Genre
import com.example.bookbuddy.ui.formatDate
import com.example.bookbuddy.util.BookAnalyzer
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.Calendar

class UnitTest {

    // --- 1. ENTITY DATA CLASS TESTS ---

    @Test
    fun testBookEntityCreation() {
        val book = Book(
            id = 10,
            title = "Dracula",
            author = "Bram Stoker",
            rating = 4.5,
            review = "Classic vampire tale.",
            pages = 418,
            status = BookStatus.FINISHED,
            date = 1000000L,
            favourite = true,
            imgpath = "/path/cover.jpg"
        )

        assertEquals(10, book.id)
        assertEquals("Dracula", book.title)
        assertEquals("Bram Stoker", book.author)
        assertEquals(4.5, book.rating!!, 0.01)
        assertEquals("Classic vampire tale.", book.review)
        assertEquals(418, book.pages)
        assertEquals(BookStatus.FINISHED, book.status)
        assertTrue(book.favourite)
        assertEquals("/path/cover.jpg", book.imgpath)
    }

    @Test
    fun testGenreEntityCreation() {
        val mainGenre = Genre(subId = 1, mainId = null, name = "Horror")
        val subGenre = Genre(subId = 2, mainId = 1, name = "Psychological Horror")

        assertEquals(1, mainGenre.subId)
        assertNull(mainGenre.mainId)
        assertEquals("Horror", mainGenre.name)

        assertEquals(2, subGenre.subId)
        assertEquals(1, subGenre.mainId)
        assertEquals("Psychological Horror", subGenre.name)
    }

    @Test
    fun testAuthorEntityCreation() {
        val author = Author(name = "Stephen King", genre = 1, magnum = 10)

        assertEquals("Stephen King", author.name)
        assertEquals(1, author.genre)
        assertEquals(Integer.valueOf(10), author.magnum)
    }

    @Test
    fun testBookGenreEntityCreation() {
        val bookGenre = BookGenre(bookId = 5, genreId = 2)

        assertEquals(5, bookGenre.bookId)
        assertEquals(2, bookGenre.genreId)
    }

    @Test
    fun testChapterEntityCreation() {
        val chapter = Chapter(id = 1, bookId = 10, chapterNumber = 1, title = "The Arrival")

        assertEquals(1, chapter.id)
        assertEquals(10, chapter.bookId)
        assertEquals(1, chapter.chapterNumber)
        assertEquals("The Arrival", chapter.title)
    }

    // --- 2. ROOM TYPE CONVERTER TESTS ---

    @Test
    fun testBookStatusConverterFromBookStatus() {
        val converter = BookStatusConverter()

        assertEquals("downloaded", converter.fromBookStatus(BookStatus.DOWNLOADED))
        assertEquals("tbr", converter.fromBookStatus(BookStatus.TBR))
        assertEquals("reading", converter.fromBookStatus(BookStatus.READING))
        assertEquals("finished", converter.fromBookStatus(BookStatus.FINISHED))
        assertEquals("dnf", converter.fromBookStatus(BookStatus.DNF))
    }

    @Test
    fun testBookStatusConverterToBookStatus() {
        val converter = BookStatusConverter()

        assertEquals(BookStatus.DOWNLOADED, converter.toBookStatus("downloaded"))
        assertEquals(BookStatus.TBR, converter.toBookStatus("tbr"))
        assertEquals(BookStatus.READING, converter.toBookStatus("reading"))
        assertEquals(BookStatus.FINISHED, converter.toBookStatus("finished"))
        assertEquals(BookStatus.DNF, converter.toBookStatus("dnf"))
        // Test fallback for unknown value
        assertEquals(BookStatus.DOWNLOADED, converter.toBookStatus("unknown_status"))
    }

    // --- 3. FORMATTER UTILITY TESTS ---

    @Test
    fun testFormatDateZeroTimestamp() {
        val formatted = formatDate(0L)
        assertNotNull(formatted)
        assertTrue(formatted.length >= 8)
    }

    // --- 4. BOOK ANALYZER UTILITY TESTS ---

    @Test
    fun testGetAvailableYears() {
        val cal = Calendar.getInstance()
        cal.set(2025, Calendar.JANUARY, 1)
        val date2025 = cal.timeInMillis

        cal.set(2024, Calendar.JUNE, 1)
        val date2024 = cal.timeInMillis

        val books = listOf(
            Book(id = 1, title = "Book 1", date = date2025),
            Book(id = 2, title = "Book 2", date = date2024)
        )

        val years = BookAnalyzer.getAvailableYears(books)
        assertEquals(2, years.size)
        assertEquals(2025, years[0])
        assertEquals(2024, years[1])
    }

    @Test
    fun testBookAnalyzerCalculations() {
        val cal = Calendar.getInstance()
        cal.set(2026, Calendar.MARCH, 15)
        val testDate = cal.timeInMillis

        val books = listOf(
            Book(id = 1, title = "Book 1", author = "Author A", pages = 200, rating = 4.0, status = BookStatus.FINISHED, date = testDate),
            Book(id = 2, title = "Book 2", author = "Author B", pages = 300, rating = 5.0, status = BookStatus.FINISHED, date = testDate)
        )
        val genres = listOf(Genre(subId = 1, mainId = null, name = "Fiction"))
        val bookGenres = listOf(BookGenre(bookId = 1, genreId = 1), BookGenre(bookId = 2, genreId = 1))

        val analysis = BookAnalyzer.analyze(books, bookGenres, genres, 2026)

        assertEquals(2026, analysis.year)
        assertEquals(2, analysis.totalBooks)
        assertEquals(500, analysis.totalPages)
        assertEquals("Fiction", analysis.topGenre)
        assertEquals(2, analysis.uniqueAuthorsCount)
    }
}
