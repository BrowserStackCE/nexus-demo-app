import 'dart:convert';

import 'package:flutter/widgets.dart';
import 'package:shared_preferences/shared_preferences.dart';

enum Domain { ecommerce, healthcare, bfsi, travel }

class CartItem {
  const CartItem(this.name, this.sku, this.price);
  final String name;
  final String sku;
  final double price;
}

class ScannedBarcode {
  const ScannedBarcode(this.raw, this.format);
  final String raw;
  final String format;
}

const validOtp = '1234';

const catalog = <CartItem>[
  CartItem('Aether Wireless Buds', 'NX-BUD-01', 129.0),
  CartItem('Nimbus Running Shoes', 'NX-SHOE-02', 98.0),
  CartItem('Lumen Desk Lamp', 'NX-LAMP-03', 64.0),
  CartItem('Cascade Water Bottle', 'NX-BTL-04', 28.0),
];

const barcodeSampleProduct = CartItem('Nexus Sample Barcode Pack', '8901234567890', 19.99);

/// App-wide state (profile is saved to SharedPreferences, like DataStore on Android).
class AppState extends ChangeNotifier {
  static const _key = 'nexus_profile_v1';

  bool hydrated = false;
  String name = '';
  String email = '';
  Domain? domain;
  String? photoPath;
  String? kycDocName;
  String phone = '';
  bool onboarded = false;
  double balance = 0;

  CartItem? cart;
  ScannedBarcode? barcode;

  Future<void> load() async {
    try {
      final prefs = await SharedPreferences.getInstance();
      final raw = prefs.getString(_key);
      if (raw != null) {
        final m = jsonDecode(raw) as Map<String, dynamic>;
        name = m['name'] as String? ?? '';
        email = m['email'] as String? ?? '';
        final d = m['domain'] as String?;
        domain = d == null ? null : Domain.values.byName(d);
        photoPath = m['photoPath'] as String?;
        kycDocName = m['kycDocName'] as String?;
        phone = m['phone'] as String? ?? '';
        onboarded = m['onboarded'] as bool? ?? false;
        balance = (m['balance'] as num?)?.toDouble() ?? 0;
      }
    } catch (_) {
      // Corrupt or missing data: start fresh.
    }
    hydrated = true;
    notifyListeners();
  }

  void update(void Function(AppState s) change) {
    change(this);
    notifyListeners();
    _save();
  }

  Future<void> _save() async {
    final prefs = await SharedPreferences.getInstance();
    await prefs.setString(
      _key,
      jsonEncode({
        'name': name,
        'email': email,
        'domain': domain?.name,
        'photoPath': photoPath,
        'kycDocName': kycDocName,
        'phone': phone,
        'onboarded': onboarded,
        'balance': balance,
      }),
    );
  }
}

/// Gives every widget below it access to [AppState] via `AppScope.of(context)`.
class AppScope extends InheritedNotifier<AppState> {
  const AppScope({super.key, required AppState state, required super.child}) : super(notifier: state);

  static AppState of(BuildContext context) =>
      context.dependOnInheritedWidgetOfExactType<AppScope>()!.notifier!;

  /// Read without rebuilding when the state changes (for callbacks).
  static AppState read(BuildContext context) =>
      (context.getElementForInheritedWidgetOfExactType<AppScope>()!.widget as AppScope).notifier!;
}
