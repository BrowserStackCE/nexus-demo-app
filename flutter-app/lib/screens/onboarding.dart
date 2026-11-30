import 'dart:async';
import 'dart:io';

import 'package:file_picker/file_picker.dart';
import 'package:flutter/material.dart';
import 'package:image_picker/image_picker.dart';

import '../camera.dart';
import '../nav.dart';
import '../services.dart';
import '../state.dart';
import '../strings.dart';
import '../test_ids.dart';
import '../theme.dart';
import '../widgets.dart';
import 'shared.dart';

class SplashPage extends StatefulWidget {
  const SplashPage({super.key});

  @override
  State<SplashPage> createState() => _SplashPageState();
}

class _SplashPageState extends State<SplashPage> {
  Timer? _timer;

  @override
  void didChangeDependencies() {
    super.didChangeDependencies();
    final s = AppScope.of(context);
    if (!s.hydrated || _timer != null) return;
    final resume = s.onboarded && s.domain != null;
    _timer = Timer(Duration(milliseconds: resume ? 700 : 1200), () {
      if (!mounted) return;
      if (resume) {
        goHome(context, s.domain!);
      } else {
        Navigator.of(context).pushReplacement(
          MaterialPageRoute(
            builder: (_) => const DomainSelectorPage(),
            settings: const RouteSettings(name: selectorRoute),
          ),
        );
      }
    });
  }

  @override
  void dispose() {
    _timer?.cancel();
    super.dispose();
  }

  @override
  Widget build(BuildContext context) {
    return Hook(
      TestIds.splashRoot,
      child: Scaffold(
        backgroundColor: masterPalette.primary,
        body: Center(
          child: Column(
            mainAxisSize: MainAxisSize.min,
            children: [
              Text('◆', style: TextStyle(fontSize: 64, color: masterPalette.secondary)),
              const SizedBox(height: 12),
              const Text(S.appName,
                  style: TextStyle(fontSize: 32, fontWeight: FontWeight.w800, color: Colors.white)),
              const SizedBox(height: 6),
              const Text(S.splashTagline, style: TextStyle(fontSize: 16, color: Color(0xFFC9CBE0))),
              const SizedBox(height: 28),
              const CircularProgressIndicator(color: Colors.white),
            ],
          ),
        ),
      ),
    );
  }
}

class DomainSelectorPage extends StatelessWidget {
  const DomainSelectorPage({super.key});

  static const _ids = {
    Domain.ecommerce: TestIds.domainCardEcommerce,
    Domain.healthcare: TestIds.domainCardHealthcare,
    Domain.bfsi: TestIds.domainCardBfsi,
    Domain.travel: TestIds.domainCardTravel,
  };

  @override
  Widget build(BuildContext context) {
    final state = AppScope.of(context);
    void choose(Domain d) {
      state.update((s) => s.domain = d);
      if (state.onboarded) {
        push(context, homePageFor(d), name: homeRoute);
      } else {
        push(context, RegisterPage(domain: d));
      }
    }

    return AppScaffold(
      title: S.appName,
      master: true,
      hideBack: true,
      rootId: TestIds.domainSelectorRoot,
      children: [
        const ScreenHeader(S.chooseDomain, subtitle: S.chooseDomainBody),
        GridView.count(
          crossAxisCount: 2,
          shrinkWrap: true,
          physics: const NeverScrollableScrollPhysics(),
          mainAxisSpacing: 14,
          crossAxisSpacing: 14,
          childAspectRatio: 1.15,
          children: [
            for (final d in Domain.values)
              Hook(
                _ids[d]!,
                child: Material(
                  color: domainPalettes[d]!.primary,
                  borderRadius: BorderRadius.circular(18),
                  child: InkWell(
                    borderRadius: BorderRadius.circular(18),
                    onTap: () => choose(d),
                    child: Padding(
                      padding: const EdgeInsets.all(16),
                      child: Column(
                        crossAxisAlignment: CrossAxisAlignment.start,
                        children: [
                          Text(domainInfo[d]!.emoji, style: const TextStyle(fontSize: 28)),
                          const Spacer(),
                          Text(domainInfo[d]!.title,
                              style: const TextStyle(
                                  color: Colors.white, fontSize: 18, fontWeight: FontWeight.w800)),
                          Text(domainInfo[d]!.sub, style: const TextStyle(color: Colors.white70, fontSize: 13)),
                        ],
                      ),
                    ),
                  ),
                ),
              ),
          ],
        ),
        const SizedBox(height: 14),
        Hook(
          TestIds.domainCardStandalone,
          child: OutlinedButton(
            onPressed: () => push(context, const StandaloneHubPage()),
            style: OutlinedButton.styleFrom(
              padding: const EdgeInsets.all(16),
              shape: RoundedRectangleBorder(borderRadius: BorderRadius.circular(18)),
            ),
            child: const Column(
              crossAxisAlignment: CrossAxisAlignment.start,
              children: [
                Text('🧪 ${S.standaloneTitle}', style: TextStyle(fontSize: 18, fontWeight: FontWeight.w800)),
                Text(S.standaloneSub),
              ],
            ),
          ),
        ),
      ],
    );
  }
}

