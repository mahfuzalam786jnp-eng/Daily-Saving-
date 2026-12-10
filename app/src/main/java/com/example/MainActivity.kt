package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Savings
import androidx.compose.material.icons.outlined.AccountBalanceWallet
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Payments
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Savings
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.auth.authStateFlow
import com.example.auth.signOut
import com.example.data.repository.DailySavingRepository
import com.example.data.repository.UiState
import com.example.ui.screens.AuthScreen
import com.example.ui.screens.HomeDashboardScreen
import com.example.ui.screens.PaymentsAndBillsScreen
import com.example.ui.screens.ProfileAndAdminScreen
import com.example.ui.screens.SavingsScreen
import com.example.ui.screens.SupportAndWalletScreen
import com.example.ui.theme.DailySavingTheme
import com.example.viewmodel.DailySavingViewModel
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            DailySavingTheme {
                DailySavingAppNavigation()
            }
        }
    }
}

private enum class MainTab(
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String,
) {
    HOME("Home", Icons.Filled.Home, Icons.Outlined.Home, "nav_home"),
    SAVINGS("Savings", Icons.Filled.Savings, Icons.Outlined.Savings, "nav_savings"),
    PAYMENTS("Pay & Bills", Icons.Filled.Payments, Icons.Outlined.Payments, "nav_payments"),
    WALLET_HUB("Wallet & More", Icons.Filled.AccountBalanceWallet, Icons.Outlined.AccountBalanceWallet, "nav_wallet"),
    PROFILE("Profile", Icons.Filled.Person, Icons.Outlined.Person, "nav_profile"),
}

@Composable
fun DailySavingAppNavigation(auth: FirebaseAuth = Firebase.auth) {
    val currentUser by auth.authStateFlow().collectAsStateWithLifecycle(initialValue = auth.currentUser)
    val user = currentUser

    if (user == null) {
        AuthScreen(onAuthSuccess = {})
    } else {
        key(user.uid) {
            DailySavingMainShell(currentUser = user)
        }
    }
}

