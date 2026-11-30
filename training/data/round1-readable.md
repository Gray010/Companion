# Training commands (round 1)

Readable copy of `training/data/round1.jsonl` (464 examples), grouped by action. Line # = line in the JSONL file.
Tell Claude what to delete, change or add; the JSONL stays the real training file.

## set_reminder (81)

| # | Command | Params |
|---|---|---|
| 1 | remind me to call the radiology rep at 3 | text=call the radiology rep; time=15:00 |
| 2 | remind me at 6 to pick up groceries | text=pick up groceries; time=18:00 |
| 3 | remind me to send the invoice at 4:30 | text=send the invoice; time=16:30 |
| 4 | remind me at 10:15 am to check the OPD list | text=check the OPD list; time=10:15 |
| 5 | remind me at 9 pm to revise insulin regimens | text=revise insulin regimens; time=21:00 |
| 6 | reminder at 11pm take my meds | text=take my meds; time=23:00 |
| 7 | in 30 minutes remind me to check the oven | text=check the oven; time=+30m |
| 8 | remind me in an hour to call the accountant | text=call the accountant; time=+1h |
| 9 | remind me in 2 hours to stretch | text=stretch; time=+2h |
| 10 | ping me in 15 mins about the doppler report | text=the doppler report; time=+15m |
| 11 | remind me in 45 min to leave for the bank | text=leave for the bank; time=+45m |
| 12 | remind me in 5 minutes to reply to Rahul | text=reply to Rahul; time=+5m |
| 13 | remind me tomorrow at 10 to book the car service | text=book the car service; time=tomorrow 10:00 |
| 14 | remind me tomorrow evening to call dad | text=call dad; time=tomorrow 18:00 |
| 15 | tomorrow morning remind me to carry the gym bag | text=carry the gym bag; time=tomorrow 07:00 |
| 16 | remind me tonight to charge the watch | text=charge the watch; time=21:00 |
| 17 | remind me this evening to check the screener alerts | text=check the screener alerts; time=18:00 |
| 18 | remind me after gym to drink a protein shake | text=drink a protein shake; time=09:00 |
| 19 | once clinic is over remind me to call the tutors | text=call the tutors; time=16:00 |
| 20 | at lunch remind me to pay the maid | text=pay the maid; time=13:00 |
| 21 | remind me this afternoon to sign the reports | text=sign the reports; time=14:00 |
| 22 | remind me on friday at 5 to plan the weekend batch | text=plan the weekend batch; time=fri 17:00 |
| 23 | monday 9am remind me about the fee collection | text=the fee collection; time=mon 09:00 |
| 24 | remind me every hour to stand up | text=stand up; time=+1h; repeat=1h |
| 25 | remind me daily at 10 pm to check sugar log | text=check sugar log; time=22:00; repeat=daily |
| 26 | every 3 hours remind me to rest my eyes | text=rest my eyes; time=+3h; repeat=3h |
| 27 | don't let me forget to renew the car insurance, remind me at 7 | text=renew the car insurance; time=19:00 |
| 28 | set a reminder for 2pm, ultrasound machine service call | text=ultrasound machine service call; time=14:00 |
| 29 | reminder: check the kite order at 3:15 | text=check the kite order; time=15:15 |
| 30 | remind me at 1 to eat lunch | text=eat lunch; time=13:00 |
| 31 | remind me at 8:30 pm to prep tomorrow's class notes | text=prep tomorrow's class notes; time=20:30 |
| 32 | yo remind me in 10 to check the parcel | text=check the parcel; time=+10m |
| 33 | remind me abt the electricity bill at 6pm | text=the electricity bill; time=18:00 |
| 34 | rmd me to buy milk at 7 | text=buy milk; time=19:00 |
| 35 | remind me to email the hospital admin tomorrow at 11 am | text=email the hospital admin; time=tomorrow 11:00 |
| 36 | remind me saturday at 10 to update the tutor schedule | text=update the tutor schedule; time=sat 10:00 |
| 37 | remind me in 90 minutes to switch off the geyser | text=switch off the geyser; time=+90m |
| 38 | remind me to check my HbA1c notes at 5:45 | text=check my HbA1c notes; time=17:45 |
| 39 | remind me to water the plants tomorrow | text=water the plants; time=tomorrow 08:00 |
| 40 | remind me at noon to call the lab | text=call the lab; time=12:00 |
| 41 | 5 baje yaad dila dena lab ko call karna hai | text=lab ko call karna; time=17:00 |
| 42 | mujhe 20 min baad yaad dilana chai banani hai | text=chai banani hai; time=+20m |
| 43 | kal subah yaad dilana gym bag rakhna hai | text=gym bag rakhna; time=tomorrow 07:00 |
| 44 | raat ko 10 baje remind karna dawai leni hai | text=dawai leni hai; time=22:00 |
| 45 | ek ghante baad remind kar dena mom ko call karna | text=mom ko call karna; time=+1h |
| 46 | clinic ke baad yaad dilana bank jaana hai | text=bank jaana hai; time=16:00 |
| 47 | shaam ko yaad dila dena tutors ki salary bhejni hai | text=tutors ki salary bhejni hai; time=18:00 |
| 48 | remind kar 3 baje report sign karni hai | text=report sign karni hai; time=15:00 |
| 49 | aadhe ghante mein yaad dilana parcel check karna | text=parcel check karna; time=+30m |
| 50 | kal 11 baje remind karna insurance renew karna hai | text=insurance renew karna hai; time=tomorrow 11:00 |
| 51 | har 2 ghante mein paani peene ka reminder laga do | text=paani peena; time=+2h; repeat=2h |
| 52 | bhai 15 min mein yaad dilana meeting join karni hai | text=meeting join karni hai; time=+15m |
| 53 | gym ke baad yaad dila dena eggs lene hai | text=eggs lene hai; time=09:00 |
| 54 | saturday 10 baje remind karna batch plan banana hai | text=batch plan banana hai; time=sat 10:00 |
| 55 | roz raat 10 baje sugar log check karne ka reminder | text=sugar log check karna; time=22:00; repeat=daily |
| 56 | dopahar 2 baje yaad dilana courier bhejna hai | text=courier bhejna hai; time=14:00 |
| 261 | remind lab 5 | text=lab; time=17:00 |
| 262 | remind gst 4 | text=gst; time=16:00 |
| 263 | remind meds 10pm | text=meds; time=22:00 |
| 264 | remind tutors 6:30 | text=tutors; time=18:30 |
| 265 | remind water 2h | text=water; time=+2h |
| 266 | remind oven 20m | text=oven; time=+20m |
| 267 | remind parcel 1h | text=parcel; time=+1h |
| 268 | remind bank tmrw 11 | text=bank; time=tomorrow 11:00 |
| 269 | remind insurance tomorrow | text=insurance; time=tomorrow 08:00 |
| 270 | remind fees mon 9 | text=fees; time=mon 09:00 |
| 271 | remind shake after gym | text=shake; time=09:00 |
| 272 | remind dad after clinic | text=dad; time=16:00 |
| 273 | remind reports 3:15 | text=reports; time=15:15 |
| 274 | remind call rahul 7 | text=call rahul; time=19:00 |
| 275 | remind stretch every 1h | text=stretch; time=+1h; repeat=1h |
| 276 | remind sugar log daily 10pm | text=sugar log; time=22:00; repeat=daily |
| 277 | reminder milk 7 | text=milk; time=19:00 |
| 278 | rem chai 15m | text=chai; time=+15m |
| 279 | remind tonight charge watch | text=charge watch; time=21:00 |
| 280 | remind lunch | text=lunch; time=13:00 |
| 281 | yaad lab 5 | text=lab; time=17:00 |
| 282 | yaad dawai raat 10 | text=dawai; time=22:00 |
| 283 | remind salary kal | text=salary; time=tomorrow 08:00 |
| 284 | remind bank shaam | text=bank; time=18:00 |
| 285 | remind paani har 2 ghante | text=paani; time=+2h; repeat=2h |

