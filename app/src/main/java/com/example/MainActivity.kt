package com.example

import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Inventory2
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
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
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.firebase.FirebaseSyncViewModel
import com.example.firebase.FirestoreRepository
import com.example.firebase.FirestoreUiState
import com.example.firebase.TedoolsAiViewModel
import com.example.firebase.attemptAutoSignIn
import com.example.firebase.authStateFlow
import com.example.firebase.configureAppCheck
import com.example.model.CustomerPrefill
import com.example.model.SavedShipmentRef
import com.example.ui.TedoolsViewModel
import com.example.ui.TrackUiState
import com.example.ui.components.WhatsAppFab
import com.example.ui.components.openWhatsApp
import com.example.ui.screens.AiAssistantScreen
import com.example.ui.screens.AlertsScreen
import com.example.ui.screens.BookPickupScreen
import com.example.ui.screens.ConsolidateScreen
import com.example.ui.screens.DirectShippingScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.InfoScreen
import com.example.ui.screens.MyShipmentsScreen
import com.example.ui.screens.PayWaybillScreen
import com.example.ui.screens.ProfileScreen
import com.example.ui.screens.StaffCreateShipmentScreen
import com.example.ui.screens.StaffDashboardScreen
import com.example.ui.screens.StaffLoginScreen
import com.example.ui.screens.StaffShipmentDetailScreen
import com.example.ui.screens.TrackResultScreen
import com.example.ui.screens.WelcomeScreen
import com.example.ui.theme.BrandEmber
import com.example.ui.theme.TedoolsTheme
import com.example.ui.theme.WarmPeachSurface
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    configureAppCheck(this, intent)
    enableEdgeToEdge()
    setContent {
      TedoolsTheme {
        TedoolsApp()
      }
    }
  }
}

private data class BottomNavTab(
  val route: String,
  val label: String,
  val selectedIcon: ImageVector,
  val unselectedIcon: ImageVector,
  val testTag: String,
)

@Composable
fun TedoolsApp(
  viewModel: TedoolsViewModel = viewModel(),
  aiViewModel: TedoolsAiViewModel = viewModel(),
) {
  val context = LocalContext.current
  val scope = rememberCoroutineScope()
  val credentialManager = remember(context) { CredentialManager.create(context) }

  val firebaseUser by
    remember { Firebase.auth.authStateFlow() }
      .collectAsStateWithLifecycle(initialValue = Firebase.auth.currentUser)

  LaunchedEffect(Unit) {
    attemptAutoSignIn(
      context = context,
      credentialManager = credentialManager,
      onAuthSuccess = {},
      onUnauthenticated = {},
      scope = scope,
    )
  }

  val authUid = firebaseUser?.uid
  if (authUid != null && authUid.isNotBlank()) {
    key(authUid) {
      val firebaseVm: FirebaseSyncViewModel =
        viewModel(
          key = authUid,
          factory =
            viewModelFactory {
              initializer {
                val app =
                  checkNotNull(this[APPLICATION_KEY]) {
                    "APPLICATION_KEY missing from CreationExtras"
                  }
                val databaseId = app.getString(R.string.firestore_database_id)
                val db = FirebaseFirestore.getInstance(databaseId)
                FirebaseSyncViewModel(FirestoreRepository(db), authUid)
              }
            },
        )
      TedoolsMainScaffold(
        viewModel = viewModel,
        aiViewModel = aiViewModel,
        firebaseUser = firebaseUser,
        firebaseVm = firebaseVm,
      )
    }
  } else {
    key("guest") {
      TedoolsMainScaffold(
        viewModel = viewModel,
        aiViewModel = aiViewModel,
        firebaseUser = null,
        firebaseVm = null,
      )
    }
  }
}

