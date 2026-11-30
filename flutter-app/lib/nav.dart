import 'package:flutter/material.dart';

import 'screens/bfsi.dart';
import 'screens/commerce.dart';
import 'screens/health_travel.dart';
import 'screens/onboarding.dart';
import 'state.dart';

const selectorRoute = '/selector';
const homeRoute = '/home';

Widget homePageFor(Domain d) => switch (d) {
      Domain.ecommerce => const CommerceHomePage(),
      Domain.healthcare => const HealthHomePage(),
      Domain.bfsi => const DashboardPage(),
      Domain.travel => const TravelHomePage(),
    };

Future<T?> push<T>(BuildContext context, Widget page, {String? name}) =>
    Navigator.of(context).push<T>(MaterialPageRoute(builder: (_) => page, settings: RouteSettings(name: name)));

/// Domain selector at the bottom of the stack, domain home on top.
void goHome(BuildContext context, Domain d) {
  final nav = Navigator.of(context);
  nav.pushAndRemoveUntil(
    MaterialPageRoute(builder: (_) => const DomainSelectorPage(), settings: const RouteSettings(name: selectorRoute)),
    (_) => false,
  );
  nav.push(MaterialPageRoute(builder: (_) => homePageFor(d), settings: const RouteSettings(name: homeRoute)));
}

void goToSelector(BuildContext context) {
  final nav = Navigator.of(context);
  var found = false;
  nav.popUntil((r) {
    if (r.settings.name == selectorRoute) found = true;
    return found || r.isFirst;
  });
  if (!found) {
    nav.pushReplacement(
      MaterialPageRoute(builder: (_) => const DomainSelectorPage(), settings: const RouteSettings(name: selectorRoute)),
    );
  }
}

void popToHome(BuildContext context) =>
    Navigator.of(context).popUntil((r) => r.settings.name == homeRoute || r.isFirst);