## set_timer (54)

| # | Command | Params |
|---|---|---|
| 57 | start a timer for 15 minutes | duration=15m |
| 58 | timer 20 min | duration=20m |
| 59 | set timer 1 hour | duration=1h |
| 60 | 30 second timer | duration=30s |
| 61 | timer for 90 seconds | duration=90s |
| 62 | set a 3 minute timer for the plank | duration=3m; label=plank |
| 63 | start a 25 minute study timer | duration=25m; label=study |
| 64 | timer for an hour and a half | duration=90m |
| 65 | set a timer for 2 hours | duration=2h |
| 66 | 8 minute timer for the eggs | duration=8m; label=eggs |
| 67 | timer 12 mins | duration=12m |
| 68 | countdown 40 minutes | duration=40m |
| 69 | set a half hour timer | duration=30m |
| 70 | start a 2 min rest timer | duration=2m; label=rest |
| 71 | timer for 50 minutes, class | duration=50m; label=class |
| 72 | set a 60 sec timer | duration=60s |
| 73 | pomodoro 25 | duration=25m; label=pomodoro |
| 74 | set timer 4 minutes for tea | duration=4m; label=tea |
| 75 | start timer 35 min cardio | duration=35m; label=cardio |
| 76 | timer for 7 minutes please | duration=7m |
| 77 | can you set a timer for 18 mins | duration=18m |
| 78 | 1 min timer | duration=1m |
| 79 | timer 3 hours for the slow cooker | duration=3h; label=slow cooker |
| 80 | set a timer for 45 seconds | duration=45s |
| 81 | start a 15 min nap timer | duration=15m; label=nap |
| 82 | 10 minute timer for reading | duration=10m; label=reading |
| 83 | 10 minute ka timer laga do | duration=10m |
| 84 | 5 min ka timer lagao | duration=5m |
| 85 | aadhe ghante ka timer | duration=30m |
| 86 | ek ghante ka timer set kar | duration=1h |
| 87 | chai ke liye 4 minute ka timer | duration=4m; label=chai |
| 88 | padhai ke liye 40 min ka timer laga | duration=40m; label=padhai |
| 89 | 30 second ka timer chalu karo | duration=30s |
| 90 | 2 minute ka rest timer | duration=2m; label=rest |
| 91 | dedh ghante ka timer lagao | duration=90m |
| 92 | timer laga 20 minute | duration=20m |
| 93 | anda ubalne ke liye 8 min ka timer | duration=8m; label=anda |
| 94 | do ghante ka timer | duration=2h |
| 286 | timer 10 | duration=10m |
| 287 | timer 5 | duration=5m |
| 288 | timer 25 | duration=25m |
| 289 | timer 1h | duration=1h |
| 290 | timer 30s | duration=30s |
| 291 | timer 90s | duration=90s |
| 292 | timer 2 min | duration=2m |
| 293 | timer 45 gym | duration=45m; label=gym |
| 294 | timer 8 eggs | duration=8m; label=eggs |
| 295 | timer 3 plank | duration=3m; label=plank |
| 296 | timer 1.5h | duration=90m |
| 297 | timer 40 study | duration=40m; label=study |
| 298 | timer 4 chai | duration=4m; label=chai |
| 299 | t 15 | duration=15m |
| 300 | timer aadha ghanta | duration=30m |
| 301 | timer dedh ghanta | duration=90m |

