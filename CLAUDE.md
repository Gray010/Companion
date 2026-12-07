# CLAUDE.md: Companion (Pet Companion)

Project context for Claude. Sections 1-8 come from handoff #1 (`docs/handoff-1.md`), updated with decisions made since.
Follow sections 3, 4 and 5 in every reply. Use section 8 values exactly. Don't re-suggest anything in section 7.
The build plan is `docs/PLAN.md`.
Checked facts with sources are in `docs/facts.md` (and Android APIs in `docs/apis.md`): read them before searching, add every new lookup there.

## Build & check
- Build: `./gradlew assembleDebug` (needs `local.properties` with `sdk.dir`, or `ANDROID_HOME`).
- Cloud env "companion" has a setup script that installs the SDK and writes `local.properties`. If Maven Central rate-limits (429), rely on the GitHub Actions run for tests.
- CI: `.github/workflows/build.yml` builds the debug APK on every push, fails if the APK asks for INTERNET, and uploads it as `companion-debug-apk`.
- Package: `com.gray010.companion`. minSdk 34 and targetSdk 34 (Android 14), compileSdk 36. Kotlin 2.0.21, AGP 8.13.2, Gradle 8.14.3, Compose BOM 2024.12.01.

## 1. Mission
- **Goal:** Build a living pet companion Android app that replaces Bixby and has the user caught up the moment he unlocks his phone, running entirely on the phone. It surfaces the apps he's about to open, info he'd otherwise open an app to check (orders, market, portfolio, messages), and tasks he started but forgot, when relevant. It also does tasks on command (reminders, timers, files, apps, calls/messages, calendar, phone settings).
- **Done looks like:** He stops opening five apps to check things; one glance and he knows. He called the goal "legendary".
- **Why it matters / context:** His own app first ("if the app is going to be mine"); published free and open source on GitHub later for "whoever can use it". No selling for now.

## 2. About the user (as relevant to this work)
- Doctor and ultrasonologist with a job; training toward a diabetes specialisation; partner in a tutoring business. Busy, limited time.
- Not a developer by trade; Claude writes the code.
- Laptop is weak ("My laptop can't build shit"): i5 8th gen, 8 GB RAM. Nothing gets built on it.
- Time zone IST; clinic until 4pm; gym 7:30-9am.
- Uses Zerodha Kite, Amazon, WhatsApp; runs a Python stock screener with Telegram alerts.

## 3. Style & communication
- **Language:** English.
- **Tone:** Direct, friendly, casual. He writes casually ("lmaoo") and dislikes needless formality.
- **Reply length:** Short. He's on the mobile app; aim for about one phone screen.
- **Formatting:** Bullets and bold labels are fine. Emojis are OK except the thumbs-up.
- **Working style:** Ask before building anything; check details first; one question at a time when refining; he makes the final calls.
- **Avoid:** The thumbs-up emoji. Re-raising the board's critique. Assuming details instead of asking.

## 4. Hard rules (word for word)
1. "ask before creating scripts"
2. "ask every time before starting to build or create outputs (docs, articles, files); check details first rather than diving in"
3. "ask before assuming things (e.g. format, missing details) instead of guessing — does not apply to which skill to use"
4. "always ask before doing things that use up the usage limit (e.g. heavy research, many searches, big builds)"
5. "never use the thumbs-up emoji with him — he hates it"
6. (dropped 2026-11-27: "Ignore the task board"; no task-board updates)
7. "skill check: for small tasks (quick questions, short edits) skip the skill search; for bigger tasks (documents, files, apps, research) ask first whether to check installed and uninstalled skills, then if yes check both … and tell him which fit before starting"
8. "nothing goes out, no outbound connection" (the app)
9. "it needs to be extremely battery and resource efficient tho"
10. "no need to make it look like part of one ui, we can make our own ui"
11. "Skip the board's decision, we gonna make it just coz I want to, i dont care about board"
12. "Always confirm what you dont know with a quick search, I need correct and Updated info with sources" (also: search third-party skills too, never hide unknowns; "I am trusting you to tell me Everything")

