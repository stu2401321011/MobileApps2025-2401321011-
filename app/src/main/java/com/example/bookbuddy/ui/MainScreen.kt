package com.example.bookbuddy.ui

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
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
import com.example.bookbuddy.database.entity.BookStatus
import com.example.bookbuddy.database.entity.Genre
import com.example.bookbuddy.ui.theme.BookBuddyTheme
import com.example.bookbuddy.util.ImageUtils
import com.example.bookbuddy.viewmodel.BookViewModel
import kotlinx.coroutines.launch

sealed class NavDestination(val route: String, val title: String, val icon: ImageVector) {
    object AllBooks : NavDestination("all_books", "All Books", Icons.Default.Book)
    object Downloads : NavDestination("downloads", "Downloads", Icons.Default.Download)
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
fun MainScreen(viewModel: BookViewModel = viewModel()) {
    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
    val scope = rememberCoroutineScope()
    var currentDestination by remember { mutableStateOf<NavDestination>(NavDestination.AllBooks) }

    val books by viewModel.allBooks.collectAsState()
    val authors by viewModel.allAuthors.collectAsState()
    val genres by viewModel.allGenres.collectAsState()

    var showAddBookDialog by remember { mutableStateOf(false) }
    var editingBook by remember { mutableStateOf<Book?>(null) }
    var showAddAuthorDialog by remember { mutableStateOf(false) }
    var showAddGenreDialog by remember { mutableStateOf(false) }

    ModalNavigationDrawer(
        drawerState = drawerState,
        drawerContent = {
            ModalDrawerSheet {
                Spacer(modifier = Modifier.height(16.dp))
                Text("BookBuddy Menu", modifier = Modifier.padding(16.dp), style = MaterialTheme.typography.titleLarge)
                HorizontalDivider()
                val destinations = listOf(
                    NavDestination.AllBooks,
                    NavDestination.Downloads,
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
                    title = { Text(currentDestination.title) },
                    navigationIcon = {
                        IconButton(onClick = {
                            scope.launch {
                                if (drawerState.isClosed) drawerState.open() else drawerState.close()
                            }
                        }) {
                            Icon(Icons.Default.Menu, contentDescription = "Open Menu")
                        }
                    },
                    actions = {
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
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = MaterialTheme.colorScheme.primaryContainer,
                        titleContentColor = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                )
            }
        ) { innerPadding ->
            Box(modifier = Modifier.padding(innerPadding)) {
                when (currentDestination) {
                    NavDestination.AllBooks -> BooksListScreen(books = books, genres = genres, onEditBook = { editingBook = it }, onDeleteBook = { viewModel.deleteBook(it) })
                    NavDestination.Downloads -> BooksListScreen(books = books.filter { it.status == BookStatus.DOWNLOADED }, genres = genres, onEditBook = { editingBook = it }, onDeleteBook = { viewModel.deleteBook(it) })
                    NavDestination.TBR -> BooksListScreen(books = books.filter { it.status == BookStatus.TBR }, genres = genres, onEditBook = { editingBook = it }, onDeleteBook = { viewModel.deleteBook(it) })
                    NavDestination.Reading -> BooksListScreen(books = books.filter { it.status == BookStatus.READING }, genres = genres, onEditBook = { editingBook = it }, onDeleteBook = { viewModel.deleteBook(it) })
                    NavDestination.Finished -> BooksListScreen(books = books.filter { it.status == BookStatus.FINISHED }, genres = genres, onEditBook = { editingBook = it }, onDeleteBook = { viewModel.deleteBook(it) })
                    NavDestination.DNF -> BooksListScreen(books = books.filter { it.status == BookStatus.DNF }, genres = genres, onEditBook = { editingBook = it }, onDeleteBook = { viewModel.deleteBook(it) })
                    NavDestination.Favourites -> BooksListScreen(books = books.filter { it.favourite }, genres = genres, onEditBook = { editingBook = it }, onDeleteBook = { viewModel.deleteBook(it) })
                    NavDestination.Authors -> AuthorsScreen(authors = authors, genres = genres, onShowAddAuthor = { showAddAuthorDialog = true })
                    NavDestination.Genres -> GenresScreen(genres = genres, onShowAddGenre = { showAddGenreDialog = true })
                }
            }

            if (showAddBookDialog) {
                AddBookDialog(
                    authors = authors,
                    genres = genres,
                    onDismiss = { showAddBookDialog = false },
                    onSave = { newBook ->
                        viewModel.insertBook(newBook)
                        showAddBookDialog = false
                    }
                )
            }

            editingBook?.let { bookToEdit ->
                EditBookDialog(
                    book = bookToEdit,
                    authors = authors,
                    genres = genres,
                    onDismiss = { editingBook = null },
                    onSave = { updatedBook ->
                        viewModel.updateBook(updatedBook)
                        editingBook = null
                    }
                )
            }

            if (showAddAuthorDialog) {
                AddAuthorDialog(
                    genres = genres,
                    onDismiss = { showAddAuthorDialog = false },
                    onSave = { newAuthor ->
                        viewModel.insertAuthor(newAuthor)
                        showAddAuthorDialog = false
                    }
                )
            }

            if (showAddGenreDialog) {
                AddGenreDialog(
                    genres = genres,
                    onDismiss = { showAddGenreDialog = false },
                    onSave = { newGenre ->
                        viewModel.insertGenre(newGenre)
                        showAddGenreDialog = false
                    }
                )
            }
        }
    }
}

@Composable
fun BooksListScreen(
    books: List<Book>,
    genres: List<Genre>,
    onEditBook: (Book) -> Unit,
    onDeleteBook: (Book) -> Unit
) {
    if (books.isEmpty()) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text("No books found in this section.", style = MaterialTheme.typography.bodyLarge)
        }
    } else {
        LazyColumn(modifier = Modifier.fillMaxSize().padding(16.dp)) {
            items(books) { book ->
                val genreObj = genres.find { it.subId == book.genre }
                val genreDisplay = genreObj?.let { genre ->
                    if (genre.mainId != null && genre.mainId != 0) {
                        val mainObj = genres.find { it.subId == genre.mainId }
                        if (mainObj != null) "${genre.name} (${mainObj.name})" else genre.name
                    } else {
                        genre.name
                    }
                } ?: "Unassigned"

                Card(
                    modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp),
                    elevation = CardDefaults.cardElevation(4.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp).fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        if (book.imgpath.isNotBlank()) {
                            AsyncImage(
                                model = book.imgpath,
                                contentDescription = book.title,
                                modifier = Modifier.size(72.dp).clip(MaterialTheme.shapes.small),
                                contentScale = ContentScale.Crop
                            )
                        } else {
                            Box(
                                modifier = Modifier.size(72.dp).clip(MaterialTheme.shapes.small).background(MaterialTheme.colorScheme.surfaceVariant),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Default.Book, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }

                        Spacer(modifier = Modifier.width(12.dp))

                        Column(modifier = Modifier.weight(1f)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(book.title, style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f))
                                if (book.favourite) {
                                    Icon(Icons.Default.Favorite, contentDescription = "Favourite", tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
                                }
                            }
                            Text("Author: ${book.author ?: "Unknown"}", style = MaterialTheme.typography.bodyMedium)
                            Text("Genre: $genreDisplay", style = MaterialTheme.typography.bodySmall)
                            Text("Status: ${book.status.value.uppercase()}", style = MaterialTheme.typography.labelMedium)
                            if (book.rating != null) {
                                Text("Rating: ${book.rating} / 5", style = MaterialTheme.typography.bodySmall)
                            }
                        }

                        Row {
                            IconButton(onClick = { onEditBook(book) }) {
                                Icon(Icons.Default.Edit, contentDescription = "Edit Book", tint = MaterialTheme.colorScheme.primary)
                            }
                            IconButton(onClick = { onDeleteBook(book) }) {
                                Icon(Icons.Default.Delete, contentDescription = "Delete Book", tint = MaterialTheme.colorScheme.error)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun AuthorsScreen(authors: List<Author>, genres: List<Genre>, onShowAddAuthor: () -> Unit) {
    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Text("Authors (${authors.size})", style = MaterialTheme.typography.titleMedium)
            Button(onClick = onShowAddAuthor) { Text("Add Author") }
        }
        Spacer(modifier = Modifier.height(8.dp))
        LazyColumn {
            items(authors) { author ->
                val genreName = genres.find { it.subId == author.genre }?.name ?: "Unassigned"
                Card(modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text(author.name, style = MaterialTheme.typography.titleMedium)
                        Text("Genre: $genreName", style = MaterialTheme.typography.bodySmall)
                    }
                }
            }
        }
    }
}

@Composable
fun GenresScreen(genres: List<Genre>, onShowAddGenre: () -> Unit) {
    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Text("Genres (${genres.size})", style = MaterialTheme.typography.titleMedium)
            Button(onClick = onShowAddGenre) { Text("Add Genre") }
        }
        Spacer(modifier = Modifier.height(8.dp))
        LazyColumn {
            items(genres) { genre ->
                val parentName = if (genre.mainId != null && genre.mainId != 0) {
                    genres.find { it.subId == genre.mainId }?.name
                } else null

                Card(modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text(genre.name, style = MaterialTheme.typography.titleMedium)
                        if (parentName != null) {
                            Text("Main Genre: $parentName", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.primary)
                        } else {
                            Text("Category: Main Genre", style = MaterialTheme.typography.bodySmall)
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddBookDialog(
    authors: List<Author>,
    genres: List<Genre>,
    onDismiss: () -> Unit,
    onSave: (Book) -> Unit
) {
    val context = LocalContext.current
    var title by remember { mutableStateOf("") }
    var authorInput by remember { mutableStateOf("") }
    var authorExpanded by remember { mutableStateOf(false) }

    var selectedGenre by remember { mutableStateOf<Genre?>(genres.find { it.subId == 1 } ?: genres.firstOrNull()) }
    var genreExpanded by remember { mutableStateOf(false) }

    var review by remember { mutableStateOf("") }
    var ratingStr by remember { mutableStateOf("") }
    var status by remember { mutableStateOf(BookStatus.DOWNLOADED) }
    var statusExpanded by remember { mutableStateOf(false) }
    var favourite by remember { mutableStateOf(false) }
    var imagePath by remember { mutableStateOf("") }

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

                Row(modifier = Modifier.fillMaxWidth()) {
                    OutlinedTextField(
                        value = ratingStr,
                        onValueChange = { ratingStr = it },
                        label = { Text("Rating (0-5)") },
                        modifier = Modifier.weight(1f),
                        singleLine = true
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.weight(1f).padding(top = 8.dp)
                    ) {
                        Checkbox(checked = favourite, onCheckedChange = { favourite = it })
                        Text("Favourite", style = MaterialTheme.typography.bodyMedium)
                    }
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
                        val rating = ratingStr.toDoubleOrNull()
                        onSave(
                            Book(
                                id = 0,
                                title = title.trim(),
                                author = authorInput.ifBlank { "Unknown" }.trim(),
                                genre = selectedGenre?.subId ?: -1,
                                rating = rating,
                                review = review.ifBlank { null },
                                status = status,
                                date = System.currentTimeMillis() / (1000 * 60 * 60 * 24),
                                favourite = favourite,
                                imgpath = imagePath
                            )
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
    onDismiss: () -> Unit,
    onSave: (Book) -> Unit
) {
    val context = LocalContext.current
    var title by remember { mutableStateOf(book.title) }
    var authorInput by remember { mutableStateOf(book.author ?: "Unknown") }
    var authorExpanded by remember { mutableStateOf(false) }

    var selectedGenre by remember { mutableStateOf<Genre?>(genres.find { it.subId == book.genre } ?: genres.firstOrNull()) }
    var genreExpanded by remember { mutableStateOf(false) }

    var review by remember { mutableStateOf(book.review ?: "") }
    var ratingStr by remember { mutableStateOf(book.rating?.toString() ?: "") }
    var status by remember { mutableStateOf(book.status) }
    var statusExpanded by remember { mutableStateOf(false) }
    var favourite by remember { mutableStateOf(book.favourite) }
    var imagePath by remember { mutableStateOf(book.imgpath) }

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

                Row(modifier = Modifier.fillMaxWidth()) {
                    OutlinedTextField(
                        value = ratingStr,
                        onValueChange = { ratingStr = it },
                        label = { Text("Rating (0-5)") },
                        modifier = Modifier.weight(1f),
                        singleLine = true
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.weight(1f).padding(top = 8.dp)
                    ) {
                        Checkbox(checked = favourite, onCheckedChange = { favourite = it })
                        Text("Favourite", style = MaterialTheme.typography.bodyMedium)
                    }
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
                        val rating = ratingStr.toDoubleOrNull()
                        onSave(
                            book.copy(
                                title = title.trim(),
                                author = authorInput.ifBlank { "Unknown" }.trim(),
                                genre = selectedGenre?.subId ?: -1,
                                rating = rating,
                                review = review.ifBlank { null },
                                status = status,
                                favourite = favourite,
                                imgpath = imagePath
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
    onDismiss: () -> Unit,
    onSave: (Author) -> Unit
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
                        onSave(Author(name = name.trim(), genre = selectedGenre?.subId ?: -1, magnum = null))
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
    onSave: (Genre) -> Unit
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
                        onSave(Genre(subId = newSubId, mainId = mainId, name = name.trim()))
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
            BooksListScreen(
                books = listOf(
                    Book(1, "The Shining", "Stephen King", 2, 4.8, "Chilling masterpiece!", BookStatus.READING, 0L, true, ""),
                    Book(2, "The Haunting of Hill House", "Shirley Jackson", 2, 4.7, "Classic ghost story.", BookStatus.DOWNLOADED, 0L, true, "")
                ),
                genres = listOf(
                    Genre(1, null, "Horror"),
                    Genre(2, 1, "Psychological Horror")
                ),
                onEditBook = {},
                onDeleteBook = {}
            )
        }
    }
}