class RegisterPage extends StatefulWidget {
  const RegisterPage({super.key, required this.domain});
  final Domain domain;

  @override
  State<RegisterPage> createState() => _RegisterPageState();
}

class _RegisterPageState extends State<RegisterPage> {
  String _name = '', _email = '', _password = '';
  bool _busy = false;

  bool get _valid => _name.trim().isNotEmpty && _email.contains('@') && _password.length >= 4;

  Future<void> _submit() async {
    setState(() => _busy = true);
    await demoLogin();
    if (!mounted) return;
    AppScope.read(context).update((s) {
      s.name = _name.trim();
      s.email = _email.trim();
      s.domain = widget.domain;
    });
    setState(() => _busy = false);
    push(context, const ProfilePhotoPage(onboarding: true));
  }

  @override
  Widget build(BuildContext context) {
    return AppScaffold(
      title: S.createAccount,
      children: [
        ScreenHeader(S.createAccount, subtitle: domainInfo[widget.domain]!.registerSub),
        AppField(label: S.fullName, id: TestIds.registerName, onChanged: (v) => setState(() => _name = v)),
        AppField(
          label: S.email,
          id: TestIds.registerEmail,
          keyboard: TextInputType.emailAddress,
          onChanged: (v) => setState(() => _email = v),
        ),
        AppField(
          label: S.password,
          id: TestIds.registerPassword,
          obscure: true,
          onChanged: (v) => setState(() => _password = v),
        ),
        const Text(S.registerFollowup, style: TextStyle(fontSize: 13)),
        gap,
        AppButton(S.continueBtn, id: TestIds.registerSubmit, loading: _busy, onPressed: _valid ? _submit : null),
      ],
    );
  }
}

class ProfilePhotoPage extends StatelessWidget {
  const ProfilePhotoPage({super.key, required this.onboarding});
  final bool onboarding;

  @override
  Widget build(BuildContext context) {
    final state = AppScope.of(context);
    final cs = Theme.of(context).colorScheme;
    final path = state.photoPath;
    return AppScaffold(
      title: S.profileTitle,
      children: [
        const ScreenHeader(S.profileTitle, subtitle: S.profileSub),
        Center(
          child: Container(
            width: 150,
            height: 150,
            clipBehavior: Clip.antiAlias,
            decoration: BoxDecoration(
              shape: BoxShape.circle,
              color: Colors.white,
              border: Border.all(color: paletteOf(context).primary, width: 3),
            ),
            child: path != null && File(path).existsSync()
                ? Hook(
                    TestIds.profilePhoto,
                    child: Semantics(
                      label: 'Profile photo',
                      image: true,
                      child: Image.file(File(path), fit: BoxFit.cover),
                    ),
                  )
                : Icon(Icons.person, size: 72, color: cs.outline),
          ),
        ),
        gap,
        AppButton(
          S.captureImage,
          id: TestIds.cameraCapture,
          onPressed: () async {
            final p = await InAppCameraPage.open(context);
            if (p != null) state.update((s) => s.photoPath = p);
          },
        ),
        AppButton(
          S.uploadGallery,
          id: TestIds.profileGallery,
          secondary: true,
          onPressed: () async {
            final img = await ImagePicker().pickImage(source: ImageSource.gallery, imageQuality: 60);
            if (img != null) state.update((s) => s.photoPath = img.path);
          },
        ),
        gap,
        AppButton(
          S.next,
          id: TestIds.btnNext,
          onPressed: () => push(context, KycPage(onboarding: onboarding)),
        ),
      ],
    );
  }
}

