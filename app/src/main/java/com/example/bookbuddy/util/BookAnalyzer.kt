package com.example.bookbuddy.util

import com.example.bookbuddy.database.entity.Book
import com.example.bookbuddy.database.entity.BookGenre
import com.example.bookbuddy.database.entity.BookStatus
import com.example.bookbuddy.database.entity.Genre
import java.text.DateFormatSymbols
import java.util.Calendar
import java.util.Date

data class MonthlyData(
    val monthNum: Int,
    val monthName: String,
    val booksRead: Int,
    val pagesRead: Int,
    val topGenre: String
)

data class GenreCount(
    val genreName: String,
    val count: Int
)

data class GenreRating(
    val genreName: String,
    val averageRating: Double,
    val totalRatedBooks: Int
)

data class YearAnalysis(
    val year: Int,
    val totalBooks: Int,
    val totalPages: Int,
    val topGenre: String,
    val monthlyData: List<MonthlyData>,
    val genreDistribution: List<GenreCount>,
    val averagePagesPerDay: Double,
    val uniqueAuthorsCount: Int,
    val booksPerAuthor: Double,
    val finishedCount: Int,
    val dnfCount: Int,
    val completionPercentage: Double,
    val genreRatings: List<GenreRating>
)

object BookAnalyzer {
    private fun findTopGenreName(genreCounts: Map<Genre, Int>): String {
        if (genreCounts.isEmpty()) return "None"
        val maxCount = genreCounts.values.maxOrNull() ?: return "None"
        val topGenres = genreCounts.filter { it.value == maxCount }.keys
        val mainGenre = topGenres.find { it.mainId == null || it.mainId == 0 }
        return (mainGenre ?: topGenres.first()).name
    }

    fun analyze(books: List<Book>, bookGenres: List<BookGenre>, genres: List<Genre>, year: Int): YearAnalysis {
        val cal = Calendar.getInstance()

        val yearBooks = books.filter { book ->
            cal.time = Date(if (book.date == 0L) System.currentTimeMillis() else book.date)
            cal.get(Calendar.YEAR) == year
        }

        val totalBooks = yearBooks.size
        val totalPages = yearBooks.sumOf { it.pages }

        val yearGenreCounts = mutableMapOf<Genre, Int>()
        val yearGenreDisplayList = mutableListOf<String>()
        for (book in yearBooks) {
            val gIds = bookGenres.filter { it.bookId == book.id }.map { it.genreId }
            val gList = genres.filter { it.subId in gIds }
            for (g in gList) {
                yearGenreCounts[g] = (yearGenreCounts[g] ?: 0) + 1
                val gName = if (g.mainId != null && g.mainId != 0) {
                    genres.find { it.subId == g.mainId }?.name ?: g.name
                } else {
                    g.name
                }
                yearGenreDisplayList.add(gName)
            }
        }

        val topYearGenre = findTopGenreName(yearGenreCounts)
        val genreDistribution = yearGenreDisplayList.groupingBy { it }.eachCount()
            .map { GenreCount(it.key, it.value) }
            .sortedByDescending { it.count }

        val monthNames = DateFormatSymbols().months

        val monthlyData = (1..12).map { mNum ->
            val monthBooks = yearBooks.filter { book ->
                cal.time = Date(if (book.date == 0L) System.currentTimeMillis() else book.date)
                cal.get(Calendar.MONTH) + 1 == mNum
            }
            val bCount = monthBooks.size
            val pCount = monthBooks.sumOf { it.pages }

            val mGenreCounts = mutableMapOf<Genre, Int>()
            for (book in monthBooks) {
                val gIds = bookGenres.filter { it.bookId == book.id }.map { it.genreId }
                val gList = genres.filter { it.subId in gIds }
                for (g in gList) {
                    mGenreCounts[g] = (mGenreCounts[g] ?: 0) + 1
                }
            }
            val mTopGenre = findTopGenreName(mGenreCounts)

            val mName = monthNames.getOrNull(mNum - 1) ?: "Month $mNum"
            MonthlyData(mNum, mName, bCount, pCount, mTopGenre)
        }

        // 1. Reading Velocity
        val daysInYear = if (year == Calendar.getInstance().get(Calendar.YEAR)) {
            Calendar.getInstance().get(Calendar.DAY_OF_YEAR).coerceAtLeast(1)
        } else {
            365
        }
        val averagePagesPerDay = totalPages.toDouble() / daysInYear.toDouble()

        // 2. Author Diversity
        val uniqueAuthors = yearBooks.mapNotNull { it.author?.ifBlank { "Unknown" } }.distinct()
        val uniqueAuthorsCount = uniqueAuthors.size
        val booksPerAuthor = if (uniqueAuthorsCount > 0) totalBooks.toDouble() / uniqueAuthorsCount.toDouble() else 0.0

        // 3. Completion vs DNF
        val finishedCount = yearBooks.count { it.status == BookStatus.FINISHED || it.status == BookStatus.READING || it.status == BookStatus.DOWNLOADED }
        val dnfCount = yearBooks.count { it.status == BookStatus.DNF }
        val totalTracked = finishedCount + dnfCount
        val completionPercentage = if (totalTracked > 0) (finishedCount.toDouble() / totalTracked.toDouble()) * 100.0 else 0.0

        // 4. Genre Rating Correlation (exclude unrated / 0 star books)
        val genreRatingsMap = mutableMapOf<String, MutableList<Double>>()
        for (book in yearBooks) {
            val r = book.rating ?: continue
            if (r <= 0.0) continue // Exclude 0 stars / unrated books
            val gIds = bookGenres.filter { it.bookId == book.id }.map { it.genreId }
            val gList = genres.filter { it.subId in gIds }
            for (g in gList) {
                val gName = if (g.mainId != null && g.mainId != 0) {
                    genres.find { it.subId == g.mainId }?.name ?: g.name
                } else {
                    g.name
                }
                genreRatingsMap.getOrPut(gName) { mutableListOf() }.add(r)
            }
        }
        val genreRatings = genreRatingsMap.map { (gName, ratings) ->
            GenreRating(gName, ratings.average(), ratings.size)
        }.sortedByDescending { it.averageRating }

        return YearAnalysis(
            year = year,
            totalBooks = totalBooks,
            totalPages = totalPages,
            topGenre = topYearGenre,
            monthlyData = monthlyData,
            genreDistribution = genreDistribution,
            averagePagesPerDay = averagePagesPerDay,
            uniqueAuthorsCount = uniqueAuthorsCount,
            booksPerAuthor = booksPerAuthor,
            finishedCount = finishedCount,
            dnfCount = dnfCount,
            completionPercentage = completionPercentage,
            genreRatings = genreRatings
        )
    }

    fun getAvailableYears(books: List<Book>): List<Int> {
        val cal = Calendar.getInstance()
        val years = books.map { book ->
            cal.time = Date(if (book.date == 0L) System.currentTimeMillis() else book.date)
            cal.get(Calendar.YEAR)
        }.distinct().sortedDescending()
        return if (years.isEmpty()) listOf(Calendar.getInstance().get(Calendar.YEAR)) else years
    }
}