@Composable
private fun TedoolsMainScaffold(
  viewModel: TedoolsViewModel,
  aiViewModel: TedoolsAiViewModel,
  firebaseUser: FirebaseUser?,
  firebaseVm: FirebaseSyncViewModel?,
) {
  val context = LocalContext.current
  val navController = rememberNavController()
  val backStackEntry by navController.currentBackStackEntryAsState()
  val currentRoute = backStackEntry?.destination?.route ?: "home"
  val isChromeHidden = currentRoute.startsWith("admin") || currentRoute == "welcome"

  val snackbarHostState = remember { SnackbarHostState() }
  val scope = rememberCoroutineScope()

  val showMessage: (String) -> Unit = remember {
    { msg ->
      scope.launch {
        snackbarHostState.currentSnackbarData?.dismiss()
        snackbarHostState.showSnackbar(msg)
      }
    }
  }

  LaunchedEffect(Unit) {
    viewModel.toastEvents.collect { message ->
      snackbarHostState.currentSnackbarData?.dismiss()
      snackbarHostState.showSnackbar(message)
    }
  }

  val onboardingDone by viewModel.onboardingDone.collectAsStateWithLifecycle()
  val session by viewModel.session.collectAsStateWithLifecycle()
  val recentNumbers by viewModel.recentNumbers.collectAsStateWithLifecycle()
  val savedShipments by viewModel.savedShipments.collectAsStateWithLifecycle()
  val savedLoading by viewModel.savedLoading.collectAsStateWithLifecycle()
  val savedNumbers by viewModel.savedNumbers.collectAsStateWithLifecycle()
  val alerts by viewModel.alerts.collectAsStateWithLifecycle()
  val pendingCounts by viewModel.pendingCounts.collectAsStateWithLifecycle()
  val trackState by viewModel.trackState.collectAsStateWithLifecycle()
  val isRefreshingTracking by viewModel.isRefreshingTracking.collectAsStateWithLifecycle()
  val lastTrackingSyncMillis by viewModel.lastTrackingSyncMillis.collectAsStateWithLifecycle()
  val payState by viewModel.payState.collectAsStateWithLifecycle()
  val paystackVerifyState by viewModel.paystackVerifyState.collectAsStateWithLifecycle()
  val authBusy by viewModel.authBusy.collectAsStateWithLifecycle()
  val staffState by viewModel.staffState.collectAsStateWithLifecycle()
  val staffDetailState by viewModel.staffDetailState.collectAsStateWithLifecycle()
  val createShipmentBusy by viewModel.createShipmentBusy.collectAsStateWithLifecycle()
  val staffRiders by viewModel.staffRiders.collectAsStateWithLifecycle()
  val aiInsightState by aiViewModel.insightState.collectAsStateWithLifecycle()
  val aiChatMessages by aiViewModel.chatMessages.collectAsStateWithLifecycle()
  val aiChatState by aiViewModel.chatState.collectAsStateWithLifecycle()

  val cloudProfileState =
    firebaseVm?.profileState?.collectAsStateWithLifecycle()?.value
  val cloudSavedState =
    firebaseVm?.savedShipmentsState?.collectAsStateWithLifecycle()?.value
  val cloudHistoryState =
    firebaseVm?.trackingHistoryState?.collectAsStateWithLifecycle()?.value

  val cloudProfile = (cloudProfileState as? FirestoreUiState.Success)?.data
  val customerPrefill =
    remember(cloudProfile, firebaseUser, session) {
      CustomerPrefill(
        name =
          cloudProfile?.displayName?.takeIf { it.isNotBlank() }
            ?: firebaseUser?.displayName?.takeIf { it.isNotBlank() }
            ?: session?.name.orEmpty(),
        email =
          firebaseUser?.email?.takeIf { it.isNotBlank() }
            ?: cloudProfile?.email?.takeIf { it.isNotBlank() }
            ?: session?.email.orEmpty(),
        phone =
          cloudProfile?.phone?.takeIf { it.isNotBlank() }
            ?: session?.phone.orEmpty(),
        address =
          cloudProfile?.address?.takeIf { it.isNotBlank() }
            ?: session?.address.orEmpty(),
      )
    }

  val isCustomerSignedIn = firebaseUser != null || session != null
  val isStaff = session != null && session?.role != "customer"

  // Show Welcome onboarding screen once on first launch if not signed in yet,
  // and advance automatically to Home if background Google auto-sign-in completes.
  LaunchedEffect(onboardingDone, isCustomerSignedIn, currentRoute) {
    if (onboardingDone == false && !isCustomerSignedIn && currentRoute == "home") {
      navController.navigate("welcome") {
        popUpTo("home") { inclusive = true }
        launchSingleTop = true
      }
    } else if (isCustomerSignedIn && currentRoute == "welcome") {
      viewModel.completeOnboarding()
      navController.navigate("home") {
        popUpTo("welcome") { inclusive = true }
        launchSingleTop = true
      }
    }
  }

  // Initialize customer profile in Firestore & sync saved shipments on Google Sign-In
  LaunchedEffect(firebaseUser?.uid) {
    if (firebaseUser != null && firebaseVm != null) {
      viewModel.completeOnboarding()
      firebaseVm.ensureInitialized(
        displayName = firebaseUser.displayName.orEmpty(),
        email = firebaseUser.email.orEmpty(),
      )
      firebaseVm.syncSavedFromApp(savedShipments)
    }
  }

  LaunchedEffect(cloudSavedState) {
    if (cloudSavedState is FirestoreUiState.Success) {
      val refs =
        cloudSavedState.data.map {
          SavedShipmentRef(trackingNumber = it.trackingNumber, notify = it.notifyEnabled)
        }
      viewModel.syncCloudRefs(refs)
    }
  }

  LaunchedEffect(cloudHistoryState) {
    if (cloudHistoryState is FirestoreUiState.Success) {
      val nums = cloudHistoryState.data.map { it.trackingNumber }.filter { it.isNotBlank() }
      viewModel.mergeCloudRecentNumbers(nums)
    }
  }

  val tabs = remember {
    listOf(
      BottomNavTab("home", "Home", Icons.Filled.Home, Icons.Outlined.Home, "nav_home"),
      BottomNavTab("consolidate", "Consol", Icons.Filled.Inventory2, Icons.Outlined.Inventory2, "nav_consol"),
      BottomNavTab("shipments", "Waybill", Icons.Filled.Description, Icons.Outlined.Description, "nav_waybill"),
      BottomNavTab("alerts", "Message", Icons.Filled.Notifications, Icons.Outlined.Notifications, "nav_message"),
      BottomNavTab("profile", "Account", Icons.Filled.Person, Icons.Outlined.Person, "nav_account"),
    )
  }

  val navigateToTrack: (String) -> Unit = { number ->
    val clean = number.trim()
    if (clean.isNotEmpty()) {
      firebaseVm?.recordTrackingHistory(clean)
      navController.navigate("track/${Uri.encode(clean)}")
    }
  }

  val navigateToPay: (String?) -> Unit = { number ->
    if (number.isNullOrBlank()) {
      viewModel.loadPayWaybill("")
      navController.navigate("pay")
    } else {
      navController.navigate("pay?number=${Uri.encode(number.trim())}")
    }
  }

  val navigateTab: (String) -> Unit = { route ->
    navController.navigate(route) {
      popUpTo("home") { inclusive = false }
      launchSingleTop = true
    }
  }

  Scaffold(
    containerColor = MaterialTheme.colorScheme.background,
    contentWindowInsets = WindowInsets(0, 0, 0, 0),
    snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
    floatingActionButton = {
      if (!isChromeHidden) {
        WhatsAppFab(onClick = { openWhatsApp(context) })
      }
    },
    bottomBar = {
      if (!isChromeHidden) {
        NavigationBar(
          containerColor = MaterialTheme.colorScheme.surface,
          tonalElevation = 3.dp,
        ) {
          tabs.forEach { tab ->
            val selected =
              when (tab.route) {
                "home" -> currentRoute == "home" || currentRoute.startsWith("track/")
                else -> currentRoute == tab.route
              }
            NavigationBarItem(
              selected = selected,
              onClick = { navigateTab(tab.route) },
              icon = {
                Icon(
                  imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                  contentDescription = tab.label,
                )
              },
              label = { Text(tab.label, maxLines = 1) },
              colors =
                NavigationBarItemDefaults.colors(
                  selectedIconColor = BrandEmber,
                  selectedTextColor = BrandEmber,
                  indicatorColor = WarmPeachSurface,
                  unselectedIconColor = Color(0xFF7D8597),
                  unselectedTextColor = Color(0xFF7D8597),
                ),
              modifier = Modifier.testTag(tab.testTag),
            )
          }
        }
      }
    },
  ) { innerPadding ->
    Box(
      modifier =
        Modifier.fillMaxSize()
          .background(MaterialTheme.colorScheme.background)
          .padding(innerPadding),
      contentAlignment = Alignment.TopCenter,
    ) {
      NavHost(
        navController = navController,
        startDestination = "home",
        modifier = Modifier.widthIn(max = 640.dp).fillMaxSize(),
      ) {
        composable("welcome") {
          WelcomeScreen(
            onGoogleSignedIn = {
              viewModel.completeOnboarding()
              showMessage("Welcome! Your Google account is connected.")
              navController.navigate("home") {
                popUpTo("welcome") { inclusive = true }
              }
            },
            onUseEmailLogin = {
              viewModel.completeOnboarding()
              navController.navigate("profile") {
                popUpTo("welcome") { inclusive = true }
              }
            },
            onStaffLogin = {
              viewModel.completeOnboarding()
              navController.navigate("admin") {
                popUpTo("welcome") { inclusive = false }
              }
            },
            onContinueAsGuest = {
              viewModel.completeOnboarding()
              navController.navigate("home") {
                popUpTo("welcome") { inclusive = true }
              }
            },
            onAuthError = showMessage,
          )
        }

        composable("home") {
          HomeScreen(
            recentNumbers = recentNumbers,
            pendingCounts = pendingCounts,
            customerName = customerPrefill.name.takeIf { it.isNotBlank() },
            isSignedIn = isCustomerSignedIn,
            isStaff = isStaff,
            onTrack = navigateToTrack,
            onConsolidate = { navController.navigate("consolidate") },
            onDirectShipping = { navController.navigate("direct") },
            onPickup = { navController.navigate("pickup") },
            onTransitInfo = { navController.navigate("info/transit") },
            onProhibitedInfo = { navController.navigate("info/prohibited") },
            onPayWaybill = { navigateToPay(null) },
            onAlerts = { navigateTab("alerts") },
            onShipments = { navigateTab("shipments") },
            onAskAi = { navController.navigate("assistant") },
            onOpenAccount = { navigateTab("profile") },
            onOpenStaff = { navController.navigate("admin") },
            onGoogleSignedIn = {
              viewModel.completeOnboarding()
              showMessage("Signed in with Google! Your details & shipments are synced.")
            },
            onAuthError = showMessage,
          )
        }

        composable("assistant") {
          AiAssistantScreen(
            messages = aiChatMessages,
            chatState = aiChatState,
            onSendMessage = { aiViewModel.sendChatMessage(it) },
            onResetChat = { aiViewModel.resetChat() },
            onBack = { navController.popBackStack() },
          )
        }

        composable(
          route = "track/{number}",
          arguments = listOf(navArgument("number") { type = NavType.StringType }),
        ) { entry ->
          val rawArg = entry.arguments?.getString("number").orEmpty()
          val trackingNumber = Uri.decode(rawArg)
          LaunchedEffect(trackingNumber) {
            aiViewModel.clearInsightForNumber(trackingNumber)
            viewModel.loadTracking(trackingNumber)
          }
          TrackResultScreen(
            state = trackState,
            savedNumbers = savedNumbers,
            isRefreshing = isRefreshingTracking,
            lastSyncedAtMillis = lastTrackingSyncMillis,
            aiInsightState = aiInsightState,
            onExplainWithAi = { aiViewModel.analyzeShipment(it) },
            onOpenAiChat = { navController.navigate("assistant") },
            onBack = { navController.popBackStack() },
            onRetry = { viewModel.loadTracking(trackingNumber) },
            onRefreshLive = { viewModel.loadTracking(trackingNumber, silent = true) },
            onToggleSaved = { tn ->
              val willSave = !savedNumbers.contains(tn)
              viewModel.toggleSaved(tn)
              if (firebaseVm != null) {
                if (willSave) {
                  val found = (trackState as? TrackUiState.Found)?.result?.shipment
                  firebaseVm.saveShipment(
                    trackingNumber = tn,
                    notifyEnabled = true,
                    origin = found?.origin.orEmpty(),
                    destination = found?.destination.orEmpty(),
                    lastStatus = found?.status.orEmpty(),
                  )
                } else {
                  firebaseVm.removeSavedShipment(tn)
                }
              }
            },
            onPayWaybill = { navigateToPay(it) },
          )
        }

        composable("consolidate") {
          ConsolidateScreen(
            prefill = customerPrefill,
            onBack = {
              if (!navController.popBackStack()) navigateTab("home")
            },
            onValidationError = showMessage,
          )
        }

        composable("direct") {
          DirectShippingScreen(
            prefill = customerPrefill,
            onBack = { navController.popBackStack() },
            onValidationError = showMessage,
          )
        }

        composable("pickup") {
          BookPickupScreen(
            prefill = customerPrefill,
            onBack = { navController.popBackStack() },
            onValidationError = showMessage,
          )
        }

        composable(
          route = "info/{topic}",
          arguments = listOf(navArgument("topic") { type = NavType.StringType }),
        ) { entry ->
          val topic = entry.arguments?.getString("topic") ?: "transit"
          InfoScreen(
            topic = topic,
            onBack = { navController.popBackStack() },
          )
        }

        composable(
          route = "pay?number={number}",
          arguments =
            listOf(
              navArgument("number") {
                type = NavType.StringType
                nullable = true
                defaultValue = null
              }
            ),
        ) { entry ->
          val encoded = entry.arguments?.getString("number")
          val initialNumber = encoded?.let { Uri.decode(it) }
          PayWaybillScreen(
            initialNumber = initialNumber,
            payState = payState,
            verifyState = paystackVerifyState,
            prefill = customerPrefill,
            onLookupNumber = { viewModel.loadPayWaybill(it) },
            onVerifyReference = { ref, tn -> viewModel.verifyPaystackPayment(ref, tn) },
            onBack = { navController.popBackStack() },
            onBackToTracking = { navigateToTrack(it) },
            onShowMessage = showMessage,
          )
        }

        composable("shipments") {
          LaunchedEffect(Unit) {
            viewModel.refreshSavedShipments()
          }
          MyShipmentsScreen(
            savedShipments = savedShipments,
            isLoading = savedLoading,
            firebaseUser = firebaseUser,
            onGoogleSignedIn = { showMessage("Signed in with Google! Your shipments are backed up.") },
            onRefreshLive = { viewModel.refreshSavedShipments(silent = true) },
            onOpenShipment = navigateToTrack,
            onRemoveShipment = { tn ->
              viewModel.removeSaved(tn)
              firebaseVm?.removeSavedShipment(tn)
            },
            onGoHome = { navigateTab("home") },
            onShowMessage = showMessage,
          )
        }

        composable("alerts") {
          LaunchedEffect(Unit) {
            viewModel.refreshSavedShipments()
          }
          AlertsScreen(
            savedShipments = savedShipments,
            alerts = alerts,
            isLoading = savedLoading,
            firebaseUser = firebaseUser,
            onGoogleSignedIn = { showMessage("Signed in with Google! Alert settings synced.") },
            onRefreshLive = { viewModel.refreshSavedShipments(silent = true) },
            onToggleNotify = { tn, enabled ->
              viewModel.setNotify(tn, enabled)
              firebaseVm?.setNotify(tn, enabled)
            },
            onShowMessage = showMessage,
          )
        }

        composable("profile") {
          ProfileScreen(
            session = session,
            authBusy = authBusy,
            firebaseUser = firebaseUser,
            cloudProfileState = cloudProfileState,
            recentNumbers = recentNumbers,
            onGoogleSignedIn = {
              viewModel.completeOnboarding()
              showMessage("Welcome! Your Google account is ready.")
            },
            onSaveAccountDetails = { name, email, phone, address ->
              if (firebaseVm != null) {
                firebaseVm.upsertProfile(name, email, phone, address) { res ->
                  res.onSuccess {
                    if (session != null) {
                      viewModel.updateProfile(name, phone, address)
                    } else {
                      showMessage("Your details have been saved")
                    }
                  }.onFailure {
                    showMessage(it.localizedMessage ?: "Could not save details")
                  }
                }
              } else if (session != null) {
                viewModel.updateProfile(name, phone, address)
              }
            },
            onSignIn = { email, pass ->
              viewModel.completeOnboarding()
              viewModel.signIn(email, pass)
            },
            onSignUp = { email, pass, name, phone ->
              viewModel.completeOnboarding()
              viewModel.signUp(email, pass, name, phone)
            },
            onSignOutAll = {
              if (session != null) {
                viewModel.signOut()
              } else {
                showMessage("Signed out")
              }
            },
            onTrackPackage = navigateToTrack,
            onOpenStaff = { navController.navigate("admin") },
            onShowMessage = showMessage,
          )
        }

        composable("admin") {
          val activeSession = session
          if (activeSession == null || activeSession.role == "customer") {
            StaffLoginScreen(
              session = activeSession,
              authBusy = authBusy,
              onSignIn = { email, pass -> viewModel.signIn(email, pass) },
              onBack = {
                if (!navController.popBackStack()) navigateTab("profile")
              },
              onShowMessage = showMessage,
            )
          } else {
            LaunchedEffect(activeSession.id, activeSession.role) {
              viewModel.loadStaffDashboard()
            }
            StaffDashboardScreen(
              session = activeSession,
              state = staffState,
              onBackToApp = {
                navController.navigate("home") {
                  popUpTo("home") { inclusive = false }
                  launchSingleTop = true
                }
              },
              onSignOut = { viewModel.signOut() },
              onOpenCreate = { navController.navigate("admin/new") },
              onSearchOrFilterChange = { query, filter ->
                viewModel.updateStaffFilter(query, filter)
              },
              onOpenShipment = { id -> navController.navigate("admin/ship/${Uri.encode(id)}") },
              onRetry = { viewModel.loadStaffDashboard() },
            )
          }
        }

        composable("admin/new") {
          val activeSession = session
          if (activeSession == null || activeSession.role != "admin") {
            LaunchedEffect(Unit) {
              navController.popBackStack()
            }
          } else {
            StaffCreateShipmentScreen(
              riders = staffRiders,
              isBusy = createShipmentBusy,
              onLoadRiders = { viewModel.loadRidersForCreate() },
              onBack = { navController.popBackStack() },
              onCreateShipment = { input ->
                viewModel.createShipment(input) { created ->
                  navController.navigate("admin/ship/${Uri.encode(created.id)}") {
                    popUpTo("admin/new") { inclusive = true }
                  }
                }
              },
              onShowMessage = showMessage,
            )
          }
        }

        composable(
          route = "admin/ship/{id}",
          arguments = listOf(navArgument("id") { type = NavType.StringType }),
        ) { entry ->
          val id = Uri.decode(entry.arguments?.getString("id").orEmpty())
          val activeSession = session
          if (activeSession == null || activeSession.role == "customer") {
            LaunchedEffect(Unit) {
              navController.popBackStack()
            }
          } else {
            LaunchedEffect(id) {
              viewModel.loadStaffShipmentDetail(id)
            }
            StaffShipmentDetailScreen(
              shipmentId = id,
              session = activeSession,
              detailState = staffDetailState,
              onBack = { navController.popBackStack() },
              onRetry = { viewModel.loadStaffShipmentDetail(id) },
              onAssignRider = { shipmentId, riderId ->
                viewModel.assignRider(shipmentId, riderId)
              },
              onUpdateStatus = { shipmentId, status, location, note ->
                viewModel.updateShipmentStatus(shipmentId, status, location, note)
              },
            )
          }
        }
      }
    }
  }
}
