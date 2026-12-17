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

### Contacts as tiles on a page

Allow placing contacts directly on one of the home screen pages. Tapping a
contact tile starts a call to that person right away, with no extra screens.
