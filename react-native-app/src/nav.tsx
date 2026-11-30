import React, { createContext, useCallback, useContext, useEffect, useMemo, useState } from 'react';
import { BackHandler } from 'react-native';
import type { Domain } from './theme';

/**
 * A tiny stack navigator. Kept in-house (instead of a navigation library) so every
 * screen and the back button have fixed, predictable test IDs for Detox.
 */
export type Route =
  | { name: 'splash' }
  | { name: 'domainSelector' }
  | { name: 'standalone' }
  | { name: 'register'; domain: Domain }
  | { name: 'profilePhoto'; onboarding: boolean }
  | { name: 'kyc'; onboarding: boolean }
  | { name: 'otp' }
  | { name: 'commerceHome' }
  | { name: 'barcode' }
  | { name: 'shipping' }
  | { name: 'checkout' }
  | { name: 'cart' }
  | { name: 'dashboard' }
  | { name: 'deposit' }
  | { name: 'withdraw' }
  | { name: 'locator' }
  | { name: 'transfer' }
  | { name: 'healthHome' }
  | { name: 'nearby' }
  | { name: 'prescription' }
  | { name: 'records' }
  | { name: 'travelHome' }
  | { name: 'travelLocal' }
  | { name: 'passport' }
  | { name: 'booking' }
  | { name: 'gpsDemo' }
  | { name: 'biometricDemo' };

export type RouteName = Route['name'];

/** Screens drawn in the neutral "master" colors instead of the chosen domain's colors. */
export const MASTER_ROUTES: RouteName[] = ['splash', 'domainSelector', 'standalone', 'gpsDemo', 'biometricDemo'];

type Nav = {
  current: Route;
  depth: number;
  push: (r: Route) => void;
  pop: () => void;
  reset: (routes: Route[]) => void;
  /** Pops back to the nearest route with [name]; resets to it when not on the stack. */
  popTo: (name: RouteName) => void;
};

const NavCtx = createContext<Nav | null>(null);

export function NavigationProvider({ children }: { children: React.ReactNode }) {
  const [stack, setStack] = useState<Route[]>([{ name: 'splash' }]);

  const push = useCallback((r: Route) => setStack((s) => [...s, r]), []);
  const pop = useCallback(() => setStack((s) => (s.length > 1 ? s.slice(0, -1) : s)), []);
  const reset = useCallback((routes: Route[]) => setStack(routes), []);
  const popTo = useCallback(
    (name: RouteName) =>
      setStack((s) => {
        const i = s.map((r) => r.name).lastIndexOf(name);
        return i >= 0 ? s.slice(0, i + 1) : [{ name } as Route];
      }),
    [],
  );

  // Android hardware back button.
  useEffect(() => {
    const sub = BackHandler.addEventListener('hardwareBackPress', () => {
      if (stack.length > 1) {
        pop();
        return true;
      }
      return false;
    });
    return () => sub.remove();
  }, [stack.length, pop]);

  const value = useMemo(
    () => ({ current: stack[stack.length - 1], depth: stack.length, push, pop, reset, popTo }),
    [stack, push, pop, reset, popTo],
  );
  return <NavCtx.Provider value={value}>{children}</NavCtx.Provider>;
}

export function useNav(): Nav {
  const v = useContext(NavCtx);
  if (!v) throw new Error('useNav must be used inside NavigationProvider');
  return v;
}

export function homeRouteFor(domain: Domain): Route {
  switch (domain) {
    case 'ecommerce':
      return { name: 'commerceHome' };
    case 'healthcare':
      return { name: 'healthHome' };
    case 'bfsi':
      return { name: 'dashboard' };
    case 'travel':
      return { name: 'travelHome' };
  }
}
