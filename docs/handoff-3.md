# active-memory handoff: Pet Companion (Companion app, offline Android pet assistant)

**Handoff #3** · 2026-11-27 · Lineage: #1 (2026-11-26): idea explored, competitors searched, board run then dropped, idea refined; nothing built. #2 (2026-11-27): repo set up, steps 1-5 + 6a built and merged, Boo art in, mockup C chosen. #3 (2026-11-27): 70 Claude skills installed in the repo, mockup C built and merged (floater + catch-up sheet), alarm/reminder phrasings fixed, mockups D approved and saved for later; next: train Boo's brain (step 7)

## 0. Instructions for Claude (read first)

You are continuing work from a previous chat. That chat is gone; this file is the complete context and the source of truth.

1. Read this whole file before replying.
2. Follow sections 3 (Style), 4 (Hard rules) and 5 (Corrections) in every reply, for the rest of this chat. They override your defaults.
3. Use the values in section 8 exactly. Never round, re-estimate, or "correct" them.
4. Do not suggest anything listed in section 7 (Changed / rejected) again unless the user brings it up.
5. Code word: Start every reply with exactly "Boss".
6. Your first reply: at most 5 lines covering the goal, the current state, and the next step (section 11). Mention any files from section 13 that were not attached. Ask the questions in section 12 if there are any. End with "Ready to continue with <next step>?" Then wait for the user's go.

## 1. Mission
- **Goal:** A pet companion Android app (Boo) that replaces Bixby, runs entirely on the phone, and catches the user up in one glance: apps he's about to open, info he'd otherwise open an app to check (orders, market, portfolio, messages), forgotten tasks. Also does tasks on command (reminders, timers, alarms, apps, calls/messages, calendar, phone settings, files).
- **Done looks like:** He stops opening five apps to check things; one glance and he knows ("legendary").
- **Context:** His own app first; free and open source on GitHub later. No selling.
- **This chat's job:** Step 7: train Boo's own brain (FunctionGemma 270M) on Colab and get it running on the phone.

