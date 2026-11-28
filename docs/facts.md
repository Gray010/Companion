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

## Android
| Fact | Source | Checked |
|---|---|---|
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

## Cloud session
| Fact | Source | Checked |
|---|---|---|
| Env "companion" setup script installs the Android SDK to /opt/android-sdk, writes local.properties and warms the Gradle cache (failures there don't stop the session) | this repo's session 2026-11-28 | 2026-11-28 |
| Maven Central (both repo.maven.apache.org and repo1.maven.org) can return 429 Too Many Requests on big jars (Robolectric's nativeruntime). Build still works; if tests can't download, push and read the GitHub Actions run, which runs the same tests | this session | 2026-11-28 |
