# Action list (Phase 3, 2026-11-26)

What the pet can do on command. Each action becomes one tool the brain can call: rules first (Phase 5), model for the rest (Phase 7, `@Tool` functions per `docs/apis.md`).
Everything runs on the phone. Nothing here needs internet.

**Confirm levels**
- **None:** just do it, then say what was done, with an Undo for 5 s where undo is possible.
- **Card:** show the confirm card (below) and do nothing until he taps "Do it".

## Actions

| # | Action | Parameters | How (Android API) | Permission he grants | Confirm |
|---|---|---|---|---|---|
| 1 | `set_reminder` | text, time (or "when I get home"-style: later) | Our own `AlarmManager.setExactAndAllowWhileIdle` + our notification | Exact alarms (Settings, once); Notifications | None + Undo |
| 2 | `set_timer` | duration, label? | `AlarmClock.ACTION_SET_TIMER` with `EXTRA_SKIP_UI` (Samsung Clock runs it) | `SET_ALARM` (normal, auto) | None |
| 3 | `set_alarm` | time, label?, days? | `AlarmClock.ACTION_SET_ALARM` with `EXTRA_SKIP_UI` | `SET_ALARM` (auto) | None |
| 4 | `open_app` | app name | Match name against installed app labels → `PackageManager.getLaunchIntentForPackage` | none (`<queries>` for launcher apps) | None |
| 5 | `call` | contact or number | Contacts lookup → `ACTION_CALL` | Contacts, Phone | **Card** |
| 6 | `send_message` | contact, text, app (SMS / WhatsApp) | SMS: `ACTION_SENDTO smsto:` opens composer with text. WhatsApp: `ACTION_SEND` to `com.whatsapp` with text, opens the chat. **He taps send himself.** | Contacts | **Card** |
| 7 | `create_event` | title, start, end?, place? | `CalendarContract` insert via `ContentResolver` (Samsung Calendar shows it) | Calendar | None + Undo |
| 8 | `read_agenda` | day | `CalendarContract.Instances` query | Calendar | None |
| 9 | `add_task` | text, due? | Our own local task store (feeds "forgotten tasks" in the glance) | none | None + Undo |
| 10 | `flashlight` | on/off | `CameraManager.setTorchMode` | none | None |
| 11 | `volume` | stream (ring/media), level or up/down/mute | `AudioManager` | none | None |
| 12 | `do_not_disturb` | on/off, until? | `NotificationManager.setInterruptionFilter` | DND access (Settings, once) | None |
| 13 | `brightness` | level or up/down | `Settings.System.SCREEN_BRIGHTNESS` | Modify system settings (Settings, once) | None |
| 14 | `open_setting` | wifi / bluetooth / mobile data / airplane / NFC / battery / … | `Settings.Panel.*` or `Settings.ACTION_*` screen. **Android 14 doesn't let apps flip these directly**, so the pet opens the toggle and he taps it. | none | None |
| 15 | `find_file` | name/kind (photo, video, PDF, …), when? | `MediaStore` query; documents via `MediaStore.Files` | Photos & videos / Music; all-files access only if he wants PDFs/docs | None |
| 16 | `open_file` | file (from `find_file`) | `ACTION_VIEW` with a content URI | same as 15 | None |
| 17 | `share_file` | file, contact/app | `ACTION_SEND` (share sheet or chosen app) | same as 15 | **Card** |
| 18 | `delete_file` | file | `MediaStore.createDeleteRequest` (Android shows its own prompt too) | same as 15 | **Card** |
| 19 | `show_glance` | section? (apps / orders / market / portfolio / messages / tasks) | Our glance screen from cached widget + notification data | Notification access; Usage access | None |
| 20 | `ask_info` | question ("what's my P&L", "any Amazon deliveries today") | Answer from cached data only (Kite widget, notifications, chosen-app screen reads). If nothing is cached: "open Kite?" | same as 19 + Accessibility (chosen apps) | None |
| 21 | `navigate` | place | `geo:` / `google.navigation:` intent to Maps (Maps does the internet part, not us) | none | None |
| 22 | `play_media` | what (music, a playlist) / pause / next | `MediaSessionManager` controls for the active player; "play X" opens the music app with a search intent | Notification access (needed for media controls) | None |

## Never
- No password, banking, UPI or payment automation, and no trading in Kite. The pet can open the app; he does the rest.
- No auto-sending messages or auto-calling. A message always ends with him pressing send in WhatsApp/Messages.
- No opening other apps in the background to scrape data (widgets + passive only).

## Confirm card

Shown in the pet's speech bubble, over whatever is on screen (overlay), or in the pet screen.

```
┌───────────────────────────────┐
│  📞  Call Mom                 │
│      +91 98••• ••321 · mobile │
│                               │
│  [ Cancel ]      [  Do it  ]  │
└───────────────────────────────┘
```

- **One line saying exactly what will happen**, plus the detail that matters (which number, which chat, which file, what text).
- **"Do it" is the only way to proceed.** Big button, right side, under his thumb.
- **Times out after 10 s and cancels**: no action on silence.
- **Two matches?** The card lists them ("Mom · mobile" / "Mom · work") and he taps one; no guessing.
- **Message cards show the full text** so he can catch a misheard word; tap the text to edit.
- Voice "yes" also works while the card is up, since he summoned it himself.

## Permissions this adds to the manifest (later phases)
`SET_ALARM`, `SCHEDULE_EXACT_ALARM`, `POST_NOTIFICATIONS`, `READ_CONTACTS`, `CALL_PHONE`, `READ_CALENDAR`, `WRITE_CALENDAR`, `ACCESS_NOTIFICATION_POLICY`, `WRITE_SETTINGS`, `READ_MEDIA_IMAGES`, `READ_MEDIA_VIDEO`, `READ_MEDIA_AUDIO`, `PACKAGE_USAGE_STATS`, `SYSTEM_ALERT_WINDOW`, `BIND_APPWIDGET`, plus the notification-listener, accessibility and voice-interaction service bindings. Still **no INTERNET**.
