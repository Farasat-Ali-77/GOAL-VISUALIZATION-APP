package com.example.labprojectmad.ui.fragments

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.unit.dp
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.navigation.fragment.findNavController
import com.example.labprojectmad.R
import com.example.labprojectmad.ui.AuthViewModel
import com.example.labprojectmad.ui.screens.*
import com.example.labprojectmad.ui.theme.*

class MainContainerFragment : Fragment() {
    private val authViewModel: AuthViewModel by activityViewModels()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        return ComposeView(requireContext()).apply {
            setContent {
                LabProjectMADTheme {
                    MainScreenContainer(
                        authViewModel = authViewModel,
                        onSignOut = {
                            authViewModel.logout()
                            findNavController().navigate(R.id.action_mainContainerFragment_to_loginFragment)
                        }
                    )
                }
            }
        }
    }
}

sealed class BottomNavItem(val route: String, val icon: ImageVector, val label: String) {
    object Summary : BottomNavItem("summary", Icons.Default.Info, "Summary")
    object Goals : BottomNavItem("goals", Icons.Default.List, "Goals")
    object Status : BottomNavItem("status", Icons.Default.CheckCircle, "Status")
    object Profile : BottomNavItem("profile", Icons.Default.Person, "Profile")
}

@Composable
fun MainScreenContainer(authViewModel: AuthViewModel, onSignOut: () -> Unit) {
    var selectedItem by remember { mutableStateOf<BottomNavItem>(BottomNavItem.Goals) }
    var detailGoalId by remember { mutableStateOf<Int?>(null) }

    Box(modifier = Modifier.fillMaxSize().background(MainGradient)) {
        if (detailGoalId != null) {
            GoalDetailScreen(
                goalId = detailGoalId!!,
                onBack = { detailGoalId = null }
            )
        } else {
            Scaffold(
                bottomBar = {
                    Surface(
                        modifier = Modifier
                            .padding(horizontal = 24.dp, vertical = 24.dp)
                            .fillMaxWidth()
                            .height(84.dp)
                            .clip(RoundedCornerShape(32.dp))
                            .border(1.dp, GlassBorder, RoundedCornerShape(32.dp)),
                        color = GlassWhiteHeavy,
                        tonalElevation = 10.dp
                    ) {
                        NavigationBar(
                            containerColor = Color.Transparent,
                            tonalElevation = 0.dp,
                            windowInsets = WindowInsets(0)
                        ) {
                            val items = listOf(
                                BottomNavItem.Summary,
                                BottomNavItem.Goals,
                                BottomNavItem.Status,
                                BottomNavItem.Profile
                            )
                            items.forEach { item ->
                                val isSelected = selectedItem == item
                                NavigationBarItem(
                                    icon = { 
                                        Icon(
                                            item.icon, 
                                            contentDescription = item.label,
                                            modifier = Modifier.size(28.dp),
                                            tint = if (isSelected) Secondary else Color.White.copy(alpha = 0.5f)
                                        ) 
                                    },
                                    label = { 
                                        Text(
                                            item.label, 
                                            style = MaterialTheme.typography.labelSmall,
                                            color = if (isSelected) Secondary else Color.White.copy(alpha = 0.5f)
                                        ) 
                                    },
                                    selected = isSelected,
                                    onClick = { selectedItem = item },
                                    colors = NavigationBarItemDefaults.colors(
                                        selectedIconColor = Secondary,
                                        unselectedIconColor = Color.White.copy(alpha = 0.4f),
                                        indicatorColor = Color.Transparent
                                    )
                                )
                            }
                        }
                    }
                },
                containerColor = Color.Transparent
            ) { paddingValues ->
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(paddingValues)
                ) {
                    when (selectedItem) {
                        BottomNavItem.Summary -> SummaryScreen()
                        BottomNavItem.Goals -> GoalListScreen(onNavigateToDetails = { detailGoalId = it })
                        BottomNavItem.Status -> StatusScreen(onNavigateToDetails = { detailGoalId = it })
                        BottomNavItem.Profile -> ProfileScreen(authViewModel = authViewModel, onSignOut = onSignOut)
                    }
                }
            }
        }
    }
}
