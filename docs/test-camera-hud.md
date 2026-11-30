# Camera HUD: phone test (S23 Ultra, One UI 6.1)

Install the `companion-debug-apk` from the GitHub Actions run. Screen reading (Accessibility › Companion) must be on: the tap spot lives in it. If it was on already, turn it off and on once so the spot appears.

1. **Tap the camera hole** in any app. The HUD should grow out of it. Tap outside or press Back: it shrinks back in.
2. **Shade still works:** pull down from the top left/right of the camera. The notification shade should open as usual. (Right on the camera it opens Boo instead.)
3. **Typing:** tap the command bar, type `torch`, send. Does the keyboard come up? (Not confirmed this works in this kind of window.)
4. **Messages card:** with a WhatsApp message waiting: tap a chat (expands), tap Open (opens the chat), swipe one away (clears it from the shade too).
5. **Coming up:** say `remind lab 5` (or any time today). The card shows it. Snooze 10 min moves the time; Done removes it, and the card vanishes if nothing else is due.
6. **Swipe** between Messages and Coming up; the dots follow.
7. **Kite / Orders:** tap the rows; they open into cards. Orders only shows with an Amazon order notification in the shade.
8. **Up next:** 5 apps at the bottom; tapping one opens it and closes the HUD. Scroll the middle: Up next and the command bar stay put.
9. **Warnings:** at 15% battery or below (not charging) a battery line shows at the top; otherwise nothing.
10. **Landscape** (video): no tap spot, tapping the top does nothing.
11. **Floater Boo:** tapping him no longer opens the HUD (on purpose).
12. **Battery:** after a day, Settings › Battery › Companion should look like before.

Tell Claude what failed, with a screenshot if you can.
