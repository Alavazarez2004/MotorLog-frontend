package com.universidad.motorlog.presentation.components

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DirectionsCar
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.universidad.motorlog.navigation.Screen
import com.universidad.motorlog.ui.theme.*

data class BottomNavItem(
    val label: String,
    val route: String,
    val icon: ImageVector
)

@Composable
fun MotorLogBottomBar(
    navController: NavController,
    currentRoute: String?
) {
    val items = listOf(
        BottomNavItem("Garaje", Screen.Garage.route, Icons.Default.DirectionsCar),
        BottomNavItem("Buscar", Screen.HistorialSearch.route, Icons.Default.Search),
        BottomNavItem("Perfil", Screen.PerfilAjustes.route, Icons.Default.Person)
    )

    NavigationBar(
        containerColor = MotorLogSurface,
        tonalElevation = 4.dp
    ) {
        items.forEach { item ->
            val selected = currentRoute == item.route ||
                    (item.route == Screen.Garage.route && currentRoute == Screen.FirstVehicle.route)

            NavigationBarItem(
                selected = selected,
                onClick = {
                    if (currentRoute != item.route) {
                        navController.navigate(item.route) {
                            popUpTo(Screen.Garage.route) { saveState = true }
                            launchSingleTop = true
                            restoreState = true
                        }
                    }
                },
                icon = {
                    Icon(
                        imageVector = item.icon,
                        contentDescription = item.label
                    )
                },
                label = {
                    Text(
                        text = item.label,
                        fontSize = 11.sp,
                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal
                    )
                },
                colors = NavigationBarItemDefaults.colors(
                    selectedIconColor = MotorLogOrange,
                    selectedTextColor = MotorLogOrange,
                    indicatorColor = MotorLogOrange.copy(alpha = 0.12f),
                    unselectedIconColor = MotorLogTextSecondary,
                    unselectedTextColor = MotorLogTextSecondary
                )
            )
        }
    }
}