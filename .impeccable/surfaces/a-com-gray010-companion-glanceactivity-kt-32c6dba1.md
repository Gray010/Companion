---
version: 1
slug: "a-com-gray010-companion-glanceactivity-kt-32c6dba1"
primary_target: "app/src/main/java/com/gray010/companion/GlanceActivity.kt"
related_targets: []
---

# Surface: Catch-up sheet + floater (mockup C)

Scope: GlanceActivity (bottom sheet, CatchUp.kt) and the edge floater (Floater.kt). Mode: Operate (he gets caught up in seconds, then leaves).
Job: see what's new across his apps and his tasks, open the one that matters, or tell Boo to do something. States: updates, nothing new, setup (permissions missing), Kite widget not pinned, confirm card.
Trigger (his call): tap-only. No pop-up on unlock.

## Direction contract
THESIS: A calm dark bottom sheet with a segmented filter and dense, scannable rows; Boo peeks from the screen edge with a count badge. Approved comp: docs/mockups/C-bottom-sheet.png (his pick, "C only").
OWN-WORLD: Sheet #12171E, text #E8EDF4, muted #93A0B2, accent #5AB4F0, gain #4BE08F, loss #FF6B6B. Inter. Tabular numerals.
STORY: He taps Boo on the edge, reads the Kite figure and the top conversations, taps one to jump into it, or clears.
FIRST VIEWPORT: As the comp: header, tabs, Kite card, Messages, Tasks; "Tell Boo…" pinned at the bottom.
FORM: comp-led (approved comp), seed: none (pinned)
SIGNATURE: Boo peeking from the edge as a half-pill with his face and the count.
