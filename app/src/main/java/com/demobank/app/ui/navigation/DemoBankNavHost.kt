package com.demobank.app.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.demobank.app.ui.bfsi.BfsiLocatorScreen
import com.demobank.app.ui.bfsi.BfsiTransferScreen
import com.demobank.app.ui.ecommerce.CommerceCartScreen
import com.demobank.app.ui.ecommerce.CommerceCheckoutScreen
import com.demobank.app.ui.ecommerce.CommerceHomeScreen
import com.demobank.app.ui.ecommerce.CommerceShippingScreen
import com.demobank.app.ui.ecommerce.CommerceVisualSearchScreen
import com.demobank.app.ui.healthcare.HealthHomeScreen
import com.demobank.app.ui.healthcare.HealthNearbyScreen
import com.demobank.app.ui.healthcare.HealthPrescriptionScreen
import com.demobank.app.ui.healthcare.HealthRecordsScreen
import com.demobank.app.ui.debug.DebugAudioScreen
import com.demobank.app.ui.debug.DebugBarcodeScreen
import com.demobank.app.ui.debug.DebugBiometricScreen
import com.demobank.app.ui.debug.DebugFilesScreen
import com.demobank.app.ui.debug.DebugGeoIpScreen
import com.demobank.app.ui.debug.DebugGpsScreen
import com.demobank.app.ui.debug.DebugHubScreen
import com.demobank.app.ui.debug.DebugImageScreen
import com.demobank.app.ui.debug.DebugNetworkScreen
import com.demobank.app.ui.debug.DebugDeepLinkScreen
import com.demobank.app.ui.debug.DebugOtpScreen
import com.demobank.app.ui.debug.DebugVideoScreen
import com.demobank.app.ui.landing.DomainSelectorScreen
import com.demobank.app.ui.landing.MasterSplashScreen
import com.demobank.app.ui.screens.DashboardScreen
import com.demobank.app.ui.screens.DepositScreen
import com.demobank.app.ui.screens.KycVerificationScreen
import com.demobank.app.ui.screens.PhoneOtpScreen
import com.demobank.app.ui.screens.ProfileScreen
import com.demobank.app.ui.screens.ProfileSetupScreen
import com.demobank.app.ui.screens.WithdrawScreen
import com.demobank.app.ui.shared.SharedRegistrationScreen
import com.demobank.app.ui.theme.AppDomain
import com.demobank.app.ui.theme.DomainTheme
import com.demobank.app.ui.theme.MasterTheme
import com.demobank.app.ui.travel.TravelBookingScreen
import com.demobank.app.ui.travel.TravelHomeScreen
import com.demobank.app.ui.travel.TravelLocalScreen
import com.demobank.app.ui.travel.TravelPassportScreen
import com.demobank.app.viewmodel.DemoBankViewModel

