import 'package:flutter/material.dart';

import '../nav.dart';
import '../services.dart';
import '../state.dart';
import '../strings.dart';
import '../test_ids.dart';
import '../widgets.dart';
import 'shared.dart';

class DashboardPage extends StatefulWidget {
  const DashboardPage({super.key});

  @override
  State<DashboardPage> createState() => _DashboardPageState();
}

class _DashboardPageState extends State<DashboardPage> {
  List<Tx>? _txs;
  String? _error;

  @override
  void initState() {
    super.initState();
    fetchTransactions().then((t) {
      if (mounted) setState(() => _txs = t);
    }).catchError((Object e) {
      if (mounted) {
        setState(() {
          _txs = const [];
          _error = '$e';
        });
      }
    });
  }

  @override
  Widget build(BuildContext context) {
    final state = AppScope.of(context);
    final cs = Theme.of(context).colorScheme;
    return AppScaffold(
      title: 'DemoBank',
      hideBack: true,
      children: [
        ScreenHeader(hello(state.name.isEmpty ? 'User' : state.name)),
        InfoCard(filled: true, children: [
          const Text(S.currentBalance),
          Bold(money(state.balance), size: 30, id: TestIds.balance),
        ]),
        AppButton(S.deposit, id: TestIds.deposit, onPressed: () => push(context, const AmountPage(deposit: true))),
        AppButton(S.withdraw,
            id: TestIds.withdraw, secondary: true, onPressed: () => push(context, const AmountPage(deposit: false))),
        AppButton(S.atmBranch,
            id: TestIds.locationFetch, secondary: true, onPressed: () => push(context, const LocatorPage())),
        AppButton(S.transfer, onPressed: () => push(context, const TransferPage())),
        gap,
        const Bold(S.recentTransactions, size: 17),
        Text('GET jsonplaceholder.typicode.com/posts', style: TextStyle(fontSize: 12, color: cs.outline)),
        if (_txs == null)
          const Padding(
            padding: EdgeInsets.all(16),
            child: Column(children: [CircularProgressIndicator(), Text(S.loadingTransactions)]),
          )
        else
          for (final tx in _txs!)
            InfoCard(children: [
              Row(
                children: [
                  Expanded(child: Text(tx.title)),
                  Bold('${tx.isCredit ? '+' : '-'}${money(tx.amount)}',
                      color: tx.isCredit ? const Color(0xFF1B7F3B) : cs.error),
                ],
              ),
            ]),
        ErrorText(_error),
        const SharedTools(),
      ],
    );
  }
}

class AmountPage extends StatefulWidget {
  const AmountPage({super.key, required this.deposit});
  final bool deposit;

  @override
  State<AmountPage> createState() => _AmountPageState();
}

class _AmountPageState extends State<AmountPage> {
  final _amount = TextEditingController();
  String? _error;

  @override
  void initState() {
    super.initState();
    _amount.addListener(() => setState(() {}));
  }

  @override
  void dispose() {
    _amount.dispose();
    super.dispose();
  }

  double? get _value {
    final v = double.tryParse(_amount.text);
    return v != null && v > 0 ? v : null;
  }

  Future<void> _confirm() async {
    final state = AppScope.read(context);
    final amount = _value!;
    if (!widget.deposit && amount > state.balance) {
      setState(() => _error = S.insufficientBalance);
      return;
    }
    state.update((s) => s.balance += widget.deposit ? amount : -amount);
    if (!widget.deposit) {
      Navigator.of(context).pop();
      return;
    }
    final wantsReceipt = await showDialog<bool>(
      context: context,
      builder: (ctx) => AlertDialog(
        title: const Text(S.depositSuccess),
        content: Text('Amount: ${money(amount)}'),
        actions: [
          TextButton(onPressed: () => Navigator.pop(ctx, false), child: const Text('Done')),
          TextButton(onPressed: () => Navigator.pop(ctx, true), child: const Text('View receipt')),
        ],
      ),
    );
    if (wantsReceipt == true) {
      final name = await createReceipt('DemoBank deposit receipt', [
        ('Account holder', state.name.isEmpty ? 'User' : state.name),
        ('Amount', money(amount)),
      ]);
      if (mounted) {
        await showDialog<void>(
          context: context,
          builder: (ctx) => AlertDialog(
            title: const Text('Receipt saved'),
            content: Text(name),
            actions: [TextButton(onPressed: () => Navigator.pop(ctx), child: const Text('OK'))],
          ),
        );
      }
    }
    if (mounted) Navigator.of(context).pop();
  }

  @override
  Widget build(BuildContext context) {
    final state = AppScope.of(context);
    final title = widget.deposit ? S.depositTitle : S.withdrawTitle;
    return AppScaffold(
      title: title,
      children: [
        ScreenHeader(title, subtitle: '${S.currentBalance}: ${money(state.balance)}'),
        AppField(
          label: S.amount,
          id: widget.deposit ? TestIds.depositAmount : TestIds.withdrawAmount,
          controller: _amount,
          keyboard: const TextInputType.numberWithOptions(decimal: true),
        ),
        ErrorText(_error),
        AppButton(
          widget.deposit ? S.confirmDeposit : S.confirmWithdraw,
          id: widget.deposit ? TestIds.confirmDeposit : TestIds.confirmWithdraw,
          onPressed: _value == null ? null : _confirm,
        ),
      ],
    );
  }
}

class LocatorPage extends StatefulWidget {
  const LocatorPage({super.key});

  @override
  State<LocatorPage> createState() => _LocatorPageState();
}

class _LocatorPageState extends State<LocatorPage> with GpsReader {
  @override
  Widget build(BuildContext context) {
    return AppScaffold(
      title: S.atmBranch,
      children: [
        const ScreenHeader(S.locator, subtitle: S.locatorSub),
        GpsStatusCard(gps),
        if (gps?.on == true)
          InfoCard(children: [
            Bold('DemoBank (${gps!.region})'),
            const Text('ATM · open 24/7 · 0.6 km'),
            const Text('Branch · 9:30–16:30 · 1.4 km'),
          ]),
        AppButton(S.refreshGps, id: TestIds.locationFetch, onPressed: refreshGps),
      ],
    );
  }
}

class TransferPage extends StatefulWidget {
  const TransferPage({super.key});

  @override
  State<TransferPage> createState() => _TransferPageState();
}

class _TransferPageState extends State<TransferPage> {
  static const _amount = 25.0;
  String? _error;

  @override
  Widget build(BuildContext context) {
    return AppScaffold(
      title: S.transfer,
      children: [
        const ScreenHeader(S.sendMoney, subtitle: S.sendMoneySub),
        InfoCard(children: [const Bold('To: Alex Rivera · ••4821'), Text(money(_amount))]),
        ErrorText(_error),
        BiometricButton(
          label: S.authorizeBiometrics,
          reason: 'Send ${money(_amount)}',
          onSuccess: () {
            final state = AppScope.read(context);
            if (state.balance < _amount) {
              setState(() => _error = S.insufficientBalance);
              return;
            }
            state.update((s) => s.balance -= _amount);
            Navigator.of(context).pop();
          },
        ),
      ],
    );
  }
}
