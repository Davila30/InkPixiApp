package com.example.inkpiki.profile

import androidx.appcompat.app.AppCompatDelegate
import androidx.core.os.LocaleListCompat
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.outlined.Language
import androidx.compose.material.icons.outlined.Image
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material.icons.outlined.Logout
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.RadioButton
import androidx.compose.material3.TextButton
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import coil3.compose.SubcomposeAsyncImage
import com.example.inkpiki.R
import com.example.inkpiki.artDetails.Artwork
import com.example.inkpiki.ui.components.ArtworkCard
import com.example.inkpiki.ui.components.InkPixiBottomNavigation
import com.example.inkpiki.ui.theme.InkPikiTheme

@Composable
fun ProfileScreen(
    viewModel: ProfileViewModel = hiltViewModel(),
    onNavigateToHome: () -> Unit,
    onNavigateToExplore: () -> Unit = {},
    onArtworkClick: (String) -> Unit = {},
    onCreateArtwork: () -> Unit = {},
    onLogout: () -> Unit = {}
) {
    val uiState by viewModel.uiState.collectAsState()
    // El idioma efectivo proviene de la configuración de Android, no de un estado duplicado.
    val language = currentProfileLanguage()

    ProfileContent(
        state = uiState,
        onNavigateToHome = onNavigateToHome,
        onNavigateToExplore = onNavigateToExplore,
        onArtworkClick = onArtworkClick,
        onCreateArtwork = onCreateArtwork,
        onRefresh = viewModel::loadProfile,
        onLogout = { viewModel.logout(onLogout) },
        language = language,
        onLanguageChange = { code ->
            AppCompatDelegate.setApplicationLocales(LocaleListCompat.forLanguageTags(code))
        }
    )
}

@Composable
private fun currentProfileLanguage(): String {
    val locales = LocalConfiguration.current.locales
    // Se selecciona el primer idioma soportado de la configuración efectiva.
    return (0 until locales.size())
        .map { locales[it].language }
        .firstOrNull { it == "es" || it == "en" } ?: "es"
}