class KycPage extends StatelessWidget {
  const KycPage({super.key, required this.onboarding});
  final bool onboarding;

  @override
  Widget build(BuildContext context) {
    final state = AppScope.of(context);
    return AppScaffold(
      title: S.kycTitle,
      children: [
        const ScreenHeader(S.kycTitle, subtitle: S.kycSub),
        const Bold(S.aadhaarUpload),
        AppButton(
          S.uploadAadhaarFile,
          id: TestIds.fileUpload,
          onPressed: () async {
            final files = await FilePicker.pickFiles(
              type: FileType.custom,
              allowedExtensions: const ['pdf', 'doc', 'docx'],
            );
            if (files.isNotEmpty) state.update((s) => s.kycDocName = files.first.name);
          },
        ),
        const Text(S.aadhaarHint, style: TextStyle(fontSize: 13)),
        if (state.kycDocName != null) InfoCard(children: [Bold(state.kycDocName!, id: TestIds.kycFileName)]),
        gap,
        AppButton(
          S.next,
          id: TestIds.btnNext,
          onPressed: () => onboarding ? push(context, const OtpPage()) : popToHome(context),
        ),
      ],
    );
  }
}

class OtpPage extends StatefulWidget {
  const OtpPage({super.key});

  @override
  State<OtpPage> createState() => _OtpPageState();
}

class _OtpPageState extends State<OtpPage> {
  final _phone = TextEditingController();
  final _otp = TextEditingController();
  bool _otpStep = false;
  String? _error;

  @override
  void initState() {
    super.initState();
    _phone.text = AppScope.read(context).phone;
    _phone.addListener(() => setState(() {}));
    _otp.addListener(() => setState(() {}));
  }

  @override
  void dispose() {
    _phone.dispose();
    _otp.dispose();
    super.dispose();
  }

  void _send() {
    AppScope.read(context).update((s) => s.phone = _phone.text);
    setState(() {
      _error = null;
      _otp.clear();
      _otpStep = true;
    });
  }

  void _verify() {
    if (_otp.text != validOtp) {
      setState(() => _error = S.invalidOtp);
      return;
    }
    final state = AppScope.read(context);
    state.update((s) => s.onboarded = true);
    goHome(context, state.domain ?? Domain.bfsi);
  }

  @override
  Widget build(BuildContext context) {
    if (!_otpStep) {
      final digits = _phone.text.replaceAll(RegExp(r'\D'), '');
      return AppScaffold(
        title: S.phoneTitle,
        children: [
          const ScreenHeader(S.phoneTitle, subtitle: S.phoneSub),
          AppField(label: S.phoneNumber, id: TestIds.phoneInput, controller: _phone, keyboard: TextInputType.phone),
          AppButton(S.sendOtp, id: TestIds.otpSend, onPressed: digits.length >= 6 ? _send : null),
          Text('Demo: the code is always $validOtp.', style: const TextStyle(fontSize: 13)),
        ],
      );
    }
    return AppScaffold(
      title: S.otpTitle,
      onBack: () => setState(() => _otpStep = false),
      children: [
        const ScreenHeader(S.otpTitle, subtitle: S.otpHint),
        Text('OTP sent to ${_phone.text}'),
        gap,
        AppField(label: 'OTP', id: TestIds.otpInput, controller: _otp, keyboard: TextInputType.number),
        ErrorText(_error, id: TestIds.otpError),
        AppButton(S.verifyOtp, id: TestIds.otpVerify, onPressed: _otp.text.length == 4 ? _verify : null),
        AppButton(S.resendOtp, secondary: true, onPressed: _send),
        AppButton(S.changePhone, secondary: true, onPressed: () => setState(() => _otpStep = false)),
      ],
    );
  }
}
