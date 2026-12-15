# Battery Cuteness Overload

Native Android app by PT Deploy Dulu Pulang Nanti. Kotlin, Jetpack Compose, Android 7.0+, target API 36.

This branch builds a side-by-side APK for testing the Accessibility settings flow. Its application ID is `com.deploydulupulangnanti.batterycutness.accessibility`. The app is named **Battery Cuteness Overload (Test)** on the device.

The app reads battery level and power state locally. Each of the 30 companions has an unplugged and a powered animation. Live follows the device, and the preview controls let you try either mode. The selected companion, favorites, and animation setting stay on the device.

## Top battery strip

Open a companion and tap **Apply to screen**, then **Open Accessibility settings**. Choose **Downloaded apps** or **Installed apps**, select **Battery Cuteness Overload (Test)**, turn on the service, and confirm **Allow**. Return to the app to apply the strip. The strip shows the local time, selected companion, and battery percentage below the system status bar. **Hide strip** removes the window and stops the strip's battery monitoring. You can turn off the service in Android Accessibility settings.

If Android shows **Restricted setting** for your direct installation of this test APK, see [Android Help for the app-specific setting](https://support.google.com/android/answer/12623953).

The test uses a system-bound Accessibility service to draw a touch-through window. It subscribes to no accessibility events and declares no capability for reading window content, capturing the screen, or performing gestures. See the [test APK privacy policy](docs/accessibility-test-privacy.md).

The Google Play release is maintained on [main](https://github.com/seandyadryan/battery-cutness-overload/tree/main). Google Play requires the narrower API whenever it can achieve the desired functionality. [Google Play Accessibility API policy](https://support.google.com/googleplay/android-developer/answer/18977446)

## Build

Open in Android Studio with Android SDK 36. Use JDK 17 or the Android Studio bundled JDK.

```powershell
./gradlew.bat :app:lintRelease :app:assembleDebug
```

The test APK is signed locally using the upload key at `D:\KEYSTORE\batterycutness.jks`. Provide its password in the current PowerShell process using a secure prompt.

```powershell
$env:BATTERYCUTNESS_KEYSTORE = 'D:/KEYSTORE/batterycutness.jks'
$env:BATTERYCUTNESS_KEYSTORE_PASSWORD = Read-Host 'Upload key password' -MaskInput
try {
    ./gradlew.bat :app:assembleRelease
} finally {
    Remove-Item Env:BATTERYCUTNESS_KEYSTORE, Env:BATTERYCUTNESS_KEYSTORE_PASSWORD
}
```

The signed test APK is in `app/build/outputs/apk/release/`.

## Store assets

The Play listing, graphics, and foreground service declaration are in the [Play release's asset folder](https://github.com/seandyadryan/battery-cutness-overload/tree/main/play-store).
