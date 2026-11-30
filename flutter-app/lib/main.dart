import 'package:flutter/material.dart';

import 'screens/onboarding.dart';
import 'state.dart';
import 'theme.dart';

void main() {
  WidgetsFlutterBinding.ensureInitialized();
  final state = AppState()..load();
  runApp(NexusDemoApp(state: state));
}

class NexusDemoApp extends StatelessWidget {
  const NexusDemoApp({super.key, required this.state});
  final AppState state;

  @override
  Widget build(BuildContext context) {
    return AppScope(
      state: state,
      child: MaterialApp(
        title: 'Nexus Demo',
        debugShowCheckedModeBanner: false,
        theme: masterPalette.toTheme(),
        home: const SplashPage(),
      ),
    );
  }
}
