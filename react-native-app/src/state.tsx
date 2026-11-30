import AsyncStorage from '@react-native-async-storage/async-storage';
import React, { createContext, useCallback, useContext, useEffect, useMemo, useState } from 'react';
import type { Domain } from './theme';

export type CartItem = { name: string; sku: string; price: number };
export type Barcode = { raw: string; format: string };

export type Profile = {
  name: string;
  email: string;
  domain: Domain | null;
  photoUri: string | null;
  kycDocName: string | null;
  phone: string;
  onboarded: boolean;
  balance: number;
};

const emptyProfile: Profile = {
  name: '',
  email: '',
  domain: null,
  photoUri: null,
  kycDocName: null,
  phone: '',
  onboarded: false,
  balance: 0,
};

export const VALID_OTP = '1234';

export const CATALOG: CartItem[] = [
  { name: 'Aether Wireless Buds', sku: 'NX-BUD-01', price: 129.0 },
  { name: 'Nimbus Running Shoes', sku: 'NX-SHOE-02', price: 98.0 },
  { name: 'Lumen Desk Lamp', sku: 'NX-LAMP-03', price: 64.0 },
  { name: 'Cascade Water Bottle', sku: 'NX-BTL-04', price: 28.0 },
];

export const BARCODE_SAMPLE_PRODUCT: CartItem = {
  name: 'Nexus Sample Barcode Pack',
  sku: '8901234567890',
  price: 19.99,
};

type AppState = {
  hydrated: boolean;
  profile: Profile;
  cart: CartItem | null;
  barcode: Barcode | null;
  updateProfile: (patch: Partial<Profile>) => void;
  setCart: (item: CartItem | null) => void;
  setBarcode: (code: Barcode | null) => void;
  signOut: () => void;
};

const STORAGE_KEY = 'nexus_profile_v1';
const Ctx = createContext<AppState | null>(null);

export function AppStateProvider({ children }: { children: React.ReactNode }) {
  const [hydrated, setHydrated] = useState(false);
  const [profile, setProfile] = useState<Profile>(emptyProfile);
  const [cart, setCart] = useState<CartItem | null>(null);
  const [barcode, setBarcode] = useState<Barcode | null>(null);

  useEffect(() => {
    AsyncStorage.getItem(STORAGE_KEY)
      .then((raw) => raw && setProfile({ ...emptyProfile, ...JSON.parse(raw) }))
      .catch(() => undefined)
      .finally(() => setHydrated(true));
  }, []);

  useEffect(() => {
    if (hydrated) AsyncStorage.setItem(STORAGE_KEY, JSON.stringify(profile)).catch(() => undefined);
  }, [hydrated, profile]);

  const updateProfile = useCallback((patch: Partial<Profile>) => setProfile((p) => ({ ...p, ...patch })), []);
  const signOut = useCallback(() => {
    setProfile(emptyProfile);
    setCart(null);
    setBarcode(null);
  }, []);

  const value = useMemo(
    () => ({ hydrated, profile, cart, barcode, updateProfile, setCart, setBarcode, signOut }),
    [hydrated, profile, cart, barcode, updateProfile, signOut],
  );
  return <Ctx.Provider value={value}>{children}</Ctx.Provider>;
}

export function useAppState(): AppState {
  const v = useContext(Ctx);
  if (!v) throw new Error('useAppState must be used inside AppStateProvider');
  return v;
}
