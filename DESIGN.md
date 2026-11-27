# Design

Recorded from the built app (2026-11-27). Platform: Android 14, Jetpack Compose + one plain View (the floater).
The contract is the approved mockup C: `docs/mockups/C-bottom-sheet.png` (+ `.html`, `base.css`). Earlier looks (halos, glass brief, pet room) were rejected.

## Shape
- **No home screen.** Boo floats on the screen edge (`Floater.kt`); tapping him opens the catch-up sheet (`GlanceActivity` + `CatchUp.kt`). The app icon opens the same sheet; missing permissions show as rows at its top, so the first open is the setup.
- Floater: 60dp half-pill tucked 6dp past the edge, `#151B24`, 1dp border `#2C3644`, soft shadow; Boo's face in a 46dp circle (crop focal point 52% / 32%); count badge 20dp `#5AB4F0` on `#04121C`. Drag anywhere, snaps to the nearer edge, remembers its spot. Hosted by the notification listener: no extra service, no persistent notification.
- Sheet: Material bottom sheet, 70% of the screen, `#12171E`, 1dp `#2A323D` edge, 22dp top corners, scrim `#04080E` at 62%. Order: handle, header (Boo 40dp, "Catch-up", "Since … · N items", Clear), segmented tabs All / Messages / Money / Tasks, Kite card, groups, "Tell Boo…" box at the bottom (confirm card before any action).

## Tokens
- Text `#E8EDF4`, muted `#93A0B2` (6.9:1 on the sheet), accent `#5AB4F0`, gain `#4BE08F`, loss `#FF6B6B`.
- Segmented control `#0C1015` / edge `#29313C`, selected `#1F2833`. Cards `#181E27`, row dividers `#1D242E`, secondary tiles `#1C2430` / `#2C3644`.
- Type: Inter (bundled variable font, 400-700, 75 KB). Title 18/700, sub 13/400, row title 14/600, row text 13/400, meta 12/500 tabular, group labels 12/600 +0.02em, Kite figure 22/700 tabular.
- Rows 60dp min, 16dp sides, 12dp gaps, 32dp app icons with 9dp corners. Controls keep the comp's 36dp height; Compose widens their tap area to 48dp.

## Behaviour
- Group order follows his day (`Glance.order`): reminders due within the hour first, Kite's group first while NSE is open, else messages. The Kite card always sits on top.
- Clear hides what's there now (and zeroes the badge); it doesn't dismiss the phone's own notifications.
- Nothing animates while idle. The only motion: the sheet's slide and the floater's snap (both follow the system animation scale).

## Check
`./gradlew testDebugUnitTest --tests '*ScreenshotTest*'` writes `app/build/screens/c-*.png` in the mockup's 412x915 frame with its sample data.