## set_alarm (48)

| # | Command | Params |
|---|---|---|
| 95 | set an alarm for 5:30 | time=05:30 |
| 96 | wake me at 6 | time=06:00 |
| 97 | alarm 6:15 am | time=06:15 |
| 98 | set alarm for 7 | time=07:00 |
| 99 | wake me up at 5 tomorrow | time=05:00 |
| 100 | alarm for 4:45 pm | time=16:45 |
| 101 | set an alarm at 2 pm for the nap | time=14:00; label=nap |
| 102 | alarm at 6:40 labelled gym | time=06:40; label=gym |
| 103 | set a 7:30 alarm | time=07:30 |
| 104 | wake me up at 6 every weekday | time=06:00; days=mon,tue,wed,thu,fri |
| 105 | alarm 8 am on weekends | time=08:00; days=sat,sun |
| 106 | set an alarm for 5:50 every day | time=05:50; days=mon,tue,wed,thu,fri,sat,sun |
| 107 | alarm at 9 pm for the class | time=21:00; label=class |
| 108 | set alarm 10:30 pm sleep | time=22:30; label=sleep |
| 109 | wake me up at quarter to 6 | time=05:45 |
| 110 | alarm at half past 6 | time=06:30 |
| 111 | wake me at 6:20 on monday wednesday friday | time=06:20; days=mon,wed,fri |
| 112 | set an alarm for 3:45 pm, clinic rounds | time=15:45; label=clinic rounds |
| 113 | set my alarm to 5:15 | time=05:15 |
| 114 | alarm for 7:05 | time=07:05 |
| 115 | need an alarm at 6:10 tomorrow | time=06:10 |
| 116 | alarm 12 noon | time=12:00 |
| 117 | set an alarm at midnight | time=00:00 |
| 118 | wake me up at 4:30 for the flight | time=04:30; label=flight |
| 119 | alarm at 7 on tuesday and thursday for gym | time=07:00; label=gym; days=tue,thu |
| 120 | subah 6 baje uthana | time=06:00 |
| 121 | 5:30 ka alarm laga do | time=05:30 |
| 122 | kal subah 7 baje ka alarm | time=07:00 |
| 123 | 6:45 pe alarm lagao gym ke liye | time=06:45; label=gym |
| 124 | roz subah 6 baje ka alarm set karo | time=06:00; days=mon,tue,wed,thu,fri,sat,sun |
| 125 | dopahar 3 baje ka alarm | time=15:00 |
| 126 | raat 11 baje alarm laga | time=23:00 |
| 127 | sunday ko 8 baje uthana | time=08:00; days=sun |
| 128 | weekdays pe 6:15 ka alarm | time=06:15; days=mon,tue,wed,thu,fri |
| 129 | saade 5 baje ka alarm | time=05:30 |
| 130 | pone 7 ka alarm lagao | time=06:45 |
| 302 | alarm 6 | time=06:00 |
| 303 | alarm 5:30 | time=05:30 |
| 304 | alarm 6:45 gym | time=06:45; label=gym |
| 305 | alarm 7 weekdays | time=07:00; days=mon,tue,wed,thu,fri |
| 306 | alarm 8 weekends | time=08:00; days=sat,sun |
| 307 | alarm 2pm nap | time=14:00; label=nap |
| 308 | alarm 4:30 | time=04:30 |
| 309 | alarm 6:15 daily | time=06:15; days=mon,tue,wed,thu,fri,sat,sun |
| 310 | alarm 10:30pm | time=22:30 |
| 311 | alarm 5:50 | time=05:50 |
| 312 | alarm subah 6 | time=06:00 |
| 313 | alarm roz 6 | time=06:00; days=mon,tue,wed,thu,fri,sat,sun |

