# Battery Cuteness Overload

Native Android app by PT Deploy Dulu Pulang Nanti. Kotlin, Jetpack Compose, Android 7.0+, target API 36.

The Google Play application ID is `com.deploydulupulangnanti.batterycutness`.

The app reads battery level and power state locally. Each of the 30 companions has an unplugged and a powered animation. Live follows the device, and the preview controls let you try either mode. The selected companion, favorites, and animation setting stay on the device.

## Top battery strip

Open a companion and tap **Apply to screen**, then **Open Accessibility settings**. Choose **Downloaded apps** or **Installed apps**, select **Battery Cuteness Overload**, turn on the service, and confirm **Allow**. Return to the app and tap **Show strip** if the display is still off. It responds to charger connections and disconnections on the Home screen and over other apps. **Hide strip** removes the window and stops the strip's battery monitoring. You can turn off the service in Android Accessibility settings.

On Android 11 and newer, **Settings → Top badge** places your companion and battery percentage at the top right. Reduce **Right spacing** to move closer to the edge, increase it to leave room for system icons, or tap **Reset** for the default spacing. The badge avoids reported cutouts and privacy indicator bounds. If the right side of the row is too crowded, the badge moves just below the top right corner.

Android controls the native battery icon and does not expose the exact positions of all status icons. Turn off **Top badge** to use the full strip with local time below the status bar. Older Android versions use this strip automatically.

If Android shows **Restricted setting** for your direct installation of this test APK, see [Android Help for the app-specific setting](https://support.google.com/android/answer/12623953).

The system-bound Accessibility service draws a touch-through window. It subscribes to no accessibility events and declares no capability for reading window content, capturing the screen, or performing gestures. See the [privacy policy](docs/index.html) and the [Play Console declaration](play-store/accessibility-declaration.md).

The app opens a bundled copy of `docs/index.html`. Upload the same standalone HTML file to your host and use its public URL in Play Console.

## Build

Open in Android Studio with Android SDK 36. Use JDK 17 or the Android Studio bundled JDK.

```powershell
./gradlew.bat :app:lintRelease :app:assembleDebug
```

Sign the release bundle locally using the upload key at `D:\KEYSTORE\batterycutness.jks`. Provide its password in the current PowerShell process using a secure prompt.

```powershell
$env:BATTERYCUTNESS_KEYSTORE = 'D:/KEYSTORE/batterycutness.jks'
$env:BATTERYCUTNESS_KEYSTORE_PASSWORD = Read-Host 'Upload key password' -MaskInput
try {
    ./gradlew.bat :app:bundleRelease
} finally {
    Remove-Item Env:BATTERYCUTNESS_KEYSTORE, Env:BATTERYCUTNESS_KEYSTORE_PASSWORD
}
```

The signed AAB is in `app/build/outputs/bundle/release/`.

## Store assets

The Play listing, graphics, and Accessibility declaration are in [play-store](play-store/).
