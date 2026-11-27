# active-memory handoff: Pet Companion (Companion app, offline Android pet assistant)

**Handoff #2** · 2026-11-27 · Lineage: #1 (2026-11-26): idea explored, competitors searched, board run then dropped, idea refined through a grill-me interview; nothing built yet; #2 (2026-11-27): repo set up, steps 1-5 + 6a built and merged, Boo art in, three rejected catch-up designs, mockup C (floater + bottom sheet) chosen; build of C not started

## 0. Instructions for Claude (read first)

You are continuing work from a previous chat. That chat is gone; this file is the complete context and the source of truth.

1. Read this whole file before replying.
2. Follow sections 3 (Style), 4 (Hard rules) and 5 (Corrections) in every reply, for the rest of this chat. They override your defaults.
3. Use the values in section 8 exactly. Never round, re-estimate, or "correct" them.
4. Do not suggest anything listed in section 7 (Changed / rejected) again unless the user brings it up.
5. Code word: None active. If the user types /amcodeword, start every reply with the phrase they choose (default "Yes Boss!").
6. Your first reply: at most 5 lines covering the goal, the current state, and the next step (section 11). Mention any files from section 13 that were not attached. Ask the questions in section 12 if there are any. End with "Ready to continue with <next step>?" Then wait for the user's go.

## 1. Mission
- **Goal:** A pet companion Android app (Boo) that replaces Bixby, runs entirely on the phone, and catches the user up in one glance: apps he's about to open, info he'd otherwise open an app to check (orders, market, portfolio, messages), forgotten tasks. Also does tasks on command (reminders, timers, alarms, apps, calls/messages, calendar, phone settings, files).
- **Done looks like:** He stops opening five apps to check things; one glance and he knows ("legendary").
- **Context:** His own app first; free and open source on GitHub later. No selling.
- **Current shape (his latest call):** NO home screen. Boo is a floater on the screen edge; tapping it opens a pop-up with the data (mockup C: bottom sheet with tabs).

