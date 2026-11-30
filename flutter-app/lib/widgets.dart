import 'package:flutter/material.dart';

import 'state.dart';
import 'test_ids.dart';
import 'theme.dart';

/// Tags [child] with an automation id: a widget key and a semantics identifier.
class Hook extends StatelessWidget {
  const Hook(this.id, {super.key, required this.child});
  final String id;
  final Widget child;

  @override
  Widget build(BuildContext context) =>
      Semantics(identifier: id, child: KeyedSubtree(key: ValueKey(id), child: child));
}

Palette paletteOf(BuildContext context, {bool master = false}) {
  final domain = AppScope.of(context).domain;
  return master || domain == null ? masterPalette : domainPalettes[domain]!;
}

/// Top bar with a back arrow + scrollable content, like the Android app's DemoBankScaffold.
class AppScaffold extends StatelessWidget {
  const AppScaffold({
    super.key,
    required this.title,
    required this.children,
    this.master = false,
    this.hideBack = false,
    this.rootId,
    this.onBack,
  });

  final String title;
  final List<Widget> children;
  final bool master;
  final bool hideBack;
  final String? rootId;
  final VoidCallback? onBack;

  @override
  Widget build(BuildContext context) {
    final palette = paletteOf(context, master: master);
    final canPop = Navigator.of(context).canPop();
    Widget page = Scaffold(
      appBar: AppBar(
        automaticallyImplyLeading: false,
        leading: !hideBack && (canPop || onBack != null)
            ? Hook(
                TestIds.navBack,
                child: IconButton(
                  tooltip: 'Back',
                  icon: const Icon(Icons.arrow_back),
                  onPressed: onBack ?? () => Navigator.of(context).maybePop(),
                ),
              )
            : null,
        title: Text(title, style: const TextStyle(fontWeight: FontWeight.w700)),
      ),
      body: SafeArea(
        top: false,
        child: ListView(padding: const EdgeInsets.fromLTRB(20, 20, 20, 40), children: children),
      ),
    );
    if (rootId != null) page = Hook(rootId!, child: page);
    return Theme(data: palette.toTheme(), child: page);
  }
}

class ScreenHeader extends StatelessWidget {
  const ScreenHeader(this.title, {super.key, this.subtitle});
  final String title;
  final String? subtitle;

  @override
  Widget build(BuildContext context) {
    final t = Theme.of(context);
    return Padding(
      padding: const EdgeInsets.only(bottom: 16),
      child: Column(
        crossAxisAlignment: CrossAxisAlignment.start,
        children: [
          Text(title, style: t.textTheme.headlineSmall?.copyWith(fontWeight: FontWeight.w800)),
          if (subtitle != null) ...[
            const SizedBox(height: 6),
            Text(subtitle!, style: t.textTheme.bodyMedium?.copyWith(color: t.colorScheme.onSurfaceVariant)),
          ],
        ],
      ),
    );
  }
}

class AppButton extends StatelessWidget {
  const AppButton(
    this.label, {
    super.key,
    required this.onPressed,
    this.id,
    this.secondary = false,
    this.loading = false,
  });
  final String label;
  final VoidCallback? onPressed;
  final String? id;
  final bool secondary;
  final bool loading;

  @override
  Widget build(BuildContext context) {
    final child = loading
        ? const SizedBox(width: 22, height: 22, child: CircularProgressIndicator(strokeWidth: 2.5))
        : Text(label, style: const TextStyle(fontSize: 16, fontWeight: FontWeight.w700));
    final style = ButtonStyle(
      minimumSize: const WidgetStatePropertyAll(Size.fromHeight(52)),
      shape: WidgetStatePropertyAll(RoundedRectangleBorder(borderRadius: BorderRadius.circular(14))),
    );
    final onTap = loading ? null : onPressed;
    Widget button = secondary
        ? OutlinedButton(onPressed: onTap, style: style, child: child)
        : FilledButton(onPressed: onTap, style: style, child: child);
    if (id != null) button = Hook(id!, child: button);
    return Padding(padding: const EdgeInsets.symmetric(vertical: 5), child: button);
  }
}

class AppField extends StatelessWidget {
  const AppField({
    super.key,
    required this.label,
    this.id,
    this.controller,
    this.onChanged,
    this.obscure = false,
    this.keyboard,
    this.readOnly = false,
    this.initialValue,
  });
  final String label;
  final String? id;
  final TextEditingController? controller;
  final ValueChanged<String>? onChanged;
  final bool obscure;
  final TextInputType? keyboard;
  final bool readOnly;
  final String? initialValue;

  @override
  Widget build(BuildContext context) {
    Widget field = TextFormField(
      controller: controller,
      initialValue: controller == null ? initialValue : null,
      onChanged: onChanged,
      obscureText: obscure,
      keyboardType: keyboard,
      readOnly: readOnly,
      decoration: InputDecoration(
        labelText: label,
        border: OutlineInputBorder(borderRadius: BorderRadius.circular(12)),
        filled: true,
        fillColor: Colors.white,
      ),
    );
    if (id != null) field = Hook(id!, child: field);
    return Padding(padding: const EdgeInsets.only(bottom: 12), child: field);
  }
}

class InfoCard extends StatelessWidget {
  const InfoCard({super.key, required this.children, this.filled = false, this.id});
  final List<Widget> children;
  final bool filled;
  final String? id;

  @override
  Widget build(BuildContext context) {
    final cs = Theme.of(context).colorScheme;
    Widget card = Card(
      color: filled ? cs.primary : Colors.white,
      elevation: 0,
      shape: RoundedRectangleBorder(
        borderRadius: BorderRadius.circular(16),
        side: BorderSide(color: filled ? cs.primary : const Color(0xFFE2E4EA)),
      ),
      margin: const EdgeInsets.symmetric(vertical: 6),
      child: Padding(
        padding: const EdgeInsets.all(16),
        child: DefaultTextStyle.merge(
          style: TextStyle(color: filled ? cs.onPrimary : cs.onSurface, fontSize: 15),
          child: Column(crossAxisAlignment: CrossAxisAlignment.start, children: children),
        ),
      ),
    );
    if (id != null) card = Hook(id!, child: card);
    return card;
  }
}

class Bold extends StatelessWidget {
  const Bold(this.text, {super.key, this.size, this.color, this.id});
  final String text;
  final double? size;
  final Color? color;
  final String? id;

  @override
  Widget build(BuildContext context) {
    Widget t = Text(text, style: TextStyle(fontWeight: FontWeight.w700, fontSize: size, color: color));
    if (id != null) t = Hook(id!, child: t);
    return t;
  }
}

class ErrorText extends StatelessWidget {
  const ErrorText(this.message, {super.key, this.id});
  final String? message;
  final String? id;

  @override
  Widget build(BuildContext context) {
    if (message == null) return const SizedBox.shrink();
    Widget t = Padding(
      padding: const EdgeInsets.symmetric(vertical: 8),
      child: Text(
        message!,
        style: TextStyle(color: Theme.of(context).colorScheme.error, fontWeight: FontWeight.w600),
      ),
    );
    if (id != null) t = Hook(id!, child: t);
    return t;
  }
}

const gap = SizedBox(height: 12);
