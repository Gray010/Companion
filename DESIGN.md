# Design

Recorded from the built app (2026-11-26). Platform: Android, Jetpack Compose, Material 3 components and type scale (Roboto).

## Boo
- His generated art: `app/src/main/res/drawable-nodpi/boo.webp` (background cut out). Animated in code (`Boo.kt`): breathe, sway, blink, sassy half-lids, glowing antenna/tail/chest. Moods: Chill, Happy, Sassy.
- Art colours: cream fur `#FEEFD9`, visor `#5C9CC5` / `#60ACD6` near the eyes, glow `#BFEFFF`.

## Two grounds
- **Boo's room** (`MainActivity`): warm off-white `#FEF8EE` matching the art, ink text `#3A3F4B`, accent `#4FA3D6`. White speech bubble, rounded 20dp. Confirm card: white, "Do it" filled accent, Cancel outlined.
- **Glance** (`GlanceScreen`, his pick): pure black `#000` (OLED-cheap), white text, secondary text 70% white. Sheets `#14181E`. Boo's own things in `#8FCBEF`.

## Signature: halos
Each app with news is a halo: dark disc `#0D1015`, app icon centred, 2dp ring and soft radial glow tinted from the app icon's most vivid colour (lifted to 85% value), count badge in the tint. Size 80dp + 6dp per update (max 128dp). Zigzag down two columns, biggest first; slow drift and breathing glow from one shared animation clock (stops when hidden). Tap opens a Material bottom sheet: updates (tap one to jump to it), Open button, the app's hosted widget.

## Rules
- Touch targets 48dp+. Text in sp via the Material type scale.
- Animate only while visible. No decorative motion beyond Boo and the halos.
- Screenshots: `./gradlew testDebugUnitTest --tests '*ScreenshotTest*'` writes `app/build/screens/*.png` (synthetic data).
