import 'package:flutter/material.dart';

import 'state.dart';

/// Per-domain colors, matching the Android app's DomainTheme.kt (light schemes).
class Palette {
  const Palette({
    required this.primary,
    required this.secondary,
    required this.background,
    required this.text,
    required this.muted,
  });
  final Color primary;
  final Color secondary;
  final Color background;
  final Color text;
  final Color muted;

  ThemeData toTheme() {
    final scheme = ColorScheme.fromSeed(
      seedColor: primary,
      primary: primary,
      onPrimary: Colors.white,
      secondary: secondary,
      surface: Colors.white,
      onSurface: text,
    );
    return ThemeData(
      colorScheme: scheme,
      scaffoldBackgroundColor: background,
      appBarTheme: AppBarTheme(backgroundColor: primary, foregroundColor: Colors.white),
      useMaterial3: true,
    );
  }
}

const masterPalette = Palette(
  primary: Color(0xFF1B1F3B),
  secondary: Color(0xFF6C63FF),
  background: Color(0xFFF4F5FB),
  text: Color(0xFF12141A),
  muted: Color(0xFF5B6070),
);

const domainPalettes = <Domain, Palette>{
  Domain.ecommerce: Palette(
    primary: Color(0xFFE85D04),
    secondary: Color(0xFF7B2CBF),
    background: Color(0xFFFFF8F3),
    text: Color(0xFF1C140E),
    muted: Color(0xFF6B5A4E),
  ),
  Domain.healthcare: Palette(
    primary: Color(0xFF0D9488),
    secondary: Color(0xFF0284C7),
    background: Color(0xFFF0FDFA),
    text: Color(0xFF134E4A),
    muted: Color(0xFF3F6B67),
  ),
  Domain.bfsi: Palette(
    primary: Color(0xFF0B3D91),
    secondary: Color(0xFF9C7A12),
    background: Color(0xFFF5F7FB),
    text: Color(0xFF1A1C1E),
    muted: Color(0xFF545A66),
  ),
  Domain.travel: Palette(
    primary: Color(0xFFE85A4F),
    secondary: Color(0xFF0F8F80),
    background: Color(0xFFFFF6F4),
    text: Color(0xFF2B1210),
    muted: Color(0xFF6E4F4B),
  ),
};

class DomainInfo {
  const DomainInfo(this.title, this.sub, this.registerSub, this.emoji);
  final String title;
  final String sub;
  final String registerSub;
  final String emoji;
}

const domainInfo = <Domain, DomainInfo>{
  Domain.ecommerce: DomainInfo('E-commerce', 'Shop, scan & checkout', 'Create your shopper account', '🛍️'),
  Domain.healthcare: DomainInfo('Healthcare', 'Care, records & nearby', 'Create your patient account', '🩺'),
  Domain.bfsi: DomainInfo('BFSI', 'Banking & transfers', 'Create your banking profile', '🏦'),
  Domain.travel: DomainInfo('Travel', 'Flights, stays & keys', 'Create your traveler account', '✈️'),
};
