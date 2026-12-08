package com.dinamite.lexlector.ui.components

import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.compose.currentBackStackEntryAsState
import com.dinamite.lexlector.model.Items_bottom_nav.*

@Composable
fun NavInferior(
    navController: NavHostController
) {
    val menuItems = listOf( //define una lista con los elementos que aparecen en la barra
        Item_bottom_nav1,
        Item_bottom_nav_leyes,
        Item_bottom_nav_apuntes, // ícono entre catálogo y perfil
        Item_bottom_nav2
    )
    //Mira el historial de navegacion para obtener la ruta actual de la pantalla
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route

    //dibuja el contenedor del menu con el color de superficie del tema (crema o azul noche)
    NavigationBar(
        containerColor = MaterialTheme.colorScheme.surface,
        tonalElevation = 6.dp
    ) {
        menuItems.forEach { item -> // genera un boton configurado con lo siguiente:
            val selected = currentRoute == item.ruta // evalua la ruta determinando si esta activa

            NavigationBarItem(
                selected = selected,
                onClick = { //define la accion, hacia que pantalla irá
                    if (!selected) {
                        navController.navigate(item.ruta) {
                            // Evita apilar pantallas repetidas al tocar varias veces el menú
                            popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                            launchSingleTop = true
                            restoreState = true
                        }
                    }
                },
                icon = {
                    Icon(imageVector = item.icon, contentDescription = item.title)
                },
                // Texto bajo el ícono: ayuda a entender cada sección en el video/demo
                label = {
                    Text(
                        text = item.title,
                        fontSize = 11.sp,
                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                    )
                },
                colors = NavigationBarItemDefaults.colors(
                    selectedIconColor = MaterialTheme.colorScheme.onSecondaryContainer,
                    selectedTextColor = MaterialTheme.colorScheme.primary,
                    unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                    unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant,
                    indicatorColor = MaterialTheme.colorScheme.secondaryContainer //píldora dorada suave
                )
            )
        }
    }
}