## open_app (58)

| # | Command | Params |
|---|---|---|
| 131 | open zerodha kite | app=Kite |
| 132 | launch amazon | app=Amazon |
| 133 | open youtube | app=YouTube |
| 134 | open gmail | app=Gmail |
| 135 | open the camera | app=Camera |
| 136 | start spotify | app=Spotify |
| 137 | open chrome | app=Chrome |
| 138 | calculator | app=Calculator |
| 139 | open google maps | app=Maps |
| 140 | open my gallery | app=Gallery |
| 141 | open instagram | app=Instagram |
| 142 | open samsung health | app=Samsung Health |
| 143 | open whatsapp business | app=WhatsApp Business |
| 144 | open my files | app=My Files |
| 145 | open the clock app | app=Clock |
| 146 | open samsung notes | app=Samsung Notes |
| 147 | launch the calendar | app=Calendar |
| 148 | take me to kite | app=Kite |
| 149 | pull up telegram | app=Telegram |
| 150 | open the play store | app=Play Store |
| 151 | open messages | app=Messages |
| 152 | open phone | app=Phone |
| 153 | open contacts | app=Contacts |
| 154 | i wanna check kite | app=Kite |
| 155 | kite kholo | app=Kite |
| 156 | whatsapp khol | app=WhatsApp |
| 157 | youtube chala do | app=YouTube |
| 158 | camera kholo jaldi | app=Camera |
| 159 | telegram khol do | app=Telegram |
| 160 | gmail open karo | app=Gmail |
| 161 | gallery dikhao | app=Gallery |
| 162 | calculator khol | app=Calculator |
| 163 | spotify chalao | app=Spotify |
| 164 | amazon wala app kholo | app=Amazon |
| 314 | kite | app=Kite |
| 315 | whatsapp | app=WhatsApp |
| 316 | amazon | app=Amazon |
| 317 | telegram | app=Telegram |
| 318 | gmail | app=Gmail |
| 319 | yt | app=YouTube |
| 320 | youtube | app=YouTube |
| 321 | camera | app=Camera |
| 322 | cam | app=Camera |
| 323 | spotify | app=Spotify |
| 324 | chrome | app=Chrome |
| 325 | calc | app=Calculator |
| 326 | maps | app=Maps |
| 327 | gallery | app=Gallery |
| 328 | insta | app=Instagram |
| 329 | health | app=Samsung Health |
| 330 | notes | app=Samsung Notes |
| 331 | files | app=My Files |
| 332 | play store | app=Play Store |
| 333 | wa business | app=WhatsApp Business |
| 334 | zerodha | app=Kite |
| 335 | open amazon | app=Amazon |
| 336 | calendar | app=Calendar |
| 337 | clock | app=Clock |

