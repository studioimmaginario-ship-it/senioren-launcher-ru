# Ideas

Feature requests and ideas that are not built yet.

## Home screen

### Allow removing the Wi-Fi and Bluetooth tiles

The Wi-Fi and Bluetooth tiles cannot be removed from the home screen right now.
They are always shown, together with Settings:

- `HomeViewModel.kt` adds `wifi`, `bluetooth` and `settings` to the home screen whether or not they are in `visibleApps`.
- `HomeScreen.kt` hides the "more" (remove) option for these three tiles.

Idea: let Wi-Fi and Bluetooth be hidden like any other tile. Settings should stay,
or there must be another way into settings, so the user is never locked out.

### Lock the home screen

Add an option to lock the home screen so that no tiles can be added, removed or
moved. It should be protected by a password or PIN, so the senior (or someone
else) cannot change the layout by accident. Unlocking it would ask for the PIN.

Today, long-pressing a tile (move, replace, remove) and the "+" tile work without
the PIN, so the senior can put any app on Home, including Android's settings.

PR #6 (rejected) asked for the PIN on every long-press and on "+". Things to avoid,
learned from it:

- An accidental long-press put the senior in front of a PIN dialog titled
  "Protected settings".
- The wrong-PIN counter is shared with the settings tile. After 5 wrong tries the
  keypad waits 30 s, doubling up to 15 minutes, so a senior poking at the dialog
  could lock the helper out of Settings.
- Every tile touched needed the PIN again.
- Phones still on the factory PIN got no protection.
- The "+" tile stayed visible, though it only led to a PIN prompt.

Options:

**A. A "Lock Home" switch.**
- A setting in Settings, also switchable from Nanny with a command such as
  `#HOME_SLOT ON/OFF` (like `#SOS_BALK`).
- While locked: "+" is hidden, long-press does nothing (or shows "Your helper
  locked Home"), and the layout is changed only in Settings.
- Good: the senior never sees a PIN prompt, there's no lockout risk, and the
  helper can lock or unlock remotely.
- Cost: Settings needs "add app" and "reorder" (today it only has visibility
  toggles); also Nanny, 7 locales and the admin docs.

**B. Edit mode with one PIN.**
- Long-press asks for the PIN once. Home then enters an edit mode: "+" appears,
  with a "Done ✓" bar at the bottom.
- Edit mode ends on Done, when the screen turns off, or after 2 minutes
  without a touch.
- Good: one PIN for a whole rearrangement, and "+" shows only while editing.
- Bad: an accidental long-press still shows the PIN prompt.

**C. A + B together (preferred).**
- The lock switch decides whether long-press does anything at all.
- Settings gets an "Arrange Home" button that returns to Home in edit mode.
  The PIN was already typed to open Settings, so it isn't asked again.
- While Home is unlocked, it behaves as it does today.

None of these is a full kiosk lock: the senior can still pull down the
notification shade and reach Android's settings from the quick-settings gear.
Blocking that needs device-owner or lock-task mode, a much larger step.

### Contacts as tiles on a page

Allow placing contacts directly on one of the home screen pages. Tapping a
contact tile starts a call to that person right away, with no extra screens.

## Notifications

### Notification history

Keep a list of the notifications that came in, so the senior (or a helper)
can see later what they missed, also after a notification was swiped away
by accident or cleared with `#NOTIFICATIES_WEG`.

- Something to start from: `service/NotificationListener.kt` already sees
  every notification posted and removed, but only counts them (for the
  badges on the home tiles); nothing is kept.
- Show it as a simple screen: newest first, app name, sender, time, and a
  big "Open" button that does what the notification would have done.
- Keep it short (a few days, or the last 50) and on the phone only. Message
  texts are private: decide whether to keep the text, or only "a message
  from X".
- Android has its own notification history (Settings > Notifications), but
  it is hard to find and off by default.

## Safety

### Tell the SOS contacts when the battery is low

`receiver/BatteryReceiver.kt` is registered for `BATTERY_LOW` but does
nothing yet (a placeholder: `/* SMS versturen naar SOS-contacten */`, the same
in the original app). A phone that dies unnoticed can't send an SOS or ring.

- Android 8+ may never deliver `BATTERY_LOW` to a receiver declared in the
  manifest. Check the level from something that already runs (the Telegram
  keep-alive or step counter service, or a periodic WorkManager job) instead.
- Send once per discharge (for example at 15%), and again only after the
  phone was charged. Say the level and that the phone needs charging.
- SMS, or Telegram without a SIM, as for SOS, but without the 🆘 marker: it
  must not sound the caregiver alarm.
- Make it a setting (on by default?) and maybe a `#ACCU AAN/UIT` command.
