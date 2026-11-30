package com.example.inkpiki.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.gestures.snapping.SnapPosition
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import com.example.inkpiki.R
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.inkpiki.ui.theme.DarkPurple
import com.example.inkpiki.ui.theme.Darkviolet
import com.example.test.explore
import com.example.test.home
import com.example.test.person

@Composable
fun InkPixiLogo(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier.fillMaxWidth(),
        contentAlignment = Alignment.Center
    ) {
        Image(
            painter = painterResource(id = R.drawable.inkpixilogo),
            contentDescription = "logo de InkPixi",
            modifier = modifier.size(65.dp)
        )
    }
}
@Composable
fun InkPixiBottomNavigation(
    currentRoute: String,
    onNavigateHome: () -> Unit,
    onNavigateExplore: () -> Unit,
    onNavigateProfile: () -> Unit
) {
    NavigationBar(
        contentColor = DarkPurple,
        tonalElevation = 8.dp,
        windowInsets = WindowInsets(0.dp) //
    ) {
        val navItemColors = NavigationBarItemDefaults.colors(
            selectedIconColor = DarkPurple,
            selectedTextColor = DarkPurple,
            indicatorColor = Darkviolet,
            unselectedIconColor = Color.Gray,
            unselectedTextColor = Color.Gray
        )

        NavigationBarItem(
            selected = currentRoute == "home",
            onClick = onNavigateHome,
            {
                Icon(
                    imageVector = home,
                    contentDescription = "Inicio"
                )
            },
            label = { Text("Inicio") },
            colors = navItemColors
        )
        // Pestaña Explorar
        NavigationBarItem(
            selected = currentRoute == "explore",
            onClick = onNavigateExplore,
            {
                Icon(
                    imageVector = explore,
                    contentDescription = "Explorar más obras"
                )
            },
            label = { Text("Explorar") },
            colors = navItemColors
        )
        // Pestaña Perfil
        NavigationBarItem(
            selected = currentRoute == "profile",
            onClick = onNavigateProfile,
            {
                Icon(
                    imageVector = person,
                    contentDescription = "Perfil"
                )
            },
            label = { Text("Perfil") },
            colors = navItemColors
        )
    }
}

/*@Preview(showBackground = true)
@Composable
fun InkPixiBottomNavigationProfilePreview() {
    InkPixiBottomNavigation(
        currentRoute = "profile",
        onNavigateHome = {},
        onNavigateExplore = {},
        onNavigateProfile = {}
    )
}*/