## call (33)

| # | Command | Params |
|---|---|---|
| 165 | call dad | contact=Dad |
| 166 | phone my partner | contact=partner |
| 167 | ring Rahul | contact=Rahul |
| 168 | call the lab | contact=Lab |
| 169 | dial 9123456780 | number=9123456780 |
| 170 | call +91 98765 12345 | number=+919876512345 |
| 171 | give mom a call | contact=Mom |
| 172 | call the accountant | contact=accountant |
| 173 | call my wife | contact=wife |
| 174 | call the hospital reception | contact=hospital reception |
| 175 | can you call Priya | contact=Priya |
| 176 | call 022 2345 6789 | number=02223456789 |
| 177 | call the gym | contact=Gym |
| 178 | call my brother | contact=brother |
| 179 | get the tutoring office on the phone | contact=tutoring office |
| 180 | mummy ko call karo | contact=Mom |
| 181 | papa ko phone lagao | contact=Dad |
| 182 | Rahul ko call kar | contact=Rahul |
| 183 | lab wale ko phone karo | contact=Lab |
| 184 | partner ko call lagao | contact=partner |
| 185 | 9988776655 pe call karo | number=9988776655 |
| 186 | bhai ko call kar do | contact=brother |
| 187 | clinic pe phone lagao | contact=Clinic |
| 361 | call rahul | contact=Rahul |
| 362 | call lab | contact=Lab |
| 363 | call partner | contact=partner |
| 364 | call mummy | contact=Mom |
| 365 | call papa | contact=Dad |
| 366 | call priya | contact=Priya |
| 367 | call clinic | contact=Clinic |
| 368 | call 9123456780 | number=9123456780 |
| 369 | ring mom | contact=Mom |
| 370 | call gym | contact=Gym |

## send_message (46)

