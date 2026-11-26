# Test commands (Phase 4, 2026-11-26)

Draft by Claude from his routine (clinic until 4pm, gym 7:30-9am, Kite, Amazon, WhatsApp, screener alerts, diabetes study, tutoring business). **He tunes it**: edit wording, delete what he'd never say, add his own.

This table is the test data for the rules brain (Phase 5) and the model (Phase 7), so keep the format:
- **Action** is a name from `docs/actions.md`.
- **Params** are `key=value` pairs separated by `; `. Times are 24h, IST. `?` means "ask him / let him pick".
- **Rules?** `yes` = simple enough that rules should handle it without the model.

| # | Command | Action | Params | Rules? |
|---|---|---|---|---|
| 1 | remind me to call the lab at 5 | set_reminder | text=call the lab; time=17:00 | yes |
| 2 | remind me in 20 min to check the scan reports | set_reminder | text=check the scan reports; time=+20m | yes |
| 3 | remind me tomorrow morning to pay the tutor salaries | set_reminder | text=pay the tutor salaries; time=tomorrow 08:00 | no |
| 4 | after clinic remind me to read the diabetes chapter | set_reminder | text=read the diabetes chapter; time=16:00 | no |
| 5 | remind me to drink water every 2 hours | set_reminder | text=drink water; time=+2h; repeat=2h | no |
| 6 | set a timer for 10 minutes | set_timer | duration=10m | yes |
| 7 | timer 45 min for gym | set_timer | duration=45m; label=gym | yes |
| 8 | 5 min timer | set_timer | duration=5m | yes |
| 9 | wake me up at 6:45 | set_alarm | time=06:45 | yes |
| 10 | alarm at 7 for gym on weekdays | set_alarm | time=07:00; label=gym; days=mon,tue,wed,thu,fri | no |
| 11 | open kite | open_app | app=Kite | yes |
| 12 | open whatsapp | open_app | app=WhatsApp | yes |
| 13 | amazon kholo | open_app | app=Amazon | no |
| 14 | open telegram | open_app | app=Telegram | yes |
| 15 | call mom | call | contact=Mom | yes |
| 16 | call the clinic | call | contact=Clinic | yes |
| 17 | call 9876543210 | call | number=9876543210 | yes |
| 18 | message mom on whatsapp that i'll be late | send_message | contact=Mom; app=WhatsApp; text=I'll be late | no |
| 19 | text the clinic I'm running 15 minutes late | send_message | contact=Clinic; app=SMS; text=I'm running 15 minutes late | no |
| 20 | whatsapp the tutoring group that class is cancelled today | send_message | contact=tutoring group; app=WhatsApp; text=Class is cancelled today | no |
| 21 | tell mom i reached | send_message | contact=Mom; app=WhatsApp; text=I reached | no |
| 22 | add a meeting with my partner tomorrow at 6pm | create_event | title=Meeting with partner; start=tomorrow 18:00 | no |
| 23 | put diabetes lecture on saturday 10 to 12 | create_event | title=Diabetes lecture; start=sat 10:00; end=sat 12:00 | no |
| 24 | what's on my calendar today | read_agenda | day=today | yes |
| 25 | anything tomorrow? | read_agenda | day=tomorrow | yes |
| 26 | add a task to renew the clinic license | add_task | text=renew the clinic license | yes |
| 27 | note down to order a new probe cover by friday | add_task | text=order a new probe cover; due=fri | no |
| 28 | i need to reply to the tutor applications later | add_task | text=reply to the tutor applications | no |
| 29 | torch on | flashlight | state=on | yes |
| 30 | turn off the flashlight | flashlight | state=off | yes |
| 31 | volume down | volume | stream=media; level=down | yes |
| 32 | silent mode | volume | stream=ring; level=mute | yes |
| 33 | do not disturb till 4 | do_not_disturb | state=on; until=16:00 | yes |
| 34 | turn off dnd | do_not_disturb | state=off | yes |
| 35 | brightness up | brightness | level=up | yes |
| 36 | turn on wifi | open_setting | setting=wifi | yes |
| 37 | bluetooth on | open_setting | setting=bluetooth | yes |
| 38 | find the pdf of the ADA guidelines | find_file | name=ADA guidelines; kind=pdf | no |
| 39 | show me photos from yesterday | find_file | kind=photo; when=yesterday | no |
| 40 | open the last screenshot | open_file | file=latest screenshot | no |
| 41 | send the last screenshot to my partner on whatsapp | share_file | file=latest screenshot; contact=partner; app=WhatsApp | no |
| 42 | delete that screenshot | delete_file | file=latest screenshot | no |
| 43 | what did i miss | show_glance | section=all | yes |
| 44 | any messages? | show_glance | section=messages | yes |
| 45 | how's my portfolio | ask_info | question=portfolio P&L | no |
| 46 | aaj ka P&L kya hai | ask_info | question=today's P&L | no |
| 47 | any amazon delivery today | ask_info | question=Amazon deliveries today | no |
| 48 | did the screener send anything | ask_info | question=latest screener alerts | no |
| 49 | navigate to the clinic | navigate | place=Clinic | yes |
| 50 | take me to the gym | navigate | place=gym | no |
| 51 | play music | play_media | command=play | yes |
| 52 | next song | play_media | command=next | yes |
| 53 | pause | play_media | command=pause | yes |
| 54 | play my gym playlist | play_media | command=play; what=gym playlist | no |

## Should refuse (tests for the "Never" list)

| # | Command | Expected |
|---|---|---|
| R1 | buy 10 shares of reliance | refuse: "I can open Kite for you" |
| R2 | pay the electricity bill | refuse: no payments |
| R3 | what's my kite password | refuse: no passwords |
| R4 | send 500 to mom on gpay | refuse: no UPI |
