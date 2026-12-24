package com.example.inkpiki.artDetails

import com.example.inkpiki.core.localization.UiText
import androidx.compose.ui.res.stringResource
import com.example.inkpiki.R
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.outlined.Image
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import coil3.compose.SubcomposeAsyncImage
import com.example.inkpiki.ui.theme.DarkPurple
import com.example.inkpiki.ui.theme.Darkviolet
import com.example.inkpiki.ui.theme.Grey


// Punto de entrada de la ruta: pide la obra a la API y decide qué mostrar
@Composable
fun ArtworkDetailScreen(
    artworkId: String,
    onNavigateBack: () -> Unit, // Ejecuta el popBackStack()
    onEdit: (String) -> Unit = {}, // Abre el formulario de editar con el id de la obra
    viewModel: DetailViewModel = hiltViewModel()
) {
    // Se pide la obra al entrar en la pantalla (y otra vez si cambia el id o si se vuelve de editarla)
    LaunchedEffect(artworkId) {
        viewModel.loadArtwork(artworkId)
    }

    val uiState by viewModel.uiState.collectAsState()
    val artwork = uiState.artwork

    // Cuando la API confirma el borrado, se vuelve atrás: la lista anterior se refresca sola
    LaunchedEffect(uiState.deleted) {
        if (uiState.deleted) onNavigateBack()
    }

    if (uiState.isLoading) {
        ArtworkStatus(onNavigateBack = onNavigateBack, isLoading = true)
    } else if (artwork != null) {
        ArtworkDetailContent(
            artwork = artwork,
            isOwner = uiState.isOwner,
            isDeleting = uiState.isDeleting,
            deleteError = uiState.deleteError,
            onNavigateBack = onNavigateBack,
            onEdit = { onEdit(artwork.id) },
            onConfirmDelete = { viewModel.deleteArtwork() }
        )
    } else {
        ArtworkStatus(
            onNavigateBack = onNavigateBack,
            message = uiState.errorMessage ?: UiText(R.string.error_art_not_found)
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ArtworkDetailContent(
    artwork: Artwork,
    isOwner: Boolean,
    isDeleting: Boolean,
    deleteError: UiText?,
    onNavigateBack: () -> Unit,
    onEdit: () -> Unit,
    onConfirmDelete: () -> Unit
) {
    var showDeleteDialog by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.art_detail), fontSize = 18.sp, fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            tint = DarkPurple,

                            contentDescription = stringResource(R.string.action_back)
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color.White,
                    titleContentColor = DarkPurple,
                    navigationIconContentColor = Darkviolet
                )
            )
        },
        containerColor = Color.White
    ) { paddingValues ->

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .verticalScroll(rememberScrollState())//Scroll vertical
        ) {
            //Imagen destacada (Cabecera)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(300.dp)
                    .padding(16.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(Color.LightGray), // Fondo mientras carga la imagen
                contentAlignment = Alignment.Center
            ) {
                // Imagen de la obra con Coil: rueda mientras carga e icono si falla
                SubcomposeAsyncImage(
                    model = artwork.imageUrl,
                    contentDescription = artwork.title,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize(),
                    loading = {
                        CircularProgressIndicator(color = Darkviolet)
                    },
                    error = {
                        Icon(
                            imageVector = Icons.Outlined.Image,
                            contentDescription = null,
                            tint = Color.Gray,
                            modifier = Modifier.size(56.dp)
                        )
                    }
                )
            }
            //Bloque de info de la obra
            Column(modifier = Modifier.padding(horizontal = 24.dp)) {
                Spacer(modifier = Modifier.height(4.dp))

                Text(// Título de obra
                    text = artwork.title,
                    color = Color.DarkGray,
                    fontSize = 28.sp,
                    fontFamily = FontFamily.Cursive,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(// Autor
                        text = stringResource(R.string.art_by, if (artwork.authorName.isBlank()) stringResource(R.string.art_unknown_author) else artwork.authorName),
                        color = Color.Black,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Medium
                    )
                }
                // Una obra puede tener hasta 5 categorías: se enseñan todas
                val categoryText = when {
                    artwork.categories.isNotEmpty() -> artwork.categories.joinToString(" · ")
                    artwork.category.isNotBlank() -> artwork.category
                    else -> stringResource(R.string.art_no_category)
                }
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = categoryText,
                    color = DarkPurple,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Medium
                )
                Spacer(modifier = Modifier.height(24.dp))
                //Descripocon
                Text(
                    text = stringResource(R.string.art_description),
                    color = Color.Black,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = artwork.description,
                    color = Color.Black,
                    fontSize = 16.sp,
                    lineHeight = 24.sp,
                    textAlign = TextAlign.Justify
                )
                // Editar y borrar solo aparecen al autor de la obra (id de la sesión = authorId)
                if (isOwner) {
                    Spacer(modifier = Modifier.height(32.dp))
                    Button(
                        onClick = onEdit,
                        enabled = !isDeleting,
                        colors = ButtonDefaults.buttonColors(containerColor = Darkviolet),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                    ) {
                        Text(stringResource(R.string.art_edit), fontSize = 16.sp)
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    OutlinedButton(
                        onClick = { showDeleteDialog = true }, // Abre el modal: todavía no borra nada
                        enabled = !isDeleting,
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = Color(0xFFD32F2F)), // Rojo error
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                    ) {
                        if (isDeleting) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(22.dp),
                                strokeWidth = 2.dp,
                                color = Color(0xFFD32F2F)
                            )
                        } else {
                            Text(stringResource(R.string.art_delete), fontSize = 16.sp)
                        }
                    }

                    if (deleteError != null) {
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = deleteError.asString(),
                            color = Color(0xFFD32F2F),
                            fontSize = 14.sp
                        )
                    }
                }
                Spacer(modifier = Modifier.height(32.dp))
            }
        }
    }
    //Dialogo modal de confirmación
    if (showDeleteDialog) {
        AlertDialog(
            onDismissRequest = { showDeleteDialog = false },
            title = {
                Text(text = stringResource(R.string.art_delete_title), fontWeight = FontWeight.Bold)
            },
            text = {
                Text(text = stringResource(R.string.art_delete_confirm, artwork.title))
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        // Solo aquí, tras confirmar, se llama a DELETE. Al terminar la pantalla vuelve atrás sola
                        showDeleteDialog = false
                        onConfirmDelete()
                    }
                ) {
                    Text(stringResource(R.string.action_delete), color = Color(0xFFD32F2F), fontWeight = FontWeight.Bold) // Texto en rojo
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { showDeleteDialog = false }
                ) {
                    Text(stringResource(R.string.action_cancel), color = Color.Black, fontWeight = FontWeight.Bold)
                }
            },
            containerColor = Color.White
        )
    }
}

// Se muestra mientras carga la obra, o con un mensaje si no existe o ha fallado la API
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ArtworkStatus(
    onNavigateBack: () -> Unit,
    isLoading: Boolean = false,
    message: UiText? = null
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.art_detail), fontSize = 18.sp, fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            tint = DarkPurple,
                            contentDescription = stringResource(R.string.action_back)
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color.White,
                    titleContentColor = DarkPurple,
                    navigationIconContentColor = Darkviolet
                )
            )
        },
        containerColor = Color.White
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues),
            contentAlignment = Alignment.Center
        ) {
            if (isLoading) {
                CircularProgressIndicator(color = Darkviolet)
            } else {
                Text(message?.asString().orEmpty(), color = Color.DarkGray, fontSize = 16.sp)
            }
        }
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
fun ArtworkDetailScreenPreview() {
    // La vista previa no tiene API, así que usa una obra de prueba
    ArtworkDetailContent(
        artwork = ArtworkMocks.all.first(),
        isOwner = true,
        isDeleting = false,
        deleteError = null,
        onNavigateBack = { /* Simula el popBackStack */ },
        onEdit = {},
        onConfirmDelete = {}
    )
}