| # | Command | Params |
|---|---|---|
| 188 | whatsapp dad that i'm on my way | contact=Dad; app=WhatsApp; text=I'm on my way |
| 189 | message my partner on whatsapp: running late, start without me | contact=partner; app=WhatsApp; text=Running late, start without me |
| 190 | text Rahul ok see you at 7 | contact=Rahul; app=SMS; text=Ok, see you at 7 |
| 191 | send an sms to the lab asking if the reports are ready | contact=Lab; app=SMS; text=Are the reports ready? |
| 192 | tell my wife i'll be home by 8 | contact=wife; app=WhatsApp; text=I'll be home by 8 |
| 193 | whatsapp the tutors group that tomorrow's class starts at 5 | contact=tutors group; app=WhatsApp; text=Tomorrow's class starts at 5 |
| 194 | message priya happy birthday! | contact=Priya; app=WhatsApp; text=Happy birthday! |
| 195 | tell the accountant i've sent the documents | contact=accountant; app=WhatsApp; text=I've sent the documents |
| 196 | send mom a message saying call me when free | contact=Mom; app=WhatsApp; text=Call me when free |
| 197 | sms the clinic reception that i'll reach by 10 | contact=clinic reception; app=SMS; text=I'll reach by 10 |
| 198 | whatsapp my brother did you book the tickets? | contact=brother; app=WhatsApp; text=Did you book the tickets? |
| 199 | reply to partner on whatsapp sounds good | contact=partner; app=WhatsApp; text=Sounds good |
| 200 | let dad know i reached the clinic | contact=Dad; app=WhatsApp; text=I reached the clinic |
| 201 | text the gym trainer that i'll skip today | contact=gym trainer; app=SMS; text=I'll skip today |
| 202 | whatsapp Rahul send me the screener file | contact=Rahul; app=WhatsApp; text=Send me the screener file |
| 203 | mummy ko whatsapp karo ki main 9 baje aaunga | contact=Mom; app=WhatsApp; text=Main 9 baje aaunga |
| 204 | papa ko message bhejo ki pahunch gaya | contact=Dad; app=WhatsApp; text=Pahunch gaya |
| 205 | Rahul ko bol do ki kal milte hai | contact=Rahul; app=WhatsApp; text=Kal milte hai |
| 206 | partner ko whatsapp kar do ki meeting 6 baje hai | contact=partner; app=WhatsApp; text=Meeting 6 baje hai |
| 207 | tutors group mein bhejo aaj class nahi hogi | contact=tutors group; app=WhatsApp; text=Aaj class nahi hogi |
| 208 | lab ko sms karo reports bhej do | contact=Lab; app=SMS; text=Reports bhej do |
| 209 | bhai ko bolo ghar aate time doodh le aaye | contact=brother; app=WhatsApp; text=Ghar aate time doodh le aana |
| 210 | wife ko message karo 10 min mein pahunch raha hoon | contact=wife; app=WhatsApp; text=10 min mein pahunch raha hoon |
| 338 | mom | contact=Mom; app=WhatsApp |
| 339 | dad | contact=Dad; app=WhatsApp |
| 340 | rahul | contact=Rahul; app=WhatsApp |
| 341 | partner | contact=partner; app=WhatsApp |
| 342 | mummy | contact=Mom; app=WhatsApp |
| 343 | papa | contact=Dad; app=WhatsApp |
| 344 | priya | contact=Priya; app=WhatsApp |
| 345 | tutors group | contact=tutors group; app=WhatsApp |
| 346 | wa mom | contact=Mom; app=WhatsApp |
| 347 | wa rahul | contact=Rahul; app=WhatsApp |
| 348 | msg mom late | contact=Mom; app=WhatsApp; text=Late |
| 349 | msg dad reached | contact=Dad; app=WhatsApp; text=Reached |
| 350 | msg rahul ok 7 | contact=Rahul; app=WhatsApp; text=Ok 7 |
| 351 | msg partner on my way | contact=partner; app=WhatsApp; text=On my way |
| 352 | msg tutors group no class today | contact=tutors group; app=WhatsApp; text=No class today |
| 353 | msg mom call me | contact=Mom; app=WhatsApp; text=Call me |
| 354 | msg priya happy bday | contact=Priya; app=WhatsApp; text=Happy bday |
| 355 | msg mummy 9 baje aaunga | contact=Mom; app=WhatsApp; text=9 baje aaunga |
| 356 | msg papa pahunch gaya | contact=Dad; app=WhatsApp; text=Pahunch gaya |
| 357 | wa rahul kal milte | contact=Rahul; app=WhatsApp; text=Kal milte |
| 358 | sms lab reports ready? | contact=Lab; app=SMS; text=Reports ready? |
| 359 | sms clinic 10 min late | contact=Clinic; app=SMS; text=10 min late |
| 360 | text rahul coming | contact=Rahul; app=SMS; text=Coming |

## create_event (27)

| # | Command | Params |
|---|---|---|
| 211 | schedule a call with the accountant friday at 4 | title=Call with accountant; start=fri 16:00 |
| 212 | add dentist appointment tomorrow at 5:30 pm | title=Dentist appointment; start=tomorrow 17:30 |
| 213 | put a tutors meeting on monday 6 to 7 pm | title=Tutors meeting; start=mon 18:00; end=mon 19:00 |
| 214 | add CME webinar on sunday at 11 | title=CME webinar; start=sun 11:00 |
| 215 | block 5 to 6 today for study | title=Study; start=17:00; end=18:00 |
| 216 | create an event dinner with Rahul at 8:30 pm at Toit | title=Dinner with Rahul; start=20:30; place=Toit |
| 217 | calendar: parent teacher meeting thursday 4:30 | title=Parent teacher meeting; start=thu 16:30 |
| 218 | add diabetes course exam on saturday 9 am to 12 pm | title=Diabetes course exam; start=sat 09:00; end=sat 12:00 |
| 219 | schedule demo class tomorrow 5 pm at the centre | title=Demo class; start=tomorrow 17:00; place=the centre |
| 220 | add car service on wednesday at 10 am | title=Car service; start=wed 10:00 |
| 221 | put lunch with mom on sunday 1 pm | title=Lunch with mom; start=sun 13:00 |
| 222 | new event: zoom with the partner at 7 tonight | title=Zoom with partner; start=19:00 |
| 223 | add hospital duty friday 8 pm to saturday 8 am | title=Hospital duty; start=fri 20:00; end=sat 08:00 |
| 224 | kal 6 baje partner ke saath meeting daal do | title=Meeting with partner; start=tomorrow 18:00 |
| 225 | sunday 11 baje webinar calendar mein daalo | title=Webinar; start=sun 11:00 |
| 226 | monday ko 5 se 6 tutors ki meeting add karo | title=Tutors meeting; start=mon 17:00; end=mon 18:00 |
| 227 | aaj shaam 7 baje dinner Rahul ke saath add kar | title=Dinner with Rahul; start=19:00 |
| 228 | saturday subah 10 baje exam hai calendar mein daal | title=Exam; start=sat 10:00 |
| 229 | kal dopahar 2 baje bank ka kaam calendar mein | title=Bank ka kaam; start=tomorrow 14:00 |
| 371 | event dentist tmrw 5:30 | title=Dentist; start=tomorrow 17:30 |
| 372 | event tutors meet mon 6-7 | title=Tutors meet; start=mon 18:00; end=mon 19:00 |
| 373 | event webinar sun 11 | title=Webinar; start=sun 11:00 |
| 374 | event dinner rahul 8:30 | title=Dinner Rahul; start=20:30 |
| 375 | event exam sat 9-12 | title=Exam; start=sat 09:00; end=sat 12:00 |
| 376 | cal car service wed 10 | title=Car service; start=wed 10:00 |
| 377 | event meeting partner kal 6 | title=Meeting partner; start=tomorrow 18:00 |
| 378 | event demo class fri 5 | title=Demo class; start=fri 17:00 |

