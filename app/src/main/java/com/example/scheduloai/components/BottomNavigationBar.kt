package com.example.scheduloai.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.BottomAppBar
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import androidx.navigation.compose.currentBackStackEntryAsState
import com.example.scheduloai.R
import com.example.scheduloai.navigation.Screen

@Composable
fun BottomNavigationBar(navController: NavController) {

    val items = listOf(
        Screen.Habits,
        Screen.Goals,
        Screen.Schedule,
        Screen.Settings
    )

    BottomAppBar(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color.Transparent)
            .clip(shape = RoundedCornerShape(topStart = 60f, topEnd = 60f, bottomStart = 0f, bottomEnd = 0f)),
        containerColor = MaterialTheme.colorScheme.secondary

    ) {
        val navBackStackEntry by navController.currentBackStackEntryAsState()
        val currentRoute = navBackStackEntry?.destination?.route

        items.forEach { screen ->
            val isSelected = currentRoute == screen.route

            IconButton(onClick = {
                if(currentRoute != screen.route) {
                    navController.navigate(screen.route) {
                        popUpTo(navController.graph.startDestinationId)
                        launchSingleTop = true
                    }
                }
                                 },
                modifier = Modifier.weight(1f)
            ) {
                Icon(painter = if(screen.icon != null) painterResource(id = screen.icon) else{painterResource(
                    R.drawable.on_complete_icon)},
                    contentDescription = screen.title,
                    tint = if(isSelected) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.onTertiary,
                    modifier = Modifier.size(30.dp)
                )
            }


        }
    }
}