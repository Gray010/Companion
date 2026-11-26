# Allowed APIs (Phase 1: docs check, 2026-11-26)

Every later phase builds only on what's listed here. "Test on phone" means the docs can't settle it; it gets checked on his S23 Ultra (One UI 6.1, Android 14).

## Brain: on-device model

| What | API / fact | Source |
|---|---|---|
| Runtime | LiteRT-LM, `com.google.ai.edge.litertlm:litertlm-android` (latest seen on Google Maven: **0.20.0**). Apache-2.0. | [LiteRT-LM repo](https://github.com/google-ai-edge/LiteRT-LM), [Kotlin guide](https://github.com/google-ai-edge/LiteRT-LM/blob/main/docs/api/kotlin/getting_started.md), Google Maven group index |
| AAR facts (inspected) | minSdk 24; arm64-v8a native lib about 10.6 MB; AAR's own manifest asks for **no** INTERNET permission | Downloaded `litertlm-android-0.20.0.aar` |
| Load / unload | `Engine(EngineConfig(modelPath = ..., backend = Backend.CPU()))` → `engine.createConversation(ConversationConfig(...))` → `conversation.sendMessage(...)` / `sendMessageAsync(...)`; both `Engine` and `Conversation` are `AutoCloseable` (`close()` / `use {}`). Fits "load on demand, unload after". | Kotlin guide §2-4 |
| Backends | `Backend.CPU()`, `Backend.GPU()` (needs extra manifest entries, see guide), `Backend.NPU(nativeLibraryDir = ...)` | Kotlin guide §2 |
| Tools | Class implementing `ToolSet` with `@Tool(description=)` methods and `@ToolParam(description=)` params (types: String, Int, Boolean, Float, Double, List of these; nullable = optional). Or `OpenApiTool` with a JSON spec + `execute(paramsJsonString)`. Registered via `ConversationConfig(tools = listOf(tool(...)))`. | Kotlin guide §6 |
| Confirm before acting | `ConversationConfig(automaticToolCalling = false)`: the model proposes a call, our code shows the confirm card, then runs it and sends the result back. Use this for calls/messages. | Kotlin guide §6 "Manual Tool Calling" |
| Model | FunctionGemma 270M (`google/functiongemma-270m-it`), tool-capable. Google's "Mobile Actions" recipe fine-tunes it in Colab with Hugging Face TRL and converts to a quantized `.litertlm` file. Reported accuracy on their eval: 58% → 85% after fine-tuning. | [Mobile Actions guide](https://ai.google.dev/gemma/docs/mobile-actions), [FunctionGemma blog](https://blog.google/technology/developers/functiongemma/) |
| Gating | Model downloads on Hugging Face are gated: he must accept Google's Gemma terms with his HF account before Colab can pull it. | [litert-community model card](https://huggingface.co/litert-community/functiongemma-270m-ft-mobile-actions) |

**Not confirmed yet (read in Phase 7, in Colab):** FunctionGemma's exact prompt/tool-call template and the Mobile Actions function list. `ai.google.dev` and `huggingface.co` are blocked from this cloud session; Colab in his browser can reach them.

## Becoming the assistant (replaces Bixby)

| What | API / fact | Source |
|---|---|---|
| Assistant role | `RoleManager.ROLE_ASSISTANT`; ask with `roleManager.createRequestRoleIntent(ROLE_ASSISTANT)`. To qualify, the app needs a `VoiceInteractionService` (with `BIND_VOICE_INTERACTION`) **or** an activity handling `ACTION_ASSIST`. | [RoleManager](https://developer.android.com/reference/android/app/role/RoleManager), [RoleManagerCompat](https://developer.android.com/reference/androidx/core/role/RoleManagerCompat), [Android roles](https://source.android.com/docs/core/permissions/android-roles) |
| Session UI | `VoiceInteractionSessionService` + `VoiceInteractionSession` | [Assistant guide](https://developer.android.com/training/articles/assistant) |
| Side key | Samsung's Side button settings let long-press pick "Digital assistant" instead of Bixby (power menu then moves to the Quick panel / Side + Volume Down). Double-press opens a chosen app. | [Samsung Side button guide](https://www.samsung.com/in/support/mobile-devices/how-to-customise-the-side-button-with-new-features-on-your-galaxy-phone-and-tablet/) |

**Test on phone:** whether One UI 6.1 lists a third-party app under long-press "Digital assistant" (Samsung's page describes newer firmware). Fallback that works regardless: double-press → open Companion.

## Live info (widgets + passive reading only)

| What | API / fact | Source |
|---|---|---|
| Host other apps' widgets | `AppWidgetHost` + `AppWidgetManager.bindAppWidgetIdIfAllowed()`; if false, launch `ACTION_APPWIDGET_BIND` so he allows it (once or always). Manifest: `BIND_APPWIDGET`. | [Build a widget host](https://developer.android.com/develop/ui/views/appwidgets/host), [AppWidgetManager](https://developer.android.com/reference/android/appwidget/AppWidgetManager) |
| Kite widget | Exists on Android: total P&L, today's P&L, invested, current value. Users report it refreshes about hourly and needs an active Kite session. | [Zerodha support](https://support.zerodha.com/category/trading-and-markets/kite-web-and-mobile/kite-mw/articles/how-do-i-add-kite-widgets-on-my-phone) |
| Notifications | `NotificationListenerService` (orders, messages, screener's Telegram alerts) | [NotificationListenerService](https://developer.android.com/reference/android/service/notification/NotificationListenerService) |
| Screen reads | `AccessibilityService`, limited to his chosen apps (`android:packageNames` in its config). Android 14 lets apps mark views as hidden from non-tool accessibility services, so some screens may read blank. | [AccessibilityService](https://developer.android.com/reference/android/accessibilityservice/AccessibilityService), [Esper on Android 14](https://www.esper.io/blog/android-14-accessibility-security-feature) |
| Predicting apps | `UsageStatsManager` (needs `PACKAGE_USAGE_STATS`, granted by him in Settings → Usage access) | [UsageStatsManager](https://developer.android.com/reference/android/app/usage/UsageStatsManager) |

**Test on phone:** whether Amazon (and others he uses) offer a home-screen widget; what Kite/Amazon/WhatsApp screens expose to accessibility.

## Sideload gotchas (Android 14)

- Sideloaded apps are blocked from Accessibility and Notification access until he opens the app's info page → ⋮ → **Allow restricted settings**. The option only appears after he has tried once and seen the "restricted" dialog. ([Kaspersky](https://www.kaspersky.co.in/blog/android-restricted-settings/26735/), [F-Droid issue](https://gitlab.com/fdroid/fdroidclient/-/issues/2680))
- Samsung Auto Blocker may block the install; pause it for the install.

## Surfaces

| What | API / fact | Source |
|---|---|---|
| Floating bubble | Overlay window `TYPE_APPLICATION_OVERLAY`; needs `SYSTEM_ALERT_WINDOW` (he grants "Appear on top") | [WindowManager.LayoutParams](https://developer.android.com/reference/android/view/WindowManager.LayoutParams) |
| Pet widget on Samsung home | Our own app widget (Compose Glance or RemoteViews); animate only while visible | [App widgets overview](https://developer.android.com/develop/ui/views/appwidgets/overview) |

## Doing tasks

| What | API / fact | Source |
|---|---|---|
| Exact reminders | `AlarmManager.setExactAndAllowWhileIdle`. On Android 14, `SCHEDULE_EXACT_ALARM` is **denied by default** for new installs: check `canScheduleExactAlarms()`, else send him to `ACTION_REQUEST_SCHEDULE_EXACT_ALARM`. `USE_EXACT_ALARM` is granted at install but meant for alarm/calendar apps (store-audited; we're sideloaded, so it's an option). | [Exact alarms denied by default](https://developer.android.com/about/versions/14/changes/schedule-exact-alarms), [Schedule alarms](https://developer.android.com/develop/background-work/services/alarms) |
| Timers / alarms / calendar / calls / messages / open apps / settings | Standard intents (`AlarmClock.ACTION_SET_TIMER`, `ACTION_SET_ALARM`, `CalendarContract`, `ACTION_CALL`/`ACTION_DIAL`, `ACTION_SENDTO`, launch intents, `Settings.*` panels). Exact list in Phase 3. | [Common intents](https://developer.android.com/guide/components/intents-common) |

## Don'ts (from this pass)

- Don't let the model run calls/messages directly: use `automaticToolCalling = false` + the confirm card.
- Don't keep the `Engine` open: create on demand, `close()` after.
- Don't assume the side-key long-press works for us on One UI 6.1 until tested.
- Don't add any library whose merged manifest brings INTERNET (CI will fail anyway).
