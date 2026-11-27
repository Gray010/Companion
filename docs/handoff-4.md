# active-memory handoff: Pet Companion (Companion app, offline Android pet assistant)

**Handoff #4** · 2026-11-27 · Lineage: #1 (2026-11-26): idea explored, competitors searched, board run then dropped, idea refined; nothing built. #2 (2026-11-27): repo set up, steps 1-5 + 6a built and merged, Boo art in, mockup C chosen. #3 (2026-11-27): 70 skills installed in repo, mockup C built and merged (floater + catch-up sheet), alarm/reminder phrasings fixed, mockups D approved and saved for later. #4 (2026-11-27): step 7 planned (no code yet): organic Boo designed, brain switched to Gemma 4 E2B, model/Colab facts checked with sources, task board dropped, rule 12 added, Cloudflare security-audit skill installed; next: Q4 (who writes training examples), then the Colab notebook

## 0. Instructions for Claude (read first)

You are continuing work from a previous chat. That chat is gone; this file is the complete context and the source of truth.

1. Read this whole file before replying.
2. Follow sections 3 (Style), 4 (Hard rules) and 5 (Corrections) in every reply, for the rest of this chat. They override your defaults.
3. Use the values in section 8 exactly. Never round, re-estimate, or "correct" them.
4. Do not suggest anything listed in section 7 (Changed / rejected) again unless the user brings it up.
5. Code word: Start every reply with exactly "Boss".
6. Your first reply: at most 5 lines covering the goal, the current state, and the next step (section 11). Mention any files from section 13 that were not attached. Ask the questions in section 12 if there are any. End with "Ready to continue with <next step>?" Then wait for the user's go.

## 1. Mission
- **Goal:** A pet companion Android app (Boo) that replaces Bixby, runs entirely on the phone, and catches the user up in one glance: apps he's about to open, info he'd otherwise open an app to check (orders, market, portfolio, messages), forgotten tasks. Also does tasks on command (reminders, timers, alarms, apps, calls/messages, calendar, phone settings, files). Boo should interact organically and understand and improve himself.
- **Done looks like:** He stops opening five apps to check things; one glance and he knows ("legendary").
- **Context:** His own app first; free and open source on GitHub later. No selling.
- **This chat's job:** Step 7: train Boo's own brain (Gemma 4 E2B) on Colab and get it running on the phone.

## 2. About the user (as relevant to this work)
- Doctor and ultrasonologist; training toward a diabetes specialisation; partner in a tutoring business. Busy.
- Not a developer; Claude writes all code. Uses the Claude mobile app (short replies). Sends phone photos of his laptop screen.
- Laptop is weak (i5 8th gen, 8 GB RAM); nothing builds on it. Builds run in the cloud session + GitHub Actions; training on Google Colab in his browser.
- IST; clinic until 4pm; gym 7:30-9am.
- Uses Zerodha Kite, Amazon, WhatsApp, Telegram (his Python stock screener sends Telegram alerts).
- Strong visual taste; made Boo's art himself.
- Has a Hugging Face account (done 2026-11-27). Has Google AI Pro via Jio, but Colab doesn't see it (free tier).
- Speaks to Boo in English and Hinglish (Latin script).

## 3. Style & communication
- **Language:** English.
- **Tone:** Direct, friendly, casual. He writes casually ("lmaoo", "you dum dum", "Bruh", "man"), gets blunt when annoyed.
- **Reply length:** Short, about one phone screen.
- **Formatting:** Bullets and bold labels fine. Emojis OK except the thumbs-up. ✅/🟡/❌/⚠️ markers work well.
- **Working style:** Ask before building; check details first; one question at a time when refining (offer A/B/C options with a pick); he makes the final calls. Show mockups (images via SendUserFile) before any UI code. Don't list done things as "next". Mark every unconfirmed claim, and confirm it with a quick search with sources (rule 18). Save each decision to CLAUDE.md and push to main right away.
- **Avoid:** The thumbs-up emoji. Re-raising the board's critique. Assuming details. Coding UI before mockup approval. Design work without the design skills. Pull requests. Answering from memory when unsure. Pointless questions (think through the situation first).

