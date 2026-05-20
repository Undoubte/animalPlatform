package com.example.animalplatform.ui.navigation

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.List
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.animalplatform.data.repository.AuditRepository
import com.example.animalplatform.data.repository.AuthRepository
import com.example.animalplatform.data.repository.SpeciesRepository
import com.example.animalplatform.data.repository.SurveyRepository
import com.example.animalplatform.ui.auth.AuthViewModel
import com.example.animalplatform.ui.auth.LoginScreen
import com.example.animalplatform.ui.auth.RegisterScreen
import com.example.animalplatform.ui.discover.DiscoverScreen
import com.example.animalplatform.ui.encyclopedia.*
import com.example.animalplatform.ui.profile.*
import com.example.animalplatform.ui.recognition.CameraScreen
import com.example.animalplatform.ui.recognition.RecognitionResultScreen
import com.example.animalplatform.ui.survey.*
import com.example.animalplatform.ui.theme.*

@Composable
fun AppNavigation(
    surveyRepository: SurveyRepository,
    speciesRepository: SpeciesRepository,
    auditRepository: AuditRepository,
    authRepository: AuthRepository
) {
    val navController = rememberNavController()
    
    val authViewModel: AuthViewModel = viewModel(
        factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                return AuthViewModel(authRepository) as T
            }
        }
    )

    val speciesViewModel: SpeciesViewModel = viewModel(
        factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                return SpeciesViewModel(speciesRepository) as T
            }
        }
    )

    val auditViewModel: AuditViewModel = viewModel(
        factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                return AuditViewModel(auditRepository) as T
            }
        }
    )

    val currentUser by authViewModel.currentUser.collectAsState()
    val isLoggedIn = remember { mutableStateOf(false) }
    val userType = remember { mutableStateOf("common") } 

    if (!isLoggedIn.value) {
        NavHost(navController = navController, startDestination = "login") {
            composable("login") {
                LoginScreen(
                    viewModel = authViewModel,
                    onLoginSuccess = { type ->
                        userType.value = type
                        isLoggedIn.value = true
                    },
                    onNavigateToRegister = { type ->
                        navController.navigate("register/$type")
                    }
                )
            }
            composable("register/{userType}") { backStackEntry ->
                val type = backStackEntry.arguments?.getString("userType") ?: "common"
                RegisterScreen(
                    userType = type,
                    viewModel = authViewModel,
                    onRegisterSuccess = {
                        navController.popBackStack()
                    },
                    onBack = { navController.popBackStack() }
                )
            }
        }
    } else {
        Scaffold(
            bottomBar = { BottomNavigationBar(navController, userType.value) },
            containerColor = BackgroundLight
        ) { innerPadding ->
            NavHost(
                navController = navController,
                startDestination = if (userType.value == "auditor") "audit_list" else "discover",
                modifier = Modifier.padding(innerPadding)
            ) {
                composable("discover") {
                    if (userType.value == "professional") {
                        ProfessionalHomeScreen(
                            onQuickRecord = { navController.navigate("survey_wizard") },
                            onCreateSurvey = { navController.navigate("new_survey") },
                            onViewRecord = { /* 查看记录 */ },
                            onViewSurvey = { /* 查看调查 */ },
                            onSyncAll = { /* 同步数据 */ }
                        )
                    } else {
                        DiscoverScreen()
                    }
                }
                
                composable("audit_list") {
                    AuditListScreen(
                        viewModel = auditViewModel,
                        onRecordSelected = { id -> navController.navigate("audit_detail/$id") },
                        onBack = { /* Stay */ }
                    )
                }
                composable("audit_detail/{recordId}") { backStackEntry ->
                    val recordId = backStackEntry.arguments?.getString("recordId")?.toLong() ?: 0L
                    AuditDetailScreen(
                        recordId = recordId,
                        auditorId = currentUser?.id ?: 1L,
                        viewModel = auditViewModel,
                        onBack = { navController.popBackStack() }
                    )
                }

                composable("encyclopedia") {
                    EncyclopediaScreen(
                        categories = getMockCategories(),
                        onCategorySelected = { categoryId ->
                            navController.navigate("species_list/$categoryId")
                        }
                    )
                }
                composable("identify") {
                    CameraScreen(
                        onTakePhoto = { navController.navigate("recognition_result") },
                        onSelectImage = { navController.navigate("recognition_result") },
                        onBack = { navController.popBackStack() }
                    )
                }
                composable("profile") {
                    val user by authViewModel.currentUser.collectAsState()
                    ProfileScreen(
                        user = UserInfo(
                            id = user?.id ?: 1L,
                            username = user?.username ?: "未知用户",
                            role = user?.role ?: userType.value
                        ),
                        onViewHistory = { navController.navigate("history") },
                        onSettings = { navController.navigate("settings") },
                        onLogout = { 
                            isLoggedIn.value = false 
                            authViewModel.resetState()
                        }
                    )
                }

                composable("species_list/{categoryId}") { backStackEntry ->
                    val categoryId = backStackEntry.arguments?.getString("categoryId")?.toLong() ?: 1
                    SpeciesListScreen(
                        categoryId = categoryId,
                        viewModel = speciesViewModel,
                        onSpeciesSelected = { speciesId ->
                            navController.navigate("species_detail/$speciesId")
                        },
                        onBack = { navController.popBackStack() }
                    )
                }

                composable("species_detail/{speciesId}") { backStackEntry ->
                    val speciesId = backStackEntry.arguments?.getString("speciesId")?.toLong() ?: 1
                    SpeciesDetailScreen(
                        speciesId = speciesId,
                        viewModel = speciesViewModel,
                        onBack = { navController.popBackStack() },
                        onCollect = {},
                        onShare = {}
                    )
                }

                composable("new_survey") {
                    NewSurveyScreen(
                        onCategorySelected = { category ->
                            navController.navigate("dynamic_form/$category")
                        }
                    )
                }
            }
        }
    }
}