@Composable
private fun ProfileContent(
    state: ProfileUiState,
    onNavigateToHome: () -> Unit,
    onNavigateToExplore: () -> Unit,
    onArtworkClick: (String) -> Unit,
    onCreateArtwork: () -> Unit,
    onRefresh: () -> Unit,
    onLogout: () -> Unit,
    language: String = "es",
    onLanguageChange: (String) -> Unit = {}
) {
    val content = state.content

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            ProfileTopBar(
                canRefresh = !state.isLoading && state.error != ProfileError.SESSION_REQUIRED,
                onRefresh = onRefresh,
                onLogout = onLogout,
                language = language,
                onLanguageChange = onLanguageChange
            )
        },
        bottomBar = {
            InkPixiBottomNavigation(
                currentRoute = "profile",
                onNavigateHome = onNavigateToHome,
                onNavigateExplore = onNavigateToExplore,
                onNavigateProfile = {}
            )
        },
        floatingActionButton = {
            if (content != null) {
                FloatingActionButton(
                    onClick = onCreateArtwork,
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary
                ) {
                    Icon(Icons.Default.Add, contentDescription = stringResource(R.string.profile_upload))
                }
            }
        }
    ) { paddingValues ->
        val bodyModifier = Modifier.fillMaxSize().padding(paddingValues)
        when {
            state.isLoading -> {
                Box(bodyModifier, contentAlignment = Alignment.Center) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        CircularProgressIndicator()
                        Text(stringResource(R.string.profile_loading))
                    }
                }
            }
            content == null -> {
                val resId = when (state.error) {
                    ProfileError.SESSION_REQUIRED -> R.string.profile_session_required
                    ProfileError.NOT_FOUND -> R.string.profile_not_found
                    ProfileError.NETWORK -> R.string.profile_network_error
                    else -> R.string.profile_error
                }
                val sessionRequired = state.error == ProfileError.SESSION_REQUIRED
                Box(bodyModifier.padding(24.dp), contentAlignment = Alignment.Center) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(
                            text = stringResource(resId),
                            textAlign = TextAlign.Center,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Button(onClick = if (sessionRequired) onLogout else onRefresh) {
                            Text(stringResource(
                                if (sessionRequired) R.string.profile_back_to_login
                                else R.string.profile_retry
                            ))
                        }
                    }
                }
            }
            else -> {
                LazyVerticalGrid(
                    columns = GridCells.Adaptive(minSize = 144.dp),
                    modifier = bodyModifier,
                    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 88.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    item(span = { GridItemSpan(maxLineSpan) }) {
                        ProfileHeaderCard(content.profile, content.artworks.size)
                    }

                    item(span = { GridItemSpan(maxLineSpan) }) {
                        Column(
                            modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = stringResource(R.string.profile_my_artworks),
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onBackground
                            )
                            content.profile.portfolioTitle?.let { title ->
                                Text(
                                    text = title,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            HorizontalDivider(color = MaterialTheme.colorScheme.secondary)
                        }
                    }

                    if (content.artworks.isEmpty()) {
                        item(span = { GridItemSpan(maxLineSpan) }) {
                            EmptyArtworks(onCreateArtwork)
                        }
                    } else {
                        items(content.artworks, key = { it.id }) { artwork ->
                            // Misma tarjeta y mismo detalle que en Inicio y Explorar.
                            ArtworkCard(
                                artwork = artwork,
                                onClick = { onArtworkClick(artwork.id) }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ProfileTopBar(
    canRefresh: Boolean,
    onRefresh: () -> Unit,
    onLogout: () -> Unit,
    language: String,
    onLanguageChange: (String) -> Unit
) {
    var menuExpanded by remember { mutableStateOf(false) }
    var languageDialog by remember { mutableStateOf(false) }

    // Cabecera integrada en el fondo, como las pantallas Inicio y Explorar.
    Row(
        modifier = Modifier.fillMaxWidth().padding(start = 16.dp, end = 16.dp, top = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = stringResource(R.string.profile_title),
            modifier = Modifier.weight(1f),
            fontWeight = FontWeight.Bold,
            style = MaterialTheme.typography.headlineMedium,
            color = MaterialTheme.colorScheme.onBackground
        )
        Box {
            Surface(
                shape = CircleShape,
                color = MaterialTheme.colorScheme.primaryContainer
            ) {
                IconButton(onClick = { menuExpanded = true }) {
                    Icon(
                        Icons.Default.Settings,
                        contentDescription = stringResource(R.string.profile_settings),
                        tint = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                }
            }
            DropdownMenu(expanded = menuExpanded, onDismissRequest = { menuExpanded = false }) {
                DropdownMenuItem(
                    text = { Text(stringResource(R.string.profile_language)) },
                    leadingIcon = { Icon(Icons.Outlined.Language, contentDescription = null) },
                    trailingIcon = {
                        Text(
                            stringResource(if (language == "en") R.string.language_english else R.string.language_spanish),
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    },
                    onClick = {
                        menuExpanded = false
                        languageDialog = true
                    }
                )
                DropdownMenuItem(
                    text = { Text(stringResource(R.string.profile_refresh)) },
                    leadingIcon = { Icon(Icons.Outlined.Refresh, contentDescription = null) },
                    enabled = canRefresh,
                    onClick = {
                        menuExpanded = false
                        onRefresh()
                    }
                )
                DropdownMenuItem(
                    text = { Text(stringResource(R.string.profile_logout)) },
                    leadingIcon = { Icon(Icons.Outlined.Logout, contentDescription = null) },
                    onClick = {
                        menuExpanded = false
                        onLogout()
                    }
                )
            }
        }
    }

    if (languageDialog) {
        AlertDialog(
            onDismissRequest = { languageDialog = false },
            title = { Text(stringResource(R.string.language_title)) },
            text = {
                Column(modifier = Modifier.selectableGroup()) {
                    listOf("es" to R.string.language_spanish, "en" to R.string.language_english)
                        .forEach { (code, label) ->
                            val selected = language == code
                            Row(
                                modifier = Modifier.fillMaxWidth().selectable(
                                    selected = selected,
                                    role = Role.RadioButton,
                                    onClick = {
                                        languageDialog = false
                                        onLanguageChange(code)
                                    }
                                ).padding(vertical = 12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                RadioButton(selected = selected, onClick = null)
                                Text(stringResource(label), style = MaterialTheme.typography.bodyLarge)
                            }
                        }
                }
            },
            confirmButton = {
                TextButton(onClick = { languageDialog = false }) {
                    Text(stringResource(R.string.action_cancel))
                }
            }
        )
    }
}

@Composable
private fun ProfileHeaderCard(profile: ArtistProfile, artworkCount: Int) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                ProfileAvatar(profile)
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = profile.fullName,
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "@${profile.username}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                    profile.location?.let { location ->
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                Icons.Outlined.LocationOn,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp),
                                tint = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = location,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
            profile.bio?.let { bio ->
                Text(
                    text = bio,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.primaryContainer
            ) {
                Text(
                    text = pluralStringResource(R.plurals.profile_artwork_count, artworkCount, artworkCount),
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onPrimaryContainer
                )
            }
        }
    }
}

@Composable
private fun ProfileAvatar(profile: ArtistProfile) {
    Box(
        modifier = Modifier.size(88.dp)
            .clip(CircleShape)
            .background(MaterialTheme.colorScheme.primaryContainer),
        contentAlignment = Alignment.Center
    ) {
        if (profile.avatarUrl.isNullOrBlank()) {
            AvatarPlaceholder(stringResource(R.string.profile_avatar, profile.fullName))
        } else {
            SubcomposeAsyncImage(
                model = profile.avatarUrl,
                contentDescription = stringResource(R.string.profile_avatar, profile.fullName),
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop,
                loading = { CircularProgressIndicator(modifier = Modifier.size(24.dp)) },
                error = { AvatarPlaceholder(null) }
            )
        }
    }
}

@Composable
private fun AvatarPlaceholder(description: String?) {
    Icon(
        Icons.Default.Person,
        contentDescription = description,
        tint = MaterialTheme.colorScheme.onPrimaryContainer,
        modifier = Modifier.size(44.dp)
    )
}

@Composable
private fun EmptyArtworks(onCreateArtwork: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Icon(
                Icons.Outlined.Image,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(40.dp)
            )
            Text(
                stringResource(R.string.profile_empty_artworks),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                textAlign = TextAlign.Center
            )
            Text(
                stringResource(R.string.profile_empty_hint),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )
            Button(onClick = onCreateArtwork, shape = RoundedCornerShape(12.dp)) {
                Text(stringResource(R.string.profile_upload))
            }
        }
    }
}

// Las vistas previas no necesitan Hilt ni hacen peticiones de red.
private fun previewProfile() = ArtistProfile(
    fullName = "Artista de ejemplo",
    username = "artista",
    location = "Málaga, España",
    bio = "Un pequeño espacio para compartir mis ilustraciones.",
    portfolioTitle = "Mi cuaderno de ideas",
    avatarUrl = null
)

@Preview(showBackground = true, widthDp = 390, heightDp = 800)
@Preview(showBackground = true, widthDp = 390, heightDp = 800, locale = "en")
@Preview(showBackground = true, widthDp = 800, heightDp = 400)
@Composable
private fun ProfileScreenPreview() {
    InkPikiTheme {
        ProfileContent(
            state = ProfileUiState(
                isLoading = false,
                content = MyProfile(
                    profile = previewProfile(),
                    artworks = listOf(
                        Artwork("1", "Ilustración de ejemplo", "", "artista", null, "Concept art"),
                        Artwork("2", "Estudio de color", "", "artista", null, "Ilustración")
                    )
                )
            ),
            onNavigateToHome = {},
            onNavigateToExplore = {},
            onArtworkClick = {},
            onCreateArtwork = {},
            onRefresh = {},
            onLogout = {},
            language = currentProfileLanguage()
        )
    }
}

@Preview(showBackground = true, widthDp = 390, heightDp = 800)
@Composable
private fun EmptyProfilePreview() {
    InkPikiTheme {
        ProfileContent(
            state = ProfileUiState(
                isLoading = false,
                content = MyProfile(previewProfile(), emptyList())
            ),
            onNavigateToHome = {},
            onNavigateToExplore = {},
            onArtworkClick = {},
            onCreateArtwork = {},
            onRefresh = {},
            onLogout = {},
            language = currentProfileLanguage()
        )
    }
}
