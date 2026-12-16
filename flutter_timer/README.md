# flutter_timer

A Flutter study timer (Pomodoro-style) application.

## Getting Started

This project is a Flutter timer application with a countdown timer and work/break session flow.

### Features

- **Countdown timer**: large `mm:ss` display with Start, Pause, and Reset controls.
- **Configurable duration**: minutes input field (defaults to 25 minutes, disabled while the timer is running).
- **Work/Break modes**: switch between Work (25 min) and Break (5 min) using the mode selector; switching is available when the timer is stopped.
- **Automatic mode switch**: when a countdown reaches zero, the app switches to the next mode and loads its default duration.
- **End-of-session alert**: plays a system alert sound and shows a SnackBar message when a session finishes.
- **Completed work sessions counter**: tracks how many work sessions have finished.
- **App icon**: the timer app icon is bundled as an asset and configured with `flutter_launcher_icons`.

### Project structure

- `lib/main.dart` - app entry point and `MaterialApp` setup.
- `lib/timer_screen.dart` - timer UI and countdown logic.
- `lib/timer_mode.dart` - work/break mode definitions and helpers.
- `lib/end_alert.dart` - end-of-session sound/snackbar alert.

### Run the app

```bash
flutter pub get
flutter run
```

### Run tests

```bash
flutter test
```

A few resources to get you started if this is your first Flutter project:

- [Learn Flutter](https://docs.flutter.dev/get-started/learn-flutter)
- [Write your first Flutter app](https://docs.flutter.dev/get-started/codelab)
- [Flutter learning resources](https://docs.flutter.dev/reference/learning-resources)

For help getting started with Flutter development, view the
[online documentation](https://docs.flutter.dev/), which offers tutorials,
samples, guidance on mobile development, and a full API reference.