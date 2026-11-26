---
version: 1
slug: "a-com-gray010-companion-glanceactivity-kt-32c6dba1"
primary_target: "app/src/main/java/com/gray010/companion/GlanceActivity.kt"
related_targets: []
---

# Surface: Glance (unlock catch-up)

Scope: GlanceActivity, the screen shown after unlock. Mode: Operate (he gets caught up in seconds, then leaves).
Job: see what's new across his apps (WhatsApp, Kite, Amazon, Telegram, messages, calls) and his forgotten tasks, open the one that matters. States: updates, nothing new, notification access missing, usage access missing.
Unlock rule (his call): pop up full screen only when something new arrived AND the phone was locked 30+ min; otherwise a silent notification ("Boo: 3 things"); nothing at all = nothing.
Unresolved: which apps count (default list for now), Kite numbers in Boo's line (needs widget text reads).

## Direction contract
THESIS: Each app with news is a floating halo of light around Boo on pure black; one glance shows who has news and how much. Refuses the default stacked list of notification cards.
OWN-WORLD: Pure black ground (#000, OLED-cheap). Halos: dark disc, app icon centred, soft glowing ring tinted from the app's own icon colour, size grows with how much is new. Boo's sky blue (#8FCBEF) for Boo's own things (tasks, permissions). White text, Material type scale.
STORY: He unlocks, sees Boo's one-liner and the halos, taps the biggest one, reads it in a sheet, opens the app or closes.
FIRST VIEWPORT: Boo's line at top. Halos float in a loose cluster filling the middle. Boo (art) small at the bottom centre. Up-next apps as small dim halos in a row above Boo, in thumb reach.
FORM: his own direction (floating halos on black), seed: none (pinned)
SIGNATURE: halos breathe and drift slowly, glow in each app's colour; tap = halo opens into a Material bottom sheet with that app's updates, "Open" button, and its widget if pinned.
