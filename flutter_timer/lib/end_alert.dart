import 'package:flutter/material.dart';
import 'package:flutter/services.dart';

void showTimerFinishedAlert(BuildContext context, String message) {
  SystemSound.play(SystemSoundType.alert);
  ScaffoldMessenger.of(context)
    ..hideCurrentSnackBar()
    ..showSnackBar(SnackBar(content: Text(message)));
}