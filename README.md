# 31 December Challenge Timer + Digital Shield

A minimal Android countdown app with a best-effort distraction guard.

- Countdown begins on 1 December at 00:00 (phone local time).
- Countdown ends on 31 December at 23:59:00 (phone local time).
- Home-screen widget displays the remaining time.
- An ongoing notification can appear on the lock screen, depending on Android lock-screen notification settings.
- An end notification rings when the countdown finishes, subject to notification and alarm permissions.
- Digital Shield uses Android Accessibility to detect selected YouTube Shorts / Instagram Reels tabs and user-entered domains visible in supported browser UI.

## Digital Shield limitations and setup

Open the app and tap **Open Accessibility settings**, then enable **December Digital Shield**.

The service is deliberately best-effort: it presses Back only if the selected Shorts/Reels label is exposed in the accessibility tree, or if a saved domain appears in visible text in one of the supported browsers. App and Android updates may change those labels. It does not inspect video content, filter all network traffic, provide a tamper-proof lock, or guarantee that every Short/Reel/site will be caught. Test on the exact apps and browser versions before relying on it. Accessibility access is powerful; enable it only because you trust this app.

Enter distracting website domains in the app, separated by commas (for example, `example.com, another-site.com`), and tap **Save website list**. Browser address-bar visibility varies, so website detection may not work in every browser.

The guard is active only from December 1 at 00:00 through December 31 at 23:59:59 according to the phone's local date/time. It does not prevent you from disabling Accessibility in Android settings.

## Build APK

The GitHub Actions workflow builds a debug APK on every push to `main`, and can also be run manually from the Actions tab. Download the `December-Challenge-Timer` artifact and install the APK on your Android phone.

On Android 13+, allow notifications. On Android 12+, allow exact alarms when prompted. Add the widget from your launcher's Widgets menu. For lock-screen visibility, enable notifications on the lock screen in Android settings.

The app uses the phone's local time zone. It automatically targets the next upcoming December 1–31 period.
