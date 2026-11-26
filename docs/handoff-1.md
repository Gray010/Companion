# active-memory handoff: Pet Companion (offline Android pet assistant)

**Handoff #1** · 2026-11-26 · Lineage: #1 (2026-11-26): idea explored, competitors searched, board run then dropped, idea refined through a grill-me interview; nothing built yet

## 0. Instructions for Claude (read first)

You are continuing work from a previous chat. That chat is gone; this file is the complete context and the source of truth.

1. Read this whole file before replying.
2. Follow sections 3 (Style), 4 (Hard rules) and 5 (Corrections) in every reply, for the rest of this chat. They override your defaults.
3. Use the values in section 8 exactly. Never round, re-estimate, or "correct" them.
4. Do not suggest anything listed in section 7 (Changed / rejected) again unless the user brings it up.
5. Code word: None active. If the user types /amcodeword, start every reply with the phrase they choose (default "Yes Boss!").
6. Your first reply: at most 5 lines covering the goal, the current state, and the next step (section 11). Mention any files from section 13 that were not attached. Ask the questions in section 12 if there are any. End with "Ready to continue with <next step>?" Then wait for the user's go.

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

## 9. People, terms & names
- **People:** None besides the user.
- **Terms & nicknames:** "glance" / "catch-up" = the unlock screen of predicted apps, live info and forgotten tasks; "the board" = founder-board skill verdict (dropped); "ECC" = Everything Claude Code skill collection; "grill me" = interview-me skill.
- **Names in use:** Working name "Pet Companion" (no final name); repo name not chosen (suggested `pet-companion`).

## 10. Work state
| Item | Status | Version / location | Notes |
|---|---|---|---|
| Statement of intent | Draft, refined; awaiting explicit yes | Section 1 + 6 here | Wake word question pending |
| founder/idea.md, founder/board/*, founder/board.md | Final but dropped | Old chat workspace only | Not needed going forward |
| GitHub repo | Not started | — | Name needed; create or have user create empty repo |
| CLAUDE.md, docs/, GitHub Actions workflow, Android skeleton | Not started | — | User to choose all parts vs brief + docs first |
| Action list, training data, Colab notebook | Not started | — | Phase 1-2 |
| Task board entry for this project | Not done | — | Board unreachable from old chat |

## 11. Next steps
1. **Next action:** Get the user's answer on the wake word (Claude's guess: no wake word; side key and bubble summon, voice only after summon) and an explicit yes on the statement of intent.
2. Get the repo name and whether to set up all parts now (CLAUDE.md, docs, Actions workflow, Android 14 skeleton with no INTERNET permission) or just CLAUDE.md + docs.
3. After his go, create the repo and set it up; CLAUDE.md must carry sections 1-8 of this file.
4. Continue in a desktop-app project session on the repo.
5. Phase 1: action list, confirm-card design, about 50-command test list from his real week. Phase 2: training data and Colab notebook.
6. Add the project and its tasks to the task board when reachable.

## 12. Open questions ⚠️
- Wake word: none (Claude's guess) or an always-listening "Hey ___" (costs battery)?
- Explicit yes on the statement of intent, or further refinements?
- Repo name (e.g. `pet-companion` or the pet's name)?
- Set up all 5 parts now, or only CLAUDE.md + docs?
- Pet's name, look and character: not discussed yet.
- Whether One UI 6.1 allows side-key long-press for a third-party assistant: unverified.
- Whether Kite, Amazon and others offer home-screen widgets: unverified.
- Engineering defaults Claude recommended but the user never confirmed: exact alarms for reminders, a one-tap confirm before calls/messages, rules before the model for simple commands.

## 13. Re-attach checklist
- Nothing to attach.

---
<sub>Audit: 13/13 sections · 11 rules · 8 corrections · 30 data points · secrets removed: none found · generated by active-memory</sub>
