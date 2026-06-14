package com.example.a220997_aqil_sirnelson_project2

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.annotation.StringRes
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.filled.Description
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FabPosition
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.text.font.FontWeight
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.compose.runtime.rememberCoroutineScope
import com.example.a220997_aqil_sirnelson_project2.ui.AppViewModelProvider
import com.example.a220997_aqil_sirnelson_project2.ui.report.ReportDetails
import com.example.a220997_aqil_sirnelson_project2.ui.report.toItem
import com.example.a220997_aqil_sirnelson_project2.ui.report.toReportDetails
import com.example.a220997_aqil_sirnelson_project2.ui.report.ReportEntryViewModel
import com.example.a220997_aqil_sirnelson_project2.ui.report.ReportForm
import com.example.a220997_aqil_sirnelson_project2.ui.report.ReportViewModel
import com.example.a220997_aqil_sirnelson_project2.ui.weather.OpenMeteoGpsScreen
import com.example.a220997_aqil_sirnelson_project2.ui.user.UserUiState
import com.example.a220997_aqil_sirnelson_project2.ui.user.UserViewModel
import com.example.a220997_aqil_sirnelson_project2.ui.theme.A220997_Aqil_DrNelson_Project1Theme
import kotlinx.coroutines.launch
import android.graphics.Bitmap
import androidx.compose.ui.platform.LocalContext
import java.io.File
import java.io.FileOutputStream
import android.content.Context
import com.google.firebase.Firebase
import com.google.firebase.analytics.analytics

enum class SafeRoadScreen(@StringRes val title: Int){
    Start(title = R.string.Home),
    Report(title = R.string.Report),
    AddReport(title = R.string.AddReport),
    Summary(title = R.string.Summary),
    Login(title = R.string.Login),
    Register(title = R.string.Login), // Reusing Login title or I could add a Register title
    EditReport(title = R.string.AddReport), // Reuse title or add new one
    Nearby(title = R.string.Nearby) // Using Home title for now
}
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        val analytics = Firebase.analytics
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            A220997_Aqil_DrNelson_Project1Theme {
                Surface(
                    modifier = Modifier
                        .fillMaxSize(),
                ) {
                    SafeRoadApp()
                }
            }
        }
    }
}