@Composable
fun AppNavHost(
    navController: NavHostController,
    viewModel: DemoBankViewModel,
    modifier: Modifier = Modifier,
    startDestination: String = Screen.Splash.route,
    pendingDeepLink: StateFlow<String?>? = null,
    onDeepLinkConsumed: () -> Unit = {}
) {
    var selectedDomain by rememberSaveable { mutableStateOf(AppDomain.BFSI.id) }
    val domain = AppDomain.fromId(selectedDomain)
    val profile by viewModel.userProfile.collectAsStateWithLifecycle()

    LaunchedEffect(profile.selectedDomainId, profile.isOnboardingComplete) {
        if (profile.isOnboardingComplete && profile.selectedDomainId.isNotBlank()) {
            selectedDomain = profile.selectedDomainId
        }
    }

    fun goToSelector() {
        navController.navigate(Screen.DomainSelector.route) {
            popUpTo(navController.graph.id) {
                inclusive = false
            }
            launchSingleTop = true
        }
    }

    fun backToDomainSelector() {
        if (!navController.popBackStack(Screen.DomainSelector.route, inclusive = false)) {
            goToSelector()
        }
    }

    fun homeRoute(chosen: AppDomain) = when (chosen) {
        AppDomain.ECOMMERCE -> Screen.CommerceHome.route
        AppDomain.HEALTHCARE -> Screen.HealthHome.route
        AppDomain.BFSI -> Screen.Dashboard.route
        AppDomain.TRAVEL -> Screen.TravelHome.route
    }

    fun goDomainHome(chosen: AppDomain = AppDomain.fromId(selectedDomain)) {
        selectedDomain = chosen.id
        navController.navigate(homeRoute(chosen)) {
            popUpTo(Screen.DomainSelector.route) { inclusive = false }
            launchSingleTop = true
        }
    }

    val fallbackLink = remember { MutableStateFlow<String?>(null) }
    val incoming by (pendingDeepLink ?: fallbackLink).collectAsStateWithLifecycle()
    LaunchedEffect(incoming) {
        val route = incoming?.takeIf { DeepLinks.isKnown(it) } ?: return@LaunchedEffect
        try {
            navController.navigate(route) { launchSingleTop = true }
        } catch (_: IllegalArgumentException) {
            // Unknown graph route — ignore so the pending link is still consumed.
        }
        onDeepLinkConsumed()
    }

    NavHost(
            navController = navController,
            startDestination = startDestination,
            modifier = modifier
        ) {
            composable(Screen.Splash.route) {
                MasterTheme {
                    MasterSplashScreen(
                        viewModel = viewModel,
                        onFinished = { profile ->
                            if (profile.isOnboardingComplete) {
                                val resumed = AppDomain.fromId(
                                    profile.selectedDomainId.ifBlank { selectedDomain }
                                )
                                selectedDomain = resumed.id
                                navController.navigate(homeRoute(resumed)) {
                                    popUpTo(Screen.Splash.route) { inclusive = true }
                                    launchSingleTop = true
                                }
                            } else {
                                navController.navigate(Screen.DomainSelector.route) {
                                    popUpTo(Screen.Splash.route) { inclusive = true }
                                }
                            }
                        }
                    )
                }
            }

            composable(Screen.DomainSelector.route) {
                MasterTheme {
                    DomainSelectorScreen(
                        viewModel = viewModel,
                        onDomainSelected = { chosen ->
                            viewModel.saveSelectedDomain(chosen.id)
                            if (profile.isOnboardingComplete) {
                                selectedDomain = chosen.id
                                goDomainHome(chosen)
                            } else {
                                navController.navigate(Screen.Register.create(chosen))
                            }
                        },
                        onOpenStandalone = { navController.navigate(Screen.DebugHub.route) }
                    )
                }
            }

            composable(Screen.DebugHub.route) {
                MasterTheme {
                    DebugHubScreen(
                        onBack = { navController.popBackStack() },
                        onOpen = { route -> navController.navigate(route) }
                    )
                }
            }
            composable(Screen.DebugImage.route) {
                MasterTheme { DebugImageScreen(onBack = { navController.popBackStack() }) }
            }
            composable(Screen.DebugBiometric.route) {
                MasterTheme { DebugBiometricScreen(onBack = { navController.popBackStack() }) }
            }
            composable(Screen.DebugVideo.route) {
                MasterTheme { DebugVideoScreen(onBack = { navController.popBackStack() }) }
            }
            composable(Screen.DebugFiles.route) {
                MasterTheme { DebugFilesScreen(onBack = { navController.popBackStack() }) }
            }
            composable(Screen.DebugAudio.route) {
                MasterTheme { DebugAudioScreen(onBack = { navController.popBackStack() }) }
            }
            composable(Screen.DebugBarcode.route) {
                MasterTheme {
                    DebugBarcodeScreen(
                        viewModel = viewModel,
                        onBack = { navController.popBackStack() }
                    )
                }
            }
            composable(Screen.DebugGeoIp.route) {
                MasterTheme {
                    DebugGeoIpScreen(
                        viewModel = viewModel,
                        onBack = { navController.popBackStack() }
                    )
                }
            }
            composable(Screen.DebugNetwork.route) {
                MasterTheme {
                    DebugNetworkScreen(
                        viewModel = viewModel,
                        onBack = { navController.popBackStack() }
                    )
                }
            }
            composable(Screen.DebugGps.route) {
                MasterTheme {
                    DebugGpsScreen(
                        viewModel = viewModel,
                        onBack = { navController.popBackStack() }
                    )
                }
            }
            composable(Screen.DebugOtp.route) {
                MasterTheme {
                    DebugOtpScreen(
                        viewModel = viewModel,
                        onBack = { navController.popBackStack() }
                    )
                }
            }
            composable(Screen.DebugDeepLink.route) {
                MasterTheme {
                    DebugDeepLinkScreen(onBack = { navController.popBackStack() })
                }
            }

            composable(
                route = Screen.Register.route,
                arguments = listOf(navArgument("domain") { type = NavType.StringType })
            ) { entry ->
                val chosen = AppDomain.fromId(entry.arguments?.getString("domain"))
                DomainTheme(domain = chosen) {
                    SharedRegistrationScreen(
                        domain = chosen,
                        viewModel = viewModel,
                        onBack = { backToDomainSelector() },
                        onRegistered = {
                            navController.navigate(Screen.OnboardProfile.create(chosen))
                        }
                    )
                }
            }

            composable(
                route = Screen.OnboardProfile.route,
                arguments = listOf(navArgument("domain") { type = NavType.StringType })
            ) { entry ->
                val chosen = AppDomain.fromId(entry.arguments?.getString("domain"))
                DomainTheme(domain = chosen) {
                    ProfileSetupScreen(
                        viewModel = viewModel,
                        onBack = { navController.popBackStack() },
                        onNext = { navController.navigate(Screen.OnboardKyc.create(chosen)) }
                    )
                }
            }

            composable(
                route = Screen.OnboardKyc.route,
                arguments = listOf(navArgument("domain") { type = NavType.StringType })
            ) { entry ->
                val chosen = AppDomain.fromId(entry.arguments?.getString("domain"))
                DomainTheme(domain = chosen) {
                    KycVerificationScreen(
                        viewModel = viewModel,
                        onBack = { navController.popBackStack() },
                        onNext = { navController.navigate(Screen.OnboardOtp.create(chosen)) }
                    )
                }
            }

            composable(
                route = Screen.OnboardOtp.route,
                arguments = listOf(navArgument("domain") { type = NavType.StringType })
            ) { entry ->
                val chosen = AppDomain.fromId(entry.arguments?.getString("domain"))
                DomainTheme(domain = chosen) {
                    PhoneOtpScreen(
                        viewModel = viewModel,
                        domainId = chosen.id,
                        onBack = { navController.popBackStack() },
                        onVerified = { goDomainHome(chosen) }
                    )
                }
            }

            composable(Screen.SharedBarcode.route) {
                DomainTheme(domain = AppDomain.ECOMMERCE) {
                    CommerceVisualSearchScreen(
                        viewModel = viewModel,
                        onBack = { navController.popBackStack() },
                        enableCart = true,
                        onAddToCart = { navController.navigate(Screen.CommerceCheckout.route) }
                    )
                }
            }
            composable(Screen.SharedProfilePhoto.route) {
                DomainTheme(domain = domain) {
                    ProfileSetupScreen(
                        viewModel = viewModel,
                        onBack = { navController.popBackStack() },
                        onNext = { navController.popBackStack() }
                    )
                }
            }
            composable(Screen.SharedKyc.route) {
                DomainTheme(domain = domain) {
                    KycVerificationScreen(
                        viewModel = viewModel,
                        onBack = { navController.popBackStack() },
                        onNext = { navController.popBackStack() }
                    )
                }
            }

            composable(Screen.CommerceHome.route) {
                DomainTheme(domain = AppDomain.ECOMMERCE) {
                    CommerceHomeScreen(
                        viewModel = viewModel,
                        onVisualSearch = { navController.navigate(Screen.SharedBarcode.route) },
                        onShipping = { navController.navigate(Screen.CommerceShipping.route) },
                        onCheckout = { navController.navigate(Screen.CommerceCheckout.route) },
                        onProfilePhoto = { navController.navigate(Screen.SharedProfilePhoto.route) },
                        onKyc = { navController.navigate(Screen.SharedKyc.route) },
                        onBack = ::goToSelector
                    )
                }
            }
            composable(Screen.CommerceVisualSearch.route) {
                DomainTheme(domain = AppDomain.ECOMMERCE) {
                    CommerceVisualSearchScreen(
                        viewModel = viewModel,
                        onBack = { navController.popBackStack() },
                        onAddToCart = { navController.navigate(Screen.CommerceCheckout.route) }
                    )
                }
            }
            composable(Screen.CommerceShipping.route) {
                DomainTheme(domain = AppDomain.ECOMMERCE) {
                    CommerceShippingScreen(
                        viewModel = viewModel,
                        onBack = { navController.popBackStack() }
                    )
                }
            }
            composable(Screen.CommerceCheckout.route) {
                DomainTheme(domain = AppDomain.ECOMMERCE) {
                    CommerceCheckoutScreen(
                        viewModel = viewModel,
                        onBack = { navController.popBackStack() },
                        onAuthorized = { navController.navigate(Screen.CommerceCart.route) }
                    )
                }
            }
            composable(Screen.CommerceCart.route) {
                DomainTheme(domain = AppDomain.ECOMMERCE) {
                    CommerceCartScreen(
                        viewModel = viewModel,
                        onBack = { navController.popBackStack() }
                    )
                }
            }

            composable(Screen.HealthHome.route) {
                DomainTheme(domain = AppDomain.HEALTHCARE) {
                    HealthHomeScreen(
                        viewModel = viewModel,
                        patientName = profile.username,
                        onNearby = { navController.navigate(Screen.HealthNearby.route) },
                        onPrescription = { navController.navigate(Screen.HealthPrescription.route) },
                        onRecords = { navController.navigate(Screen.HealthRecords.route) },
                        onProfilePhoto = { navController.navigate(Screen.SharedProfilePhoto.route) },
                        onKyc = { navController.navigate(Screen.SharedKyc.route) },
                        onBack = ::goToSelector
                    )
                }
            }
            composable(Screen.HealthNearby.route) {
                DomainTheme(domain = AppDomain.HEALTHCARE) {
                    HealthNearbyScreen(viewModel = viewModel, onBack = { navController.popBackStack() })
                }
            }
            composable(Screen.HealthPrescription.route) {
                DomainTheme(domain = AppDomain.HEALTHCARE) {
                    HealthPrescriptionScreen(onBack = { navController.popBackStack() })
                }
            }
            composable(Screen.HealthRecords.route) {
                DomainTheme(domain = AppDomain.HEALTHCARE) {
                    HealthRecordsScreen(viewModel = viewModel, onBack = { navController.popBackStack() })
                }
            }

            composable(Screen.TravelKyc.route) {
                DomainTheme(domain = AppDomain.TRAVEL) {
                    KycVerificationScreen(
                        viewModel = viewModel,
                        onBack = { navController.popBackStack() },
                        onNext = { navController.popBackStack() }
                    )
                }
            }
            composable(Screen.TravelHome.route) {
                DomainTheme(domain = AppDomain.TRAVEL) {
                    TravelHomeScreen(
                        viewModel = viewModel,
                        onLocal = { navController.navigate(Screen.TravelLocal.route) },
                        onPassport = { navController.navigate(Screen.TravelPassport.route) },
                        onKyc = { navController.navigate(Screen.SharedKyc.route) },
                        onBooking = { navController.navigate(Screen.TravelBooking.route) },
                        onProfilePhoto = { navController.navigate(Screen.SharedProfilePhoto.route) },
                        onBack = ::goToSelector
                    )
                }
            }
            composable(Screen.TravelLocal.route) {
                DomainTheme(domain = AppDomain.TRAVEL) {
                    TravelLocalScreen(viewModel = viewModel, onBack = { navController.popBackStack() })
                }
            }
            composable(Screen.TravelPassport.route) {
                DomainTheme(domain = AppDomain.TRAVEL) {
                    TravelPassportScreen(onBack = { navController.popBackStack() })
                }
            }
            composable(Screen.TravelBooking.route) {
                DomainTheme(domain = AppDomain.TRAVEL) {
                    TravelBookingScreen(viewModel = viewModel, onBack = { navController.popBackStack() })
                }
            }

            composable(Screen.BfsiProfileSetup.route) {
                DomainTheme(domain = AppDomain.BFSI) {
                    ProfileSetupScreen(
                        viewModel = viewModel,
                        onBack = { navController.popBackStack() },
                        onNext = { navController.navigate(Screen.KycVerification.route) }
                    )
                }
            }
            composable(Screen.KycVerification.route) {
                DomainTheme(domain = AppDomain.BFSI) {
                    KycVerificationScreen(
                        viewModel = viewModel,
                        onBack = { navController.popBackStack() },
                        onNext = { navController.navigate(Screen.PhoneOtp.route) }
                    )
                }
            }
            composable(Screen.PhoneOtp.route) {
                DomainTheme(domain = AppDomain.BFSI) {
                    PhoneOtpScreen(
                        viewModel = viewModel,
                        domainId = AppDomain.BFSI.id,
                        onBack = { navController.popBackStack() },
                        onVerified = { goDomainHome(AppDomain.BFSI) }
                    )
                }
            }
            composable(Screen.Dashboard.route) {
                DomainTheme(domain = AppDomain.BFSI) {
                    DashboardScreen(
                        viewModel = viewModel,
                        onDeposit = { navController.navigate(Screen.Deposit.route) },
                        onWithdraw = { navController.navigate(Screen.Withdraw.route) },
                        onProfile = { navController.navigate(Screen.Profile.route) },
                        onLocator = { navController.navigate(Screen.BfsiLocator.route) },
                        onTransfer = { navController.navigate(Screen.BfsiTransfer.route) },
                        onKyc = { navController.navigate(Screen.SharedKyc.route) },
                        onChangeDomain = ::goToSelector
                    )
                }
            }
            composable(Screen.Deposit.route) {
                DomainTheme(domain = AppDomain.BFSI) {
                    DepositScreen(
                        viewModel = viewModel,
                        onBack = { navController.popBackStack() },
                        onDone = { navController.popBackStack() }
                    )
                }
            }
            composable(Screen.Withdraw.route) {
                DomainTheme(domain = AppDomain.BFSI) {
                    WithdrawScreen(
                        viewModel = viewModel,
                        onBack = { navController.popBackStack() },
                        onDone = { navController.popBackStack() }
                    )
                }
            }
            composable(Screen.Profile.route) {
                DomainTheme(domain = AppDomain.BFSI) {
                    ProfileScreen(
                        viewModel = viewModel,
                        onBack = { navController.popBackStack() }
                    )
                }
            }
            composable(Screen.BfsiLocator.route) {
                DomainTheme(domain = AppDomain.BFSI) {
                    BfsiLocatorScreen(viewModel = viewModel, onBack = { navController.popBackStack() })
                }
            }
            composable(Screen.BfsiTransfer.route) {
                DomainTheme(domain = AppDomain.BFSI) {
                    BfsiTransferScreen(
                        viewModel = viewModel,
                        onBack = { navController.popBackStack() },
                        onDone = { navController.popBackStack() }
                    )
                }
            }
        }
}

@Composable
fun DemoBankNavHost(
    navController: NavHostController,
    viewModel: DemoBankViewModel,
    modifier: Modifier = Modifier,
    startDestination: String = Screen.Splash.route
) {
    AppNavHost(navController, viewModel, modifier)
}
