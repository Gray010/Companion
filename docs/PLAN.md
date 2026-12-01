# Build plan: Companion

**Primary goal:** He unlocks his S23 Ultra and one glance at the pet tells him what he'd otherwise open five apps to check (the apps he's about to use, orders/market/portfolio/messages, forgotten tasks), and he can tell it to do things, all without anything leaving the phone.

Approved 2026-11-26 ("yes to all 8"). Each phase should be doable in a fresh session using CLAUDE.md + this file.
Rules that apply to every phase: no INTERNET permission (CI enforces it), battery first (event-driven, nothing polling), ask him before building each phase.

---

## Phase 1: Docs check ✅ (2026-11-26, see docs/apis.md)
**How this serves the primary goal:** Every later phase leans on Android 14 APIs and the 270M model's format; getting them wrong means rebuilding.

- **What:** Confirm from official docs, with sources: `RoleManager.ROLE_ASSISTANT` / `VoiceInteractionService` (default assistant + side key on One UI 6.1), `AppWidgetHost` (hosting other apps' widgets), `NotificationListenerService`, `AccessibilityService` limits on Android 14, `TYPE_APPLICATION_OVERLAY` bubble, `UsageStatsManager` (predicting apps), `AlarmManager.setExactAndAllowWhileIdle` + `SCHEDULE_EXACT_ALARM`. Plus the 270M Mobile Actions model's input/output format and its Android runtime.
- **Output:** `docs/apis.md`, an "Allowed APIs" list with links, plus "doesn't exist / deprecated" notes.
- **Verify:** Every API in the list has a doc link; open questions from handoff section 12 (side key, Kite/Amazon widgets) answered or marked "test on phone".
- **Guard:** Don't write app code in this phase. It's heavy research, so ask before starting.

## Phase 2: Scaffold ✅ (2026-11-26)
**How this serves the primary goal:** A repo that builds an installable APK in the cloud is the base for everything else.

- **Done:** CLAUDE.md, docs, `.github/workflows/build.yml`, Android 14 Compose skeleton, INTERNET stripped in the manifest and checked in CI.
- **Verify:** `./gradlew assembleDebug` passes; `aapt2 dump permissions` shows no INTERNET; Actions run is green and has the APK artifact.

## Phase 3: Action list + confirm card ✅ (2026-11-26, see docs/actions.md)
**How this serves the primary goal:** "Does tasks on command" needs a fixed list of what the pet can do, and calls/messages must never fire by mistake.

- **What:** `docs/actions.md`: each action (reminder, timer, alarm, open app, call, message, calendar event, settings toggles, files) with its parameters, the Android intent/API it maps to (from Phase 1), and whether it needs a confirm card. Design the one-tap confirm card for calls/messages.
- **Verify:** Every action maps to an API from `docs/apis.md`; he approves the list.
- **Guard:** No action that automates passwords, banking or payments.

## Phase 4: Test list ✅ draft (2026-11-26, see docs/test-commands.md; he tunes it)
**How this serves the primary goal:** About 50 real commands from his week are the yardstick for the rules brain and the model.

- **What:** `docs/test-commands.md`: about 50 commands he'd actually say (clinic until 4pm, gym 7:30-9am, Kite, Amazon, WhatsApp, screener), each with the expected action + parameters.
- **Verify:** He confirms they sound like him; each maps to an action in `docs/actions.md`.

## Phase 5: Rules brain ✅ (2026-11-26, 30 of 54 test commands handled without the model)
**How this serves the primary goal:** Simple commands should work instantly with zero model cost or battery.

- **What:** A Kotlin command parser for the simple cases (timers, alarms, open X, call X), with unit tests driven by `docs/test-commands.md`.
- **Verify:** `./gradlew test` passes; report how many of the ~50 commands rules handle alone.
- **Guard:** No model loaded for anything rules can handle.

## Phase 6: Pet + catch-up (6a ✅ 2026-11-26; 6b floater + sheet (mockup C) ✅ merged 2026-11-27, phone test ongoing; mockups D (open from Boo, resting floater, empty B) ✅ done; resting floater ✅ built 2026-11-28, open-from-Boo + empty B build later; "Up next" apps (Usage access) ✅ built 2026-11-28; mockups E (floater message box) + F (roaming, parcel carry, fan-out, quick replies, thought bubble, night) ✅ approved 2026-11-28, build later; energy modes (home Wi-Fi vs outside/Power saving) decided; 6c widget skipped; 6d side key + assistant later; 6e app screen + HUD out of the floater + edge tuck + swipe/expand notifications ✅ built 2026-11-30, phone test next; 6f camera HUD ✅ built 2026-11-30, phone test next)

### 6f Camera HUD (mockup G, his setup in docs/mockups/G-setup.json)
1. Tap zone: BooEyes puts an invisible accessibility-overlay spot over the camera hole (portrait only, from `Display.getCutout()`); draws and runs nothing until tapped.
2. HUD out of the camera: `Hud.kt` is now an accessibility overlay hosted by BooEyes; outline grows from the hole into the card (240 ms), app behind dims 20%, tap outside or Back closes, no auto-close, max 70% of the screen.
3. Layout: warnings (battery ≤15% not charging, ≥43°C, storage <5% or <3 GB; `brain/Status.kt`), Boo's line (`Glance.line`), Messages + Coming up swipe cards (fit content, vanish when empty), Kite + Orders rows that open, Up next (5 big icons) + command bar pinned.
4. Data: Orders = Amazon notification status by word list (`Status.orderStep`, LiveBridge idea); Coming up = next reminder (overdue up to 6 h) or calendar event in 12 h, Snooze 10 min / Done (reminders now store their alarm id so both cancel the old alarm).
5. Floater: tapping him no longer opens the HUD (option B); he stays for roaming/talking later.
6. Phone test: see docs/test-camera-hud.md.
**How this serves the primary goal:** This is the thing he looks at: the pet and the catch-up screen.

- **What:** Ask first: pet's name, look, character (not discussed yet). Then: pet screen (own UI, not One UI), home-screen pet widget, floating bubble, unlock glance (predicted apps from UsageStats, hosted widgets, notification-derived info, forgotten tasks). Personality that reacts to his day and grows; no needs, guilt or dying.
- **Verify:** On his phone: unlock shows the glance; the pet only animates while visible; battery check after a day.
- **Guard:** Widgets + passive reading only. Never open other apps to fetch data. No launcher, no Now Bar pill.

## Phase 7: Model
**How this serves the primary goal:** The commands rules can't parse need a small brain that still runs fully on the phone.

- **What:** Colab notebook (`training/`) to fine-tune Gemma 4 E2B (LoRA, free T4) in Gemma 4's own tool-call format (one model for actions + chat) on data built from `docs/actions.md` + `docs/test-commands.md`; export it for the on-device runtime found in Phase 1; load on demand, unload after.
- **Already built (2026-11-28, ahead of training so the model gets real screen text from day one):** screen reading (`BooEyes`): one read after the screen settles, every app except ones he switches off (banking/UPI/payment start off, passwords never read), last screen per app kept on the phone; Kite's screen fills the P&L card; "What Boo read" page (per-app switches, last text, Wipe). Phone test 2026-11-29: "What I read" froze, Kite not read; screen reading v2 built same day (all text fields + windows, row layout, open/15 s/scroll timing, "hides its text" marker, instant "What I read"). Next if needed: screenshot + ML Kit backup for apps that hide text.
- **Kaggle (2026-12-01, v6, Colab free GPU too limited):** `training/boo_brain_round1_kaggle_1_train.ipynb` (GPU T4 x2, Internet On, secret `GITHUB_TOKEN`, Save & Run All; Output `round1/lora` + scores) then `training/boo_brain_round1_kaggle_2_export.ipynb` (TPU VM v5e-8 for RAM, input = notebook 1 output; Output `boo-round1.litertlm`). Same cells as the Colab one. Not run yet.
- **Notebook (2026-11-30):** `training/boo_brain_round1.ipynb` (repo is private: open via Colab › File › Open notebook › GitHub › "Include private repos"; clone uses a read-only `GITHUB_TOKEN` in Colab Secrets). Part 1 on T4: ours + 500 `google/mobile-actions` rows, LoRA r16, 3 epochs, tests on `docs/test-commands.md` before/after, LoRA to Drive. Part 2 on TPU v5e-1 (RAM): merge, int4 text-only `.litertlm`, re-test that file, save to Drive `Companion/round1/boo-round1.litertlm`. Trained and exported with LiteRT-LM's own on-device template. Not run yet. App-side loader not built yet.
- **Then (7b, organic Boo):** the same model for one-line comments from on-screen text (from `BooEyes`, apps he hasn't switched off); triggers = events + tap + moments; gatekeeper (silent / face / speak, tone by moment); reaction log + nightly retune while charging; screen off = silent except urgent buzzes (repeat calls, VIP messages, due reminders, events in 10 min). See CLAUDE.md decisions.
- **Also round 2 (notification summaries):** the model learns to turn a notification into a 1-2 word tag (e.g. "OTP", "Order shipped", "Payment ₹500", "Meeting 3pm"). In the catch-up each row shows the sender + this tag instead of the full text. Until the model ships, rows stay as they are (no rules stopgap).
- **Where it learns:** training and retraining only on Colab; the model file is copied to the phone separately from the APK and can be swapped without a rebuild. On the phone only the gatekeeper/preferences retune (while charging); on-device LLM training is research-only (docs/facts.md).
- **Needs from him:** Hugging Face account (Gemma 4 is Apache 2.0, no terms gate); runs the notebook in his browser.
- **Verify:** Accuracy on the held-out test commands; model loads, answers and unloads on the phone.

## Phase 8: Build + install
**How this serves the primary goal:** He needs it on his phone, not on GitHub.

- **Install checklist so far:** "Let me read your screen" (Accessibility › Installed apps › Companion; if blocked: App info › ⋮ › Allow restricted settings), "Let me see which apps you open" (Usage access), notification access, Appear on top.
- **What:** A release signing key stored as a GitHub secret (so updates install over each other); a short install guide for the S23: allow the install, pause Auto Blocker, "Allow restricted settings" for accessibility, add to "Never sleeping apps", set as default digital assistant.
- **Verify:** He installs from the Actions artifact and an update installs without uninstalling.

## Phase 9: Verify
**How this serves the primary goal:** Proves he can actually stop opening five apps.

- Run the ~50 commands on his phone; check the glance after unlock across a normal day; check battery use in Samsung's battery settings; re-run the INTERNET check on the release APK.

---

**Not now:** wake word · launcher / home-screen replacement · Now Bar pill · Play Store · selling · active fetching from other apps.
