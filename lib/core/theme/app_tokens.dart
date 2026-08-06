import 'package:flutter/material.dart';

/// Design tokens — source of truth for the "Field Command Center" system.
/// See DESIGN.md. Flat tonal-layering depth, no shadows, 44px touch targets.
abstract final class AppColors {
  static const Color navyTeal = Color(0xFF0D3B4E);
  static const Color navyTealDeep = Color(0xFF0A2D3B);
  static const Color navyTealLight = Color(0xFF1A5C74);
  static const Color amber = Color(0xFFF59E0B);
  static const Color coral = Color(0xFFEF4444);
  static const Color white = Color(0xFFFFFFFF);
  static const Color slate = Color(0xFF64748B);
  static const Color borderLight = Color(0xFFE2E8F0);
  static const Color surfaceMuted = Color(0xFFF8FAFC);
}

abstract final class AppSpacing {
  static const double xs = 4;
  static const double sm = 8;
  static const double md = 12;
  static const double lg = 16;
  static const double xl = 24;
  static const double touchTarget = 44;
}

abstract final class AppRadius {
  static const double sm = 4;
  static const double md = 8;
  static const double pill = 9999;
}
