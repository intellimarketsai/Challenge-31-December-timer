# 31 December Challenge Timer

A minimal Android countdown app for the December challenge.

- Countdown begins on 1 December at 00:00 (phone local time).
- Countdown ends on 31 December at 23:59:00 (phone local time).
- Home-screen widget displays the remaining time.
- An ongoing notification can appear on the lock screen, depending on Android lock-screen notification settings.
- An end notification rings when the countdown finishes, subject to notification and alarm permissions.

## Build APK

The GitHub Actions workflow builds a debug APK on every push to `main`, and can also be run manually from the Actions tab. Download the `December-Challenge-Timer` artifact and install the APK on your Android phone.

On Android 13+, allow notifications. On Android 12+, allow exact alarms when prompted. Add the widget from your launcher's Widgets menu. For lock-screen visibility, enable notifications on the lock screen in Android settings.

The app uses the phone's local time zone. It automatically targets the next upcoming December 1–31 period.
