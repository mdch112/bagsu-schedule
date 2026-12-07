# Juice redesign (0.4.0 Juice Dev)

Base: 9f2dec2c67866babdb62e6b79e0a9dd32fe3c122 (build 71).

Both user-provided HTML concepts are adapted in native Compose as six selectable schedule layouts. Default is Juice 2 Expressive. Settings > Пары и ещё > Дизайн расписания or palette icon opens chooser; original Compose is also selectable. Reference palettes are optional; disable "Цвета макета" for existing custom/Monet/BAGSU theme, gradients and contrast. Existing theme settings and new preview are retained.

The HTML prototypes contain sample schedule data, hardcoded time/progress, five-day strips, mock system bars and placeholder navigation. The implementation uses real PDF-derived data, six study days, real Yekaterinburg time and progress, lesson details, day/week paging, pull-to-refresh, changes, settings, and isolated APK updates. No audio, syllabus, profile, or room database is fabricated. Glass is translucent compositing with ambient background, not optical refraction.

Separate package ru.bagsurb.schedule.juice, separate juice-N releases. Original branches remain unchanged. Test all six variants, empty days, long titles, paging, current lesson, theme/preview, widget, notifications and updates on device.