## read_agenda (23)

| # | Command | Params |
|---|---|---|
| 230 | what do i have tomorrow | day=tomorrow |
| 231 | what's my schedule today | day=today |
| 232 | am i free on saturday | day=sat |
| 233 | any meetings on monday? | day=mon |
| 234 | show my calendar for friday | day=fri |
| 235 | what's planned for today | day=today |
| 236 | do i have anything on sunday | day=sun |
| 237 | what's next on my calendar | day=today |
| 238 | how busy am i tomorrow | day=tomorrow |
| 239 | wednesday's agenda | day=wed |
| 240 | aaj kya kya hai | day=today |
| 241 | kal ka schedule batao | day=tomorrow |
| 242 | saturday ko kuch hai kya | day=sat |
| 243 | aaj calendar mein kya hai | day=today |
| 379 | agenda | day=today |
| 380 | today | day=today |
| 381 | tomorrow | day=tomorrow |
| 382 | agenda tmrw | day=tomorrow |
| 383 | agenda sat | day=sat |
| 384 | agenda mon | day=mon |
| 385 | schedule | day=today |
| 386 | kal ka plan | day=tomorrow |
| 387 | aaj | day=today |

## add_task (26)

| # | Command | Params |
|---|---|---|
| 244 | add to my list buy printer ink | text=buy printer ink |
| 245 | todo: update the fee sheet | text=update the fee sheet |
| 246 | add a task file the GST return by monday | text=file the GST return; due=mon |
| 247 | i have to read the ADA chapter on CGM | text=read the ADA chapter on CGM |
| 248 | put fix the clinic printer on my todo | text=fix the clinic printer |
| 249 | add task call the AC guy tomorrow | text=call the AC guy; due=tomorrow |
| 250 | note: hire a new physics tutor | text=hire a new physics tutor |
| 251 | don't forget to review the screener code this week | text=review the screener code; due=sun |
| 252 | add buy a new gel bottle for the probe today | text=buy a new gel bottle for the probe; due=today |
| 253 | add to tasks send rent agreement copy | text=send rent agreement copy |
| 254 | i should prepare the quiz for thursday batch | text=prepare the quiz for thursday batch; due=thu |
| 255 | remember to return the library book | text=return the library book |
| 256 | todo list mein daal do printer theek karwana | text=printer theek karwana |
| 257 | task add karo kal tak fee sheet update karni hai | text=fee sheet update karni hai; due=tomorrow |
| 258 | likh lo naya tutor hire karna hai | text=naya tutor hire karna hai |
| 259 | mujhe CGM wala chapter padhna hai, list mein daal | text=CGM wala chapter padhna hai |
| 260 | friday tak GST file karna hai note kar lo | text=GST file karna hai; due=fri |
| 388 | task printer ink | text=printer ink |
| 389 | task gst mon | text=gst; due=mon |
| 390 | task hire physics tutor | text=hire physics tutor |
| 391 | todo fee sheet tmrw | text=fee sheet; due=tomorrow |
| 392 | todo library book | text=library book |
| 393 | task quiz thu | text=quiz; due=thu |
| 394 | task ac guy | text=ac guy |
| 395 | todo cgm chapter | text=cgm chapter |
| 396 | task probe gel today | text=probe gel; due=today |

