# Product

<!-- impeccable:product-schema 1 -->

## Platform

android

## Users
One person: the owner, a doctor and ultrasonologist who also studies for a diabetes specialisation and co-runs a tutoring business. He uses it on his Samsung S23 Ultra (One UI 6.1, Android 14) in quick glances between clinic (until 4pm), gym (7:30-9am) and tutoring work. Published free and open source later for whoever can use it.

## Product Purpose
Catch him up the moment he unlocks his phone (the apps he's about to open, info he'd otherwise open an app to check such as orders, market, portfolio and messages, and tasks he started but forgot) and do tasks on command (reminders, timers, alarms, apps, calls/messages, calendar, phone settings, files). Success: he stops opening five apps to check things; one glance and he knows.

## Positioning
A pet with personality (Boo) that works fully offline: the app has no internet permission and only reads other apps' widgets and notifications on the phone. No other Android app combines a pet, no network and phone-wide control.

## Operating Context
Glanced at right after unlock, often for a few seconds. Commands are typed now; voice comes later, only after he summons Boo (no wake word). Replaces Bixby via the side key. Apps in his day: Zerodha Kite, Amazon, WhatsApp, Telegram (his stock screener's alerts).

## Capabilities and Constraints
- No INTERNET permission, ever; CI fails the build if it appears.
- Extremely battery efficient: event-driven, animate only while visible, model loaded on demand.
- Live info only from widgets and passive reading (notifications; screen reads only for apps he picks). Never opens other apps to fetch data.
- No launcher replacement, no Now Bar / always-on display surfaces.
- Calls, messages, sharing and deleting always go through a one-tap confirm card. No banking, payment, UPI, password or trading automation.
- Action list: docs/actions.md. Test commands: docs/test-commands.md.

## Brand Commitments
- Pet: Boo (renamable), a round sky-blue fuzz ball with big curious eyes and a small smile. Art: his image (docs/mockups/his-fuzz-boo-art.png, background removed) → app/src/main/res/drawable-nodpi/boo_peek.webp and ic_boo_art.webp.
- Personality: chill with a sassy streak. Short lines, teasing, never mean. Reacts to his day and grows; no needs, guilt or dying.
- Own original UI. Not One UI's look.

## Evidence on Hand
Boo's art (above). No screenshots, users or testimonials exist; don't invent any.

## Product Principles
1. A glance beats a screen: the answer comes first, details only on demand.
2. Boo talks like a friend, not a system: short, casual, a little sassy.
3. Nothing leaves the phone, and nothing runs that he didn't see.
4. Battery is a feature: if it doesn't need to move or run, it doesn't.
