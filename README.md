# NFC Capability & HCE Demo App

This project is a React Native application that demonstrates **Near Field Communication (NFC) Tag Reading** and **Host Card Emulation (HCE)** natively on Android.

---

## 1. Reading NFC Tags

We implemented two different approaches for reading NFC tags: background scanning (when the app is closed) and foreground scanning (when the app is open).

### Background Scanning (Intent Filters)
When the app is running in the background or completely closed, the Android system handles NFC tag discovery and delivers it via an `Intent`.

1. **`nfc_tech_filter.xml`**:
   - Located at `android/app/src/main/res/xml/nfc_tech_filter.xml`.
   - Lists supported NFC technologies (`IsoDep`, `NfcA`, `MifareClassic`). If a scanned tag matches any of these, Android knows this app can handle it.
2. **`AndroidManifest.xml`**:
   - We registered an `android.nfc.action.TECH_DISCOVERED` intent filter inside the `<activity>` tag for `MainActivity`.
   - This ensures the OS routes the tag discovery to our app.
3. **`MainActivity.kt`**:
   - Overrode `onCreate` and `onNewIntent` to intercept the `NfcAdapter.ACTION_TECH_DISCOVERED` intent.
   - We extract the `Tag` object from the intent extras and process its ID.

### Foreground Scanning (Reader Mode)
When the app is actively on-screen, relying on intents can be slow. We use Android's **Reader Mode** API for instant, reliable scanning.

1. **`MainActivity.kt`**:
   - In `onResume()`, we call `NfcAdapter.enableReaderMode()` to actively take control of the NFC hardware and scan aggressively.
   - In `onPause()`, we release this control via `NfcAdapter.disableReaderMode()`.
   - When a tag is detected, the `onTagDiscovered(tag: Tag?)` callback is triggered instantly on a background thread.

---

## 2. Host Card Emulation (HCE)

Instead of just reading tags, the device can also emulate an NFC tag, allowing external readers (like POS terminals) to communicate with it.

1. **`MyHostApduService.kt`**:
   - A custom background service extending Android's `HostApduService`.
   - Wakes up automatically when an external reader pings the device.
   - The `processCommandApdu` method receives the external reader's APDU commands, allowing us to respond (e.g., sending `9000` for success).
2. **`apduservice.xml`**:
   - Located at `android/app/src/main/res/xml/apduservice.xml`.
   - Registers a unique **AID** (Application ID) used by the external reader to address our specific application. Currently set to `F0010203040506`.
3. **`AndroidManifest.xml`**:
   - We declared `MyHostApduService` as an exported `<service>` with the `BIND_NFC_SERVICE` permission so the Android OS can bind to it.
   - Declared necessary hardware features: `android.hardware.nfc` and `android.hardware.nfc.hce` to ensure the app is only installed on capable devices.

---

## 3. Release Build & Signing

To ensure the application can be built for release to the Google Play Store or distributed as a standalone APK:

1. **Keystore Generation**: 
   - A 2048-bit RSA keystore named `release.keystore` was generated in the `android/app/` directory.
2. **`build.gradle` Configuration**:
   - We updated `android/app/build.gradle` to include a `release` signing config utilizing `release.keystore`.
   - The `release` build type now points to `signingConfig signingConfigs.release`.
3. **Building**:
   - Running `./gradlew assembleRelease` inside the `android/` directory produces a signed production APK at `android/app/build/outputs/apk/release/app-release.apk`.

---

# Original React Native Instructions

This is a new [**React Native**](https://reactnative.dev) project, bootstrapped using [`@react-native-community/cli`](https://github.com/react-native-community/cli).

## Getting Started

> **Note**: Make sure you have completed the [Set Up Your Environment](https://reactnative.dev/docs/set-up-your-environment) guide before proceeding.

### Step 1: Start Metro

First, you will need to run **Metro**, the JavaScript build tool for React Native.

To start the Metro dev server, run the following command from the root of your React Native project:

```sh
# Using npm
npm start

# OR using Yarn
yarn start
```

### Step 2: Build and run your app

With Metro running, open a new terminal window/pane from the root of your React Native project, and use one of the following commands to build and run your Android or iOS app:

#### Android

```sh
# Using npm
npm run android

# OR using Yarn
yarn android
```

#### iOS

For iOS, remember to install CocoaPods dependencies (this only needs to be run on first clone or after updating native deps).

The first time you create a new project, run the Ruby bundler to install CocoaPods itself:

```sh
bundle install
```

Then, and every time you update your native dependencies, run:

```sh
bundle exec pod install
```

For more information, please visit [CocoaPods Getting Started guide](https://guides.cocoapods.org/using/getting-started.html).

```sh
# Using npm
npm run ios

# OR using Yarn
yarn ios
```

If everything is set up correctly, you should see your new app running in the Android Emulator, iOS Simulator, or your connected device.

This is one way to run your app — you can also build it directly from Android Studio or Xcode.

### Step 3: Modify your app

Now that you have successfully run the app, let's make changes!

Open `App.tsx` in your text editor of choice and make some changes. When you save, your app will automatically update and reflect these changes — this is powered by [Fast Refresh](https://reactnative.dev/docs/fast-refresh).

When you want to forcefully reload, for example to reset the state of your app, you can perform a full reload:

- **Android**: Press the <kbd>R</kbd> key twice or select **"Reload"** from the **Dev Menu**, accessed via <kbd>Ctrl</kbd> + <kbd>M</kbd> (Windows/Linux) or <kbd>Cmd ⌘</kbd> + <kbd>M</kbd> (macOS).
- **iOS**: Press <kbd>R</kbd> in iOS Simulator.

## Troubleshooting

If you're having issues getting the above steps to work, see the [Troubleshooting](https://reactnative.dev/docs/troubleshooting) page.

## Learn More

To learn more about React Native, take a look at the following resources:

- [React Native Website](https://reactnative.dev) - learn more about React Native.
- [Getting Started](https://reactnative.dev/docs/environment-setup) - an **overview** of React Native and how setup your environment.
- [Learn the Basics](https://reactnative.dev/docs/getting-started) - a **guided tour** of the React Native **basics**.
- [Blog](https://reactnative.dev/blog) - read the latest official React Native **Blog** posts.
- [`@facebook/react-native`](https://github.com/facebook/react-native) - the Open Source; GitHub **repository** for React Native.