@Composable
fun BottomNavigationBar(navController: NavHostController, userType: String) {
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = navBackStackEntry?.destination

    NavigationBar(
        containerColor = Color.White,
        tonalElevation = 0.dp
    ) {
        if (userType != "auditor") {
            NavigationBarItem(
                icon = { Icon(Icons.Filled.Home, contentDescription = "发现") },
                label = { Text("发现") },
                selected = currentDestination?.hierarchy?.any { it.route == "discover" } == true,
                onClick = {
                    navController.navigate("discover") {
                        popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                        launchSingleTop = true
                        restoreState = true
                    }
                }
            )
        } else {
            NavigationBarItem(
                icon = { Icon(Icons.Filled.List, contentDescription = "审核") },
                label = { Text("审核") },
                selected = currentDestination?.hierarchy?.any { it.route == "audit_list" } == true,
                onClick = {
                    navController.navigate("audit_list") {
                        popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                        launchSingleTop = true
                        restoreState = true
                    }
                }
            )
        }
        
        NavigationBarItem(
            icon = { Text("📖", fontSize = 20.sp) },
            label = { Text("百科") },
            selected = currentDestination?.hierarchy?.any { it.route == "encyclopedia" } == true,
            onClick = {
                navController.navigate("encyclopedia") {
                    popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                    launchSingleTop = true
                    restoreState = true
                }
            }
        )
        
        NavigationBarItem(
            icon = { Icon(Icons.Filled.Person, contentDescription = "我的") },
            label = { Text("我的") },
            selected = currentDestination?.hierarchy?.any { it.route == "profile" } == true,
            onClick = {
                navController.navigate("profile") {
                    popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                    launchSingleTop = true
                    restoreState = true
                }
            }
        )
    }
}

fun getMockCategories(): List<CategoryItem> {
    return listOf(
        CategoryItem(1, "哺乳动物", "包括人类、猫、狗等"),
        CategoryItem(2, "鸟类", "包括麻雀、老鹰、孔雀等"),
        CategoryItem(3, "爬行动物", "包括蛇、乌龟、鳄鱼等"),
        CategoryItem(4, "两栖动物", "包括青蛙、蟾蜍等"),
        CategoryItem(5, "鱼类", "包括金鱼、鲨鱼等"),
        CategoryItem(6, "昆虫", "包括蝴蝶、蜜蜂、蚂蚁等")
    )
}