## 4. Hard rules (word for word)
1. "ask before creating scripts"
2. "ask every time before starting to build or create outputs (docs, articles, files); check details first rather than diving in"
3. "ask before assuming things (e.g. format, missing details) instead of guessing — does not apply to which skill to use"
4. "always ask before doing things that use up the usage limit (e.g. heavy research, many searches, big builds)"
5. "never use the thumbs-up emoji with him — he hates it"
6. (dropped 2026-11-27: "Ignore the task board, delete it from memory or whatever"; no task-board updates)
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
18. "Always confirm what you dont know with a quick search, I need correct and Updated info with sources" (also "Search third party skills man"; "I am trusting you to tell me Everything , so I know what we have to do"; "Search all things unconfirmed") — rule 12 in CLAUDE.md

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
| 15 | Sent skill zips to upload to his claude.ai account | "We will use them from Github only" |
| 16 | Mentioned PR flow | "stop with the Pull requests"; "Remove the thing about PRs" from CLAUDE.md |
| 17 | Skills in one flat folder | Categories (done as folder prefixes) |
| 18 | Planned a Rive brief for a freelancer | "There is not going to be anyone for rive rigging , we will have to do it ourselves" |
| 19 | Proposed animation art routes right away | "Animations come later.. I only told you how it will come" |
| 20 | Sheet border drew a box; sheet slid up from the bottom | Box removed (fixed); pop-up should come from the floater (mockup D, later) |
| 21 | Floater fully visible all the time | "floating icon needs to fade out and be on the edges, it is intrusive rn" (mockup D, later) |
| 22 | Listed the approved D mockups as "next" | "D mockups are already added, mark as done, you dum dum" |
| 23 | Asked whether Boo should stay silent during clinic/gym | "Bruh , What would it do if I am not even using the phone?" (screen off = Boo silent anyway; think it through first) |
| 24 | Skipped third-party skill search, left unknowns unchecked, answered from memory (e.g. said Gemma 4 uses FunctionGemma's tool format, which was wrong) | "Search third party skills man what you doing ? You would blind me"; search every unconfirmed thing; give sources (rule 18) |

## 6. Decisions
| Decision | Why |
|---|---|
| Native Kotlin + Jetpack Compose | Fits overlay, assistant role, widgets |
| No INTERNET permission; CI fails if the APK has it | User's call |
| Live info only via widgets + passive reading (notifications; accessibility screen text for chosen apps) | User's call |
| Replaces Bixby: default digital assistant; side key opens it (6d, later) | User's refinement |
| No wake word; summoned by side key/floater; voice only after summon | "no wake word" |
| Training on Colab (his browser); APK via GitHub Actions; test on his phone | Laptop can't build |
| Target Android 14 (One UI 6.1) | He won't update |
| Battery: event-driven, animate only when visible, model loaded on demand and unloaded | User's rule |
| Repo `Gray010/Companion`; finished work straight to `main`, no PRs | "merge it directly"; "stop with the Pull requests" |
| Pet: Boo, cute little furry robot cat; cream fur, sky-blue visor/eyes; chill + sassy; renamable | User's picks |
| No home screen. Floater on screen edge; tap → catch-up sheet (mockup C), tabs All / Messages / Money / Tasks | "C only"; tap-only |
| App icon opens the sheet; missing permissions show as setup rows in it | Avoids an unapproved new screen |
| "Tell Boo…" text box at the bottom of the sheet | User's pick |
| Sheet groups reorder by his day | "Yes, reorder" |
| Confirm card before every action until the brain is trained; revisit after step 7 | "Ask and show for now, until its trained" |
| Skills in repo `.claude/skills/`, prefixes ml-/control-/widget-/background-/perf-/light-/ui-/core-, index README.md, licences SOURCES.md | "We will use them from Github only" |
| Boo animation later: built by us, procedural, mood-driven, never repeating, only while visible | User |
| Mockups D approved, build later (grow out of Boo; floater 40% half tucked; empty option B) | "Build both, but not yet" |
| 6d later; 6c skipped | User |
| **Organic Boo:** comments on what's on screen and his day; triggers = events (app switch, new notification) + tap/summon + "moments" (first unlock, after gym, clinic over, late night, doomscrolling, market open/close, parcel delivered, charging, low battery, idle); never a constant stream | "C, both but not limited to both" |
| **Gatekeeper** per event: silent / face only / speak; tone fits the moment (helpful, caring, excited, sassy only when it lands); short memory of his day; no repeated lines | "it doesnt always need to be sassy ... interact organically" |
| **Self-improving:** logs reactions on phone (tap, dismiss, ignore, reply, opened suggestion) + direct feedback ("not now", "more of this"); retunes gatekeeper + preference profile nightly while charging; chat-model refresh only on Colab from a log he exports by hand | "Understand and improve itself" |
| **Screen off:** Boo silent, logs + scores; catch-up of what mattered on next unlock. Urgent buzzes from day one: repeat calls (2+ in 10 min), VIP contacts' messages, reminders due now, calendar events in 10 min; money/phone/rest learned from what he acts on | "Yes, inform urgent stuff"; "People, tasks, let it learn the rest" |
| **One brain: Gemma 4 E2B**, LoRA fine-tuned in Gemma 4's own tool-call format, does actions + chat; rules still run first; loads on demand, unloads after | "Yes, lock it in" (one model); "Yes, switch to Gemma 4 E2B" |
| Training round 1 = actions only (17 actions + `google/mobile-actions` + variants); Boo-voice chat/personality = round 2 | "A" |
| Languages: English + Hinglish in Latin script (no Devanagari), so English-only vocab trim stays possible | "A and B" |
| Train on Colab free T4; export on Colab TPU v5e-1 runtime (47 GB RAM); pay for compute only if export fails | User's checks (screenshots) |
| Slimming plan: text-only use (vision/audio already load on demand), int4, short context (~2-4k); vocab trim maybe; layer slicing only if slow | Claude's plan, user didn't object |
| Cloudflare security-audit skill installed as `core-security-audit` | "Install the cloudflare's security skill" |
| Task board dropped | "Ignore the task board" |

## 7. Changed / rejected
- Repo name `pet-companion` → `Companion`
- Halo screen, orbit/bokeh mockups, glass "Today's Brief", Boo home screen → rejected; replaced by floater + sheet C
- Unlock pop-up → tap-only
- Mockups A (list), B (tiles) → C
- Rive rig by freelancer → ❌; procedural animation by us, later
- Uploading skills to claude.ai account → ❌ GitHub repo only
- Nested skill subfolders → folder-name prefixes
- Bottom-up sheet slide + always-visible floater → mockup D, saved for later
- Usage-access "Up next" apps → not in C; `brain/Predict.kt` kept unused
- Weather card → dropped (no internet)
- FunctionGemma 270M actions + separate chat model → one model (user: "Yes, lock it in")
- Gemma 3 1B → Gemma 4 E2B (newer, Apache 2.0, made for phones)
- FunctionGemma's tool tokens (`<start_function_call>`) → Gemma 4's own (`<|tool_call>` …)
- Task board updates (old rule 6) → ❌ dropped
- Clinic/gym quiet-hours question → moot (screen off = silent)
- ❌ Gemini Nano (weights not released, AICore only, S23 Ultra not in visible device lists, untrainable, cloud fallback breaks "nothing goes out")
- ❌ Qwen3.5 0.8B/2B (no tool-call scores at small sizes; reports of format drops)
- ❌ Third-party model-pruning (Socket flagged), hf-llm-trainer (paid HF Jobs), model-quantization (GGUF) skills — not installed; user chose Cloudflare's instead
- ❌ Distilling into a tiny model (too much work for now)
- ❌ three.js for Boo, code-drawn Boo, active fetching, launcher, Now Bar pill, One UI look, Tamagotchi needs/guilt, cloud AI, Expo/React Native, Appwrite, pull requests

## 8. Data & facts (exact)
- **Phone:** Samsung S23 Ultra, 12 GB RAM, Snapdragon 8 Gen 2, One UI 6.1 / Android 14; will not update.
- **Samsung issues:** battery killing ("Never sleeping apps"); Auto Blocker may block sideloaded APKs; "Allow restricted settings" needed before notification/accessibility access for a sideloaded app. Debug builds differ in signing key: uninstall before each update until step 8.
- **GitHub:** account Gray010, repo `Gray010/Companion`. `main` latest `ebaf335` (plus this handoff commit). Work branch `ccr-26fb22f0-h69p0l`. CI uploads `companion-debug-apk`. (CLAUDE.md section 8 GitHub line is stale: says repo not created yet.)
- **Cloud environment:** personal env "companion" (id env_017AkNds4wAyZkEGej9Kcodj) allows `dl.google.com` (Google Maven reachable at dl.google.com/android/maven2). Android SDK must be reinstalled in a fresh container: cmdline-tools to /opt/android-sdk, platforms 34 + 36, build-tools 35.0.0 + 36.0.0, platform-tools; `local.properties` = `sdk.dir=/opt/android-sdk`. `huggingface.co` and `ai.google.dev` blocked here. Container has 15 GB RAM, 4 CPUs.
- **Build:** Kotlin 2.0.21, AGP 8.13.2, Gradle 8.14.3, Compose BOM 2024.12.01, activity-compose 1.9.3, minSdk 34, targetSdk 34, compileSdk 36, package `com.gray010.companion`. Tests: JUnit 4.13.2, Robolectric 4.18.1, Roborazzi 1.36.0. 26 unit tests passing. Release APK 2.3 MB unsigned, no INTERNET. Font Inter variable TTF 400-700, 75 KB.
- **Model: Gemma 4 E2B** (released 2026-04-02, Apache 2.0, no HF terms gate). E2B = 2.3B effective params, 5.1B with embeddings. Phone build `litert-community/gemma-4-E2B-it-litert-lm`: 2.58 GB (decoder 0.79 GB + embeddings 1.12 GB; vision ~150M, audio ~300M params, loaded on demand); text use ~0.8 GB RAM. Google: 8 GB RAM / 2 GB storage min; up to 4x faster, up to 60% less battery than earlier Gemma.
- **Gemma 4 tool format:** declarations in `<|tool>…<tool|>` in the system turn; calls `<|tool_call>…<tool_call|>`; results `<|tool_response>`; all strings wrapped in `<|"|>`; six special tool tokens. Verify exact strings against the tokenizer config before training.
- **Training:** Unsloth Gemma 4 E2B LoRA needs 8-10 GB VRAM; community example on one T4: r=16, alpha=16, 3 epochs, lr 2e-4. Dataset `google/mobile-actions` (CC-BY-4.0, English, JSONL, `metadata` = "train"/"eval", tools + messages).
- **Export:** `litert-torch-nightly`, `litert-torch export_hf` on `google/gemma-4-E2B-it` with `--externalize_embedder` and a chat template override; community int4 (`dynamic_wi4_afp32`) result 2.39 GB, ~8 min on a 64 GB Mac; another ~12 min on Colab A100 80 GB; an E4B export peaked at 92+ GB RAM. No official RAM figure.
- **Colab (his account, checked 2026-11-27):** free tier; Settings → Subscription shows nothing; only CPU, T4 GPU, v5e-1 TPU selectable (A100/H100/L4/G4/v6e greyed). TPU v5e-1 runtime `free -g` = 47 GB total RAM.
- **Runtime:** `com.google.ai.edge.litertlm:litertlm-android` latest 0.20.0 (Google Maven metadata, lastUpdated 2026-11-23; versions 0.18.0, 0.18.1, 0.19.0, 0.19.1, 0.20.0). Kotlin API stable; native function calling. Known issues: GPU number corruption in JSON (e.g. 1234.00) → fall back to CPU if seen; LiteRT-LM GitHub issue #2202 (10 findings in sustained Android tool-calling).
- **Slimming facts:** English-only vocab prune of E2B: 5.10B → 3.99B params (-21.8%), same English greedy output (community, `ugonfor/gemma-4-E2B-it-en`); LiteRT export of a pruned model unconfirmed. Gemma vocab 262,144 tokens. No official Gemma 4 layer-slicing recipe (only Gemma 3n Mix-n-Match).
- **Rules brain:** handles 30 of 54 test commands (before 6b additions); refuses buy/sell shares, pay bills, passwords/OTP/PIN, UPI apps, "send rs N". Added: "set an alarm for 6", "alarm at 6:30", "set alarm 7:15 am", "remind me at 5 to X", "remind me to X in 20 minutes". Bare time 1-7 = pm for reminders/DND, as-said for alarms.
- **Actions list:** `docs/actions.md`, 17 actions: set_reminder, set_timer, set_alarm, open_app, call, send_message, create_event, read_agenda, add_task, flashlight, volume, do_not_disturb, brightness, open_setting, find_file, open_file, share_file. Card confirm for call, send_message, share_file. Test commands: `docs/test-commands.md` (54).
- **Watched notification apps:** com.whatsapp, com.whatsapp.w4b, org.telegram.messenger, com.zerodha.kite3, in.amazon.mShop.android.shopping, com.google.android.gm, com.samsung.android.messaging, com.google.android.apps.messaging, com.samsung.android.dialer, com.google.android.dialer, com.android.server.telecom, com.samsung.android.calendar, com.google.android.calendar.
- **Mockup C palette:** sheet #12171E, edge #2A323D, text #E8EDF4, muted #93A0B2, accent #5AB4F0, gain #4BE08F, loss #FF6B6B, segmented #0C1015 / #29313C / selected #1F2833, card #181E27, divider #1D242E, scrim #04080E at 62%; floater 60dp #151B24 / #2C3644, badge #5AB4F0 on #04121C.
- **Skills (73 in `.claude/skills/`):** step 7 fits: ml-unsloth (Orchestra-Research, MIT), ml-gemma-trainer (google-gemma/gemma-skills, Apache; covers Gemma 4 + LiteRT), ml-gemma-dev, ml-functiongemma-trainer (monday8am/skills, MIT; export script reference), ml-generate-synthetic-data, ml-accuracy-safe-quantization, ml-litert-conversion-workflow, ml-litert-lm, ml-peft-fine-tuning. New: `core-security-audit` (cloudflare/security-audit-skill @c1c8a8c, MIT; scripts use only fs/path, no network).

## 9. People, terms & names
- **People:** None besides the user.
- **Terms:** "Boo" = the pet; "floater" = Boo on the screen edge; "catch-up"/"sheet"/"pop-up" = GlanceActivity's sheet; "C" = built mockup; "D" = saved mockups; "the brain" = rules + the model; "gatekeeper" = per-event silent/face/speak decider; "moments" = day/habit/phone triggers; "round 1/round 2" = actions training / personality training; "the board" = founder-board verdict (dropped).
- **Names in use:** `GlanceActivity.kt`, `CatchUp.kt`, `Floater.kt`, `BooNotifications.kt`, `Actions.kt` (`Reply`/`Option`/`Mood`), `Alarms.kt`, `brain/Rules.kt`, `brain/Resolve.kt`, `brain/Glance.kt`, `brain/Predict.kt` (unused), `ScreenshotTest.kt`. Planned: `training/` (Colab notebook), `training/data/` (examples).

## 10. Work state
| Item | Status | Version / location | Notes |
|---|---|---|---|
| Steps 1-5, 6a, 6b | Done | main | 6b phone test ongoing |
| Mockups D | Done (saved) | docs/mockups/D-* | Build later |
| CLAUDE.md | Updated | main ebaf335 | Has all step-7 decisions, rule 12, Colab facts |
| PLAN.md phase 7 | Updated | main | Gemma 4 E2B, 7b organic Boo |
| Cloudflare security-audit skill | Installed | .claude/skills/core-security-audit | Audit not run yet |
| Step 7 Colab notebook | Not started | training/ (planned) | Waiting on Q4, then ask before creating |
| Training examples | Not started | training/data/ (planned) | Q4 |
| Organic Boo (7b) | Designed only | CLAUDE.md decisions | Build after round 1 works |
| 6c home widget | Skipped | — | |
| 6d side key / assistant, step 8 signing, step 9 verify | Later | — | |

## 11. Next steps
1. **Next action:** Get his answer to Q4: who writes the round-1 training examples — A) Claude writes them now as a file in `training/data/` (about 50-100 English + Hinglish phrasings per action, built around his day; he skims a sample), or B) generated in Colab by a bigger model. Claude recommended A.
2. Then ask before creating the Colab notebook in `training/`: load `google/mobile-actions` + our examples → Unsloth LoRA on Gemma 4 E2B (T4) → test on held-out `docs/test-commands.md` → int4 text-focused `.litertlm` export on the TPU v5e-1 runtime.
3. Then: load the model in the app with LiteRT-LM 0.20.0 on demand (rules first, model only when rules return null), unload after; keep the confirm card; test CPU vs GPU for the number bug.
4. Later: round 2 (Boo voice), organic Boo (gatekeeper, moments, learning, urgent buzzes), 6d, mockups D, step 8, step 9, procedural animation, optional security audit.

## 12. Open questions ⚠️
- Q4: training examples written by Claude (A, recommended) or generated in Colab (B)?
- Does the export fit in 47 GB RAM? (test; fallback: pay for compute units)
- VIP contacts: which people? (not asked yet; needed when urgent buzzes are built)
- Alarms/reminders on the 6b APK: still failing? what did he type and what did Boo reply?

## 13. Re-attach checklist
- Nothing to attach: everything is in the repo (`docs/handoff-4.md`, `CLAUDE.md`, `docs/PLAN.md`, `docs/actions.md`, `docs/test-commands.md`, `docs/apis.md`, `docs/mockups/`). Start the new session on repo `Gray010/Companion`, branch `main`, and say "Continue from handoff-4".

---
<sub>Audit: 13/13 sections · 18 rules · 24 corrections · 61 data points · secrets removed: none found · generated by active-memory</sub>