@Composable
fun SafeRoadApp(
    reportModel: ReportViewModel = viewModel(factory = AppViewModelProvider.Factory),
    reportEntryViewModel: ReportEntryViewModel = viewModel(factory = AppViewModelProvider.Factory),
    userModel: UserViewModel = viewModel(factory = AppViewModelProvider.Factory),
    navController: NavHostController = rememberNavController()
){
    val coroutineScope = rememberCoroutineScope()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentScreen = SafeRoadScreen.valueOf(
        backStackEntry?.destination?.route ?: SafeRoadScreen.Start.name
    )
    val userState by userModel.uiState.collectAsState()

    LaunchedEffect(userState.userId) {
        reportModel.setUserId(userState.userId)
    }

    Scaffold(
        topBar = {
            Navbar(
                currentScreen = currentScreen,
                canNavigateBack = navController.previousBackStackEntry != null,
                navigateUp = { navController.navigateUp() },
                userState = userState,
                toLogin = { navController.navigate(SafeRoadScreen.Login.name) },
                onLogout = {
                    userModel.logout()
                    navController.navigate(SafeRoadScreen.Start.name) {
                        popUpTo(SafeRoadScreen.Start.name) { inclusive = true }
                    }
                }
            )
        },
        bottomBar = {
            if (currentScreen != SafeRoadScreen.Login && currentScreen != SafeRoadScreen.Register)
                NaviBar(
                    currentScreen = currentScreen,
                    onHome= {navController.navigate(SafeRoadScreen.Start.name)},
                    onMyReport= {navController.navigate(SafeRoadScreen.Report.name)}
                )
        },

        // 1. ADD THE BIG CIRCLE BUTTON HERE
        floatingActionButton = {
            if (currentScreen == SafeRoadScreen.Start || currentScreen == SafeRoadScreen.Report){
                androidx.compose.material3.FloatingActionButton(
                    onClick = { if (userState.username == "Guest") { navController.navigate(SafeRoadScreen.Login.name) } else { navController.navigate(SafeRoadScreen.AddReport.name) }},
                    shape = androidx.compose.foundation.shape.CircleShape,
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary,
                    // REMOVE THE SHADOW HERE
                    elevation = androidx.compose.material3.FloatingActionButtonDefaults.elevation(
                        defaultElevation = 0.dp,
                        pressedElevation = 0.dp,
                        focusedElevation = 0.dp,
                        hoveredElevation = 0.dp
                    ),
                    modifier = Modifier
                        .size(70.dp)
                        .offset(y = 65.dp)
                        .border(
                            width = 6.dp,
                            color = MaterialTheme.colorScheme.surfaceContainer,
                            shape = androidx.compose.foundation.shape.CircleShape
                        )
                ) {
                    Icon(
                        painter = androidx.compose.ui.res.painterResource(id = R.drawable.add),
                        contentDescription = "Add Report",
                        modifier = Modifier.size(35.dp)
                    )
                }
            }
        },
        // 2. POSITION IT IN THE CENTER
        floatingActionButtonPosition = FabPosition.Center,
    ) { innerPadding ->
        val userState by userModel.uiState.collectAsState()
        val reportState by reportModel.uiState.collectAsState()

        NavHost(
            navController = navController,
            startDestination = SafeRoadScreen.Start.name,
            modifier = Modifier.padding(innerPadding)
        ){
            composable(route = SafeRoadScreen.Start.name) {
                HomeScreen(
                    onNearbyClick = { navController.navigate(SafeRoadScreen.Nearby.name) }
                )
            }

            composable(route = SafeRoadScreen.AddReport.name) {
                val context = LocalContext.current
                ReportForm(
                    onSubmitButtonClicked = { sub, cat, desc, loc, bitmap ->
                        val imagePath = bitmap?.let { saveBitmapToInternalStorage(context, it) }
                        reportModel.setData(sub, cat, desc, loc, imagePath)
                        reportEntryViewModel.updateUiState(
                            ReportDetails(
                                subject = sub,
                                category = cat,
                                description = desc,
                                location = loc,
                                evidenceImage = imagePath
                            )
                        )
                        navController.navigate(SafeRoadScreen.Summary.name)
                    },
                    onCancelButtonClicked = { navController.navigateUp() }
                )
            }

            composable(route = SafeRoadScreen.Summary.name) {
                SummaryScreen(
                    uiState = reportState,
                    onSendClick = {
                        coroutineScope.launch {
                            reportEntryViewModel.saveReport(userState.userId)
                        }
                        navController.navigate(SafeRoadScreen.Report.name)
                    }
                )
            }

            composable(route = SafeRoadScreen.Report.name) {
                val userReports by reportModel.userReports.collectAsState()
                MyReportScreen(
                    UserState = userState,
                    userReports = userReports,
                    onEditReport = { report ->
                        reportEntryViewModel.updateUiState(report.toReportDetails())
                        navController.navigate(SafeRoadScreen.EditReport.name)
                    },
                    onDeleteReport = { report ->
                        coroutineScope.launch {
                            reportEntryViewModel.deleteReport(report)
                        }
                    }
                )
            }

            composable(route = SafeRoadScreen.EditReport.name) {
                val context = LocalContext.current
                val reportDetails = reportEntryViewModel.reportUiState.reportDetails
                ReportForm(
                    initialSubject = reportDetails.subject,
                    initialCategory = reportDetails.category,
                    initialLocation = reportDetails.location,
                    initialDescription = reportDetails.description,
                    initialEvidenceImage = reportDetails.evidenceImage,
                    title = "Update Report",
                    onSubmitButtonClicked = { sub, cat, desc, loc, bitmap ->
                        val imagePath = bitmap?.let { saveBitmapToInternalStorage(context, it) }
                        coroutineScope.launch {
                            val updatedReport = reportDetails.copy(
                                subject = sub,
                                category = cat,
                                description = desc,
                                location = loc,
                                evidenceImage = imagePath ?: reportDetails.evidenceImage
                            ).toItem(userState.userId)
                            // Call repository directly or fix ViewModel
                            // reportEntryViewModel.updateReport(...) 
                            // Using a temporary fix here by assuming we can update via the repository
                            // But better to just use reportEntryViewModel.saveReport or similar if it handled updates
                            // For now, let's just use the ViewModel's updateUiState and then we'll fix the ViewModel method signature
                            reportEntryViewModel.updateUiState(updatedReport.toReportDetails())
                            reportEntryViewModel.updateReport(userState.userId)
                        }
                        navController.navigate(SafeRoadScreen.Report.name)
                    },
                    onCancelButtonClicked = { navController.navigateUp() }
                )
            }

            composable(route = SafeRoadScreen.Login.name) {
                LoginScreen(
                    onLoginClick = { name, pass, onResult ->
                        userModel.login(name, pass) { success ->
                            if (success) {
                                navController.navigate(SafeRoadScreen.Start.name) {
                                    popUpTo(SafeRoadScreen.Login.name) { inclusive = true }
                                }
                            }
                            onResult(success)
                        }
                    },
                    onRegisterNavigate = {
                        navController.navigate(SafeRoadScreen.Register.name)
                    }
                )
            }

            composable(route = SafeRoadScreen.Register.name) {
                RegisterScreen(
                    onRegisterClick = { name, pass, onResult ->
                        userModel.registerUser(name, pass) { success ->
                            if (success) {
                                navController.navigate(SafeRoadScreen.Start.name) {
                                    popUpTo(SafeRoadScreen.Register.name) { inclusive = true }
                                }
                            }
                            onResult(success)
                        }
                    },
                    onBackToLogin = {
                        navController.navigate(SafeRoadScreen.Login.name)
                    }
                )
            }
            
            composable(route = SafeRoadScreen.Nearby.name) {
                OpenMeteoGpsScreen()
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun Navbar(
    currentScreen: SafeRoadScreen,
    canNavigateBack: Boolean,
    navigateUp: () -> Unit,
    userState: UserUiState,
    toLogin: () -> Unit,
    onLogout: () -> Unit,
    modifier: Modifier = Modifier
) {
    TopAppBar(
        title = {
            Column {
                Text(
                    text = "SafeRoad",
                    style = MaterialTheme.typography.headlineSmall,
                    color = MaterialTheme.colorScheme.onPrimary,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "Hello ${userState.username}!",
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onPrimary
                )
            }
        },
        colors = TopAppBarDefaults.mediumTopAppBarColors(
            containerColor = MaterialTheme.colorScheme.primary
        ),
        modifier = modifier.height(100.dp),
        navigationIcon = {
            if (canNavigateBack) {
                IconButton(onClick = navigateUp) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Back",
                        tint = MaterialTheme.colorScheme.onPrimary
                    )
                }
            }
        },
        actions = {
            if (userState.username == "Guest") {
                TextButton(onClick = toLogin) {
                    Text("Login", color = MaterialTheme.colorScheme.onPrimary, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                }
            } else {
                TextButton(onClick = onLogout) {
                    Text("Logout", color = MaterialTheme.colorScheme.onPrimary, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
    )
}

@Composable
fun NaviBar(
    currentScreen: SafeRoadScreen,
    onHome: () -> Unit,
    onMyReport: () -> Unit,
    modifier: Modifier = Modifier
){
    NavigationBar(
        modifier = modifier.height(100.dp),
    ) {
        NavigationBarItem(
            selected = currentScreen == SafeRoadScreen.Start,
            onClick = onHome,
            icon = {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Icon(
                        imageVector = if (currentScreen == SafeRoadScreen.Start) Icons.Filled.Home else Icons.Outlined.Home,
                        contentDescription = "Home"
                    )
                    Text(text = "Home", style = MaterialTheme.typography.labelSmall)
                }
            }
        )
        NavigationBarItem(
            selected = currentScreen == SafeRoadScreen.Report,
            onClick = onMyReport,
            icon = {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Icon(
                        imageVector = Icons.Default.Description,
                        contentDescription = "Report",
                        modifier = Modifier.size(24.dp)
                    )
                    Text(text = "Report", style = MaterialTheme.typography.labelSmall)
                }
            }
        )
    }
}

private fun saveBitmapToInternalStorage(context: Context, bitmap: Bitmap): String {
    val filename = "evidence_${System.currentTimeMillis()}.jpg"
    val file = File(context.filesDir, filename)
    FileOutputStream(file).use {
        bitmap.compress(Bitmap.CompressFormat.JPEG, 90, it)
    }
    return file.absolutePath
}
