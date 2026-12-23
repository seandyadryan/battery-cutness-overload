# Play Console Accessibility declaration

- **App** — Battery Cuteness Overload 1.0.4
- **Package** — `com.deploydulupulangnanti.batterycutness`
- **Developer** — PT Deploy Dulu Pulang Nanti

## Public listing

Paste [English](full-description.en-US.txt) or [Indonesian](full-description.id-ID.txt) into the corresponding store listing's **Full description**. Check each published translation and custom listing separately. The declaration below goes in App content.

## Declaration selections

| Play Console field | Answer |
| --- | --- |
| Is this an accessibility tool? | No |
| Purpose | App functionality |
| Do you collect or share personal or sensitive data using the accessibility capabilities? | No |

## Feature description to paste

> Battery Cuteness Overload uses the Android AccessibilityService API to draw an optional, touch-through battery display on the Home screen and over other apps. The compact badge shows the selected mascot and battery percentage in the status bar area on supported devices. The full strip below the status bar also shows local time. Both respond to power connections and disconnections while the app is in the background. Android retains its own battery icon.
>
> Tap Apply to screen or Show strip to see the in-app disclosure. Later dismisses this prompt and keeps the display off. Choose Open Accessibility settings, enable Battery Cuteness Overload and confirm Allow in Android Settings. Return to the app and tap Show strip if the display is still off. Hide strip removes the window and stops its battery monitoring. Users can disable the service in Android Accessibility settings.
>
> The service draws its own window using TYPE_ACCESSIBILITY_OVERLAY. It receives no accessibility events, reads no screen content, captures no screenshots, observes no taps, and performs no gestures. Battery state, the local time, and the user's chosen character are used on the device. The app does not collect or share data through the Accessibility API.

## Minimum-scope review

The older full strip below the status bar also worked with Display over other apps. Android places [ordinary application overlays](https://developer.android.com/reference/android/view/WindowManager.LayoutParams#TYPE_APPLICATION_OVERLAY) below the system status bar. The compact badge in 1.0.4 uses an Accessibility overlay in that row, with a fallback to the full strip when space is limited. Neither mode changes the native battery icon. [Google Play policy](https://support.google.com/googleplay/android-developer/answer/18977446?hl=en) requires narrower APIs where possible. Approval remains subject to review.

## Review video link

Upload `accessibility-declaration-demo-1.0.4.mp4` to YouTube as Unlisted and enter its watch URL in the Accessibility declaration. The edited recording shows the in-app disclosure, declining and reopening it, allowing the service in Android Settings, changing power on the Home screen, switching layouts and hiding the display. It uses the signed 1.0.4 APK on an Android 16 emulator with simulated charger changes.

[Google Play AccessibilityService declaration and video requirements](https://support.google.com/googleplay/android-developer/answer/10964491?hl=en)