## 2. About the user (as relevant to this work)
- Doctor and ultrasonologist; training toward a diabetes specialisation; partner in a tutoring business. Busy.
- Not a developer; Claude writes all code. Uses the Claude mobile app (short replies).
- Laptop is weak (i5 8th gen, 8 GB RAM); nothing builds on it. Builds run in the cloud session + GitHub Actions; model training on Google Colab in his browser.
- IST; clinic until 4pm; gym 7:30-9am.
- Uses Zerodha Kite, Amazon, WhatsApp, Telegram (his Python stock screener sends Telegram alerts).
- Strong visual taste; generates images himself (made Boo's art).
- Currently testing the 6b APK on his phone.

## 3. Style & communication
- **Language:** English.
- **Tone:** Direct, friendly, casual. He writes casually ("lmaoo", "you dum dum"), gets blunt when annoyed.
- **Reply length:** Short, about one phone screen.
- **Formatting:** Bullets and bold labels fine. Emojis OK except the thumbs-up.
- **Working style:** Ask before building; check details first; one question at a time when refining (the AskUserQuestion dialog with 1-3 short questions works well); he makes the final calls. Show mockups (images, sent with SendUserFile) before any UI code. Don't list things already done as "next".
- **Avoid:** The thumbs-up emoji. Re-raising the board's critique. Assuming details. Coding UI before he approves a mockup. Design work without visibly using the design skills. Pull requests.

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
15. "And stop with the Pull requests" (no PRs; push finished work straight to main)
16. "We will use them from Github only" (skills live in the repo, not the claude.ai account)
17. "Ask and show for now , until its trained" (confirm card before every action until the brain is trained)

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
| 10 | Built halo screen using design skill only for setup | "you didnt use a single design skill, this is dumb"; run the real design workflow |
| 11 | Showed halo/orbit/bokeh mockups | "i CLEARLY DISLIKE ALL THE MOCKUPS" |
| 12 | Built "Today's Brief" panel by eye | "You didnt use a single design skill" |
| 13 | Wrote UI code before mockup approval, cute glassy layout | "stop making code before showing me the mockuos"; robust UI; no home screen; floater + pop-up |
| 14 | Forgot to send rendered mockups | Always send images with SendUserFile |
| 15 | Sent skill zips to upload to his claude.ai account | "No need to send more zips ... We will use them from Github only" |
| 16 | Mentioned PR flow | "stop with the Pull requests"; later "Remove the thing about PRs" from CLAUDE.md |
| 17 | Skills in one flat folder | Organise into categories (done as folder prefixes, since Claude Code only loads skills one folder deep) |
| 18 | Planned a Rive brief for a freelancer | "There is not going to be anyone for rive rigging , we will have to do it ourselves" |
| 19 | Proposed animation art routes right away | "Animations come later.. I only told you how it will come" |
| 20 | Sheet border drew a box from the top of the screen to half way; sheet slid up from the bottom | Remove the box (fixed); pop-up should come from the floating icon (mockup D saved for later) |
| 21 | Floater fully visible all the time | "floating icon needs to fade out and be on the edges, it is intrusive rn" (mockup D saved for later) |
| 22 | Listed the approved D mockups as a "next" item | "D mockups are already added, mark as done, you dum dum" |

## 6. Decisions
| Decision | Why |
|---|---|
| Native Kotlin + Jetpack Compose | Fits overlay, assistant role, widgets |
| No INTERNET permission; CI fails if the APK has it | User's call |
| Live info only via widgets + passive reading (notifications) | User's call |
| Replaces Bixby: default digital assistant; side key opens it (6d, later) | User's refinement |
| No wake word; summoned by side key/floater; voice only after summon | "no wake word" |
| Brain: rules first, then our own fine-tuned FunctionGemma 270M via LiteRT-LM | User asked for own tiny model |
| Training on Colab (his browser); APK via GitHub Actions; test on his phone | Laptop can't build |
| Target Android 14 (One UI 6.1) | He won't update |
| Battery: event-driven, animate only when visible, model loaded on demand and unloaded | User's rule |
| Repo `Gray010/Companion`; finished work goes straight to `main`, no PRs | "merge it directly"; "stop with the Pull requests" |
| Pet: Boo, cute little furry robot cat; cream fur, sky-blue visor/eyes; chill + sassy; renamable | User's picks |
| No home screen. Floater on the screen edge; tap → catch-up sheet (mockup C) with tabs All / Messages / Money / Tasks | "C only"; tap-only, no unlock pop-up |
| App icon opens the sheet; missing permissions show as setup rows inside it | User said yes to a one-time setup; built this way to avoid an unapproved new screen |
| "Tell Boo…" text box at the bottom of the sheet | User's pick |
| Updates = default app list for now; the model will learn from usage later | "Default for now, but intelligent model will work out as per usage" |
| Sheet groups reorder by his day (due reminders first; Kite in market hours; else messages) | "Yes, reorder" |
| Confirm card before every action until the brain is trained; revisit auto-run after step 7 | "Ask and show for now, until its trained" |
| Skills in repo `.claude/skills/`, folder prefixes ml-/control-/widget-/background-/perf-/light-/ui-/core-, index README.md, licences SOURCES.md | "We will use them from Github only" |
| Boo animation later: built by us, procedural and mood-driven, reacts to his day, never repeating loops, animate only while visible | "we will have to do it ourselves ... it needs to have its own movement and feel alive"; "Animations come later" |
| Mockups D approved, saved, build later: pop-up grows out of Boo and shrinks back; floater rests 40% opacity half tucked, no badge, slides out full with badge on new stuff; empty pop-up = option B ("All caught up" + coming-up reminder + Kite card) | "Build both, but not yet"; "B: + Coming up"; "mark as done" |
| 6d (side key / default assistant) later; 6c (home widget) skipped | User (2026-11-27): "6d later", "Skip" |
| Next: train the brain (step 7) | "we will begin training brain now" |

## 7. Changed / rejected
- Repo name `pet-companion` → `Companion`
- Halo screen, orbit/bokeh mockups, glass "Today's Brief", Boo pet home screen → rejected; replaced by floater + sheet C
- Unlock pop-up (new + away 30+ min) → tap-only
- Mockups A (list panel), B (tiles) → C
- Rive rig by a freelancer → ❌ no rigger; procedural animation built by us, later
- Uploading skills to the claude.ai account (zips) → ❌ GitHub repo only
- Real nested skill subfolders → folder-name prefixes (nested folders aren't loaded by Claude Code)
- Bottom-up sheet slide + always-visible floater → mockup D (grow out of Boo, faded half-tucked floater), saved for later
- Usage-access "Up next" apps → not in mockup C; `brain/Predict.kt` kept but unused, permission removed
- Weather card → dropped (no internet)
- ❌ three.js for Boo, code-drawn Boo, active fetching, launcher, Now Bar pill, One UI look, Tamagotchi needs/guilt, cloud AI, Expo/React Native, Appwrite, pull requests

## 8. Data & facts (exact)
- **Phone:** Samsung S23 Ultra, 12 GB RAM, Snapdragon 8 Gen 2, One UI 6.1 / Android 14; will not update.
- **Samsung issues:** battery killing ("Never sleeping apps"); Auto Blocker may block sideloaded APKs; "Allow restricted settings" needed before notification/accessibility access for a sideloaded app (option appears only after the refusal dialog once). Debug builds differ in signing key: uninstall before each update until step 8.
- **GitHub:** account Gray010, repo `Gray010/Companion`. `main` = merge `e4595be` (step 6b) plus later doc commits. Work branch `ccr-3aeedf9c-9ekr6w` (identical to main at merge). CI uploads `companion-debug-apk`.
- **Cloud environment:** personal env "companion" (id env_017AkNds4wAyZkEGej9Kcodj) allows `dl.google.com`. Android SDK must be reinstalled in a fresh container: cmdline-tools from dl.google.com to /opt/android-sdk, then platforms 34 + 36, build-tools 35.0.0 + 36.0.0, platform-tools; `local.properties` = `sdk.dir=/opt/android-sdk`. `ai.google.dev` and `huggingface.co` are blocked in this env (Colab in his browser can reach them).
- **Build:** Kotlin 2.0.21, AGP 8.13.2, Gradle 8.14.3, Compose BOM 2024.12.01 (material3 1.3.x), activity-compose 1.9.3, minSdk 34, targetSdk 34, compileSdk 36, package `com.gray010.companion`. Tests: JUnit 4.13.2, Robolectric 4.18.1, Roborazzi 1.36.0. 26 unit tests passing. Release APK 2.3 MB (unsigned), no INTERNET. Font: Inter, one variable TTF 400-700, 75 KB (`res/font/inter.ttf`, licence `docs/licenses/Inter-OFL.txt`).
- **Model runtime:** `com.google.ai.edge.litertlm:litertlm-android` 0.20.0 (minSdk 24, arm64 native lib about 10.6 MB, no INTERNET in its manifest). Model: FunctionGemma 270M (`google/functiongemma-270m-it`), gated on Hugging Face (he must accept Gemma terms). Google's Mobile Actions recipe: 58% → 85% after fine-tuning. Use `automaticToolCalling = false` for confirm cards. Prompt/tool-call template not yet confirmed (read it in Colab).
- **Rules brain:** handles 30 of 54 test commands (before this chat's additions); refuses 4 Never-list cases (buy/sell shares, pay bills, passwords/OTP/PIN, UPI apps, "send rs N"). Added this chat: "set an alarm for 6", "alarm at 6:30", "set alarm 7:15 am", "remind me at 5 to X", "remind me to X in 20 minutes". Bare time 1-7 = pm for reminders/DND, as-said for alarms.
- **Actions list:** `docs/actions.md`, 17 actions: set_reminder, set_timer, set_alarm, open_app, call, send_message, create_event, read_agenda, add_task, flashlight, volume, do_not_disturb, brightness, open_setting, find_file, open_file, share_file. Card confirm for call, send_message, share_file. Test commands: `docs/test-commands.md` (54 commands).
- **Skills for step 7 (in repo):** ml-functiongemma-trainer (written for paid HF Jobs, adapt to Colab), ml-gemma-trainer, ml-gemma-dev, ml-trl-training, ml-huggingface-datasets, ml-unsloth, ml-peft-fine-tuning, ml-training-recipes, ml-knowledge-distillation, ml-litert-conversion-workflow, ml-accuracy-safe-quantization, ml-litert-model-equivalence-test, ml-generate-synthetic-data, ml-error-discovery, ml-write-code-eval, ml-fine-tuning-dataset-curator, ml-litert-lm, ml-litert-runtime, ml-ml-kit-genai-prompt-api, ml-mlkit-agent-api (Gemini Nano ones may not run on the S23 Ultra; check first).
- **Watched notification apps (`BooNotifications.WATCHED`):** com.whatsapp, com.whatsapp.w4b, org.telegram.messenger, com.zerodha.kite3, in.amazon.mShop.android.shopping, com.google.android.gm, com.samsung.android.messaging, com.google.android.apps.messaging, com.samsung.android.dialer, com.google.android.dialer, com.android.server.telecom, com.samsung.android.calendar, com.google.android.calendar.
- **Mockup C palette:** sheet #12171E, edge #2A323D, text #E8EDF4, muted #93A0B2, accent #5AB4F0, gain #4BE08F, loss #FF6B6B, segmented #0C1015 / #29313C / selected #1F2833, card #181E27, divider #1D242E, scrim #04080E at 62%; floater 60dp #151B24 / #2C3644, badge #5AB4F0 on #04121C.
- **Task board:** artifact "Task board", slug 59ff00f7-f5fb-4c49-afc8-f45eed6bad4d (https://claude.ai/artifact/C7ZUnQRhsJVhtcEEu5zPSc). Collections tasks, projects, wins, log; project ids oet, research, diabetes, screener, laptop. Task doc fields: title, project, inbox, status open|done, due, time, energy, waitingOn, waitingSince, snoozeUntil, recur + doneDates, createdAt/updatedAt (ms), addedBy "Claude", addedFrom "<chat name>"; done: doneBy, doneFrom, doneAt; plus a log doc {at, who:"Claude", from, action, title}. Never delete his tasks. Priorities: urgent, today, tomorrow, whenever. This chat: ArtifactData returned "no such artifact or no access", and it isn't in this account's artifact list. Companion project not on the board yet.

## 9. People, terms & names
- **People:** None besides the user.
- **Terms:** "Boo" = the pet (renamable); "floater" = Boo on the screen edge; "catch-up"/"sheet"/"pop-up" = GlanceActivity's sheet; "C" = built bottom-sheet mockup; "D" = saved mockups (open from Boo, resting floater, empty B); "the brain" = rules + the model; "the board" = founder-board verdict (dropped).
- **Names in use:** `GlanceActivity.kt` (sheet host, data gathering, Kite widget reading, launcher), `CatchUp.kt` (sheet UI, palette, Inter), `Floater.kt` (overlay View), `BooNotifications.kt` (listener + floater host), `Actions.kt` (action runner + `Reply`/`Option`/`Mood`), `Alarms.kt`, `brain/Rules.kt`, `brain/Resolve.kt`, `brain/Glance.kt` (order, task, dueSoon, todayPnl, line), `brain/Predict.kt` (unused), `ScreenshotTest.kt` (writes app/build/screens/c-*.png).

## 10. Work state
| Item | Status | Version / location | Notes |
|---|---|---|---|
| Steps 1-5, 6a | Done | main | |
| 6b floater + catch-up sheet (mockup C) | Merged | main e4595be | 90% measured match with the comp; he is phone-testing |
| Sheet outline-box bug | Fixed | main | |
| Alarm/reminder phrasings | Fixed | main | Waiting for his report of what he typed if it still fails |
| Mockups D | Done (approved, saved) | docs/mockups/D-open.png, D-floater.png, D-empty.png, D-*.html | Build later |
| 70 skills | Done | .claude/skills/ (README.md index, SOURCES.md licences) | android-design local-only (no licence) |
| CLAUDE.md, PLAN.md, DESIGN.md | Updated | main | PLAN phase 6 line updated |
| 6c home widget | Skipped | — | |
| 6d side key / default assistant | Later | — | |
| Step 7 model | Not started | — | Next |
| Step 8 signing + install guide, step 9 verify | Not started | — | |
| Task board entry | Not done | — | Board unreachable from this account |

## 11. Next steps
1. **Next action:** Start step 7. Rule 7 first: ask whether to check skills (the ml- skills are already installed, list which fit). Then confirm the details in section 12, then propose (and ask before creating) a Colab notebook in `training/` that builds a FunctionGemma dataset from `docs/actions.md` + `docs/test-commands.md` (plus synthetic variants), fine-tunes `google/functiongemma-270m-it` on a free Colab GPU, evaluates on held-out test commands, and exports a quantized `.litertlm`.
2. Then: load the model in the app with LiteRT-LM 0.20.0 on demand (rules first, model only when rules return null), unload after; keep the confirm card.
3. Later: 6d side key, build mockups D, step 8 signing + install guide, step 9 verify, procedural Boo animation.

## 12. Open questions ⚠️
- Does he have a Hugging Face account with Google's Gemma terms accepted for `google/functiongemma-270m-it`? (yes / not yet)
- Colab free (T4) or Colab Pro?
- Model v1 scope: all 17 actions, or only what rules can't handle yet?
- Alarms/reminders on the new APK: what did he type and what did Boo reply, if it still fails?
- Task board link that works from this account (it currently returns "not found").

## 13. Re-attach checklist
- Nothing to attach: everything is in the repo (`docs/handoff-3.md`, `docs/actions.md`, `docs/test-commands.md`, `docs/apis.md`, `docs/PLAN.md`, `docs/mockups/`). Start the new session on repo `Gray010/Companion`, branch `main`.

---
<sub>Audit: 13/13 sections · 17 rules · 22 corrections · 52 data points · secrets removed: none found · generated by active-memory</sub>
