package com.example.bookbuddy.ui

import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import com.example.bookbuddy.database.entity.Author
import com.example.bookbuddy.database.entity.Book
import com.example.bookbuddy.database.entity.BookGenre
import com.example.bookbuddy.database.entity.BookStatus
import com.example.bookbuddy.database.entity.Genre
import com.example.bookbuddy.ui.theme.BookBuddyTheme
import com.example.bookbuddy.util.ImageUtils
import com.example.bookbuddy.viewmodel.BookViewModel
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

fun formatDate(millis: Long): String {
    val formatter = SimpleDateFormat("dd-MM-yyyy", Locale.getDefault())
    return formatter.format(Date(if (millis == 0L) System.currentTimeMillis() else millis))
}

sealed class NavDestination(val route: String, val title: String, val icon: ImageVector) {
    object Home : NavDestination("home", "Home", Icons.Default.Home)
    object Library : NavDestination("library", "Library", Icons.Default.Book)
    object TBR : NavDestination("tbr", "TBR", Icons.Default.Bookmark)
    object Reading : NavDestination("reading", "Reading", Icons.Default.MenuBook)
    object Finished : NavDestination("finished", "Finished", Icons.Default.CheckCircle)
    object DNF : NavDestination("dnf", "DNF", Icons.Default.Cancel)
    object Favourites : NavDestination("favourites", "Favourites", Icons.Default.Favorite)
    object Authors : NavDestination("authors", "Authors", Icons.Default.Person)
    object Genres : NavDestination("genres", "Genres", Icons.Default.Category)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainScreen(
    isDarkTheme: Boolean = false,
    onToggleTheme: () -> Unit = {},
    viewModel: BookViewModel = viewModel()
) {
    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
    val scope = rememberCoroutineScope()
    var currentDestination by remember { mutableStateOf<NavDestination>(NavDestination.Home) }

    val books by viewModel.allBooks.collectAsState()
    val authors by viewModel.allAuthors.collectAsState()
    val genres by viewModel.allGenres.collectAsState()
    val bookGenres by viewModel.allBookGenres.collectAsState()

    var showAddBookDialog by remember { mutableStateOf(false) }
    var selectedBookForDetail by remember { mutableStateOf<Book?>(null) }
    var editingBook by remember { mutableStateOf<Book?>(null) }
    var showAddAuthorDialog by remember { mutableStateOf(false) }
    var showAddGenreDialog by remember { mutableStateOf(false) }
    var editingGenre by remember { mutableStateOf<Genre?>(null) }

    var duplicateBookCandidate by remember { mutableStateOf<Pair<Book, Book>?>(null) }
    var duplicateAuthorCandidate by remember { mutableStateOf<String?>(null) }
    var duplicateGenreCandidate by remember { mutableStateOf<String?>(null) }

    // Phone back button handles closing detail view
    BackHandler(enabled = selectedBookForDetail != null) {
        selectedBookForDetail = null
    }

    ModalNavigationDrawer(
        drawerState = drawerState,
        drawerContent = {
            ModalDrawerSheet {
                Spacer(modifier = Modifier.height(16.dp))
                Text("BookBuddy Menu", modifier = Modifier.padding(16.dp), style = MaterialTheme.typography.titleLarge)
                HorizontalDivider()
                val destinations = listOf(
                    NavDestination.Home,
                    NavDestination.Library,
                    NavDestination.TBR,
                    NavDestination.Reading,
                    NavDestination.Finished,
                    NavDestination.DNF,
                    NavDestination.Favourites,
                    NavDestination.Authors,
                    NavDestination.Genres
                )
                destinations.forEach { destination ->
                    NavigationDrawerItem(
                        icon = { Icon(destination.icon, contentDescription = destination.title) },
                        label = { Text(destination.title) },
                        selected = currentDestination == destination,
                        onClick = {
                            currentDestination = destination
                            selectedBookForDetail = null
                            scope.launch { drawerState.close() }
                        },
                        modifier = Modifier.padding(NavigationDrawerItemDefaults.ItemPadding)
                    )
                }
            }
        }
    ) {
        Scaffold(
            topBar = {
                TopAppBar(
                    title = { Text(selectedBookForDetail?.title ?: currentDestination.title) },
                    navigationIcon = {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            IconButton(onClick = {
                                if (selectedBookForDetail != null) {
                                    selectedBookForDetail = null
                                } else {
                                    scope.launch {
                                        if (drawerState.isClosed) drawerState.open() else drawerState.close()
                                    }
                                }
                            }) {
                                Icon(
                                    if (selectedBookForDetail != null) Icons.Default.ArrowBack else Icons.Default.Menu,
                                    contentDescription = if (selectedBookForDetail != null) "Back" else "Open Menu"
                                )
                            }
                            if (selectedBookForDetail == null) {
                                IconButton(onClick = onToggleTheme) {
                                    Icon(
                                        imageVector = if (isDarkTheme) Icons.Default.WbSunny else Icons.Default.DarkMode,
                                        contentDescription = "Toggle Dark/Light Mode"
                                    )
                                }
                            }
                        }
                    },
                    actions = {
                        if (selectedBookForDetail == null) {
                            when (currentDestination) {
                                NavDestination.Authors -> {
                                    IconButton(onClick = { showAddAuthorDialog = true }) {
                                        Icon(Icons.Default.Add, contentDescription = "Add Author")
                                    }
                                }
                                NavDestination.Genres -> {
                                    IconButton(onClick = { showAddGenreDialog = true }) {
                                        Icon(Icons.Default.Add, contentDescription = "Add Genre")
                                    }
                                }
                                else -> {
                                    IconButton(onClick = { showAddBookDialog = true }) {
                                        Icon(Icons.Default.Add, contentDescription = "Add Book")
                                    }
                                }
                            }
                        } else {
                            IconButton(onClick = { editingBook = selectedBookForDetail }) {
                                Icon(Icons.Default.Edit, contentDescription = "Edit Book")
                            }
                            IconButton(onClick = {
                                selectedBookForDetail?.let { viewModel.deleteBook(it) }
                                selectedBookForDetail = null
                            }) {
                                Icon(Icons.Default.Delete, contentDescription = "Delete Book", tint = MaterialTheme.colorScheme.error)
                            }
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = MaterialTheme.colorScheme.primaryContainer,
                        titleContentColor = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                )
            }
        ) { innerPadding ->
            Box(modifier = Modifier.padding(innerPadding)) {
                if (selectedBookForDetail != null) {
                    BookDetailScreen(
                        book = selectedBookForDetail!!,
                        genres = genres,
                        bookGenres = bookGenres,
                        onEdit = { editingBook = selectedBookForDetail },
                        onDelete = {
                            viewModel.deleteBook(it)
                            selectedBookForDetail = null
                        }
                    )
                } else {
                    when (currentDestination) {
                        NavDestination.Home -> HomeScreen(
                            books = books,
                            genres = genres,
                            bookGenres = bookGenres,
                            onBookClick = { selectedBookForDetail = it },
                            onNavigateTo = { currentDestination = it }
                        )
                        NavDestination.Library -> LibraryGridScreen(
                            books = books,
                            genres = genres,
                            bookGenres = bookGenres,
                            onBookClick = { selectedBookForDetail = it }
                        )
                        NavDestination.TBR -> BooksListScreen(books = books.filter { it.status == BookStatus.TBR }, genres = genres, bookGenres = bookGenres, onBookClick = { selectedBookForDetail = it })
                        NavDestination.Reading -> BooksListScreen(books = books.filter { it.status == BookStatus.READING }, genres = genres, bookGenres = bookGenres, onBookClick = { selectedBookForDetail = it })
                        NavDestination.Finished -> BooksListScreen(books = books.filter { it.status == BookStatus.FINISHED }, genres = genres, bookGenres = bookGenres, onBookClick = { selectedBookForDetail = it })
                        NavDestination.DNF -> BooksListScreen(books = books.filter { it.status == BookStatus.DNF }, genres = genres, bookGenres = bookGenres, onBookClick = { selectedBookForDetail = it })
                        NavDestination.Favourites -> BooksListScreen(books = books.filter { it.favourite }, genres = genres, bookGenres = bookGenres, onBookClick = { selectedBookForDetail = it })
                        NavDestination.Authors -> AuthorsScreen(authors = authors, books = books, genres = genres, onShowAddAuthor = { showAddAuthorDialog = true }, onBookClick = { selectedBookForDetail = it })
                        NavDestination.Genres -> GenresScreen(genres = genres, books = books, bookGenres = bookGenres, onShowAddGenre = { showAddGenreDialog = true }, onEditGenre = { editingGenre = it }, onDeleteGenre = { viewModel.deleteGenre(it) }, onBookClick = { selectedBookForDetail = it })
                    }
                }
            }

            if (showAddBookDialog) {
                AddBookDialog(
                    authors = authors,
                    genres = genres,
                    existingBooks = books,
                    onDismiss = { showAddBookDialog = false },
                    onSaveRequest = { newBook, genreId ->
                        val existing = books.find { it.title.equals(newBook.title, ignoreCase = true) }
                        if (existing != null) {
                            duplicateBookCandidate = Pair(newBook, existing)
                        } else {
                            viewModel.insertBook(newBook, genreId)
                            showAddBookDialog = false
                        }
                    }
                )
            }

            duplicateBookCandidate?.let { (newBook, existingBook) ->
                DuplicateBookDialog(
                    newBook = newBook,
                    existingBook = existingBook,
                    onDismiss = { duplicateBookCandidate = null },
                    onConfirmSave = {
                        val genreId = genres.find { it.subId == newBook.id }?.subId ?: -1
                        viewModel.insertBook(newBook, genreId)
                        duplicateBookCandidate = null
                        showAddBookDialog = false
                    }
                )
            }

            editingBook?.let { bookToEdit ->
                EditBookDialog(
                    book = bookToEdit,
                    authors = authors,
                    genres = genres,
                    bookGenres = bookGenres,
                    onDismiss = { editingBook = null },
                    onSave = { updatedBook, genreId ->
                        viewModel.updateBook(updatedBook, genreId)
                        editingBook = null
                        selectedBookForDetail = updatedBook
                    }
                )
            }

            editingGenre?.let { genreToEdit ->
                EditGenreDialog(
                    genre = genreToEdit,
                    genres = genres,
                    onDismiss = { editingGenre = null },
                    onSave = { updatedGenre ->
                        viewModel.updateGenre(updatedGenre)
                        editingGenre = null
                    }
                )
            }

            if (showAddAuthorDialog) {
                AddAuthorDialog(
                    genres = genres,
                    existingAuthors = authors,
                    onDismiss = { showAddAuthorDialog = false },
                    onSaveRequest = { newAuthor ->
                        if (authors.any { it.name.equals(newAuthor.name, ignoreCase = true) }) {
                            duplicateAuthorCandidate = newAuthor.name
                        } else {
                            viewModel.insertAuthor(newAuthor)
                            showAddAuthorDialog = false
                        }
                    }
                )
            }

            duplicateAuthorCandidate?.let { authorName ->
                AlertDialog(
                    onDismissRequest = { duplicateAuthorCandidate = null },
                    title = { Text("Duplicate Author") },
                    text = { Text("An author named '$authorName' already exists. Are you sure you want to add/save this author again?") },
                    confirmButton = {
                        Button(onClick = {
                            viewModel.insertAuthor(Author(name = authorName, genre = -1, magnum = null))
                            duplicateAuthorCandidate = null
                            showAddAuthorDialog = false
                        }) { Text("Yes, Save") }
                    },
                    dismissButton = {
                        TextButton(onClick = { duplicateAuthorCandidate = null }) { Text("Cancel") }
                    }
                )
            }

            if (showAddGenreDialog) {
                AddGenreDialog(
                    genres = genres,
                    onDismiss = { showAddGenreDialog = false },
                    onSaveRequest = { newGenre ->
                        if (genres.any { it.name.equals(newGenre.name, ignoreCase = true) }) {
                            duplicateGenreCandidate = newGenre.name
                        } else {
                            viewModel.insertGenre(newGenre)
                            showAddGenreDialog = false
                        }
                    }
                )
            }

            duplicateGenreCandidate?.let { genreName ->
                AlertDialog(
                    onDismissRequest = { duplicateGenreCandidate = null },
                    title = { Text("Duplicate Genre") },
                    text = { Text("A genre named '$genreName' already exists. Are you sure you want to add/save this genre again?") },
                    confirmButton = {
                        Button(onClick = {
                            val newSubId = (System.currentTimeMillis() % 100000).toInt()
                            viewModel.insertGenre(Genre(subId = newSubId, mainId = null, name = genreName))
                            duplicateGenreCandidate = null
                            showAddGenreDialog = false
                        }) { Text("Yes, Save") }
                    },
                    dismissButton = {
                        TextButton(onClick = { duplicateGenreCandidate = null }) { Text("Cancel") }
                    }
                )
            }
        }
    }
}

@Composable
fun HomeScreen(
    books: List<Book>,
    genres: List<Genre>,
    bookGenres: List<BookGenre>,
    onBookClick: (Book) -> Unit,
    onNavigateTo: (NavDestination) -> Unit
) {
    val readingBooks = books.filter { it.status == BookStatus.READING }
    val tbrBooks = books.filter { it.status == BookStatus.TBR }
    val dnfBooks = books.filter { it.status == BookStatus.DNF }
    val finishedBooks = books.filter { it.status == BookStatus.FINISHED }
    val favouriteBooks = books.filter { it.favourite }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(vertical = 16.dp)
    ) {
        CarouselSection(title = "Reading", books = readingBooks, onHeaderClick = { onNavigateTo(NavDestination.Reading) }, onBookClick = onBookClick)
        CarouselSection(title = "TBR", books = tbrBooks, onHeaderClick = { onNavigateTo(NavDestination.TBR) }, onBookClick = onBookClick)
        CarouselSection(title = "Finished", books = finishedBooks, onHeaderClick = { onNavigateTo(NavDestination.Finished) }, onBookClick = onBookClick)
        CarouselSection(title = "DNF", books = dnfBooks, onHeaderClick = { onNavigateTo(NavDestination.DNF) }, onBookClick = onBookClick)
        CarouselSection(title = "Favourites", books = favouriteBooks, onHeaderClick = { onNavigateTo(NavDestination.Favourites) }, onBookClick = onBookClick)
    }
}

@Composable
fun CarouselSection(
    title: String,
    books: List<Book>,
    onHeaderClick: () -> Unit,
    onBookClick: (Book) -> Unit
) {
    if (books.isNotEmpty()) {
        Column(modifier = Modifier.padding(bottom = 20.dp)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleLarge,
                modifier = Modifier
                    .padding(horizontal = 16.dp)
                    .clickable { onHeaderClick() },
                color = MaterialTheme.colorScheme.primary
            )
            Spacer(modifier = Modifier.height(8.dp))
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                contentPadding = PaddingValues(horizontal = 16.dp)
            ) {
                items(books) { book ->
                    Column(
                        modifier = Modifier
                            .width(130.dp)
                            .clickable { onBookClick(book) }
                    ) {
                        if (book.imgpath.isNotBlank()) {
                            AsyncImage(
                                model = book.imgpath,
                                contentDescription = book.title,
                                modifier = Modifier
                                    .width(130.dp)
                                    .height(180.dp)
                                    .clip(MaterialTheme.shapes.medium),
                                contentScale = ContentScale.Crop
                            )
                        } else {
                            Box(
                                modifier = Modifier
                                    .width(130.dp)
                                    .height(180.dp)
                                    .clip(MaterialTheme.shapes.medium)
                                    .background(MaterialTheme.colorScheme.surfaceVariant),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Default.Book, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(48.dp))
                            }
                        }

                        Spacer(modifier = Modifier.height(6.dp))

                        Text(
                            text = book.title,
                            style = MaterialTheme.typography.bodyMedium,
                            maxLines = 2,
                            modifier = Modifier.fillMaxWidth()
                        )

                        Text(
                            text = book.author ?: "Unknown",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun LibraryGridScreen(books: List<Book>, genres: List<Genre>, bookGenres: List<BookGenre>, onBookClick: (Book) -> Unit) {
    var sortDescending by remember { mutableStateOf(true) }

    val libraryBooks = books.filter { it.status == BookStatus.DOWNLOADED }
    val sortedBooks = if (sortDescending) {
        libraryBooks.sortedByDescending { it.date }
    } else {
        libraryBooks.sortedBy { it.date }
    }

    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Library (${sortedBooks.size})", style = MaterialTheme.typography.titleMedium)
            TextButton(onClick = { sortDescending = !sortDescending }) {
                Text(if (sortDescending) "Newest First ▾" else "Oldest First ▴")
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        if (sortedBooks.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text("No library books found.", style = MaterialTheme.typography.bodyLarge)
            }
        } else {
            LazyVerticalGrid(
                columns = GridCells.Fixed(3),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                items(sortedBooks) { book ->
                    val genreIds = bookGenres.filter { it.bookId == book.id }.map { it.genreId }
                    val bookGenreList = genres.filter { it.subId in genreIds }
                    val genreDisplay = bookGenreList.joinToString(", ") { genre ->
                        if (genre.mainId != null && genre.mainId != 0) {
                            val parent = genres.find { it.subId == genre.mainId }
                            if (parent != null) "${genre.name} (${parent.name})" else genre.name
                        } else {
                            genre.name
                        }
                    }

                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onBookClick(book) }
                    ) {
                        if (book.imgpath.isNotBlank()) {
                            AsyncImage(
                                model = book.imgpath,
                                contentDescription = book.title,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(150.dp)
                                    .clip(MaterialTheme.shapes.medium),
                                contentScale = ContentScale.Crop
                            )
                        } else {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(150.dp)
                                    .clip(MaterialTheme.shapes.medium)
                                    .background(MaterialTheme.colorScheme.surfaceVariant),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Default.Book, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }

                        Spacer(modifier = Modifier.height(4.dp))
                        Text(book.title, style = MaterialTheme.typography.bodyMedium, maxLines = 2)
                        Text(book.author ?: "Unknown", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1)
                        if (genreDisplay.isNotBlank()) {
                            Text(genreDisplay, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary, maxLines = 1)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun BooksListScreen(books: List<Book>, genres: List<Genre>, bookGenres: List<BookGenre>, onBookClick: (Book) -> Unit) {
    var sortDescending by remember { mutableStateOf(true) }
    val sortedBooks = if (sortDescending) {
        books.sortedByDescending { it.date }
    } else {
        books.sortedBy { it.date }
    }

    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Books (${sortedBooks.size})", style = MaterialTheme.typography.titleMedium)
            TextButton(onClick = { sortDescending = !sortDescending }) {
                Text(if (sortDescending) "Newest First ▾" else "Oldest First ▴")
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        if (sortedBooks.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text("No books found in this section.", style = MaterialTheme.typography.bodyLarge)
            }
        } else {
            LazyColumn(modifier = Modifier.fillMaxSize()) {
                items(sortedBooks) { book ->
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 6.dp)
                            .clickable { onBookClick(book) },
                        elevation = CardDefaults.cardElevation(2.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp).fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            if (book.imgpath.isNotBlank()) {
                                AsyncImage(
                                    model = book.imgpath,
                                    contentDescription = book.title,
                                    modifier = Modifier.size(64.dp).clip(MaterialTheme.shapes.small),
                                    contentScale = ContentScale.Crop
                                )
                            } else {
                                Box(
                                    modifier = Modifier.size(64.dp).clip(MaterialTheme.shapes.small).background(MaterialTheme.colorScheme.surfaceVariant),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(Icons.Default.Book, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                            }

                            Spacer(modifier = Modifier.width(12.dp))

                            Column(modifier = Modifier.weight(1f)) {
                                Text(book.title, style = MaterialTheme.typography.titleMedium)
                                Text("Author: ${book.author ?: "Unknown"}", style = MaterialTheme.typography.bodyMedium)
                                Text("Status: ${book.status.value.uppercase()}", style = MaterialTheme.typography.labelMedium)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun AuthorsScreen(
    authors: List<Author>,
    books: List<Book>,
    genres: List<Genre>,
    onShowAddAuthor: () -> Unit,
    onBookClick: (Book) -> Unit
) {
    var expandedAuthorName by remember { mutableStateOf<String?>(null) }

    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Text("Authors (${authors.size})", style = MaterialTheme.typography.titleMedium)
            Button(onClick = onShowAddAuthor) { Text("Add Author") }
        }
        Spacer(modifier = Modifier.height(8.dp))
        LazyColumn(modifier = Modifier.fillMaxSize()) {
            items(authors) { author ->
                val authorBooks = books.filter { it.author.equals(author.name, ignoreCase = true) }
                val genreName = genres.find { it.subId == author.genre }?.name ?: "Unassigned"
                val isExpanded = expandedAuthorName == author.name

                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp)
                        .clickable {
                            expandedAuthorName = if (isExpanded) null else author.name
                        },
                    elevation = CardDefaults.cardElevation(2.dp)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(author.name, style = MaterialTheme.typography.titleMedium)
                                Text("Genre: $genreName | Books: ${authorBooks.size}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            Icon(
                                imageVector = if (isExpanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                                contentDescription = if (isExpanded) "Collapse" else "Expand"
                            )
                        }

                        if (isExpanded) {
                            Spacer(modifier = Modifier.height(12.dp))
                            HorizontalDivider()
                            Spacer(modifier = Modifier.height(12.dp))

                            if (authorBooks.isEmpty()) {
                                Text("No books by this author yet.", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            } else {
                                LazyVerticalGrid(
                                    columns = GridCells.Fixed(3),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp),
                                    modifier = Modifier.heightIn(max = 400.dp)
                                ) {
                                    items(authorBooks) { book ->
                                        Column(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .clickable { onBookClick(book) }
                                        ) {
                                            if (book.imgpath.isNotBlank()) {
                                                AsyncImage(
                                                    model = book.imgpath,
                                                    contentDescription = book.title,
                                                    modifier = Modifier
                                                        .fillMaxWidth()
                                                        .height(120.dp)
                                                        .clip(MaterialTheme.shapes.small),
                                                    contentScale = ContentScale.Crop
                                                )
                                            } else {
                                                Box(
                                                    modifier = Modifier
                                                        .fillMaxWidth()
                                                        .height(120.dp)
                                                        .clip(MaterialTheme.shapes.small)
                                                        .background(MaterialTheme.colorScheme.surfaceVariant),
                                                    contentAlignment = Alignment.Center
                                                ) {
                                                    Icon(Icons.Default.Book, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
                                                }
                                            }
                                            Spacer(modifier = Modifier.height(4.dp))
                                            Text(book.title, style = MaterialTheme.typography.bodySmall, maxLines = 2)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun GenresScreen(
    genres: List<Genre>,
    books: List<Book>,
    bookGenres: List<BookGenre>,
    onShowAddGenre: () -> Unit,
    onEditGenre: (Genre) -> Unit,
    onDeleteGenre: (Genre) -> Unit,
    onBookClick: (Book) -> Unit
) {
    var expandedGenreName by remember { mutableStateOf<String?>(null) }

    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Text("Genres (${genres.size})", style = MaterialTheme.typography.titleMedium)
            Button(onClick = onShowAddGenre) { Text("Add Genre") }
        }
        Spacer(modifier = Modifier.height(8.dp))
        LazyColumn(modifier = Modifier.fillMaxSize()) {
            items(genres) { genre ->
                val genreBookIds = bookGenres.filter { it.genreId == genre.subId }.map { it.bookId }
                val genreBooks = books.filter { it.id in genreBookIds }
                val parentName = if (genre.mainId != null && genre.mainId != 0) {
                    genres.find { it.subId == genre.mainId }?.name
                } else null
                val isExpanded = expandedGenreName == genre.name

                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp)
                        .clickable {
                            expandedGenreName = if (isExpanded) null else genre.name
                        },
                    elevation = CardDefaults.cardElevation(2.dp)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(genre.name, style = MaterialTheme.typography.titleMedium)
                                if (parentName != null) {
                                    Text("Main Genre: $parentName | Books: ${genreBooks.size}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.primary)
                                } else {
                                    Text("Category: Main Genre | Books: ${genreBooks.size}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                            }
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                IconButton(onClick = { onEditGenre(genre) }) {
                                    Icon(Icons.Default.Edit, contentDescription = "Edit Genre", tint = MaterialTheme.colorScheme.primary)
                                }
                                IconButton(onClick = { onDeleteGenre(genre) }) {
                                    Icon(Icons.Default.Delete, contentDescription = "Delete Genre", tint = MaterialTheme.colorScheme.error)
                                }
                                Icon(
                                    imageVector = if (isExpanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                                    contentDescription = if (isExpanded) "Collapse" else "Expand"
                                )
                            }
                        }

                        if (isExpanded) {
                            Spacer(modifier = Modifier.height(12.dp))
                            HorizontalDivider()
                            Spacer(modifier = Modifier.height(12.dp))

                            if (genreBooks.isEmpty()) {
                                Text("No books in this genre yet.", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            } else {
                                LazyVerticalGrid(
                                    columns = GridCells.Fixed(3),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp),
                                    modifier = Modifier.heightIn(max = 400.dp)
                                ) {
                                    items(genreBooks) { book ->
                                        Column(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .clickable { onBookClick(book) }
                                        ) {
                                            if (book.imgpath.isNotBlank()) {
                                                AsyncImage(
                                                    model = book.imgpath,
                                                    contentDescription = book.title,
                                                    modifier = Modifier
                                                        .fillMaxWidth()
                                                        .height(120.dp)
                                                        .clip(MaterialTheme.shapes.small),
                                                    contentScale = ContentScale.Crop
                                                )
                                            } else {
                                                Box(
                                                    modifier = Modifier
                                                        .fillMaxWidth()
                                                        .height(120.dp)
                                                        .clip(MaterialTheme.shapes.small)
                                                        .background(MaterialTheme.colorScheme.surfaceVariant),
                                                    contentAlignment = Alignment.Center
                                                ) {
                                                    Icon(Icons.Default.Book, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
                                                }
                                            }
                                            Spacer(modifier = Modifier.height(4.dp))
                                            Text(book.title, style = MaterialTheme.typography.bodySmall, maxLines = 2)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun BookDetailScreen(
    book: Book,
    genres: List<Genre>,
    bookGenres: List<BookGenre>,
    onEdit: () -> Unit,
    onDelete: (Book) -> Unit
) {
    val genreIds = bookGenres.filter { it.bookId == book.id }.map { it.genreId }
    val bookGenreList = genres.filter { it.subId in genreIds }
    val genreDisplay = bookGenreList.joinToString(", ") { genre ->
        if (genre.mainId != null && genre.mainId != 0) {
            val parent = genres.find { it.subId == genre.mainId }
            if (parent != null) "${genre.name} (${parent.name})" else genre.name
        } else {
            genre.name
        }
    }.ifBlank { "Unassigned" }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        if (book.imgpath.isNotBlank()) {
            AsyncImage(
                model = book.imgpath,
                contentDescription = book.title,
                modifier = Modifier
                    .width(180.dp)
                    .height(260.dp)
                    .clip(MaterialTheme.shapes.medium),
                contentScale = ContentScale.Crop
            )
        } else {
            Box(
                modifier = Modifier
                    .width(180.dp)
                    .height(260.dp)
                    .clip(MaterialTheme.shapes.medium)
                    .background(MaterialTheme.colorScheme.surfaceVariant),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Default.Book, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(64.dp))
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        Text(book.title, style = MaterialTheme.typography.headlineSmall, modifier = Modifier.align(Alignment.CenterHorizontally))
        Text("by ${book.author ?: "Unknown"}", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)

        Spacer(modifier = Modifier.height(12.dp))

        StarRatingDisplay(rating = book.rating)

        Spacer(modifier = Modifier.height(16.dp))

        Card(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("Genre:", style = MaterialTheme.typography.bodyMedium)
                    Text(genreDisplay, style = MaterialTheme.typography.bodyMedium)
                }
                Spacer(modifier = Modifier.height(8.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("Status:", style = MaterialTheme.typography.bodyMedium)
                    Text(book.status.value.uppercase(), style = MaterialTheme.typography.bodyMedium)
                }
                Spacer(modifier = Modifier.height(8.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text("Favourite:", style = MaterialTheme.typography.bodyMedium)
                    Icon(
                        imageVector = if (book.favourite) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                        contentDescription = if (book.favourite) "Favourite" else "Not Favourite",
                        tint = if (book.favourite) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Spacer(modifier = Modifier.height(8.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("Date Last Edited:", style = MaterialTheme.typography.bodyMedium)
                    Text(formatDate(book.date), style = MaterialTheme.typography.bodyMedium)
                }
            }
        }

        if (!book.review.isNullOrBlank()) {
            Spacer(modifier = Modifier.height(16.dp))
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("Review", style = MaterialTheme.typography.titleMedium)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(book.review, style = MaterialTheme.typography.bodyMedium)
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
            Button(onClick = onEdit, modifier = Modifier.weight(1f)) {
                Icon(Icons.Default.Edit, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text("Edit")
            }
            OutlinedButton(onClick = { onDelete(book) }, modifier = Modifier.weight(1f), colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.error)) {
                Icon(Icons.Default.Delete, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text("Delete")
            }
        }
    }
}

@Composable
fun StarRatingDisplay(rating: Double?, modifier: Modifier = Modifier) {
    val score = rating ?: 0.0
    if (score == 0.0) {
        Text("Unrated", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    } else {
        Row(modifier = modifier, verticalAlignment = Alignment.CenterVertically) {
            for (i in 1..5) {
                val icon = if (score >= i) Icons.Default.Star else Icons.Default.StarBorder
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(24.dp)
                )
            }
            Spacer(modifier = Modifier.width(8.dp))
            Text(text = "%.1f".format(score), style = MaterialTheme.typography.bodyMedium)
        }
    }
}

@Composable
fun StarRatingSelector(rating: Double, onRatingChanged: (Double) -> Unit) {
    Column {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Text("Rating: ${if (rating == 0.0) "Unrated (0 stars)" else "%.1f".format(rating)}", style = MaterialTheme.typography.bodyMedium)
            if (rating > 0.0) {
                TextButton(onClick = { onRatingChanged(0.0) }) {
                    Text("Clear (0 stars)")
                }
            }
        }
        Row(verticalAlignment = Alignment.CenterVertically) {
            for (i in 1..5) {
                IconButton(
                    onClick = {
                        val newRating = if (rating == i.toDouble()) i.toDouble() - 0.5 else i.toDouble()
                        onRatingChanged(newRating.coerceIn(0.0, 5.0))
                    },
                    modifier = Modifier.size(40.dp)
                ) {
                    val icon = if (rating >= i) Icons.Default.Star else Icons.Default.StarBorder
                    Icon(
                        imageVector = icon,
                        contentDescription = "$i stars",
                        tint = MaterialTheme.colorScheme.primary
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DatePickerField(
    dateMillis: Long,
    onDateSelected: (Long) -> Unit
) {
    var showDialog by remember { mutableStateOf(false) }
    val formattedDate = remember(dateMillis) { formatDate(dateMillis) }

    OutlinedTextField(
        value = formattedDate,
        onValueChange = {},
        readOnly = true,
        label = { Text("Date Last Edited") },
        trailingIcon = {
            IconButton(onClick = { showDialog = true }) {
                Icon(Icons.Default.DateRange, contentDescription = "Select Date")
            }
        },
        modifier = Modifier.fillMaxWidth().clickable { showDialog = true }
    )

    if (showDialog) {
        val datePickerState = rememberDatePickerState(
            initialSelectedDateMillis = if (dateMillis == 0L) System.currentTimeMillis() else dateMillis
        )
        DatePickerDialog(
            onDismissRequest = { showDialog = false },
            confirmButton = {
                TextButton(onClick = {
                    datePickerState.selectedDateMillis?.let { millis ->
                        onDateSelected(millis)
                    }
                    showDialog = false
                }) {
                    Text("OK")
                }
            },
            dismissButton = {
                TextButton(onClick = { showDialog = false }) {
                    Text("Cancel")
                }
            }
        ) {
            DatePicker(state = datePickerState)
        }
    }
}

@Composable
fun DuplicateBookDialog(
    newBook: Book,
    existingBook: Book,
    onDismiss: () -> Unit,
    onConfirmSave: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Duplicate Book Found") },
        text = {
            Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
                Text("A book titled '${existingBook.title}' by ${existingBook.author} already exists.")
                Spacer(modifier = Modifier.height(12.dp))
                if (existingBook.imgpath.isNotBlank()) {
                    AsyncImage(
                        model = existingBook.imgpath,
                        contentDescription = existingBook.title,
                        modifier = Modifier.size(100.dp).clip(MaterialTheme.shapes.small),
                        contentScale = ContentScale.Crop
                    )
                } else {
                    Box(
                        modifier = Modifier.size(100.dp).clip(MaterialTheme.shapes.small).background(MaterialTheme.colorScheme.surfaceVariant),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Default.Book, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
                Spacer(modifier = Modifier.height(12.dp))
                Text("Are you sure you want to add this book again?", style = MaterialTheme.typography.bodyMedium)
            }
        },
        confirmButton = {
            Button(onClick = onConfirmSave) { Text("Yes, Save Anyway") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddBookDialog(
    authors: List<Author>,
    genres: List<Genre>,
    existingBooks: List<Book>,
    onDismiss: () -> Unit,
    onSaveRequest: (Book, Int) -> Unit
) {
    val context = LocalContext.current
    var title by remember { mutableStateOf("") }
    var authorInput by remember { mutableStateOf("") }
    var authorExpanded by remember { mutableStateOf(false) }

    var selectedGenre by remember { mutableStateOf<Genre?>(genres.find { it.subId == 1 } ?: genres.firstOrNull()) }
    var genreExpanded by remember { mutableStateOf(false) }

    var review by remember { mutableStateOf("") }
    var rating by remember { mutableStateOf(4.0) }
    var status by remember { mutableStateOf(BookStatus.DOWNLOADED) }
    var statusExpanded by remember { mutableStateOf(false) }
    var favourite by remember { mutableStateOf(false) }
    var imagePath by remember { mutableStateOf("") }
    var dateMillis by remember { mutableStateOf(System.currentTimeMillis()) }

    val imagePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        uri?.let {
            val savedPath = ImageUtils.saveImageToInternalStorage(context, it)
            if (savedPath != null) {
                imagePath = savedPath
            }
        }
    }

    val filteredAuthors = authors.filter { it.name.contains(authorInput, ignoreCase = true) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Add New Book") },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth().verticalScroll(rememberScrollState())
            ) {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Book Title *") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )
                Spacer(modifier = Modifier.height(8.dp))

                ExposedDropdownMenuBox(
                    expanded = authorExpanded,
                    onExpandedChange = { authorExpanded = !authorExpanded },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    OutlinedTextField(
                        value = authorInput,
                        onValueChange = {
                            authorInput = it
                            authorExpanded = true
                        },
                        label = { Text("Author (Type or Select)") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = authorExpanded) },
                        modifier = Modifier.menuAnchor().fillMaxWidth(),
                        singleLine = true
                    )
                    if (filteredAuthors.isNotEmpty()) {
                        ExposedDropdownMenu(
                            expanded = authorExpanded,
                            onDismissRequest = { authorExpanded = false }
                        ) {
                            filteredAuthors.forEach { author ->
                                DropdownMenuItem(
                                    text = { Text(author.name) },
                                    onClick = {
                                        authorInput = author.name
                                        authorExpanded = false
                                    }
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                ExposedDropdownMenuBox(
                    expanded = genreExpanded,
                    onExpandedChange = { genreExpanded = !genreExpanded },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    val currentGenreLabel = selectedGenre?.let { genre ->
                        if (genre.mainId != null && genre.mainId != 0) {
                            val parent = genres.find { it.subId == genre.mainId }
                            if (parent != null) "${genre.name} (${parent.name})" else genre.name
                        } else {
                            genre.name
                        }
                    } ?: "Select Genre"

                    OutlinedTextField(
                        value = currentGenreLabel,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Genre") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = genreExpanded) },
                        modifier = Modifier.menuAnchor().fillMaxWidth()
                    )
                    ExposedDropdownMenu(
                        expanded = genreExpanded,
                        onDismissRequest = { genreExpanded = false }
                    ) {
                        genres.forEach { genre ->
                            val label = if (genre.mainId != null && genre.mainId != 0) {
                                val parent = genres.find { it.subId == genre.mainId }
                                if (parent != null) "${genre.name} (${parent.name})" else genre.name
                            } else {
                                genre.name
                            }
                            DropdownMenuItem(
                                text = { Text(label) },
                                onClick = {
                                    selectedGenre = genre
                                    genreExpanded = false
                                }
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                ExposedDropdownMenuBox(
                    expanded = statusExpanded,
                    onExpandedChange = { statusExpanded = !statusExpanded },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    OutlinedTextField(
                        value = status.value.uppercase(),
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Status") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = statusExpanded) },
                        modifier = Modifier.menuAnchor().fillMaxWidth()
                    )
                    ExposedDropdownMenu(
                        expanded = statusExpanded,
                        onDismissRequest = { statusExpanded = false }
                    ) {
                        BookStatus.entries.forEach { bookStatus ->
                            DropdownMenuItem(
                                text = { Text(bookStatus.value.uppercase()) },
                                onClick = {
                                    status = bookStatus
                                    statusExpanded = false
                                }
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                DatePickerField(dateMillis = dateMillis, onDateSelected = { dateMillis = it })

                Spacer(modifier = Modifier.height(12.dp))

                StarRatingSelector(rating = rating, onRatingChanged = { rating = it })

                Spacer(modifier = Modifier.height(8.dp))

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Checkbox(checked = favourite, onCheckedChange = { favourite = it })
                    Text("Favourite", style = MaterialTheme.typography.bodyMedium)
                }

                Spacer(modifier = Modifier.height(8.dp))

                OutlinedTextField(
                    value = review,
                    onValueChange = { review = it },
                    label = { Text("Review") },
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(12.dp))

                Button(onClick = { imagePickerLauncher.launch("image/*") }, modifier = Modifier.fillMaxWidth()) {
                    Icon(Icons.Default.Image, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(if (imagePath.isBlank()) "Select Cover Image" else "Image Saved ✓")
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (title.isNotBlank()) {
                        onSaveRequest(
                            Book(
                                id = 0,
                                title = title.trim(),
                                author = authorInput.ifBlank { "Unknown" }.trim(),
                                rating = rating,
                                review = review.ifBlank { null },
                                status = status,
                                date = dateMillis,
                                favourite = favourite,
                                imgpath = imagePath
                            ),
                            selectedGenre?.subId ?: -1
                        )
                    }
                }
            ) {
                Text("Save")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditBookDialog(
    book: Book,
    authors: List<Author>,
    genres: List<Genre>,
    bookGenres: List<BookGenre>,
    onDismiss: () -> Unit,
    onSave: (Book, Int) -> Unit
) {
    val context = LocalContext.current
    var title by remember { mutableStateOf(book.title) }
    var authorInput by remember { mutableStateOf(book.author ?: "Unknown") }
    var authorExpanded by remember { mutableStateOf(false) }

    val currentGenreId = bookGenres.find { it.bookId == book.id }?.genreId ?: -1
    var selectedGenre by remember { mutableStateOf<Genre?>(genres.find { it.subId == currentGenreId } ?: genres.firstOrNull()) }
    var genreExpanded by remember { mutableStateOf(false) }

    var review by remember { mutableStateOf(book.review ?: "") }
    var rating by remember { mutableStateOf(book.rating ?: 4.0) }
    var status by remember { mutableStateOf(book.status) }
    var statusExpanded by remember { mutableStateOf(false) }
    var favourite by remember { mutableStateOf(book.favourite) }
    var imagePath by remember { mutableStateOf(book.imgpath) }
    var dateMillis by remember { mutableStateOf(if (book.date == 0L) System.currentTimeMillis() else book.date) }

    val imagePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        uri?.let {
            val savedPath = ImageUtils.saveImageToInternalStorage(context, it)
            if (savedPath != null) {
                imagePath = savedPath
            }
        }
    }

    val filteredAuthors = authors.filter { it.name.contains(authorInput, ignoreCase = true) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Edit Book") },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth().verticalScroll(rememberScrollState())
            ) {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Book Title *") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )
                Spacer(modifier = Modifier.height(8.dp))

                ExposedDropdownMenuBox(
                    expanded = authorExpanded,
                    onExpandedChange = { authorExpanded = !authorExpanded },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    OutlinedTextField(
                        value = authorInput,
                        onValueChange = {
                            authorInput = it
                            authorExpanded = true
                        },
                        label = { Text("Author") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = authorExpanded) },
                        modifier = Modifier.menuAnchor().fillMaxWidth(),
                        singleLine = true
                    )
                    if (filteredAuthors.isNotEmpty()) {
                        ExposedDropdownMenu(
                            expanded = authorExpanded,
                            onDismissRequest = { authorExpanded = false }
                        ) {
                            filteredAuthors.forEach { author ->
                                DropdownMenuItem(
                                    text = { Text(author.name) },
                                    onClick = {
                                        authorInput = author.name
                                        authorExpanded = false
                                    }
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                ExposedDropdownMenuBox(
                    expanded = genreExpanded,
                    onExpandedChange = { genreExpanded = !genreExpanded },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    val currentGenreLabel = selectedGenre?.let { genre ->
                        if (genre.mainId != null && genre.mainId != 0) {
                            val parent = genres.find { it.subId == genre.mainId }
                            if (parent != null) "${genre.name} (${parent.name})" else genre.name
                        } else {
                            genre.name
                        }
                    } ?: "Select Genre"

                    OutlinedTextField(
                        value = currentGenreLabel,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Genre") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = genreExpanded) },
                        modifier = Modifier.menuAnchor().fillMaxWidth()
                    )
                    ExposedDropdownMenu(
                        expanded = genreExpanded,
                        onDismissRequest = { genreExpanded = false }
                    ) {
                        genres.forEach { genre ->
                            val label = if (genre.mainId != null && genre.mainId != 0) {
                                val parent = genres.find { it.subId == genre.mainId }
                                if (parent != null) "${genre.name} (${parent.name})" else genre.name
                            } else {
                                genre.name
                            }
                            DropdownMenuItem(
                                text = { Text(label) },
                                onClick = {
                                    selectedGenre = genre
                                    genreExpanded = false
                                }
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                ExposedDropdownMenuBox(
                    expanded = statusExpanded,
                    onExpandedChange = { statusExpanded = !statusExpanded },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    OutlinedTextField(
                        value = status.value.uppercase(),
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Status") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = statusExpanded) },
                        modifier = Modifier.menuAnchor().fillMaxWidth()
                    )
                    ExposedDropdownMenu(
                        expanded = statusExpanded,
                        onDismissRequest = { statusExpanded = false }
                    ) {
                        BookStatus.entries.forEach { bookStatus ->
                            DropdownMenuItem(
                                text = { Text(bookStatus.value.uppercase()) },
                                onClick = {
                                    status = bookStatus
                                    statusExpanded = false
                                }
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                DatePickerField(dateMillis = dateMillis, onDateSelected = { dateMillis = it })

                Spacer(modifier = Modifier.height(12.dp))

                StarRatingSelector(rating = rating, onRatingChanged = { rating = it })

                Spacer(modifier = Modifier.height(8.dp))

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Checkbox(checked = favourite, onCheckedChange = { favourite = it })
                    Text("Favourite", style = MaterialTheme.typography.bodyMedium)
                }

                Spacer(modifier = Modifier.height(8.dp))

                OutlinedTextField(
                    value = review,
                    onValueChange = { review = it },
                    label = { Text("Review") },
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(12.dp))

                Button(onClick = { imagePickerLauncher.launch("image/*") }, modifier = Modifier.fillMaxWidth()) {
                    Icon(Icons.Default.Image, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(if (imagePath.isBlank()) "Select Cover Image" else "Change Cover Image")
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (title.isNotBlank()) {
                        onSave(
                            book.copy(
                                title = title.trim(),
                                author = authorInput.ifBlank { "Unknown" }.trim(),
                                rating = rating,
                                review = review.ifBlank { null },
                                status = status,
                                date = dateMillis,
                                favourite = favourite,
                                imgpath = imagePath
                            ),
                            selectedGenre?.subId ?: -1
                        )
                    }
                }
            ) {
                Text("Update")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditGenreDialog(
    genre: Genre,
    genres: List<Genre>,
    onDismiss: () -> Unit,
    onSave: (Genre) -> Unit
) {
    var name by remember { mutableStateOf(genre.name) }
    var selectedParentGenre by remember { mutableStateOf<Genre?>(genres.find { it.subId == genre.mainId }) }
    var parentExpanded by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Edit Genre") },
        text = {
            Column(modifier = Modifier.fillMaxWidth()) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Genre Name *") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )
                Spacer(modifier = Modifier.height(8.dp))

                ExposedDropdownMenuBox(
                    expanded = parentExpanded,
                    onExpandedChange = { parentExpanded = !parentExpanded },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    val parentLabel = selectedParentGenre?.name ?: "None (Main Category)"
                    OutlinedTextField(
                        value = parentLabel,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Main Category / Parent Genre") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = parentExpanded) },
                        modifier = Modifier.menuAnchor().fillMaxWidth()
                    )
                    ExposedDropdownMenu(
                        expanded = parentExpanded,
                        onDismissRequest = { parentExpanded = false }
                    ) {
                        DropdownMenuItem(
                            text = { Text("None (Main Category)") },
                            onClick = {
                                selectedParentGenre = null
                                parentExpanded = false
                            }
                        )
                        genres.filter { it.subId != genre.subId }.forEach { parentCandidate ->
                            DropdownMenuItem(
                                text = { Text(parentCandidate.name) },
                                onClick = {
                                    selectedParentGenre = parentCandidate
                                    parentExpanded = false
                                }
                            )
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (name.isNotBlank()) {
                        onSave(
                            genre.copy(
                                name = name.trim(),
                                mainId = selectedParentGenre?.subId
                            )
                        )
                    }
                }
            ) {
                Text("Update")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddAuthorDialog(
    genres: List<Genre>,
    existingAuthors: List<Author>,
    onDismiss: () -> Unit,
    onSaveRequest: (Author) -> Unit
) {
    var name by remember { mutableStateOf("") }
    var selectedGenre by remember { mutableStateOf<Genre?>(genres.find { it.subId == 1 } ?: genres.firstOrNull()) }
    var genreExpanded by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Add New Author") },
        text = {
            Column(modifier = Modifier.fillMaxWidth()) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Author Name *") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )
                Spacer(modifier = Modifier.height(8.dp))

                ExposedDropdownMenuBox(
                    expanded = genreExpanded,
                    onExpandedChange = { genreExpanded = !genreExpanded },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    val genreLabel = selectedGenre?.name ?: "Select Primary Genre"
                    OutlinedTextField(
                        value = genreLabel,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Primary Genre") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = genreExpanded) },
                        modifier = Modifier.menuAnchor().fillMaxWidth()
                    )
                    ExposedDropdownMenu(
                        expanded = genreExpanded,
                        onDismissRequest = { genreExpanded = false }
                    ) {
                        genres.forEach { genre ->
                            DropdownMenuItem(
                                text = { Text(genre.name) },
                                onClick = {
                                    selectedGenre = genre
                                    genreExpanded = false
                                }
                            )
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (name.isNotBlank()) {
                        onSaveRequest(Author(name = name.trim(), genre = selectedGenre?.subId ?: -1, magnum = null))
                    }
                }
            ) {
                Text("Save")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddGenreDialog(
    genres: List<Genre>,
    onDismiss: () -> Unit,
    onSaveRequest: (Genre) -> Unit
) {
    var name by remember { mutableStateOf("") }
    var selectedParentGenre by remember { mutableStateOf<Genre?>(null) }
    var parentExpanded by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Add New Genre") },
        text = {
            Column(modifier = Modifier.fillMaxWidth()) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Genre Name *") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )
                Spacer(modifier = Modifier.height(8.dp))

                ExposedDropdownMenuBox(
                    expanded = parentExpanded,
                    onExpandedChange = { parentExpanded = !parentExpanded },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    val parentLabel = selectedParentGenre?.name ?: "None (Main Category)"
                    OutlinedTextField(
                        value = parentLabel,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Main Category / Parent Genre") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = parentExpanded) },
                        modifier = Modifier.menuAnchor().fillMaxWidth()
                    )
                    ExposedDropdownMenu(
                        expanded = parentExpanded,
                        onDismissRequest = { parentExpanded = false }
                    ) {
                        DropdownMenuItem(
                            text = { Text("None (Main Category)") },
                            onClick = {
                                selectedParentGenre = null
                                parentExpanded = false
                            }
                        )
                        genres.forEach { genre ->
                            DropdownMenuItem(
                                text = { Text(genre.name) },
                                onClick = {
                                    selectedParentGenre = genre
                                    parentExpanded = false
                                }
                            )
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (name.isNotBlank()) {
                        val newSubId = (System.currentTimeMillis() % 100000).toInt()
                        val mainId = selectedParentGenre?.subId
                        onSaveRequest(Genre(subId = newSubId, mainId = mainId, name = name.trim()))
                    }
                }
            ) {
                Text("Save")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}

@Preview(showBackground = true)
@Composable
fun MainScreenPreview() {
    BookBuddyTheme {
        Surface {
            HomeScreen(
                books = listOf(
                    Book(1, "The Shining", "Stephen King", 4.5, "Chilling masterpiece!", BookStatus.READING, 0L, true, ""),
                    Book(2, "The Haunting of Hill House", "Shirley Jackson", 4.0, "Classic ghost story.", BookStatus.DOWNLOADED, 0L, true, "")
                ),
                genres = listOf(
                    Genre(1, null, "Horror"),
                    Genre(2, 1, "Psychological Horror")
                ),
                bookGenres = emptyList(),
                onBookClick = {},
                onNavigateTo = {}
            )
        }
    }
}
