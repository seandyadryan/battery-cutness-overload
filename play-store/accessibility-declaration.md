# Play Console Accessibility declaration

- **App** — Battery Cuteness Overload 1.0.3
- **Package** — `com.deploydulupulangnanti.batterycutness`
- **Developer** — PT Deploy Dulu Pulang Nanti

## Declaration selections

| Play Console field | Answer |
| --- | --- |
| Is this an accessibility tool? | No |
| Purpose | App functionality |
| Do you collect or share personal or sensitive data using the accessibility capabilities? | No |

## Feature description to paste

> Battery Cuteness Overload uses an optional Android Accessibility service to draw a touch-through battery strip directly below the Android system status bar, including on the Home screen and over other apps. The strip shows the selected mascot, local time, and battery percentage. It switches between its plugged-in and unplugged animations when external power changes, even when the app is in the background.
>
> Tap Apply to screen or Show strip to see the in-app disclosure. Later dismisses this prompt and keeps the strip off. Open Accessibility settings lets the user enable Battery Cuteness Overload and confirm Allow in Android Settings. Hide strip removes the window and stops its battery monitoring. Users can also disable the service in Android Accessibility settings.
>
> The service draws its own window using TYPE_ACCESSIBILITY_OVERLAY. It receives no accessibility events, reads no screen content, captures no screenshots, observes no taps, and performs no gestures. Battery state, the local time, and the user's chosen character are used on the device. The app does not collect or share data through the Accessibility API.

## Minimum-scope review

An earlier version used Android's Display over other apps permission to show a comparable battery strip. This version implements the user-selected Accessibility settings flow. Neither API changes the native Android battery indicator. Google Play requires a narrower API where it can achieve the desired functionality. Do not claim that the previous approach could not draw the strip or that Google Play has approved this use.

## Review video link

Upload `accessibility-declaration-demo.mp4` to YouTube as Unlisted and enter its watch URL in the Accessibility declaration. The video shows the in-app disclosure, declining and reopening it, allowing the service in Android Settings, and changing the animation on the Home screen. The charger is simulated on an Android 15 emulator.

[Google Play AccessibilityService declaration and video requirements](https://support.google.com/googleplay/android-developer/answer/10964491?hl=en)
