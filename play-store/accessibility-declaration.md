# Play Console Accessibility declaration

- **App** — Battery Cuteness Overload 1.0.5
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

> Battery Cuteness Overload uses the Android AccessibilityService API to draw an optional, touch-through battery display on the Home screen and over other apps. The compact badge shows the selected mascot and battery percentage at the top right on supported devices. Users can adjust the spacing in Settings. The full strip below the status bar also shows local time. Both respond to power connections and disconnections while the app is in the background. Android retains its own battery icon.
>
> Tap Apply to screen or Show strip to see the in-app disclosure. Later dismisses this prompt and keeps the display off. Choose Open Accessibility settings, enable Battery Cuteness Overload and confirm Allow in Android Settings. Return to the app and tap Show strip if the display is still off. Hide strip removes the window and stops its battery monitoring. Users can disable the service in Android Accessibility settings.
>
> The service draws its own window using TYPE_ACCESSIBILITY_OVERLAY. It receives no accessibility events, reads no screen content, captures no screenshots, observes no taps, and performs no gestures. Battery state, the local time, and the user's chosen character are used on the device. The app does not collect or share data through the Accessibility API.

## Minimum-scope review

The older full strip below the status bar also worked with Display over other apps. Android places [ordinary application overlays](https://developer.android.com/reference/android/view/WindowManager.LayoutParams#TYPE_APPLICATION_OVERLAY) below the system status bar. The compact badge uses an Accessibility overlay in that row. It moves below the top right corner when space is limited. Neither mode changes the native battery icon. [Google Play policy](https://support.google.com/googleplay/android-developer/answer/18977446?hl=en) requires narrower APIs where possible. Approval remains subject to review.

## Review video link

The edited Android 16 video `accessibility-declaration-demo-1.0.5.mp4` labels both versions. It reuses the unchanged permission flow from 1.0.4, including the disclosure, declining and reopening it, and enabling the service in Android Settings. The 1.0.5 footage shows the top right badge, simulated charger changes on the Home screen, Right spacing, Reset and Hide strip. Upload the video to YouTube as Unlisted and enter its watch URL in the Accessibility declaration.

[Google Play AccessibilityService declaration and video requirements](https://support.google.com/googleplay/android-developer/answer/10964491?hl=en)