## 5. Corrections log
| # | Claude did | The user wanted |
|---|---|---|
| 1 | Asked whether he had a GitHub account | "I already have github connected to you, you should know" (it's Gray010) |
| 2 | Built the plan around the founder board's conditions (narrow v1) | Drop the board entirely; build the full vision |
| 3 | Guessed to-dos would be the main part of the unlock catch-up | "ToDos are a part of it but not much important"; apps, in-app info and forgotten tasks matter more |
| 4 | Suggested internet for live data (with allowlist) | No outbound connection; installed apps do the lookups |
| 5 | Guessed active fetching (pet opens Kite/Amazon briefly) was fine | "widgets + passive" only |
| 6 | Guessed a launcher replacing the home screen | He asked for other options; launcher out |
| 7 | Proposed a Now Bar pill on the always-on display | "no now bar pill, i have one ui 6.1 and i dont plan on updating it" |
| 8 | Proposed matching One UI's look | Own UI |
| 9 | Asked whether to run the skill check (rule 7) | "if its a rule, you dont need to ask me everytime": just do the skill check for bigger tasks and say which skills fit |

## 6. Decisions
| Decision | Why |
|---|---|
| Native Kotlin + Jetpack Compose Android app | Best fit for overlay, assistant role, widgets |
| No INTERNET permission; nothing leaves the phone | User's call |
| Live info via other apps' widgets + passive reading (notifications, "last seen" screen reads via accessibility, every app except those he switches off) | User chose "widgets + passive"; 2026-11-28: "All I will exclude what I dont want" |
| Replaces Bixby: registered as default digital assistant; side-key double-press opens it | User's refinement |
| Surfaces: pet widget on Samsung's home screen, full pet screen hosting other apps' widgets, floating bubble in other apps | Claude's guess, user didn't object; part of the restate awaiting a yes |
| Own original UI and character, not One UI style | User's call |
| Pet has personality and reacts to his day, then grows; no needs, guilt or dying | User said yes |
| Brain: our own fine-tuned on-device model (now one Gemma 4 E2B for actions + chat, see "One brain" below) plus rules first for simple commands | User asked to train our own tiny model |
| Model training on Google Colab; APK built by GitHub Actions; testing on his phone | Laptop can't build |
| Target Android 14 (One UI 6.1) | He won't update |
| Battery: event-driven, model loaded on demand and unloaded, learning while charging, animate only when visible, screen reading event-driven (one read after the screen settles, switched-off apps ignored) | User's efficiency rule |
| Free, open source on GitHub; no selling now | User's call |
| Work moves to a Claude desktop-app project session on the repo, with CLAUDE.md carrying context | User asked to build from a projects session, not chat |

## 7. Changed / rejected
- Claude API brain → fully local model (user wants its own intelligence)
- Strict offline only → internet allowed → "nothing goes out, no outbound connection"; installed apps fetch, the pet reads
- Founder board's narrowed v1 and its conditions → dropped (user doesn't care about the board)
- Building on the laptop → cloud (Colab + GitHub Actions)
- ❌ Active fetching (pet opens apps itself to read data)
- ❌ Launcher / replacing the home screen
- ❌ Now Bar pill / always-on display beyond a notification icon (One UI 6.1, no updates)
- ❌ Commanding Bixby (no public way) → replace Bixby instead
- ❌ Copying One UI's look
- ❌ Tamagotchi-style needs/guilt
- ❌ Cloud AI, any outbound connection
- ❌ Gemma 3 1B / FunctionGemma 270M as the brain → Gemma 4 E2B; ❌ Gemini Nano (AICore only, not trainable)
- ❌ Task board updates (user: "Ignore the task board")
- ❌ Expo/React Native and Appwrite (don't fit native Kotlin / no-internet)
- Screen reading for chosen apps only → all apps, he excludes what he doesn't want (2026-11-28)
- ❌ Debug dump screen for Kite's widget (2026-11-28: "No"); the "What Boo read" page is the user-facing view instead
- ❌ Storing build downloads on GitHub (Android SDK licence bans redistribution; libraries as a Release zip declined, option B)
- ❌ Obsidian for memory (repo Markdown already does it; 2026-11-28)

## 8. Data & facts (exact)
- **Phone:** Samsung S23 Ultra, 12 GB RAM, Snapdragon 8 Gen 2, One UI 6.1 / Android 14; will not update.
- **Samsung issues:** battery killing (guide user to "Never sleeping apps"); Auto Blocker / security scan may block sideloaded APKs; Android 14 "Allow restricted settings" needed before enabling accessibility for a sideloaded app.
- **GitHub:** account Gray010; project repo `Gray010/Companion` (also Gray010/OSTRemote, fork, 2021).
- **Reference apps (from web search, not hands-on):** Alex Offline Assistant (GitHub 5ur4jd-dev/Alex; offline, rule-based, no internet permission; blocks password/banking/payment automation), PokeClaw (on-device Gemma phone agent; simple commands run with zero LLM calls; Samsung flagged its APK as malware, false positive), Pocket-Assistant, Mias, Meow Assistant, Aide, Lafina AI, LCDPet (F-Droid, no internet permission), PetPause (floating pet overlay). No app found combining pet + no network + phone-wide control on Android.
- **Model building block:** Google's `google/mobile-actions` dataset (CC-BY-4.0) and fine-tuning recipes; the 270M FunctionGemma model itself is dropped (see section 7).
- **Android skills found (none installed):** ECC (affaan-m/everything-claude-code): android-clean-architecture, kotlin-patterns; rcosteira79/android-skills (most complete set); plugins KotlinSense, kotlin-lsp (code intelligence), Oh My Android (needs a Mac). Advice given: read a third-party SKILL.md before installing.

### Decisions added after handoff #1 (2026-11-26)
| Decision | Why |
|---|---|
| Repo is `Gray010/Companion` | User created it |
| No wake word; side key and floating bubble summon the pet, voice only after summon | User's call ("no wake word") |
| Statement of intent (sections 1 + 6) accepted; the 8-step plan in docs/PLAN.md approved | User said "yes to all 8" |
| All five setup parts done at once: repo, CLAUDE.md, docs, Actions workflow, Android 14 skeleton | User's call |
| Android SDK installed in the cloud session (env "companion" allows dl.google.com) so builds are checked before pushing | User approved |
| Pet: Boo, a round sky-blue fuzz ball with big curious eyes and a small smile, nothing else on him; chill + sassy; renamable in the app. Art = his image (docs/mockups/his-fuzz-boo-art.png, background removed) → `boo_peek.webp` (face) + `ic_boo_art.webp` (icon). Replaces the robot cat | User (2026-11-28): "We are changing Boo's design"; sent the art, "Remove background and use this" |
| Step 6 split into 6a Boo + talk, 6b unlock glance, 6c home widget, 6d bubble + default assistant | Claude's proposal, user said "go 6a" |
| Merge each finished step straight into main | User: "merge it directly" |
| Actions: Boo shows a confirm card and asks before every action until the brain is trained; revisit auto-run after step 7 | User: "Ask and show for now, until its trained" (2026-11-27) |
| Skills live in the repo (`.claude/skills/`, grouped by folder prefix ml-/control-/widget-/background-/perf-/light-/ui-/core-; index in README.md, sources in SOURCES.md), not the claude.ai account | User: "We will use them from Github only" |
| Boo animation (later): no Rive rigger; we build it ourselves. Procedural and mood-driven, reacts to his day, never repeating loops; animate only while visible | User (2026-11-27): "we will have to do it ourselves ... it needs to have its own movement and feel alive" |
| Saved for later (approved mockups D, not built yet): catch-up grows out of Boo and shrinks back into him (docs/mockups/D-open.png); floater rests at 40% half tucked in the edge, no badge, slides out full with badge on new stuff (D-floater.png); empty pop-up = option B, "All caught up" + coming-up reminder + Kite card (D-empty.png, D-empty-B.html) | User (2026-11-27): "Build both, but not yet"; "B: + Coming up" |
| Live, organic Boo: comments on what's on screen and on his day; triggered by events (app switch, new notification), tap/summon, and "moments" (first unlock, after gym, clinic over, late night, doomscrolling, market open/close, parcel delivered, charging, low battery, idle); never a constant stream | User (2026-11-27): "C, both but not limited to both" |
| Gatekeeper decides per event: silent / face only / speak; tone fits the moment (helpful, caring, excited, sassy only when it lands); short memory of his day, no repeated lines | User: "it doesnt always need to be sassy ... interact organically" |
| Self-improving: logs his reactions on the phone (tap, dismiss, ignore, reply, opened suggestion) + direct feedback ("not now", "more of this"); retunes gatekeeper + preference profile nightly while charging; chat-model refresh only on Colab from a log he exports by hand | User: "Understand and improve itself" |
| Screen off: Boo silent, just logs and scores; catch-up of what mattered on next unlock. Exception, urgent buzzes: repeat calls (2+ in 10 min), VIP contacts' messages, reminders due now, calendar events in 10 min; money/phone/other urgency is learned from what he acts on | User: "Yes, inform urgent stuff"; "People, tasks, let it learn the rest" |
| One brain: Gemma 4 E2B (Apache 2.0, no HF gate; ~2 GB, 8 GB RAM min; phone build `litert-community/gemma-4-E2B-it-litert-lm`) fine-tuned with LoRA on free Colab T4 (Unsloth, 8-10 GB VRAM) in Gemma 4's own tool-call format (`<|tool>`, `<|tool_call>`, `<|tool_response>`, strings in `<|"|>`; not FunctionGemma's tokens) on our actions + test commands + synthetic variants (+ Google's `google/mobile-actions` dataset (CC-BY-4.0, JSONL)) + Boo-voice chat; does both actions and organic chat; reads on-screen text via accessibility (chosen apps only); loads on demand, unloads after; rules still run first. Watch: reported GPU number corruption in JSON (fall back to CPU if seen); LiteRT-LM latest is 0.20.0 (Google Maven, checked 2026-11-27). Stock .litertlm is 2.58 GB (decoder 0.79 GB + embeddings 1.12 GB + vision ~150M + audio ~300M params); text use needs ~0.8 GB RAM, vision/audio load only on demand. Slimming: English-only vocab prune cut E2B params 5.10B to 3.99B in a community test (LiteRT export of a pruned model unconfirmed); Gemma 4 layer slicing has no official recipe. Colab (checked 2026-11-27): his account is free tier (Jio AI Pro not unlocking A100/L4/H100); available T4 (train) and TPU v5e-1 with 47 GB RAM (`free -g`), use it for the CPU-heavy .litertlm export (community E2B exports used 64-80 GB machines, so 47 GB may be tight). Gemini Nano not usable (weights not released, S23 Ultra not listed, untrainable, cloud fallback) | User (2026-11-27): "Yes, switch to Gemma 4 E2B" (replaces Gemma 3 1B) |
| Training round 1 = actions only (17 actions + `google/mobile-actions` + variants); Boo-voice chat/personality = round 2. Languages: English + Hinglish in Latin script (no Devanagari), so English-only vocab trim stays possible | User (2026-11-27): "A"; "A and B" |
| Command style: 1-2 words, keyword first ("kite", "torch", "remind lab 5", "msg mom late", "timer 10"). Rules handle bare keywords instantly (no model); model handles short messy ones; training data adds a short-form batch on top of the longer phrasings in `training/data/round1.jsonl` | User (2026-11-27): "it would be 1 or 2 words only"; picked B (keyword first) |
| A bare contact name ("mom") opens their WhatsApp chat (send_message with no text); "torch"/"dnd" alone toggle | User (2026-11-27): "B" (open chat) |
| Catch-up rows: sender name + a 1-2 word summary of the notification instead of its full text; summaries come from the model (training round 2), no keyword-rules stopgap; rows unchanged until then | User (2026-11-28): "B. Add training plan and yes sender name stays" |
| Saved for later (approved mockups E + F, not built yet): floater message box (Boo talking, new notif = sender + 1-2 word tag, reminder with quick buttons; docs/mockups/E-say.png); roaming as a main behaviour, not an extra (walks the edges, paw trail), carries things in (parcel delivered), fan-out pills for several updates, quick-reply chips, thought bubble from a corner (doomscroll), night curl-up dimmed (F-more.png) | User (2026-11-28): "i like all of them"; roaming "more than sometimes thing on top" |
| Energy modes: outside and/or Power saving on = max saving (Boo mostly parked, few or no walks); home and not on Power saving = roams and animates far more often. "Home" = connected to the home Wi-Fi he picks once (SSID read needs location permission + Location on; reading it while Boo runs in the background likely needs "Allow all the time" (ACCESS_BACKGROUND_LOCATION); Android 12+ reads it via NetworkCallback with FLAG_INCLUDE_LOCATION_INFO; no GPS use; check One UI 6.1 on his phone) | User (2026-11-28): "when I am outside and/or has power saving on, it goes to Max power saving mode ... when I am home ... it can move way more frequently"; home detection: "A, home wifi" |
| Screen reading (step 7b part) built before Colab training: `BooEyes` accessibility service reads on-screen text once the screen settles (1.5 s after the last change), every app except ones he switches off; banking/UPI/payment apps start off; password fields never read; skips shade, keyboards, launcher; last screen per app kept in private storage only. Kite's screen also fills the Kite P&L card (label "Today's/Day's P&L" only) | User (2026-11-28): "Yes, build screen reading first"; "All I will exclude what I dont want"; "Banking Off by default" |
| "What Boo read" page (`ReadingActivity`, linked from the catch-up as "What I read"): per-app switches, last read text per app, Wipe. How he checks the rules: no network permission in App info, Mobile data 0 bytes, Battery usage per app, Accessibility toggle, public code | User (2026-11-28): "In, build it" |
| Usage access used too (Android's built-in two-week app history): catch-up "Up next" row shows the apps he's likely to open now (`Predict.apps`) | User (2026-11-28): "why not use Whatever is already built in" |
| Bug fixes merged 2026-11-28: floater rest/fade (mockup D-floater: 40%, half tucked, no badge; slides out full with badge on new stuff); Kite P&L reader accepts "+1,240 (+0.5%)" and same-line labels; "reminder"/"rem" = "remind", "reminder 10" = plain reminder at 10:00 (bare number = clock time, like "remind lab 5") | User (2026-11-28): "Also Build all the bug fixes we talked about" |
| Model can't replace plumbing: the brain decides what to do, the app's code still has to see and act. Training happens on Colab; the model file is copied to the phone separately from the APK and can be swapped any time. On-phone: only light learning (gatekeeper/preferences while charging); model retrain stays on Colab (on-device LLM training is research-only, see docs/facts.md) | Explained 2026-11-28 after he asked "can we have model which can handle things" |
| Cloud env "companion" setup script (approved 2026-11-28): installs Android SDK to /opt/android-sdk, writes local.properties, warms the Gradle cache; libraries download normally (option B). `docs/facts.md` = every checked fact with source + date, read before searching | User: "Add it"; "B"; "add to the setup all things you need to actively research again and again" |
| Screen reading v2 (fix for "doesn't read Kite", 2026-11-29): reads every text field (text, description (Flutter apps like Kite put words there), state, tooltip, pane title) from all of the app's windows (popups, dialogs, sheets); keeps layout as rows ("Day's P&L · +1,240.50") so the P&L pairs by row; screen name = pane title, else first heading, else Android class. When: 0.7 s after an app/screen opens, then at most every 15 s while it changes (no more waiting for a still screen), every 3 s while scrolling (adds rows that scroll in). Never reads what he types (his "No") or passwords. Marks apps that give back almost no text as "Hides its text". "What I read" loads in the background (opened instantly), shows only read apps with screen · time · ms; all apps + switches behind "Apps". A read on leaving an app isn't possible (the next app is already on screen); the last periodic read stands in. Picture backup (screenshot + ML Kit) only if apps still hide text; Gemma vision later | User (2026-11-29): "Your fix needs to be expansive"; typing: "No"; "build and push" |
| App screen + HUD (2026-11-30): the app icon opens Boo's own full-screen app (normal app, in Recents). Tapping the floater grows a small HUD card (340dp wide, ~60% tall) straight out of Boo over any app and shrinks back into him; tap outside or Back closes it; "Open" goes to the app screen. HUD is an overlay window that exists only while open. Fling Boo at the edge (or drop him half off it) and he tucks to a 14dp sliver; tap the sliver to bring him out. Notification rows: tap = expand (every message / long text + Open), swipe either way = dismiss (clears it from the phone too). Data gathering shared in `Feed.kt` | User (2026-11-30): "let it have its own App screen ... AND a floater which opens on top ... WE NEED TO CREATE A HUD"; "come out of the floater itself"; "tuck away when I swipe it on the edge"; swipe gestures |
| Natural-language commands come from the model, not more keywords; he won't give exact phrasings. Next after the HUD: app-side model loader (rules first, model when rules return null) + run round 1 training | User (2026-11-30): "I want model to be able to understand me ... Natural language to Whatever App needs as command" |
| Queue after HUD (agreed 2026-11-30): model loader; Kite P&L via screenshot + bundled ML Kit OCR (Kite hides its text from accessibility); smarter "Up next" (weekday/weekend, what he opens after X) without the model; summaries stay round 2 | User: "Yes" to the sorted list |
| HUD moves to the camera hole: invisible tap zone over the punch-hole (accessibility overlay, BooEyes), tap and the HUD grows out of it. Top = phone status (no numbers: Boo's line, warnings only when off, running now, coming up with snooze/done, quick toggles + command box), then catch-up. Picked (2026-11-30): slim list with Boo's line, warnings, coming up (dropped running now + toggles/command box); cards kept: Messages > Kite > Orders (Today, Up next dropped); hybrid of slim + cards, his final setup (2026-11-30) in docs/mockups/G-setup.json: order Warnings, Boo line (slim) > Messages + Coming up (deep cards, swipe) > Kite, Orders (rows that grow) > Up next (max 5 full-size app icons) + command bar (no quick toggles) pinned at the bottom, never scroll; cards fit their content height (368px wide, 26px corners); empty cards vanish (no "nothing here" screens); full width, 70% max height, 42px corners, text 90%, black + mint, grow from camera 240 ms, dim 20%, no auto-close. Customiser: docs/mockups/G-camera-hud.html | User (2026-11-30): "I tap camera cutout and it comes out"; "leave all the numbers"; HUD picks; "swipe-able different cards like in the screenshot"; "We are going to make a hybrid" (B: slim + cards); "Make it so I can customise it completely" |
| Camera HUD built (2026-11-30, PLAN 6f): tap zone + HUD are accessibility overlays hosted by BooEyes (no tap zone in landscape); floater tap no longer opens the HUD (option B: floater stays for roaming/talking); built straight through steps 1-4, no separate tap test first; phone checklist docs/test-camera-hud.md | User (2026-11-30): "B. And no need for a small build, build complete till step 4" |
| Queue add (2026-11-30), ideas from LiveBridge (GPL-3.0, ideas only, no code copied): read status out of notifications (delivery/parcel, cab arriving, food order) with on-device dictionary rules, feeds catch-up + "parcel delivered" moment; pull OTPs from notifications into a catch-up row. See docs/facts.md "Other apps" | User: "Add only from Live bridge"; "Queue + facts.md" |
| Floater off by default (tap did nothing since the HUD moved to the camera hole); switch in a new Settings page (gear on the app screen): Floater, Boo's name, "What I read" link, permissions with On/Off. Catch-up asks for "Appear on top" only while the floater is on | User (2026-12-03): "C"; Settings set: "Done" |
