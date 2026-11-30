/// UI text, copied from the Android app's res/values/strings.xml so tests can
/// match the same words on every platform.
class S {
  static const appName = 'Nexus Demo';
  static const splashTagline = 'Multi-domain testing showcase';
  static const chooseDomain = 'Choose a domain';
  static const chooseDomainBody =
      'Each journey covers biometrics, camera injection, and geolocation for automated testing.';
  static const standaloneTitle = 'Standalone demo';
  static const standaloneSub = 'Test features without the full flow';
  static const standaloneBody =
      'Jump into any feature without completing onboarding. Pick a test, run it, then come back here.';

  static const createAccount = 'Create account';
  static const fullName = 'Full name';
  static const email = 'Email';
  static const password = 'Password';
  static const continueBtn = 'Continue';
  static const registerFollowup =
      'Profile photo, Aadhaar / ID KYC, and phone OTP follow after registration.';

  static const profileTitle = 'Profile Photo';
  static const profileSub = 'Add a photo for your account';
  static const captureImage = 'Capture Image';
  static const uploadGallery = 'Upload from Gallery';
  static const next = 'Next';

  static const kycTitle = 'KYC Verification';
  static const kycSub = 'Upload your Aadhaar / ID document';
  static const aadhaarUpload = 'Aadhaar / ID Upload';
  static const uploadAadhaarFile = 'Upload PDF / DOC';
  static const aadhaarHint = 'Accepted formats: PDF, DOC, DOCX';

  static const phoneTitle = 'Verify Phone';
  static const phoneNumber = 'Phone Number';
  static const phoneSub = 'Enter your mobile number. We send OTP 1234.';
  static const sendOtp = 'Send OTP';
  static const otpTitle = 'Enter OTP';
  static const otpHint = 'Enter the 4-digit code';
  static const verifyOtp = 'Verify OTP';
  static const resendOtp = 'Resend OTP';
  static const changePhone = 'Change phone number';
  static const invalidOtp = 'Invalid OTP. Please enter 1234.';

  static const sharedDemoTools = 'Shared demo tools';
  static const scanBarcode = 'Scan barcode';
  static const changeDomain = 'Change domain';

  static const shopTitle = 'Nexus Shop';
  static const shopFeatured = 'Featured';
  static const shopFeaturedSub = 'Same onboarding as BFSI: photo, KYC, OTP. Then shop.';
  static const visualSearchBarcode = 'Visual search / barcode';
  static const calculateShipping = 'Calculate shipping';
  static const barcodeScannerTitle = 'Barcode scanner';
  static const scanABarcode = 'Scan a barcode';
  static const scanBarcodeSub =
      'The scanner shows the real payload (link / app) in its own section, then a separate mock product.';
  static const barcodeScanned = 'Barcode scanned';
  static const whatsInBarcode = "What's in this barcode";
  static const mappedMockProduct = 'Mapped mock product';
  static const demoMappingOnly =
      'Demo mapping only — this sample item is not the barcode payload above.';
  static const addMockToCart = 'Add mock product to cart';
  static const scanAnother = 'Scan another barcode';
  static const noBarcodeYet = 'No barcode read yet';
  static const openBarcodeScanner = 'Open barcode scanner';
  static const shippingTitle = 'Shipping';
  static const deliveryRegion = 'Delivery region';
  static const deliveryRegionSub = 'Region is auto-selected from device GPS.';
  static const shipToGps = 'Ship to (GPS)';
  static const detectingGps = 'Detecting GPS…';
  static const refreshGpsRegion = 'Refresh GPS region';
  static const checkoutTitle = 'One-tap checkout';
  static const confirmBiometrics = 'Confirm with biometrics';
  static const confirmBiometricsSub = 'Face ID / fingerprint adds the item to your cart.';
  static const authorizeBiometrics = 'Authorize with biometrics';
  static const cartTitle = 'Cart';
  static const productInCart = 'Product in cart';
  static const cartSub = 'Checkout downloads a sample receipt to Downloads.';
  static const checkoutDownloadReceipt = 'Checkout & download receipt';

  static const currentBalance = 'Current Balance';
  static const deposit = 'Deposit';
  static const withdraw = 'Withdraw';
  static const atmBranch = 'ATM / Branch';
  static const transfer = 'Transfer';
  static const recentTransactions = 'Recent Transactions';
  static const loadingTransactions = 'Loading transactions…';
  static const depositTitle = 'Deposit Funds';
  static const withdrawTitle = 'Withdraw Funds';
  static const amount = 'Amount';
  static const confirmDeposit = 'Confirm Deposit';
  static const confirmWithdraw = 'Confirm Withdraw';
  static const depositSuccess = 'Deposit successful';
  static const insufficientBalance = 'Insufficient balance.';
  static const locator = 'Locator';
  static const locatorSub = 'Branches mapped from device GPS state.';
  static const refreshGps = 'Refresh GPS';
  static const sendMoney = 'Send money';
  static const sendMoneySub = 'Biometrics authorize the debit.';

  static const patientHome = 'Patient home';
  static const healthHomeSub = 'Same onboarding as BFSI: photo, KYC, OTP.';
  static const nextAppointment = 'Next appointment';
  static const findHospitals = 'Find hospitals near me';
  static const uploadPrescription = 'Upload prescription (camera)';
  static const viewRecords = 'View medical records';
  static const nearMe = 'Near me';
  static const prescriptionTitle = 'Prescription';
  static const scanRx = 'Scan insurance or Rx';
  static const scanRxSub = 'Camera preview supports image injection.';
  static const documentReceived = 'Document received';
  static const openCamera = 'Open camera';
  static const recordsTitle = 'Records';
  static const sensitiveRecords = 'Sensitive records';
  static const sensitiveRecordsSub = 'Locked behind Face ID / fingerprint.';
  static const unlockBiometrics = 'Unlock with biometrics';

  static const travelTitle = 'Horizon Travel';
  static const whereNext = 'Where next?';
  static const travelHomeSub = 'Same onboarding as BFSI: photo, KYC, OTP.';
  static const destination = 'Destination';
  static const localAttractions = 'Local attractions & weather';
  static const scanPassport = 'Scan passport for check-in';
  static const checkoutBooking = 'Checkout booking';
  static const aroundYou = 'Around you';
  static const scanPassportTitle = 'Scan passport';
  static const scanPassportSub = 'Inject an ID image through the camera.';
  static const bookingCheckout = 'Checkout';
  static const confirmBooking = 'Confirm booking';
  static const confirmBookingSub = 'Biometrics first, then download a sample receipt.';
  static const payBiometrics = 'Pay with biometrics';
  static const downloadBookingReceipt = 'Download booking receipt';

  static const capture = 'Capture';
  static const capturing = 'Capturing…';
  static const waitingForCamera = 'Waiting for camera…';
  static const cancel = 'Cancel';
}

String money(double amount) => '\$${amount.toStringAsFixed(2)}';
String receiptSaved(String name) => 'Receipt saved: $name';
String hello(String name) => 'Hello, $name';
