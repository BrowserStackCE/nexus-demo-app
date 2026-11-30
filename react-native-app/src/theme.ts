/** Per-domain colors, matching the Android app's DomainTheme.kt (light schemes). */
export type Domain = 'ecommerce' | 'healthcare' | 'bfsi' | 'travel';

export type Palette = {
  primary: string;
  onPrimary: string;
  secondary: string;
  background: string;
  surface: string;
  text: string;
  muted: string;
  error: string;
  border: string;
};

const base = { onPrimary: '#FFFFFF', surface: '#FFFFFF', error: '#B3261E', border: '#E2E4EA' };

export const masterPalette: Palette = {
  ...base,
  primary: '#1B1F3B',
  secondary: '#6C63FF',
  background: '#F4F5FB',
  text: '#12141A',
  muted: '#5B6070',
};

export const domainPalettes: Record<Domain, Palette> = {
  ecommerce: { ...base, primary: '#E85D04', secondary: '#7B2CBF', background: '#FFF8F3', text: '#1C140E', muted: '#6B5A4E' },
  healthcare: { ...base, primary: '#0D9488', secondary: '#0284C7', background: '#F0FDFA', text: '#134E4A', muted: '#3F6B67' },
  bfsi: { ...base, primary: '#0B3D91', secondary: '#9C7A12', background: '#F5F7FB', text: '#1A1C1E', muted: '#545A66' },
  travel: { ...base, primary: '#E85A4F', secondary: '#0F8F80', background: '#FFF6F4', text: '#2B1210', muted: '#6E4F4B' },
};

export const domainInfo: Record<Domain, { title: string; sub: string; registerSub: string; emoji: string }> = {
  ecommerce: { title: 'E-commerce', sub: 'Shop, scan & checkout', registerSub: 'Create your shopper account', emoji: '🛍️' },
  healthcare: { title: 'Healthcare', sub: 'Care, records & nearby', registerSub: 'Create your patient account', emoji: '🩺' },
  bfsi: { title: 'BFSI', sub: 'Banking & transfers', registerSub: 'Create your banking profile', emoji: '🏦' },
  travel: { title: 'Travel', sub: 'Flights, stays & keys', registerSub: 'Create your traveler account', emoji: '✈️' },
};
