import 'dart:async';

import 'package:flutter/material.dart';
import 'package:flutter/services.dart';

/// Timer screen: app icon, big mm:ss display, a minutes field, and Start / Pause / Reset.
class TimerScreen extends StatefulWidget {
  const TimerScreen({super.key});

  @override
  State<TimerScreen> createState() => _TimerScreenState();
}

class _TimerScreenState extends State<TimerScreen> {
  static const int _defaultMinutes = 25;

  final TextEditingController _minutesController =
      TextEditingController(text: _defaultMinutes.toString());

  Timer? _timer; // Ticks once per second while the countdown is running.
  int _remainingSeconds = _defaultMinutes * 60;
  bool _isRunning = false;

  /// Reads the minutes field as an int (0 if empty or invalid).
  int get _minutesFromField => int.tryParse(_minutesController.text.trim()) ?? 0;

  /// Formats the remaining seconds as mm:ss.
  String get _formattedTime {
    final int minutes = _remainingSeconds ~/ 60;
    final int seconds = _remainingSeconds % 60;
    return '${minutes.toString().padLeft(2, '0')}:'
        '${seconds.toString().padLeft(2, '0')}';
  }

  /// Starts a new countdown, or resumes a paused one.
  void _start() {
    if (_isRunning || _remainingSeconds <= 0) return;

    setState(() => _isRunning = true);

    _timer = Timer.periodic(const Duration(seconds: 1), (Timer timer) {
      if (_remainingSeconds <= 1) {
        // Reached zero: stop ticking and show 00:00.
        timer.cancel();
        setState(() {
          _remainingSeconds = 0;
          _isRunning = false;
        });
      } else {
        // Lower the remaining time and redraw the screen.
        setState(() => _remainingSeconds--);
      }
    });
  }

  /// Pauses the countdown and keeps the remaining time.
  void _pause() {
    _timer?.cancel();
    setState(() => _isRunning = false);
  }

  /// Stops the countdown and restores the time from the minutes field.
  void _reset() {
    _timer?.cancel();
    setState(() {
      _isRunning = false;
      _remainingSeconds = _minutesFromField * 60;
    });
  }

  /// Updates the display when the minutes field changes (not possible while running).
  void _onMinutesChanged(String _) {
    setState(() => _remainingSeconds = _minutesFromField * 60);
  }

  @override
  void dispose() {
    // Always cancel the timer and controller to avoid leaks.
    _timer?.cancel();
    _minutesController.dispose();
    super.dispose();
  }

  @override
  Widget build(BuildContext context) {
    final TextTheme textTheme = Theme.of(context).textTheme;

    return Scaffold(
      appBar: AppBar(title: const Text('Study Timer'), centerTitle: true),
      body: Center(
        child: SingleChildScrollView(
          padding: const EdgeInsets.all(24),
          child: Column(
            mainAxisAlignment: MainAxisAlignment.center,
            children: [
              // Same icon as the app launcher icon.
              ClipRRect(
                borderRadius: BorderRadius.circular(24),
                child: Image.asset(
                  'assets/icon/icon.png',
                  width: 96,
                  height: 96,
                ),
              ),
              const SizedBox(height: 24),

              // Large countdown display.
              Text(
                _formattedTime,
                style: textTheme.displayLarge?.copyWith(
                  fontSize: 88,
                  fontWeight: FontWeight.bold,
                  fontFeatures: const [FontFeature.tabularFigures()],
                ),
              ),
              const SizedBox(height: 32),

              // Minutes input (disabled while the timer is running).
              SizedBox(
                width: 160,
                child: TextField(
                  controller: _minutesController,
                  enabled: !_isRunning,
                  keyboardType: TextInputType.number,
                  textAlign: TextAlign.center,
                  inputFormatters: [
                    FilteringTextInputFormatter.digitsOnly,
                    LengthLimitingTextInputFormatter(3),
                  ],
                  decoration: const InputDecoration(
                    labelText: 'Minutes',
                    border: OutlineInputBorder(),
                  ),
                  onChanged: _onMinutesChanged,
                ),
              ),
              const SizedBox(height: 32),

              // Control buttons.
              Wrap(
                spacing: 12,
                runSpacing: 12,
                alignment: WrapAlignment.center,
                children: [
                  FilledButton.icon(
                    onPressed: (_isRunning || _remainingSeconds <= 0) ? null : _start,
                    icon: const Icon(Icons.play_arrow),
                    label: const Text('Start'),
                  ),
                  FilledButton.tonalIcon(
                    onPressed: _isRunning ? _pause : null,
                    icon: const Icon(Icons.pause),
                    label: const Text('Pause'),
                  ),
                  OutlinedButton.icon(
                    onPressed: _reset,
                    icon: const Icon(Icons.refresh),
                    label: const Text('Reset'),
                  ),
                ],
              ),
            ],
          ),
        ),
      ),
    );
  }
}