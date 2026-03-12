# Contact QR Hub

Simple Android app scaffold for showing:
- a generated phone contact QR (vCard)
- an imported LinkedIn QR image
- an imported WhatsApp QR image

## Notes
- Android apps cannot reliably read the private QR screens inside LinkedIn and WhatsApp, so this project opens those apps and lets the user import a screenshot or saved QR image.
- The contact QR is generated locally from the fields entered in the app.

## Build
1. Open this folder in Android Studio.
2. Let Android Studio install the Android SDK/Gradle components it requests.
3. Build the APK with `Build > Build APK(s)`.
