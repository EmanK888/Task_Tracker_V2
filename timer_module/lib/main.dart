import 'package:flutter/material.dart';

import 'timer_screen.dart';

void main() {
  runApp(const TimerApp());
}

/// Root widget of the study timer app.
class TimerApp extends StatelessWidget {
  const TimerApp({super.key});

  @override
  Widget build(BuildContext context) {
    return MaterialApp(
      title: 'Study Timer',
      debugShowCheckedModeBanner: false,
      theme: ThemeData(
        colorSchemeSeed: Colors.indigo,
        useMaterial3: true,
      ),
      home: const TimerScreen(),
    );
  }
}