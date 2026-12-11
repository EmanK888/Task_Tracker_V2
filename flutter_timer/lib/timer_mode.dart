enum TimerMode { work, breakTime }

const int workMinutes = 25;
const int breakMinutes = 5;

int minutesForMode(TimerMode mode) =>
    mode == TimerMode.work ? workMinutes : breakMinutes;

String labelForMode(TimerMode mode) =>
    mode == TimerMode.work ? 'Work' : 'Break';

TimerMode nextMode(TimerMode mode) =>
    mode == TimerMode.work ? TimerMode.breakTime : TimerMode.work;