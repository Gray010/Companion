# Checked facts

Everything Claude has looked up for this project, with source and date, so fresh sessions don't search again.
**Read this (and `docs/apis.md` for Android APIs) before searching.** Re-check a fact only if it's older than ~3 months,
or it's about versions, prices or limits that change. Add every new lookup here, newest at the top of its section.
Model and Colab facts live in CLAUDE.md section "Decisions added after handoff #1" (One brain row).

## Kite / Zerodha
| Fact | Source | Checked |
|---|---|---|
| Android widget shows total P&L, today's P&L, invested, current value, holdings only (no positions P&L) | [Zerodha support](https://support.zerodha.com/category/trading-and-markets/kite-web-and-mobile/kite-mw/articles/how-do-i-add-kite-widgets-on-my-phone), [TradingQnA](https://tradingqna.com/t/zerodha-p-l-widget-update-request/181380) | 2026-11-28 |
| Widget refreshes about hourly and needs an active Kite login (user reports, not official) | [TradingQnA](https://tradingqna.com/t/zerodha-p-l-widget-update-request/181380) | 2026-11-28 |
| Kite package: `com.zerodha.kite3` | in code since step 6 | 2026-11-27 |
| Kite 3 mobile was rewritten in Flutter (2019 talk; Zerodha blog "From Native to React Native to Flutter"); Android stack not stated outright. Flutter apps often expose text as contentDescription, not text | [zerodha.tech](https://zerodha.tech/blog/from-native-to-react-native-to-flutter/), [HasGeek 2019](https://hasgeek.com/fragments/2019/sub/flutter-zero-to-production-in-3-months-building-in-3X974ygTFFf4TDR1wyJJHT) | 2026-11-29 |

## Gemma 4 E2B
| Fact | Source | Checked |
|---|---|---|
| Training/export path checked from source (gemma.ai, unsloth.ai, HF blocked here): Unsloth E2B notebook = `FastModel.from_pretrained("unsloth/gemma-4-E2B-it", load_in_4bit=False)`, transformers 5.5.0, LoRA via `FastModel.get_peft_model`. Export = litert-torch `export_hf.export(model, output_dir, task)`; Gemma 4 defaults: int4 `dynamic_wi4b32_afp32`, externalized embedder, cache 4096, chat template from `litert-community/gemma-4-E2B-it-litert-lm` unless `jinja_chat_template_override` (local path ok). LiteRT-LM's on-device Gemma 4 template (`models/gemma4/chat_template_e2b_e4b.jinja`) reads text only from content parts, ends a tool-call turn with `<\|tool_response>`; our round1 rows render through it and parse back 464/464. Python test API: `litert_lm.Engine(path)`, `create_conversation(tools=[Tool], automatic_tool_calling=False)`, `send_message().tool_calls`. `google/mobile-actions` = `dataset.jsonl`, one JSON per line with `tools`, `messages` (has `developer` role), `metadata` = train/eval | [litert-torch export.py + gemma4 ext](https://github.com/google-ai-edge/litert-torch/tree/main/litert_torch/generative/export_hf), [LiteRT-LM models/gemma4](https://github.com/google-ai-edge/LiteRT-LM/tree/main/models/gemma4) (commit 8ae0058), [Unsloth E2B notebook](https://github.com/unslothai/notebooks/blob/main/nb/Gemma4_(E2B)-Text.ipynb), [Google mobile-actions notebook](https://github.com/google-gemini/gemma-cookbook/tree/main/FunctionGemma) | 2026-11-30 |
| Unsloth has free Colab notebooks for Gemma 4 E2B fine-tuning; its guide covers GGUF export, not `.litertlm`. One user report: a fine-tuned Gemma 4 loaded in LiteRT-LM but broke on the first message because the on-device Jinja parser can't handle its chat template (patch template before export; unconfirmed by Google). No ready Colab found that goes Gemma 4 → `.litertlm` end to end | [Unsloth Gemma 4 guide](https://unsloth.ai/docs/models/gemma-4/train), [DEV post](https://dev.to/jdshah/my-fine-tuned-gemma-4-loaded-fine-then-broke-on-the-first-message-1nef), [Google convert tutorial (270M)](https://developers.google.com/edge/litert-lm/tutorials/convert-and-run) | 2026-11-29 |
| Skills check for step 7: no new skills beyond the installed ones; the online "gemma trainer" skill is Google's gemma-skills, already in the repo as `ml-gemma-trainer` | [skillsdirectory](https://www.skillsdirectory.com/skills/skillmds-gemma-trainer), SearchSkills (no account matches) | 2026-11-29 |
| Inputs: text, images (OCR incl. handwriting, screen/UI understanding, charts, documents, object detection, pointing), audio (speech recognition + speech translation; E2B/E4B/12B only). Video = frame sequences | [HF model card](https://huggingface.co/google/gemma-4-E2B-it) | 2026-11-29 |
| 128K context (E2B); 35+ languages out of the box, pre-trained on 140+; native function calling | [HF model card](https://huggingface.co/google/gemma-4-E2B-it) | 2026-11-29 |

## Gemma 4 (vision / audio)
| Fact | Source | Checked |
|---|---|---|
| Gemma 4 family vision: object detection, document/PDF parsing, screen and UI understanding, charts, OCR (multilingual), handwriting, pointing; variable image sizes. Audio (E2B/E4B only): speech recognition + speech-to-translated-text. E2B-specific scores not found | Gemma 4 model card via [HF copy](https://huggingface.co/soniqo/Gemma-4-E2B-LiteRT-LM) | 2026-11-29 |
| LiteRT-LM loads vision/audio encoders on demand; web build is text-only; not confirmed yet that the Kotlin API takes image/audio input for E2B (check LiteRT-LM docs before building) | [LiteRT-LM blog](https://developers.googleblog.com/blazing-fast-on-device-genai-with-litert-lm/), [model card copy](https://huggingface.co/huggingworld/gemma-4-E2B-it-litert-lm) | 2026-11-29 |

## Free GPU (Colab alternatives)
| Fact | Source | Checked |
|---|---|---|
| Kaggle: about 30 GPU-hours/week (floats, no official number), 2x T4 16 GB (P100 reportedly retired 2026-09-15, unconfirmed), 12 h max per GPU session, 9 h TPU; quota counts wall-clock time, idle burns it. System RAM: no current official figure | [gpuperhour](https://gpuperhour.com/blog/free-cloud-gpus-and-credits), [resourify](https://resourify.com/resources/kaggle), [awesome-free-compute](https://amitpandeytiktok.github.io/awesome-free-compute-2026/compute.html) | 2026-12-01 |
| Kaggle notebooks: GPU sessions reportedly 29 GB RAM (up from 13; no official page found); TPU v5e-8 replaced v3-8 in 2025 (RAM not found). Secrets: Add-ons › Secrets, read with `from kaggle_secrets import UserSecretsClient; UserSecretsClient().get_secret(label)`; Internet must be On. "Save & Run All (Commit)" runs headless and keeps `/kaggle/working` as Output (reported cap ~20 GB / ~500 files, unconfirmed); another notebook can take that Output as input | [Medium 29 GB](https://medium.com/@fareedkhandev/kaggles-new-29gb-ram-gpus-the-power-you-need-absolutely-free-b458c3c501ba), [aimultiple](https://aimultiple.com/free-cloud-gpu), [Qiita secrets](https://qiita.com/Isaka-code/items/a2dd80d2c67aac5d2a26), [gist](https://gist.github.com/medvedev/661cae2f5b9cae7a0e0af9ae6074a770), [Medium pipelines](https://medium.com/@davidmezzetti/building-analysis-pipelines-with-kaggle-c745671d273e), [HF note](https://huggingface.co/datasets/John6666/forum2/blame/main/kaggle_dead_kernel_error.md) | 2026-12-01 |
| Lightning AI: free plan reported as 15 credits/month (~22 h T4); a 2026-09-21 report says it became a one-time grant. T4 $0.19/h. Not confirmed on lightning.ai | [aicreditmart](https://aicreditmart.com/ai-credits-providers/lightning-ai-free-plan-22-gpu-hours-month-guide-2026/), [usagepricing](https://www.usagepricing.com/blueprint/activity/lightning-ai-2026-09-21-gpu-rate-card-reprice), [Lightning billing FAQ](https://lightning.ai/docs/platform/overview/faq/billing.md) | 2026-12-01 |
| Unsloth: Gemma 4 E2B needs ~8 GB VRAM; official free Kaggle notebook is only for 31B, E2B is Colab-only officially; community E2B fine-tunes report Kaggle T4 | [Unsloth Gemma 4 guide](https://unsloth.ai/docs/models/gemma-4/train), [Unsloth notebooks](https://unsloth.ai/docs/get-started/unsloth-notebooks), [HF blog Hindi E2B](https://huggingface.co/blog/pankajpandey-dev/train-gemma-with-hindi) | 2026-12-01 |

## Android
| Fact | Source | Checked |
|---|---|---|
| Reading the connected Wi-Fi name (SSID) needs location permission + Location on, else `<unknown ssid>`; from the background Android 10+ needs ACCESS_BACKGROUND_LOCATION (KDE Connect, Syncthing hit this); Android 12+ read it via NetworkCallback(FLAG_INCLUDE_LOCATION_INFO). Foreground-service exemption not confirmed | [AOSP](https://android.googlesource.com/platform/frameworks/opt/net/wifi/+/8978e2582b00882d04765f3970b05e7f2888a2e4), [WifiInfo](https://developer.android.com/reference/android/net/wifi/WifiInfo.html), [DAVx5](https://davx5.com/faq/wifi-ssid-restriction-location-permission), [KDE MR 280](https://invent.kde.org/network/kdeconnect-android/-/merge_requests/280), [KDE MR 356](https://invent.kde.org/network/kdeconnect-android/-/merge_requests/356), [Syncthing #1960](https://www.github.com/syncthing/syncthing-android/issues/1960) | 2026-11-28 |
| Android 12+ blocks touches passing through another app's window unless its window alpha <= max obscuring opacity (0.8; read at runtime). A Boo-sized overlay moved around doesn't hit this: taps outside it go straight to the app. Accessibility overlays are trusted | [Android dev blog](https://medium.com/androiddevelopers/untrusted-touch-events-2c0e0b9c374c), [AOSP](https://android.googlesource.com/platform/frameworks/base/+/a451d5bae2e2) | 2026-11-28 |
| Cutout tap zone: `TYPE_APPLICATION_OVERLAY` shows over apps but not over system UI (status bar), per an Android O report. Notch/cutout apps use the accessibility service's `TYPE_ACCESSIBILITY_OVERLAY` instead (no SYSTEM_ALERT_WINDOW needed). Not confirmed on One UI 6.1: whether it covers the status bar around the camera hole; test on phone | [AccessibilityService](https://developer.android.com/reference/kotlin/android/accessibilityservice/AccessibilityService), [Android Authority](https://androidauthority.com/android-o-draw-over-system-763178), [Androxus](https://androxus.com/blogs/turn-notch-into-shortcut-bar), [Androxus 2](https://androxus.com/blogs/are-dynamic-island-apps-safe), [Cutouts](https://developer.android.com/guide/topics/display-cutout) | 2026-11-30 |
| Typing in an accessibility overlay: not confirmed. Android docs say a focusable overlay can take focus, and FLAG_NOT_FOCUSABLE / FLAG_ALT_FOCUSABLE_IM windows can't get the keyboard; nothing found specific to TYPE_ACCESSIBILITY_OVERLAY. HUD window is left focusable; test on phone | [Keyboard visibility](https://developer.android.com/training/keyboard-input/visibility) | 2026-11-30 |
| `AccessibilityService.takeScreenshot()` (API 30+), needs `android:canTakeScreenshot="true"`; rate-limited (AOSP: 1/s in one commit, 333 ms in another; too soon = ERROR_TAKE_SCREENSHOT_INTERVAL_TIME_SHORT) | [TakeScreenshotCallback](https://developer.android.com/reference/android/accessibilityservice/AccessibilityService.TakeScreenshotCallback), [AOSP commit mirror](https://gitlab.e.foundation/e/os/android_frameworks_base/-/commit/979600dce1789ac905f5dec5039c7e9c317959cc) | 2026-11-29 |
| ML Kit text recognition v2: bundled `com.google.mlkit:text-recognition` is linked into the app (works offline, bigger APK); unbundled `play-services-mlkit-text-recognition` downloads via Play Services. Docs don't say whether INTERNET is required (we strip it anyway) | [Install paths](https://developers.google.com/ml-kit/tips/installation-paths), [Text recognition v2](https://developers.google.com/ml-kit/vision/text-recognition/v2/android?hl=ja) | 2026-11-29 |
| `Settings.ACTION_ACCESSIBILITY_DETAILS_SETTINGS` isn't in the public SDK (compile error); use `ACTION_ACCESSIBILITY_SETTINGS` | compile error in this repo | 2026-11-28 |
| Android 14 lets apps mark views hidden from non-tool accessibility services, so some screens may read blank | see `docs/apis.md` | 2026-11-26 |
| On-device LLM *training* (LoRA) on Android: research only (MobileFineTuner); Google's tools (LiteRT-LM, MediaPipe) only run models. MediaPipe LLM Inference is maintenance-only, move to LiteRT-LM | [MobileFineTuner](https://arxiv.org/html/2512.08211v1), [LiteRT](https://developers.googleblog.com/en/litert-the-universal-framework-for-on-device-ai/), [MediaPipe guide](https://developers.google.com/edge/mediapipe/solutions/genai/llm_inference/android?hl=id) | 2026-11-28 |
| Android SDK licence forbids redistributing the SDK (so it can't be stored on GitHub) | [SDK terms](https://developer.android.com/sdk/terms), [older copy](https://android.googlesource.com/platform/frameworks/base/+/56a2301/docs/html/sdk/terms_body.html) | 2026-11-28 |

## GitHub
| Fact | Source | Checked |
|---|---|---|
| Repo files over 100 MiB are blocked (Git LFS for bigger); release assets up to 2 GiB each, no total cap | [GitHub docs](https://docs.github.com/en/repositories/working-with-files/managing-large-files/about-large-files-on-github) | 2026-11-28 |

## Obsidian
| Fact | Source | Checked |
|---|---|---|
| An Obsidian vault is just a folder of Markdown; Claude Code can use one directly or via MCP servers, but those need the vault on a machine Claude can reach | [DEV guide](https://dev.to/starmorph/obsidian-claude-code-the-complete-integration-guide-8c7), [obsidian-mcp-server](https://pypi.org/project/obsidian-mcp-server) | 2026-11-28 |
| Obsidian Git plugin is "highly unstable" on mobile (isomorphic-git); GitSync (Android/iOS) or GitHub-API plugins are the alternatives | [obsidian-git](https://github.com/vinzent03/obsidian-git), [Obsidian forum](https://forum.obsidian.md/t/guide-using-git-to-sync-your-obsidian-vault-on-android-devices/41887/7) | 2026-11-28 |

## Skills (third-party, for screen reading)
| Fact | Source | Checked |
|---|---|---|
| Fits: repo's `control-pokeclaw-android-ai-agent` (its manifest sample has extra permissions, take the pattern only), `perf-mobile-energy-efficiency-review`, `control-android-permissions-security` | repo | 2026-11-28 |
| Don't fit: a11y-bridge (serves the screen over HTTP, breaks no-network rule), android-use (adb from a computer), android-accessibility checklists (TalkBack/UI audits) | [a11y-bridge](https://www.skills.sh/site/modelscope.cn/a11y-bridge), [android-use](https://skills.sh/agentiveau/myagentive/android-use), [android-accessibility](https://skills.sh/new-silvermoon/awesome-android-skills/android-accessibility) | 2026-11-28 |

## Other apps
| Fact | Source | Checked |
|---|---|---|
| LiveBridge (appsfolder/livebridge, Flutter + Kotlin, GPL-3.0, 1.2k stars, last commit 2026-11-29): turns notifications into Android 16 Live Updates via a NotificationListenerService + `POST_PROMOTED_NOTIFICATIONS`; detects status (taxi, delivery, food order, weather) with per-language dictionaries; extracts OTPs; per-app filters. "Use Android 16 or newer", so it won't run on his Android 14. Declares INTERNET (README: "Dictionary auto-update"). Kotlin source not read | [GitHub](https://github.com/appsfolder/livebridge), [README](https://raw.githubusercontent.com/appsfolder/livebridge/main/README.md), [manifest](https://raw.githubusercontent.com/appsfolder/livebridge/main/android/app/src/main/AndroidManifest.xml) | 2026-11-30 |

## Cloud session
| Fact | Source | Checked |
|---|---|---|
| Env "companion" setup script installs the Android SDK to /opt/android-sdk, writes local.properties and warms the Gradle cache (failures there don't stop the session) | this repo's session 2026-11-28 | 2026-11-28 |
| Maven Central (both repo.maven.apache.org and repo1.maven.org) can return 429 Too Many Requests on big jars (Robolectric's nativeruntime). Build still works; if tests can't download, push and read the GitHub Actions run, which runs the same tests | this session | 2026-11-28 |
