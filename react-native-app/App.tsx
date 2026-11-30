import { StatusBar } from 'expo-status-bar';
import React from 'react';
import { SafeAreaProvider } from 'react-native-safe-area-context';
import { NavigationProvider, Route, useNav } from './src/nav';
import { BarcodeScreen, CartScreen, CheckoutScreen, CommerceHomeScreen, ShippingScreen } from './src/screens/commerce';
import { DashboardScreen, DepositScreen, LocatorScreen, TransferScreen, WithdrawScreen } from './src/screens/bfsi';
import {
  BookingScreen,
  HealthHomeScreen,
  NearbyScreen,
  PassportScreen,
  PrescriptionScreen,
  RecordsScreen,
  TravelHomeScreen,
  TravelLocalScreen,
} from './src/screens/healthTravel';
import {
  DomainSelectorScreen,
  KycScreen,
  OtpScreen,
  ProfilePhotoScreen,
  RegisterScreen,
  SplashScreen,
} from './src/screens/onboarding';
import { BiometricDemoScreen, GpsDemoScreen, StandaloneHubScreen } from './src/screens/shared';
import { AppStateProvider } from './src/state';

function renderRoute(route: Route) {
  switch (route.name) {
    case 'splash':
      return <SplashScreen />;
    case 'domainSelector':
      return <DomainSelectorScreen />;
    case 'standalone':
      return <StandaloneHubScreen />;
    case 'register':
      return <RegisterScreen domain={route.domain} />;
    case 'profilePhoto':
      return <ProfilePhotoScreen onboarding={route.onboarding} />;
    case 'kyc':
      return <KycScreen onboarding={route.onboarding} />;
    case 'otp':
      return <OtpScreen />;
    case 'commerceHome':
      return <CommerceHomeScreen />;
    case 'barcode':
      return <BarcodeScreen />;
    case 'shipping':
      return <ShippingScreen />;
    case 'checkout':
      return <CheckoutScreen />;
    case 'cart':
      return <CartScreen />;
    case 'dashboard':
      return <DashboardScreen />;
    case 'deposit':
      return <DepositScreen />;
    case 'withdraw':
      return <WithdrawScreen />;
    case 'locator':
      return <LocatorScreen />;
    case 'transfer':
      return <TransferScreen />;
    case 'healthHome':
      return <HealthHomeScreen />;
    case 'nearby':
      return <NearbyScreen />;
    case 'prescription':
      return <PrescriptionScreen />;
    case 'records':
      return <RecordsScreen />;
    case 'travelHome':
      return <TravelHomeScreen />;
    case 'travelLocal':
      return <TravelLocalScreen />;
    case 'passport':
      return <PassportScreen />;
    case 'booking':
      return <BookingScreen />;
    case 'gpsDemo':
      return <GpsDemoScreen />;
    case 'biometricDemo':
      return <BiometricDemoScreen />;
  }
}

function CurrentScreen() {
  const { current, depth } = useNav();
  // Keyed by stack depth so each pushed screen gets fresh local state.
  return <React.Fragment key={`${depth}-${current.name}`}>{renderRoute(current)}</React.Fragment>;
}

export default function App() {
  return (
    <SafeAreaProvider>
      <AppStateProvider>
        <NavigationProvider>
          <StatusBar style="light" />
          <CurrentScreen />
        </NavigationProvider>
      </AppStateProvider>
    </SafeAreaProvider>
  );
}