## flashlight (7)

| # | Command | Params |
|---|---|---|
| 397 | torch | state=toggle |
| 398 | flashlight | state=toggle |
| 399 | torch off | state=off |
| 400 | light on | state=on |
| 401 | flash off | state=off |
| 402 | torch band | state=off |
| 403 | torch jala | state=on |

## volume (11)

| # | Command | Params |
|---|---|---|
| 404 | vol up | stream=media; level=up |
| 405 | vol down | stream=media; level=down |
| 406 | volume max | stream=media; level=max |
| 407 | vol 50 | stream=media; level=50 |
| 408 | mute | stream=media; level=mute |
| 409 | silent | stream=ring; level=mute |
| 410 | ring up | stream=ring; level=up |
| 411 | ringer max | stream=ring; level=max |
| 412 | ringer 30 | stream=ring; level=30 |
| 413 | awaaz kam | stream=media; level=down |
| 414 | awaaz badha | stream=media; level=up |

## do_not_disturb (8)

| # | Command | Params |
|---|---|---|
| 415 | dnd | state=toggle |
| 416 | dnd on | state=on |
| 417 | dnd off | state=off |
| 418 | dnd 1h | state=on; until=+1h |
| 419 | dnd till 4 | state=on; until=16:00 |
| 420 | dnd 30m | state=on; until=+30m |
| 421 | dnd till 9 | state=on; until=09:00 |
| 422 | disturb mat karo | state=on |

## brightness (7)

| # | Command | Params |
|---|---|---|
| 423 | bright up | level=up |
| 424 | bright down | level=down |
| 425 | brightness max | level=max |
| 426 | brightness 40 | level=40 |
| 427 | dim | level=down |
| 428 | brighter | level=up |
| 429 | bright min | level=min |

## open_setting (14)

| # | Command | Params |
|---|---|---|
| 430 | wifi | setting=wifi |
| 431 | bt | setting=bluetooth |
| 432 | bluetooth | setting=bluetooth |
| 433 | data | setting=mobile data |
| 434 | mobile data off | setting=mobile data |
| 435 | airplane | setting=airplane |
| 436 | flight mode | setting=airplane |
| 437 | hotspot | setting=hotspot |
| 438 | nfc | setting=nfc |
| 439 | battery | setting=battery |
| 440 | location | setting=location |
| 441 | gps off | setting=location |
| 442 | storage | setting=storage |
| 443 | wifi band karo | setting=wifi |

## find_file (9)

| # | Command | Params |
|---|---|---|
| 444 | find ada pdf | name=ADA; kind=pdf |
| 445 | find invoice | name=invoice |
| 446 | photos yesterday | kind=photo; when=yesterday |
| 447 | screenshots today | kind=screenshot; when=today |
| 448 | find rent agreement | name=rent agreement; kind=document |
| 449 | videos last week | kind=video; when=last week |
| 450 | pdfs | kind=pdf |
| 451 | find fee sheet | name=fee sheet |
| 452 | kal ki photos | kind=photo; when=yesterday |

## open_file (6)

| # | Command | Params |
|---|---|---|
| 453 | last ss | file=latest screenshot |
| 454 | open last screenshot | file=latest screenshot |
| 455 | last photo | file=latest photo |
| 456 | last download | file=latest download |
| 457 | open invoice pdf | file=invoice pdf |
| 458 | open fee sheet | file=fee sheet |

## share_file (6)

| # | Command | Params |
|---|---|---|
| 459 | share last ss rahul | file=latest screenshot; contact=Rahul; app=WhatsApp |
| 460 | send last photo mom | file=latest photo; contact=Mom; app=WhatsApp |
| 461 | share invoice partner | file=invoice; contact=partner; app=WhatsApp |
| 462 | share last download | file=latest download |
| 463 | share fee sheet tutors group | file=fee sheet; contact=tutors group; app=WhatsApp |
| 464 | last ss papa ko bhejo | file=latest screenshot; contact=Dad; app=WhatsApp |
