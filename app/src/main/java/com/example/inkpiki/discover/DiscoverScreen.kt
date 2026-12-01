package com.example.inkpiki.discover

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.inkpiki.ui.components.ArtworkCard
import com.example.inkpiki.ui.components.InkPixiBottomNavigation
import com.example.inkpiki.ui.components.InkPixiSearchBar
import com.example.inkpiki.ui.theme.InkPikiTheme

@Composable
fun DiscoverScreen(
    viewModel: DiscoverViewModel = remember { DiscoverViewModel() },
    onNavigateToHome: () -> Unit,
    onNavigateToProfile: () -> Unit,
    onArtworkClick: (String) -> Unit = {}
) {
    val artworks = viewModel.artworks

    Scaffold(
        // topBar = { HomeTopBar(onProfileClick = onNavigateToProfile) }, // quitado provisionalmente, igual que en Home y Perfil
        bottomBar = {
            InkPixiBottomNavigation(
                currentRoute = "explore",
                onNavigateHome = onNavigateToHome,
                onNavigateExplore = { }, // ya estamos en Explorar
                onNavigateProfile = onNavigateToProfile
            )
        }
    ) { paddingValues ->
        // Cuadrícula de 2 columnas, igual que en Home
        LazyVerticalGrid(
            columns = GridCells.Fixed(2),
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .background(MaterialTheme.colorScheme.background),
            contentPadding = PaddingValues(start = 24.dp, end = 24.dp, bottom = 24.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // 1) Título y barra de búsqueda ocupando las 2 columnas
            item(span = { GridItemSpan(maxLineSpan) }) {
                DiscoverHeader(
                    query = viewModel.query,
                    onQueryChange = { viewModel.onQueryChange(it) }
                )
            }

            // 2) Obras (al pulsar una vamos a su detalle)
            if (artworks.isEmpty()) {
                item(span = { GridItemSpan(maxLineSpan) }) {
                    Text(
                        text = "Todavía no hay obras que explorar",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(vertical = 16.dp)
                    )
                }
            } else {
                items(artworks, key = { it.id }) { artwork ->
                    ArtworkCard(
                        artwork = artwork,
                        onClick = { onArtworkClick(artwork.id) }
                    )
                }
            }
        }
    }
}

@Composable
private fun DiscoverHeader(
    query: String,
    onQueryChange: (String) -> Unit
) {
    Column(
        modifier = Modifier.padding(top = 24.dp, bottom = 8.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            text = "Explorar arte",
            fontSize = 32.sp,
            fontWeight = FontWeight.Bold,
            lineHeight = 36.sp,
            color = MaterialTheme.colorScheme.onBackground
        )
        InkPixiSearchBar(
            query = query,
            onQueryChange = onQueryChange
        )
    }
}

//@Preview(showBackground = true, showSystemUi = true)
//@Composable
//fun DiscoverScreenPreview() {
//    InkPikiTheme {
//       DiscoverScreen(
//            viewModel = DiscoverViewModel(),
//            onNavigateToHome = {},
//            onNavigateToProfile = {}
//        )
//    }
//}