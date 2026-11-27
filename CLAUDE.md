# CLAUDE.md: Companion (Pet Companion)

Project context for Claude. Sections 1-8 come from handoff #1 (`docs/handoff-1.md`), updated with decisions made since.
Follow sections 3, 4 and 5 in every reply. Use section 8 values exactly. Don't re-suggest anything in section 7.
The build plan is `docs/PLAN.md`.

## Build & check
- Build: `./gradlew assembleDebug` (needs `local.properties` with `sdk.dir`, or `ANDROID_HOME`).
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
6. "in any chat about one of his projects, keep his task-board up to date without asking (add new tasks, mark finished ones done, note things waiting on someone), tagging each change as made by Claude with the chat's name" (how: section 8)
7. "skill check: for small tasks (quick questions, short edits) skip the skill search; for bigger tasks (documents, files, apps, research) ask first whether to check installed and uninstalled skills, then if yes check both … and tell him which fit before starting"
8. "nothing goes out, no outbound connection" (the app)
9. "it needs to be extremely battery and resource efficient tho"
10. "no need to make it look like part of one ui, we can make our own ui"
11. "Skip the board's decision, we gonna make it just coz I want to, i dont care about board"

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

## 6. Decisions
| Decision | Why |
|---|---|
| Native Kotlin + Jetpack Compose Android app | Best fit for overlay, assistant role, widgets |
| No INTERNET permission; nothing leaves the phone | User's call |
| Live info via other apps' widgets + passive reading (notifications, "last seen" screen reads via accessibility, limited to chosen apps) | User chose "widgets + passive" |
| Replaces Bixby: registered as default digital assistant; side-key double-press opens it | User's refinement |
| Surfaces: pet widget on Samsung's home screen, full pet screen hosting other apps' widgets, floating bubble in other apps | Claude's guess, user didn't object; part of the restate awaiting a yes |
| Own original UI and character, not One UI style | User's call |
| Pet has personality and reacts to his day, then grows; no needs, guilt or dying | User said yes |
| Brain: our own small fine-tuned on-device model (about 270M action model; maybe a 1-2B chat model later) plus rules first for simple commands | User asked to train our own tiny model |
| Model training on Google Colab; APK built by GitHub Actions; testing on his phone | Laptop can't build |
| Target Android 14 (One UI 6.1) | He won't update |
| Battery: event-driven, model loaded on demand and unloaded, learning while charging, animate only when visible, screen reading only for chosen apps | User's efficiency rule |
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
- ❌ Expo/React Native and Appwrite (don't fit native Kotlin / no-internet)

## 8. Data & facts (exact)
- **Phone:** Samsung S23 Ultra, 12 GB RAM, Snapdragon 8 Gen 2, One UI 6.1 / Android 14; will not update.
- **Samsung issues:** battery killing (guide user to "Never sleeping apps"); Auto Blocker / security scan may block sideloaded APKs; Android 14 "Allow restricted settings" needed before enabling accessibility for a sideloaded app.
- **GitHub:** account Gray010; only existing repo is Gray010/OSTRemote (fork, 2021). New repo not created yet; Claude's access may only cover existing repos.
- **Task board:** artifact "Task board", slug 59ff00f7-f5fb-4c49-afc8-f45eed6bad4d (https://claude.ai/artifact/C7ZUnQRhsJVhtcEEu5zPSc). Read with db_list/db_query/db_get, write with db_write, always pass ifVersion for existing docs. Collections: tasks, projects, wins, log. Project ids: oet, research, diabetes, screener, laptop. Task doc: title, project (id), inbox (bool), status open|done, due YYYY-MM-DD, time "5 min"|"30 min"|"deep work", energy low|medium|high, waitingOn, waitingSince, snoozeUntil, recur "daily" + doneDates, createdAt/updatedAt (ms), addedBy "Claude", addedFrom "<chat name>"; when finishing set status done, doneBy "Claude", doneFrom "<chat name>", doneAt (ms). Also add a log doc {at, who:"Claude", from:"<chat name>", action, title}. Never delete his tasks. Priority levels: urgent, today, tomorrow, whenever. In the last chat db_list on this slug returned "not found"; the project hasn't been added yet.
- **Reference apps (from web search, not hands-on):** Alex Offline Assistant (GitHub 5ur4jd-dev/Alex; offline, rule-based, no internet permission; blocks password/banking/payment automation), PokeClaw (on-device Gemma phone agent; simple commands run with zero LLM calls; Samsung flagged its APK as malware, false positive), Pocket-Assistant, Mias, Meow Assistant, Aide, Lafina AI, LCDPet (F-Droid, no internet permission), PetPause (floating pet overlay). No app found combining pet + no network + phone-wide control on Android.
- **Model building block:** Google's 270M-parameter on-device function-calling model for Android "Mobile Actions", with open fine-tuning recipes.
- **Android skills found (none installed):** ECC (affaan-m/everything-claude-code): android-clean-architecture, kotlin-patterns; rcosteira79/android-skills (most complete set); plugins KotlinSense, kotlin-lsp (code intelligence), Oh My Android (needs a Mac). Advice given: read a third-party SKILL.md before installing.

### Decisions added after handoff #1 (2026-11-26)
| Decision | Why |
|---|---|
| Repo is `Gray010/Companion` | User created it |
| No wake word; side key and floating bubble summon the pet, voice only after summon | User's call ("no wake word") |
| Statement of intent (sections 1 + 6) accepted; the 8-step plan in docs/PLAN.md approved | User said "yes to all 8" |
| All five setup parts done at once: repo, CLAUDE.md, docs, Actions workflow, Android 14 skeleton | User's call |
| Android SDK installed in the cloud session (env "companion" allows dl.google.com) so builds are checked before pushing | User approved |
| Pet: Boo, a cute little furry robot cat; soft 2D; cream fur with sky-blue panels/eyes; chill + sassy; renamable in the app | User's picks (2026-11-26) |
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
| Brains: FunctionGemma 270M = actions; Gemma 3 1B (text only, ~530 MB int4) = organic chat, reads on-screen text via accessibility (chosen apps only); each loads on demand and unloads. HF account + Gemma terms: not yet | User (2026-11-27): "A" (text only over Gemma 3n vision) |
