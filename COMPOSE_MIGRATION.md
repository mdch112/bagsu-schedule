# Compose migration — 0.3.0 Dev

Isolated experimental app ID: ru.bagsurb.schedule.compose (local: .compose.local).
The Java branch and its updater are not modified. Compose APKs use compose-N tags.

Native Kotlin/Compose: schedule, horizontal pager, pull-to-refresh, history, basic settings, Material 3 theme and controls. Java remains the shared activity host and data/theme engine. Advanced settings retain the existing Views implementation via the settings link (custom gradient dial, brightness/contrast, custom colors, layout controls, etc.). Java PDF parser, sync, notifications, RemoteViews widget and APK updater are retained. The app uses existing preferences and has independent data because of the experimental app ID.

Test: build :app:assembleDebug; install alongside the Java app; compare schedule, day/week swipes, refresh, history, practice/credit highlighting, preset and dynamic themes, advanced settings, widget, notifications and updates. No merge into original branch until verified.
