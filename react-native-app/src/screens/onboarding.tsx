import * as DocumentPicker from 'expo-document-picker';
import * as ImagePicker from 'expo-image-picker';
import React, { useEffect, useState } from 'react';
import { ActivityIndicator, Image, Pressable, StyleSheet, Text, View } from 'react-native';
import { useSafeAreaInsets } from 'react-native-safe-area-context';
import { InAppCamera } from '../camera';
import { AppButton, Body, Card, ErrorText, Field, Gap, Scaffold, ScreenHeader, usePalette } from '../components';
import { homeRouteFor, useNav } from '../nav';
import { demoLogin } from '../services';
import { useAppState, VALID_OTP } from '../state';
import { S } from '../strings';
import { Domain, domainInfo, domainPalettes, masterPalette } from '../theme';
import { TestIDs } from '../testIDs';

export function SplashScreen() {
  const { hydrated, profile } = useAppState();
  const nav = useNav();
  const insets = useSafeAreaInsets();
  useEffect(() => {
    if (!hydrated) return;
    const resume = profile.onboarded && profile.domain;
    const t = setTimeout(
      () =>
        nav.reset(
          resume ? [{ name: 'domainSelector' }, homeRouteFor(profile.domain as Domain)] : [{ name: 'domainSelector' }],
        ),
      resume ? 700 : 1200,
    );
    return () => clearTimeout(t);
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, [hydrated]);
  return (
    <View testID={TestIDs.SPLASH_ROOT} style={[splash.root, { paddingTop: insets.top }]}>
      <Text style={splash.logo}>◆</Text>
      <Text style={splash.title}>{S.appName}</Text>
      <Text style={splash.tag}>{S.splashTagline}</Text>
      <ActivityIndicator color="#fff" style={{ marginTop: 28 }} />
    </View>
  );
}

export function DomainSelectorScreen() {
  const nav = useNav();
  const { profile, updateProfile } = useAppState();
  const insets = useSafeAreaInsets();
  const choose = (domain: Domain) => {
    updateProfile({ domain });
    if (profile.onboarded) nav.push(homeRouteFor(domain));
    else nav.push({ name: 'register', domain });
  };
  const domains: { domain: Domain; id: string }[] = [
    { domain: 'ecommerce', id: TestIDs.DOMAIN_CARD_ECOMMERCE },
    { domain: 'healthcare', id: TestIDs.DOMAIN_CARD_HEALTHCARE },
    { domain: 'bfsi', id: TestIDs.DOMAIN_CARD_BFSI },
    { domain: 'travel', id: TestIDs.DOMAIN_CARD_TRAVEL },
  ];
  return (
    <View testID={TestIDs.DOMAIN_SELECTOR_ROOT} style={[styles.flex, { backgroundColor: masterPalette.background }]}>
      <Scaffold title={S.appName} hideBack>
        <ScreenHeader title={S.chooseDomain} subtitle={S.chooseDomainBody} />
        <View style={grid.wrap}>
          {domains.map(({ domain, id }) => {
            const info = domainInfo[domain];
            const pal = domainPalettes[domain];
            return (
              <Pressable
                key={domain}
                testID={id}
                accessibilityRole="button"
                accessibilityLabel={info.title}
                onPress={() => choose(domain)}
                style={({ pressed }) => [grid.card, { backgroundColor: pal.primary, opacity: pressed ? 0.85 : 1 }]}
              >
                <Text style={grid.emoji}>{info.emoji}</Text>
                <Text style={grid.title}>{info.title}</Text>
                <Text style={grid.sub}>{info.sub}</Text>
              </Pressable>
            );
          })}
        </View>
        <Pressable
          testID={TestIDs.DOMAIN_CARD_STANDALONE}
          accessibilityRole="button"
          accessibilityLabel={S.standaloneTitle}
          onPress={() => nav.push({ name: 'standalone' })}
          style={[grid.standalone, { borderColor: masterPalette.secondary }]}
        >
          <Text style={[grid.title, { color: masterPalette.text }]}>🧪 {S.standaloneTitle}</Text>
          <Text style={[grid.sub, { color: masterPalette.muted }]}>{S.standaloneSub}</Text>
        </Pressable>
        <Gap h={insets.bottom} />
      </Scaffold>
    </View>
  );
}

export function RegisterScreen({ domain }: { domain: Domain }) {
  const nav = useNav();
  const { updateProfile } = useAppState();
  const [name, setName] = useState('');
  const [email, setEmail] = useState('');
  const [password, setPassword] = useState('');
  const [busy, setBusy] = useState(false);
  const valid = name.trim().length > 0 && email.includes('@') && password.length >= 4;

  const submit = async () => {
    setBusy(true);
    await demoLogin();
    updateProfile({ name: name.trim(), email: email.trim(), domain });
    setBusy(false);
    nav.push({ name: 'profilePhoto', onboarding: true });
  };

  return (
    <Scaffold title={S.createAccount}>
      <ScreenHeader title={S.createAccount} subtitle={domainInfo[domain].registerSub} />
      <Field label={S.fullName} testID={TestIDs.REGISTER_NAME} value={name} onChangeText={setName} autoCapitalize="words" />
      <Field
        label={S.email}
        testID={TestIDs.REGISTER_EMAIL}
        value={email}
        onChangeText={setEmail}
        autoCapitalize="none"
        keyboardType="email-address"
      />
      <Field
        label={S.password}
        testID={TestIDs.REGISTER_PASSWORD}
        value={password}
        onChangeText={setPassword}
        secureTextEntry
      />
      <Body size={13}>{S.registerFollowup}</Body>
      <Gap />
      <AppButton testID={TestIDs.REGISTER_SUBMIT} label={S.continueBtn} disabled={!valid} loading={busy} onPress={submit} />
    </Scaffold>
  );
}

export function ProfilePhotoScreen({ onboarding }: { onboarding: boolean }) {
  const nav = useNav();
  const c = usePalette();
  const { profile, updateProfile } = useAppState();
  const [cameraOpen, setCameraOpen] = useState(false);
  const [error, setError] = useState<string | null>(null);

  const pickFromGallery = async () => {
    setError(null);
    const res = await ImagePicker.launchImageLibraryAsync({ mediaTypes: ['images'], quality: 0.6 });
    if (!res.canceled && res.assets[0]) updateProfile({ photoUri: res.assets[0].uri });
  };

  return (
    <Scaffold title={S.profileTitle}>
      <ScreenHeader title={S.profileTitle} subtitle={S.profileSub} />
      <View style={[photo.circle, { borderColor: c.primary, backgroundColor: c.surface }]}>
        {profile.photoUri ? (
          <Image
            testID={TestIDs.PROFILE_PHOTO}
            accessibilityLabel="Profile photo"
            source={{ uri: profile.photoUri }}
            style={photo.image}
          />
        ) : (
          <Text style={[photo.placeholder, { color: c.muted }]}>👤</Text>
        )}
      </View>
      <ErrorText message={error} />
      <AppButton testID={TestIDs.CAMERA_CAPTURE} label={S.captureImage} onPress={() => setCameraOpen(true)} />
      <AppButton testID={TestIDs.PROFILE_GALLERY} label={S.uploadGallery} variant="secondary" onPress={pickFromGallery} />
      <Gap />
      <AppButton
        testID={TestIDs.BTN_NEXT}
        label={S.next}
        onPress={() => nav.push({ name: 'kyc', onboarding })}
      />
      <InAppCamera
        visible={cameraOpen}
        onCancel={() => setCameraOpen(false)}
        onCaptured={(uri) => {
          updateProfile({ photoUri: uri });
          setCameraOpen(false);
        }}
      />
    </Scaffold>
  );
}

export function KycScreen({ onboarding }: { onboarding: boolean }) {
  const nav = useNav();
  const { profile, updateProfile } = useAppState();

  const pick = async () => {
    const res = await DocumentPicker.getDocumentAsync({
      type: [
        'application/pdf',
        'application/msword',
        'application/vnd.openxmlformats-officedocument.wordprocessingml.document',
      ],
      copyToCacheDirectory: true,
    });
    if (!res.canceled && res.assets[0]) updateProfile({ kycDocName: res.assets[0].name });
  };

  const next = () => {
    if (onboarding) nav.push({ name: 'otp' });
    else if (profile.domain) nav.popTo(homeRouteFor(profile.domain).name);
    else nav.pop();
  };

  return (
    <Scaffold title={S.kycTitle}>
      <ScreenHeader title={S.kycTitle} subtitle={S.kycSub} />
      <Body bold>{S.aadhaarUpload}</Body>
      <AppButton testID={TestIDs.FILE_UPLOAD} label={S.uploadAadhaarFile} onPress={pick} />
      <Body size={13}>{S.aadhaarHint}</Body>
      {profile.kycDocName ? (
        <Card>
          <Body testID={TestIDs.KYC_FILE_NAME} bold>
            {profile.kycDocName}
          </Body>
        </Card>
      ) : null}
      <Gap />
      <AppButton testID={TestIDs.BTN_NEXT} label={S.next} onPress={next} />
    </Scaffold>
  );
}

export function OtpScreen() {
  const nav = useNav();
  const { profile, updateProfile } = useAppState();
  const [phone, setPhone] = useState(profile.phone);
  const [otp, setOtp] = useState('');
  const [step, setStep] = useState<'phone' | 'otp'>('phone');
  const [error, setError] = useState<string | null>(null);
  const digits = phone.replace(/\D/g, '');

  const send = () => {
    setError(null);
    updateProfile({ phone });
    setOtp('');
    setStep('otp');
  };

  const verify = () => {
    if (otp !== VALID_OTP) {
      setError(S.invalidOtp);
      return;
    }
    updateProfile({ onboarded: true });
    if (profile.domain) nav.reset([{ name: 'domainSelector' }, homeRouteFor(profile.domain)]);
  };

  if (step === 'phone') {
    return (
      <Scaffold title={S.phoneTitle}>
        <ScreenHeader title={S.phoneTitle} subtitle={S.phoneSub} />
        <Field
          label={S.phoneNumber}
          testID={TestIDs.PHONE_INPUT}
          value={phone}
          onChangeText={(t) => /^[0-9+\- ]{0,20}$/.test(t) && setPhone(t)}
          keyboardType="phone-pad"
          placeholder="+91 98765 43210"
        />
        <AppButton testID={TestIDs.OTP_SEND} label={S.sendOtp} disabled={digits.length < 6} onPress={send} />
        <Body size={13}>Demo: the code is always {VALID_OTP}.</Body>
      </Scaffold>
    );
  }
  return (
    <Scaffold title={S.otpTitle} onBack={() => setStep('phone')}>
      <ScreenHeader title={S.otpTitle} subtitle={S.otpHint} />
      <Body>OTP sent to {phone}</Body>
      <Gap h={8} />
      <Field
        label="OTP"
        testID={TestIDs.OTP_INPUT}
        value={otp}
        onChangeText={(t) => /^\d{0,4}$/.test(t) && setOtp(t)}
        keyboardType="number-pad"
        maxLength={4}
      />
      <ErrorText testID={TestIDs.OTP_ERROR} message={error} />
      <AppButton testID={TestIDs.OTP_VERIFY} label={S.verifyOtp} disabled={otp.length !== 4} onPress={verify} />
      <AppButton label={S.resendOtp} variant="secondary" onPress={send} />
      <AppButton label={S.changePhone} variant="secondary" onPress={() => setStep('phone')} />
    </Scaffold>
  );
}

const styles = StyleSheet.create({ flex: { flex: 1 } });

const splash = StyleSheet.create({
  root: { flex: 1, alignItems: 'center', justifyContent: 'center', backgroundColor: masterPalette.primary },
  logo: { fontSize: 64, color: masterPalette.secondary },
  title: { fontSize: 32, fontWeight: '800', color: '#fff', marginTop: 12 },
  tag: { fontSize: 16, color: '#C9CBE0', marginTop: 6 },
});

const grid = StyleSheet.create({
  wrap: { flexDirection: 'row', flexWrap: 'wrap', justifyContent: 'space-between' },
  card: { width: '48%', minHeight: 140, borderRadius: 18, padding: 16, marginBottom: 14, justifyContent: 'flex-end' },
  emoji: { fontSize: 30, marginBottom: 'auto' },
  title: { color: '#fff', fontSize: 18, fontWeight: '800' },
  sub: { color: 'rgba(255,255,255,0.88)', fontSize: 13, marginTop: 4 },
  standalone: { borderWidth: 2, borderStyle: 'dashed', borderRadius: 18, padding: 16, marginTop: 4 },
});

const photo = StyleSheet.create({
  circle: {
    width: 150,
    height: 150,
    borderRadius: 75,
    borderWidth: 3,
    alignSelf: 'center',
    alignItems: 'center',
    justifyContent: 'center',
    overflow: 'hidden',
    marginBottom: 16,
  },
  image: { width: '100%', height: '100%' },
  placeholder: { fontSize: 64 },
});