@Composable
private fun DailySavingMainShell(currentUser: FirebaseUser) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember { CredentialManager.create(context) }

    val viewModel: DailySavingViewModel = viewModel(
        key = currentUser.uid,
        factory = viewModelFactory {
            initializer {
                val app = checkNotNull(this[APPLICATION_KEY]) {
                    "APPLICATION_KEY missing from CreationExtras"
                }
                val databaseId = app.getString(R.string.firestore_database_id)
                val db = FirebaseFirestore.getInstance(databaseId)
                DailySavingViewModel(
                    repository = DailySavingRepository(db),
                    currentUserId = currentUser.uid,
                    currentUser = currentUser
                )
            }
        }
    )

    val profileState by viewModel.profileState.collectAsStateWithLifecycle()
    val walletState by viewModel.walletState.collectAsStateWithLifecycle()
    val savingPlansState by viewModel.savingPlansState.collectAsStateWithLifecycle()
    val savingEntriesState by viewModel.savingEntriesState.collectAsStateWithLifecycle()
    val ledgerState by viewModel.demoLedgerState.collectAsStateWithLifecycle()
    val notificationsState by viewModel.notificationsState.collectAsStateWithLifecycle()
    val userComplaintsState by viewModel.userComplaintsState.collectAsStateWithLifecycle()
    val offersState by viewModel.offersState.collectAsStateWithLifecycle()
    val announcementsState by viewModel.announcementsState.collectAsStateWithLifecycle()
    val templatesState by viewModel.savingTemplatesState.collectAsStateWithLifecycle()

    val isAdmin by viewModel.isAdmin.collectAsStateWithLifecycle()
    val adminUsersState by viewModel.adminUsersState.collectAsStateWithLifecycle()
    val adminLedgerState by viewModel.adminLedgerState.collectAsStateWithLifecycle()
    val adminComplaintsState by viewModel.adminComplaintsState.collectAsStateWithLifecycle()
    val adminAuditLogsState by viewModel.adminAuditLogsState.collectAsStateWithLifecycle()

    val actionMessage by viewModel.actionMessage.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(actionMessage) {
        val msg = actionMessage?.first
        if (!msg.isNullOrBlank()) {
            snackbarHostState.showSnackbar(msg)
            viewModel.clearMessage()
        }
    }

    var selectedTab by remember { mutableStateOf(MainTab.HOME) }
    var preselectedModuleId by remember { mutableStateOf<String?>(null) }
    var walletHubSubTab by remember { mutableIntStateOf(0) }

    if (selectedTab != MainTab.HOME) {
        BackHandler { selectedTab = MainTab.HOME }
    }

    val profile = (profileState as? UiState.Success)?.data
    val wallet = (walletState as? UiState.Success)?.data

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useRail = maxWidth >= 700.dp

        Scaffold(
            contentWindowInsets = WindowInsets.safeDrawing,
            snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
            bottomBar = {
                if (!useRail) {
                    NavigationBar {
                        MainTab.entries.forEach { tab ->
                            val selected = selectedTab == tab
                            NavigationBarItem(
                                selected = selected,
                                onClick = { selectedTab = tab },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                        contentDescription = tab.label
                                    )
                                },
                                label = { Text(tab.label) },
                                modifier = Modifier.testTag(tab.testTag)
                            )
                        }
                    }
                }
            }
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                if (useRail) {
                    NavigationRail {
                        MainTab.entries.forEach { tab ->
                            val selected = selectedTab == tab
                            NavigationRailItem(
                                selected = selected,
                                onClick = { selectedTab = tab },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                        contentDescription = tab.label
                                    )
                                },
                                label = { Text(tab.label) },
                                modifier = Modifier.testTag(tab.testTag)
                            )
                        }
                    }
                }

                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.TopCenter
                ) {
                    Box(modifier = Modifier.widthIn(max = 920.dp).fillMaxSize()) {
                        when (selectedTab) {
                            MainTab.HOME -> HomeDashboardScreen(
                                profileState = profileState,
                                walletState = walletState,
                                savingPlansState = savingPlansState,
                                ledgerState = ledgerState,
                                notificationsState = notificationsState,
                                offersState = offersState,
                                announcementsState = announcementsState,
                                onNavigateSavings = { selectedTab = MainTab.SAVINGS },
                                onNavigatePaymentsModule = { moduleId ->
                                    preselectedModuleId = moduleId
                                    selectedTab = MainTab.PAYMENTS
                                },
                                onOpenWalletHub = {
                                    walletHubSubTab = 0
                                    selectedTab = MainTab.WALLET_HUB
                                },
                                onOpenNotifications = {
                                    walletHubSubTab = 1
                                    selectedTab = MainTab.WALLET_HUB
                                },
                                onOpenProfile = { selectedTab = MainTab.PROFILE }
                            )

                            MainTab.SAVINGS -> SavingsScreen(
                                savingPlansState = savingPlansState,
                                savingEntriesState = savingEntriesState,
                                templatesState = templatesState,
                                wallet = wallet,
                                onCreatePlan = viewModel::createSavingPlan,
                                onLogContribution = { plan, amt, note, useDemo ->
                                    viewModel.logSavingContribution(plan, amt, note, wallet, useDemo)
                                },
                                onToggleStatus = viewModel::toggleSavingPlanStatus,
                                onDeletePlan = viewModel::deleteSavingPlan
                            )

                            MainTab.PAYMENTS -> PaymentsAndBillsScreen(
                                profile = profile,
                                preselectedModuleId = preselectedModuleId,
                                onClearPreselected = { preselectedModuleId = null },
                                onOpenWalletHistory = {
                                    walletHubSubTab = 0
                                    selectedTab = MainTab.WALLET_HUB
                                }
                            )

                            MainTab.WALLET_HUB -> SupportAndWalletScreen(
                                initialSubTab = walletHubSubTab,
                                profile = profile,
                                wallet = wallet,
                                ledgerState = ledgerState,
                                offersState = offersState,
                                notificationsState = notificationsState,
                                complaintsState = userComplaintsState,
                                onAddDemoFunds = viewModel::addDemoFunds,
                                onToggleFreeze = viewModel::toggleWalletFreeze,
                                onUpdateLimits = viewModel::updateWalletLimits,
                                onMarkNotificationRead = viewModel::markNotificationRead,
                                onSubmitComplaint = viewModel::submitComplaint
                            )

                            MainTab.PROFILE -> ProfileAndAdminScreen(
                                profile = profile,
                                isAdmin = isAdmin,
                                adminUsersState = adminUsersState,
                                adminLedgerState = adminLedgerState,
                                adminComplaintsState = adminComplaintsState,
                                offersState = offersState,
                                announcementsState = announcementsState,
                                templatesState = templatesState,
                                auditLogsState = adminAuditLogsState,
                                onUpdateProfile = viewModel::updateProfile,
                                onSignOut = { signOut(credentialManager, scope) },
                                onAdminUpdateUserStatus = viewModel::adminUpdateUserStatus,
                                onAdminUpdateLedgerStatus = viewModel::adminUpdateLedgerStatus,
                                onAdminUpdateComplaint = viewModel::adminUpdateComplaint,
                                onAdminCreateOffer = viewModel::adminCreateOffer,
                                onAdminDeleteOffer = viewModel::adminDeleteOffer,
                                onAdminCreateAnnouncement = viewModel::adminCreateAnnouncement,
                                onAdminCreateTemplate = viewModel::adminCreateSavingTemplate
                            )
                        }
                    }
                }
            }
        }
    }
}
