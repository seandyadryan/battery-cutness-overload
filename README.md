# Battery Cuteness Overload

Native Android app by PT Deploy Dulu Pulang Nanti. Kotlin, Jetpack Compose, Android 7.0+, target API 36.

The app reads battery level and power state locally. Each of the 30 companions has an unplugged and a powered animation. Live follows the device, and the preview controls let you try either mode. The selected companion, favorites, and animation setting stay on the device.

## Top battery strip

Open a companion and tap **Apply to screen**. In Android Settings, choose **Battery Cuteness Overload**, enable **Allow display over other apps**, and return to the app. The pink strip sits just below the system status bar and shows local time, the selected companion, and the live battery percentage. Use **Hide strip** in the app or its optional notification to stop it. Android controls its own status bar and can hide overlays on protected screens.

For Play Console, the foreground service declaration and its video field are documented in [play-store/foreground-service-declaration.md](play-store/foreground-service-declaration.md).

## Build

Open in Android Studio with Android SDK 36. Use JDK 17 or the Android Studio bundled JDK.

```powershell
./gradlew.bat :app:lintRelease :app:assembleDebug
```

The release bundle is signed locally using the upload key at `D:\KEYSTORE\batterycutness.jks`. Provide its password in the current PowerShell process using a secure prompt.

```powershell
$env:BATTERYCUTNESS_KEYSTORE = 'D:/KEYSTORE/batterycutness.jks'
$env:BATTERYCUTNESS_KEYSTORE_PASSWORD = Read-Host 'Upload key password' -MaskInput
try {
    ./gradlew.bat :app:bundleRelease
} finally {
    Remove-Item Env:BATTERYCUTNESS_KEYSTORE, Env:BATTERYCUTNESS_KEYSTORE_PASSWORD
}
```

The locally signed AAB is in `app/build/outputs/bundle/release/`. Use it with Play App Signing as the upload bundle. The Android APK and unsigned CI AAB are for verification. GitHub Actions uses a GitHub-hosted Ubuntu runner and runs manually from the Actions tab. Enable **Publish the privacy policy** when running the workflow after editing `docs/index.html`.

## Store assets

The English listing copy and release notes are in [play-store/listing.en-US.md](play-store/listing.en-US.md). The same folder contains the icon, feature graphic, and framed device screenshots. The landscape MP4 is a local export for the YouTube upload. Screens in the frames come from the Android app running on an emulator. The outer foldable, unfolded foldable, desktop-size and tablet-size images show the app at the corresponding dimensions.

The authoring scripts are in `play-store/tools`. With Python, Pillow, and imageio-ffmpeg installed, use `capture.py` with the `phone`, `large`, and `fold` groups to capture the debug app on a disposable foldable Android emulator. Pass `--record` to the phone group to also capture the preview clips. Run `render.py` and `video.py` to compose the English graphics and trailer. The graphics use Georgia and Segoe UI from the Windows fonts directory. Use `STUDIO_FONTS` to set a different directory with the same font files.

Privacy policy and support are available from the settings panel in the app. [Public privacy policy](https://seandyadryan.github.io/battery-cutness-overload/)
