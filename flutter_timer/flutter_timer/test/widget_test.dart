import 'package:flutter_test/flutter_test.dart';
import 'package:material_ui/material_ui.dart';

import 'package:flutter_timer/main.dart';

void main() {
  testWidgets('Timer counts down and pauses', (WidgetTester tester) async {
    // Build the app and trigger a frame.
    await tester.pumpWidget(const TimerApp());

    // The default countdown starts at 25:00.
    expect(find.text('25:00'), findsOneWidget);

    // Tap Start and let one second pass.
    await tester.tap(find.text('Start'));
    await tester.pump(const Duration(seconds: 1));

    // The display should now show 24:59.
    expect(find.text('24:59'), findsOneWidget);

    // Pause so no periodic timer is left running when the test ends.
    await tester.tap(find.text('Pause'));
    await tester.pump();
  });
}