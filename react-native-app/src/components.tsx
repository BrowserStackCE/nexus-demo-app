import React from 'react';
import {
  ActivityIndicator,
  KeyboardAvoidingView,
  Platform,
  Pressable,
  ScrollView,
  StyleSheet,
  Text,
  TextInput,
  TextInputProps,
  View,
  ViewStyle,
} from 'react-native';
import { useSafeAreaInsets } from 'react-native-safe-area-context';
import { MASTER_ROUTES, useNav } from './nav';
import { useAppState } from './state';
import { domainPalettes, masterPalette, Palette } from './theme';
import { TestIDs } from './testIDs';

export function usePalette(): Palette {
  const { current } = useNav();
  const { profile } = useAppState();
  if (MASTER_ROUTES.includes(current.name) || !profile.domain) return masterPalette;
  return domainPalettes[profile.domain];
}

type ScaffoldProps = {
  title: string;
  children: React.ReactNode;
  testID?: string;
  /** Hide the back arrow (domain home screens use "Change domain" instead). */
  hideBack?: boolean;
  onBack?: () => void;
};

/** Top bar with a back arrow + scrollable content, like the Android app's DemoBankScaffold. */
export function Scaffold({ title, children, testID, hideBack, onBack }: ScaffoldProps) {
  const c = usePalette();
  const nav = useNav();
  const insets = useSafeAreaInsets();
  const showBack = !hideBack && nav.depth > 1;
  return (
    <View style={[styles.flex, { backgroundColor: c.background }]} testID={testID}>
      <View style={[styles.topBar, { paddingTop: insets.top + 8, backgroundColor: c.primary }]}>
        {showBack ? (
          <Pressable
            testID={TestIDs.NAV_BACK}
            accessibilityRole="button"
            accessibilityLabel="Back"
            hitSlop={12}
            onPress={onBack ?? nav.pop}
            style={styles.backBtn}
          >
            <Text style={[styles.backArrow, { color: c.onPrimary }]}>‹</Text>
          </Pressable>
        ) : (
          <View style={styles.backBtn} />
        )}
        <Text style={[styles.topTitle, { color: c.onPrimary }]} numberOfLines={1} accessibilityRole="header">
          {title}
        </Text>
      </View>
      <KeyboardAvoidingView style={styles.flex} behavior={Platform.OS === 'ios' ? 'padding' : undefined}>
        <ScrollView
          contentContainerStyle={[styles.content, { paddingBottom: insets.bottom + 32 }]}
          keyboardShouldPersistTaps="handled"
        >
          {children}
        </ScrollView>
      </KeyboardAvoidingView>
    </View>
  );
}

export function ScreenHeader({ title, subtitle }: { title: string; subtitle?: string }) {
  const c = usePalette();
  return (
    <View style={styles.header}>
      <Text style={[styles.h1, { color: c.text }]}>{title}</Text>
      {subtitle ? <Text style={[styles.sub, { color: c.muted }]}>{subtitle}</Text> : null}
    </View>
  );
}

type ButtonProps = {
  label: string;
  onPress: () => void;
  testID?: string;
  disabled?: boolean;
  loading?: boolean;
  variant?: 'primary' | 'secondary';
  style?: ViewStyle;
};

export function AppButton({ label, onPress, testID, disabled, loading, variant = 'primary', style }: ButtonProps) {
  const c = usePalette();
  const primary = variant === 'primary';
  const inactive = disabled || loading;
  return (
    <Pressable
      testID={testID}
      accessibilityRole="button"
      accessibilityLabel={label}
      accessibilityState={{ disabled: !!inactive }}
      disabled={inactive}
      onPress={onPress}
      style={({ pressed }) => [
        styles.button,
        primary
          ? { backgroundColor: c.primary }
          : { backgroundColor: c.surface, borderColor: c.primary, borderWidth: 1.5 },
        inactive && { opacity: 0.45 },
        pressed && { opacity: 0.8 },
        style,
      ]}
    >
      {loading ? (
        <ActivityIndicator color={primary ? c.onPrimary : c.primary} />
      ) : (
        <Text style={[styles.buttonText, { color: primary ? c.onPrimary : c.primary }]}>{label}</Text>
      )}
    </Pressable>
  );
}

export function Field({ label, testID, ...rest }: TextInputProps & { label: string }) {
  const c = usePalette();
  return (
    <View style={styles.field}>
      <Text style={[styles.fieldLabel, { color: c.muted }]}>{label}</Text>
      <TextInput
        testID={testID}
        accessibilityLabel={label}
        placeholderTextColor={c.muted}
        style={[styles.input, { borderColor: c.border, color: c.text, backgroundColor: c.surface }]}
        {...rest}
      />
    </View>
  );
}

export function Card({ children, style, testID }: { children: React.ReactNode; style?: ViewStyle; testID?: string }) {
  const c = usePalette();
  return (
    <View testID={testID} style={[styles.card, { backgroundColor: c.surface, borderColor: c.border }, style]}>
      {children}
    </View>
  );
}

export function Body({
  children,
  bold,
  color,
  testID,
  size = 15,
}: {
  children: React.ReactNode;
  bold?: boolean;
  color?: string;
  testID?: string;
  size?: number;
}) {
  const c = usePalette();
  return (
    <Text testID={testID} style={{ color: color ?? c.text, fontWeight: bold ? '700' : '400', fontSize: size, marginVertical: 2 }}>
      {children}
    </Text>
  );
}

export function ErrorText({ message, testID }: { message?: string | null; testID?: string }) {
  const c = usePalette();
  if (!message) return null;
  return (
    <Text testID={testID} style={[styles.error, { color: c.error }]}>
      {message}
    </Text>
  );
}

export function Gap({ h = 12 }: { h?: number }) {
  return <View style={{ height: h }} />;
}

export const styles = StyleSheet.create({
  flex: { flex: 1 },
  topBar: { flexDirection: 'row', alignItems: 'center', paddingHorizontal: 8, paddingBottom: 12 },
  backBtn: { width: 40, height: 36, alignItems: 'center', justifyContent: 'center' },
  backArrow: { fontSize: 34, lineHeight: 36, fontWeight: '300' },
  topTitle: { flex: 1, fontSize: 19, fontWeight: '700', marginLeft: 4 },
  content: { padding: 20 },
  header: { marginBottom: 16 },
  h1: { fontSize: 24, fontWeight: '800' },
  sub: { fontSize: 15, marginTop: 6, lineHeight: 21 },
  button: { minHeight: 52, borderRadius: 14, alignItems: 'center', justifyContent: 'center', paddingHorizontal: 16, marginVertical: 5 },
  buttonText: { fontSize: 16, fontWeight: '700' },
  field: { marginBottom: 12 },
  fieldLabel: { fontSize: 13, fontWeight: '600', marginBottom: 6 },
  input: { borderWidth: 1, borderRadius: 12, paddingHorizontal: 14, paddingVertical: 12, fontSize: 16 },
  card: { borderWidth: 1, borderRadius: 16, padding: 16, marginVertical: 6 },
  error: { marginVertical: 8, fontWeight: '600' },
});
