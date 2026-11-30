/// Automation hooks shared with the native Android app (TestTags.kt) and the
/// React Native app (src/testIDs.ts).
///
/// Each id is set both as a widget `ValueKey` (for `find.byKey` in Flutter
/// integration tests) and as a semantics `identifier` (resource-id on Android,
/// accessibilityIdentifier on iOS, for Appium / BrowserStack).
class TestIds {
  static const splashRoot = 'splash_root';
  static const domainSelectorRoot = 'domain_selector_root';
  static const domainCardEcommerce = 'domain_card_ecommerce';
  static const domainCardHealthcare = 'domain_card_healthcare';
  static const domainCardBfsi = 'domain_card_bfsi';
  static const domainCardTravel = 'domain_card_travel';
  static const domainCardStandalone = 'domain_card_standalone';
  static const standaloneHubRoot = 'standalone_hub_root';
  static const standaloneItemImage = 'standalone_item_image';
  static const standaloneItemBiometric = 'standalone_item_biometric';
  static const standaloneItemBarcode = 'standalone_item_barcode';
  static const standaloneItemGps = 'standalone_item_gps';

  static const navBack = 'nav_back';

  static const registerName = 'register_input_name';
  static const registerEmail = 'register_input_email';
  static const registerPassword = 'register_input_password';
  static const registerSubmit = 'register_btn_submit';

  static const profilePhoto = 'profile_photo';
  static const profileGallery = 'profile_btn_gallery';
  static const kycFileName = 'kyc_file_name';
  static const phoneInput = 'phone_input';
  static const otpSend = 'otp_btn_send';
  static const otpInput = 'otp_input';
  static const otpVerify = 'otp_btn_verify';
  static const otpError = 'otp_error';
  static const btnNext = 'btn_next';

  static const cameraPreview = 'hook_camera_preview';
  static const cameraCapture = 'hook_camera_capture';
  static const cameraShutter = 'camera_btn_shutter';
  static const cameraCancel = 'camera_btn_cancel';
  static const deposit = 'hook_deposit';
  static const confirmDeposit = 'hook_confirm_deposit';
  static const depositAmount = 'deposit_input_amount';
  static const withdraw = 'hook_withdraw';
  static const withdrawAmount = 'withdraw_input_amount';
  static const confirmWithdraw = 'hook_confirm_withdraw';
  static const balance = 'dashboard_balance';
  static const biometricAuthorize = 'hook_biometric_authorize';
  static const locationFetch = 'hook_location_fetch';
  static const geoIpStatus = 'hook_geo_ip_status';
  static const gpsStatus = 'gps_status';
  static const fileDownload = 'hook_file_download';
  static const fileUpload = 'hook_file_upload';
  static const receiptStatus = 'receipt_status';
  static const barcodeValue = 'hook_barcode_value';
  static const barcodeFormat = 'hook_barcode_format';
  static const barcodePayload = 'hook_barcode_payload';
  static const barcodeOpen = 'hook_barcode_open';
  static const barcodeOpenScanner = 'barcode_btn_open_scanner';
  static const changeDomain = 'btn_change_domain';
  static const cartTotal = 'cart_total';

  static String product(String sku) => 'product_$sku';
}
