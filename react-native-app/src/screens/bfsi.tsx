import React, { useEffect, useState } from 'react';
import { ActivityIndicator, Alert, View } from 'react-native';
import { AppButton, Body, Card, ErrorText, Field, Gap, Scaffold, ScreenHeader, usePalette } from '../components';
import { createReceipt, fetchTransactions, Tx } from '../services';
import { hello, money, S } from '../strings';
import { TestIDs } from '../testIDs';
import { BiometricButton, GpsStatusCard, SharedTools, useApp, useGps } from './shared';

export function DashboardScreen() {
  const { nav, profile } = useApp();
  const c = usePalette();
  const [txs, setTxs] = useState<Tx[] | null>(null);
  const [error, setError] = useState<string | null>(null);
  useEffect(() => {
    fetchTransactions()
      .then(setTxs)
      .catch((e) => {
        setTxs([]);
        setError(String(e));
      });
  }, []);
  return (
    <Scaffold title="DemoBank" hideBack>
      <ScreenHeader title={hello(profile.name || 'User')} />
      <Card style={{ backgroundColor: c.primary, borderColor: c.primary }}>
        <Body color={c.onPrimary}>{S.currentBalance}</Body>
        <Body testID={TestIDs.BALANCE} color={c.onPrimary} bold size={30}>
          {money(profile.balance)}
        </Body>
      </Card>
      <AppButton testID={TestIDs.DEPOSIT} label={S.deposit} onPress={() => nav.push({ name: 'deposit' })} />
      <AppButton testID={TestIDs.WITHDRAW} label={S.withdraw} variant="secondary" onPress={() => nav.push({ name: 'withdraw' })} />
      <AppButton testID={TestIDs.LOCATION_FETCH} label={S.atmBranch} variant="secondary" onPress={() => nav.push({ name: 'locator' })} />
      <AppButton label={S.transfer} onPress={() => nav.push({ name: 'transfer' })} />
      <Gap />
      <Body bold size={17}>
        {S.recentTransactions}
      </Body>
      <Body size={12} color={c.muted}>
        GET jsonplaceholder.typicode.com/posts
      </Body>
      {txs === null ? (
        <View style={{ padding: 16 }}>
          <ActivityIndicator color={c.primary} />
          <Body>{S.loadingTransactions}</Body>
        </View>
      ) : (
        txs.map((tx) => (
          <Card key={tx.id} style={{ flexDirection: 'row', justifyContent: 'space-between' }}>
            <Body>{tx.title}</Body>
            <Body bold color={tx.isCredit ? '#1B7F3B' : c.error}>
              {(tx.isCredit ? '+' : '-') + money(tx.amount)}
            </Body>
          </Card>
        ))
      )}
      <ErrorText message={error} />
      <SharedTools />
    </Scaffold>
  );
}

function AmountScreen({ kind }: { kind: 'deposit' | 'withdraw' }) {
  const { nav, profile, updateProfile } = useApp();
  const [text, setText] = useState('');
  const [error, setError] = useState<string | null>(null);
  const amount = Number(text);
  const valid = text.length > 0 && !Number.isNaN(amount) && amount > 0;
  const isDeposit = kind === 'deposit';

  const confirm = () => {
    if (!isDeposit && amount > profile.balance) {
      setError(S.insufficientBalance);
      return;
    }
    updateProfile({ balance: profile.balance + (isDeposit ? amount : -amount) });
    if (!isDeposit) {
      nav.pop();
      return;
    }
    Alert.alert(S.depositSuccess, `Amount: ${money(amount)}`, [
      {
        text: 'View receipt',
        onPress: async () => {
          const r = await createReceipt({
            title: 'DemoBank deposit receipt',
            lines: [
              ['Account holder', profile.name || 'User'],
              ['Amount', money(amount)],
            ],
          });
          Alert.alert('Receipt saved', r.name, [{ text: 'OK', onPress: nav.pop }]);
        },
      },
      { text: 'Done', onPress: nav.pop },
    ]);
  };

  return (
    <Scaffold title={isDeposit ? S.depositTitle : S.withdrawTitle}>
      <ScreenHeader
        title={isDeposit ? S.depositTitle : S.withdrawTitle}
        subtitle={`${S.currentBalance}: ${money(profile.balance)}`}
      />
      <Field
        label={S.amount}
        testID={isDeposit ? TestIDs.DEPOSIT_AMOUNT : TestIDs.WITHDRAW_AMOUNT}
        value={text}
        onChangeText={(t) => /^\d*\.?\d{0,2}$/.test(t) && setText(t)}
        keyboardType="decimal-pad"
        placeholder="$ 0.00"
      />
      <ErrorText message={error} />
      <AppButton
        testID={isDeposit ? TestIDs.CONFIRM_DEPOSIT : TestIDs.CONFIRM_WITHDRAW}
        label={isDeposit ? S.confirmDeposit : S.confirmWithdraw}
        disabled={!valid}
        onPress={confirm}
      />
    </Scaffold>
  );
}

export const DepositScreen = () => <AmountScreen kind="deposit" />;
export const WithdrawScreen = () => <AmountScreen kind="withdraw" />;

export function LocatorScreen() {
  const [gps, refresh] = useGps();
  return (
    <Scaffold title={S.atmBranch}>
      <ScreenHeader title={S.locator} subtitle={S.locatorSub} />
      <GpsStatusCard gps={gps} />
      {gps?.on ? (
        <Card>
          <Body bold>DemoBank ({gps.region})</Body>
          <Body>ATM · open 24/7 · 0.6 km</Body>
          <Body>Branch · 9:30–16:30 · 1.4 km</Body>
        </Card>
      ) : null}
      <AppButton testID={TestIDs.LOCATION_FETCH} label={S.refreshGps} onPress={refresh} />
    </Scaffold>
  );
}

export function TransferScreen() {
  const { nav, profile, updateProfile } = useApp();
  const amount = 25;
  const [error, setError] = useState<string | null>(null);
  return (
    <Scaffold title={S.transfer}>
      <ScreenHeader title={S.sendMoney} subtitle={S.sendMoneySub} />
      <Card>
        <Body bold>To: Alex Rivera · ••4821</Body>
        <Body>{money(amount)}</Body>
      </Card>
      <ErrorText message={error} />
      <BiometricButton
        label={S.authorizeBiometrics}
        prompt={`Send ${money(amount)}`}
        onSuccess={() => {
          if (profile.balance < amount) {
            setError(S.insufficientBalance);
            return;
          }
          updateProfile({ balance: profile.balance - amount });
          nav.pop();
        }}
      />
    </Scaffold>
  );
}