## 2. About the user (as relevant to this work)
- Doctor and ultrasonologist; training toward a diabetes specialisation; partner in a tutoring business. Busy.
- Not a developer; Claude writes all code. Uses the Claude mobile app (short replies).
- Laptop is weak (i5 8th gen, 8 GB RAM); nothing builds on it. Builds run in the cloud session + GitHub Actions.
- IST; clinic until 4pm; gym 7:30-9am.
- Uses Zerodha Kite, Amazon, WhatsApp, Telegram (his Python stock screener sends Telegram alerts).
- Has strong visual taste; generates images himself (made Boo's art and the "Today's Brief" reference).

## 3. Style & communication
- **Language:** English.
- **Tone:** Direct, friendly, casual. He writes casually ("lmaoo"), gets blunt when annoyed ("this is dumb", "cute mix aligned shit").
- **Reply length:** Short, about one phone screen.
- **Formatting:** Bullets and bold labels fine. Emojis OK except the thumbs-up.
- **Working style:** Ask before building; check details first; one question at a time when refining (the AskUserQuestion dialog with 1-3 short questions worked fine); he makes the final calls. Show mockups (images) before any UI code.
- **Avoid:** The thumbs-up emoji. Re-raising the board's critique. Assuming details. Coding UI before he has approved a mockup. Doing design work without visibly using the design skills.

## 4. Hard rules (word for word)
1. "ask before creating scripts"
2. "ask every time before starting to build or create outputs (docs, articles, files); check details first rather than diving in"
3. "ask before assuming things (e.g. format, missing details) instead of guessing — does not apply to which skill to use"
4. "always ask before doing things that use up the usage limit (e.g. heavy research, many searches, big builds)"
5. "never use the thumbs-up emoji with him — he hates it"
6. "in any chat about one of his projects, keep his task-board up to date without asking (add new tasks, mark finished ones done, note things waiting on someone), tagging each change as made by Claude with the chat's name" (how: section 8)
7. "skill check: for small tasks (quick questions, short edits) skip the skill search; for bigger tasks (documents, files, apps, research) ask first whether to check installed and uninstalled skills, then if yes check both … and tell him which fit before starting"
8. "nothing goes out, no outbound connection" (the app)
9. "it needs to be extremely battery and resource efficient tho"
10. "no need to make it look like part of one ui, we can make our own ui"
11. "Skip the board's decision, we gonna make it just coz I want to, i dont care about board"
12. "stop making code before showing me the mockuos" (mockup images first, code only after he picks)
13. "the ui needsnto be robust, instead of this cute mix aligned shit"
14. "Use the designing skills man" (use the impeccable design skill, visibly, for UI work)

## 5. Corrections log
| # | Claude did | The user wanted |
|---|---|---|
| 1 | Asked whether he had a GitHub account | "I already have github connected to you, you should know" (it's Gray010) |
| 2 | Built the plan around the founder board's conditions | Drop the board entirely; build the full vision |
| 3 | Guessed to-dos would be the main part of the catch-up | "ToDos are a part of it but not much important"; apps, in-app info, forgotten tasks matter more |
| 4 | Suggested internet for live data | No outbound connection; installed apps do the lookups |
| 5 | Guessed active fetching was fine | "widgets + passive" only |
| 6 | Guessed a launcher replacing the home screen | Launcher out |
| 7 | Proposed a Now Bar pill | "no now bar pill, i have one ui 6.1 and i dont plan on updating it" |
| 8 | Proposed matching One UI's look | Own UI |
| 9 | Tried to create repo `pet-companion` | He made it himself: `Companion` |
| 10 | Built the halo catch-up screen using design skill only for setup, skipped review/polish | "you didnt use a single design skill, this is dumb"; run the real design workflow |
| 11 | Showed halo/orbit/bokeh mockups | "i CLEARLY DISLIKE ALL THE MOCKUPS" |
| 12 | Built "Today's Brief" glass panel from his reference by eye | "You didnt use a single design skill" |
| 13 | Wrote UI code before he approved a mockup, made a cute glassy layout | "stop making code before showing me the mockuos"; "robust" UI; no home screen; floater + pop-up |
| 14 | Forgot to send rendered mockups | "what happened to showing me mock ups?"; always send images with SendUserFile |

## 6. Decisions
| Decision | Why |
|---|---|
| Native Kotlin + Jetpack Compose | Fits overlay, assistant role, widgets |
| No INTERNET permission; CI fails if the APK has it | User's call |
| Live info only via widgets + passive reading (notifications; screen reads only for chosen apps) | User's call |
| Replaces Bixby: default digital assistant; side key opens it (6d, later) | User's refinement |
| No wake word; Boo summoned by side key/floater; voice only after summon | User: "no wake word" |
| Brain: rules first, then a small fine-tuned on-device model (FunctionGemma 270M via LiteRT-LM) | User asked for own tiny model |
| Training on Colab (his browser); APK via GitHub Actions; test on his phone | Laptop can't build |
| Target Android 14 (One UI 6.1) | He won't update |
| Battery: event-driven, animate only when visible, model on demand | User's rule |
| Repo `Gray010/Companion` | He created it |
| 8-step plan in docs/PLAN.md approved; all 5 setup parts done | "yes to all 8, all five parts" |
| Merge each finished step straight into `main` | "merge it directly" |
| Pet: Boo, cute little furry robot cat; soft 2D; cream fur, sky-blue visor/panels/eyes; chill + sassy; renamable in-app | User's picks |
| Boo's look = his generated art (docs/mockups/his-boo-art.png → app/src/main/res/drawable-nodpi/boo.webp) | He supplied it |
| Boo poses later via a Rive rig (needs a person to build it in the Rive editor) | User chose "Rive rig" over image prompts |
| **No home screen. A floating Boo on the screen edge; tap → pop-up with the data** | User's latest call |
| **Pop-up = mockup C: bottom sheet with tabs All / Messages / Money / Tasks** | "C only" |
| Pop-up opens only when he taps the floater (no auto pop-up on unlock) | User: "Tap floating Boo only" |
| Content: Updates (WhatsApp, Telegram/screener, Amazon, Gmail, missed calls…), Kite P&L, Reminders + tasks; "let it update based on my activities" | User's picks |
| Weather card dropped (no internet) | Can't fetch weather |
| Handoff first, then build C in a fresh chat | User's choice |

## 7. Changed / rejected
- Repo name `pet-companion` → `Companion`
- Unlock catch-up screen with floating halos on black → rejected ("CLEARLY DISLIKE")
- Halos orbiting Boo with bokeh background → rejected
- Glass "Today's Brief" panel (his reference style, cute, peeking Boo, bubble) → rejected as "cute mix aligned"
- Boo pet home screen with type box (6a MainActivity) → no home screen; app icon should only open a one-time setup page (proposed, see section 12)
- Pop-up on unlock (new + away 30+ min rule) → tap-only
- Mockup A (list panel) and B (tiles) → C chosen
- ❌ three.js for Boo animation (needs a hidden browser = battery; no 3D model of Boo)
- ❌ Code-drawn Boo (Canvas shapes) → replaced by his art
- ❌ Active fetching, launcher, Now Bar pill, One UI look, Tamagotchi needs/guilt, cloud AI, Expo/React Native, Appwrite (from handoff #1)

## 8. Data & facts (exact)
- **Phone:** Samsung S23 Ultra, 12 GB RAM, Snapdragon 8 Gen 2, One UI 6.1 / Android 14; will not update.
- **Samsung issues:** battery killing ("Never sleeping apps"); Auto Blocker may block sideloaded APKs; "Allow restricted settings" needed before accessibility/notification access for a sideloaded app (option appears only after the refusal dialog once).
- **GitHub:** account Gray010, repo `Gray010/Companion`. Branches: `main` = 3a954c4 (through step 6a). `step/6b-glance` = 6dcd7d0 (unmerged; halos + brief work, now outdated UI but useful backend). Others merged: docs/handoff-1, setup/skeleton, step/3-actions, step/4-test-commands, step/5-rules, step/6a-boo.
- **Cloud environment:** personal env "companion" (id env_017AkNds4wAyZkEGej9Kcodj) adds `dl.google.com`; Android SDK at /opt/android-sdk (platforms 34, 36; build-tools 35.0.0, 36.0.0). `ai.google.dev` and `huggingface.co` are blocked in this env.
- **Build:** Kotlin 2.0.21, AGP 8.13.2, Gradle 8.14.3, Compose BOM 2024.12.01, activity-compose 1.9.3, minSdk 34, targetSdk 34, compileSdk 36, package `com.gray010.companion`. Tests: JUnit 4.13.2, Robolectric 4.18.1, Roborazzi 1.36.0 (1.79.0 fails: Kotlin metadata 2.3). Shallow clone: link each pushed branch with `git config --add remote.origin.fetch ...` + `git branch -u` or the stop hook complains.
- **Model runtime:** `com.google.ai.edge.litertlm:litertlm-android` 0.20.0 (minSdk 24, no INTERNET in its manifest); FunctionGemma 270M (`google/functiongemma-270m-it`), gated on Hugging Face (he must accept Gemma terms). Use `automaticToolCalling = false` for confirm cards.
- **Rive:** `app.rive:rive-android` 11.17.0, minSdk 21, no permissions, AAR 13.7 MB.
- **Rules brain:** handles 30 of 54 test commands; refuses 4 Never-list cases. Bare time 1-7 = pm for reminders/DND, as-said for alarms.
- **Unlock/away threshold used earlier:** 30 min (`Glance.AWAY_MINUTES`), now unused since tap-only.
- **Watched notification apps (default list, `BooNotifications.WATCHED`):** com.whatsapp, com.whatsapp.w4b, org.telegram.messenger, com.zerodha.kite3, in.amazon.mShop.android.shopping, com.google.android.gm, com.samsung.android.messaging, com.google.android.apps.messaging, com.samsung.android.dialer, com.google.android.dialer, com.android.server.telecom, com.samsung.android.calendar, com.google.android.calendar.
- **Kite widget (from Zerodha support):** shows total P&L, today's P&L, invested, current value; refreshes about hourly; needs active Kite session. P&L parsed from hosted widget text by `Glance.todayPnl`.
- **Mockup C spec (docs/mockups/C-bottom-sheet.html):** 412x915 frame; font Inter; sheet #12171E, border #2A323D, radius 22 top; rows divider #1D242E; muted text #93A0B2; accent #5AB4F0; gain #4BE08F, loss #FF6B6B; segmented control bg #0C1015, selected #1F2833; floater 60x60 on right edge, bg #151B24, border #2C3644, badge #5AB4F0; tabular numerals; row min-height 60, 16 px side padding.
- **Task board:** artifact "Task board", slug 59ff00f7-f5fb-4c49-afc8-f45eed6bad4d (https://claude.ai/artifact/C7ZUnQRhsJVhtcEEu5zPSc). Collections tasks, projects, wins, log; project ids oet, research, diabetes, screener, laptop. Task doc fields: title, project, inbox, status open|done, due, time, energy, waitingOn, waitingSince, snoozeUntil, recur + doneDates, createdAt/updatedAt (ms), addedBy "Claude", addedFrom "<chat name>"; done: doneBy, doneFrom, doneAt; plus a log doc {at, who:"Claude", from, action, title}. Never delete his tasks. Priorities: urgent, today, tomorrow, whenever. In this chat ArtifactData access was denied by the session's permission classifier; the Companion project is still not on the board.

## 9. People, terms & names
- **People:** None besides the user.
- **Terms:** "Boo" = the pet (renamable); "floater" = Boo on the screen edge; "glance"/"catch-up" = the pop-up; "C" = chosen bottom-sheet mockup; "the board" = founder-board verdict (dropped); "Rive rig" = animatable Boo made in the Rive editor.
- **Names in use:** `MainActivity` (6a pet screen, to be removed), `Actions.kt` (action runner + confirm card), `Alarms.kt`, `brain/Rules.kt`, `brain/Resolve.kt`, `brain/Predict.kt`, `brain/Glance.kt` (onUnlock, todayPnl, line), `BooNotifications.kt` (listener + unlock receiver), `GlanceActivity.kt` + `GlanceScreen.kt` (halos, outdated), `BriefScreen.kt` (glass brief, outdated), `Boo.kt` (art + code animation), `ScreenshotTest.kt` (writes app/build/screens/*.png).

## 10. Work state
| Item | Status | Version / location | Notes |
|---|---|---|---|
| CLAUDE.md, docs/PLAN.md, apis.md, actions.md, test-commands.md | Done | main | PLAN marks 1-5 done, 6a done |
| Step 6a: pet screen + talk box + Actions + reminders | Merged | main 3a954c4 | Pet home screen now unwanted |
| Boo art (boo.webp), app icon, boo_peek/boo_lying cutouts | Done | step/6b-glance | Poses cut from his reference image |
| Notification reader, Predict, Glance brain, P&L parser + tests | Done | step/6b-glance | Reuse for C |
| Halo screen, Brief panel | Rejected | step/6b-glance | Delete when building C |
| PRODUCT.md, DESIGN.md, .impeccable/ (brief, critique, comp regions) | Done | step/6b-glance | DESIGN.md describes rejected looks; rewrite after C |
| Mockup C | Approved | docs/mockups/C-bottom-sheet.png + .html | The contract for the build |
| Floater + sheet C | Not started | — | Next |
| 6c home widget, 6d default assistant/side key | Not started | — | 6d partly covered by floater (overlay permission) |
| Steps 7 (model), 8 (signing + install guide), 9 (verify) | Not started | — | Debug builds differ in signing key: uninstall before each update until step 8 |
| Rive brief for a freelancer | Not started | — | Poses: peek, wink lying, float at edge, hop; inputs: mood, peek, wink, tap |
| Task board entry | Not done | — | Access denied in this chat |

## 11. Next steps
1. **Next action:** Build mockup C for real: a floater overlay service (Boo face 60dp on the right edge, count badge, drag up/down, snaps to left/right edge, needs "Appear on top") and a bottom sheet matching docs/mockups/C-bottom-sheet.png (tabs All/Messages/Money/Tasks, Kite figure on top, grouped rows with right-aligned times, Clear). Base it on branch `step/6b-glance` (reuse BooNotifications, Glance.todayPnl, Predict, widget hosting); delete GlanceScreen/BriefScreen/halo code and the pet home screen; the launcher icon opens only a one-time setup page for permissions (confirm first, section 12).
2. Render the built sheet with ScreenshotTest and send it next to mockup C (SendUserFile) before merging; run the impeccable design skill (critique/polish) visibly.
3. Merge into main after his OK; update DESIGN.md and PLAN.md.
4. Write the Rive brief for a freelancer.
5. Then 6c/6d, step 7 model (Colab), step 8 signing key + install guide.
6. Add the project and tasks to the task board when access works.

## 12. Open questions ⚠️
- Launcher icon: open a one-time setup page (grant overlay, notification and usage access) and then just start the floater? (Claude's proposal, not yet confirmed.)
- Where does typing/voice commands to Boo live now that the pet screen goes away (e.g. a text field in the sheet, or only via side key later)?
- Which apps count as "Updates": keep the default list in section 8, or let him pick?
- "Let it update based on my activities": Claude's reading is reorder by what matters now (Kite in market hours, messages when many, reminders when due). Not confirmed.

## 13. Re-attach checklist
- Nothing to attach: the repo has everything (docs/handoff-2.md, docs/mockups/C-bottom-sheet.png, docs/mockups/his-boo-art.png, docs/mockups/his-reference-brief.png). Start the new session with repo `Gray010/Companion` and branch `step/6b-glance`.

---
<sub>Audit: 13/13 sections · 14 rules · 14 corrections · 45 data points · secrets removed: none found · generated by active-memory</sub>
