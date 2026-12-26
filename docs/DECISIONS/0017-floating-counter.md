# 0017: Floating counter and Quick Settings tile, in a session-only foreground service

Status: decided by the owner on 2026-12-26. He will try both surfaces and pick.

## Decision

- Both are built: an overlay window (`TYPE_APPLICATION_OVERLAY`) and a Quick Settings tile. The counter screen
  always works and needs neither. All three read one count.
- The overlay is held by a foreground service of type `specialUse` that exists only while the window is shown.
  This adds to plan v0.3.10's "no always-running service": it is not always running, and it is a third
  foreground service next to audio and the downloader.
- It starts only from the user's tap inside Rafiq (on the first screen; the counter screen stays one number and
  one button). Not at boot, not restarted by the system (`START_NOT_STICKY`).
- Permissions, the whole allowlist of `tools/check_manifest.py`: `FOREGROUND_SERVICE`,
  `FOREGROUND_SERVICE_SPECIAL_USE`, `SYSTEM_ALERT_WINDOW`. `POST_NOTIFICATIONS` is not requested.
- The window holds the number (tap counts) and a close button (tap closes). It can be dragged; the position is
  not remembered.
- The tile needs no permission and no foreground service. One tap is one count.

## Limits of Android that shape it

- A tile has one tap. It counts, so it cannot also stop the service. The window is closed by its own button or
  by the notification.
- On Android 13 and later, without `POST_NOTIFICATIONS`, the service notification is not in the drawer, so its
  close action cannot be reached there. The system's task manager lists the app and can stop it, which stops the
  whole app.
- From Android 11 the overlay settings open as a list of all apps.
- The window is not shown over the lock screen, and other apps may hide it.
- Whether MagicOS lets the service live is not known until tried on the test phone.

## First run

1. The user taps the floating counter button. If the overlay is already allowed, the window appears; stop here.
2. Rafiq explains, with Android's OK and Cancel. Cancel ends it.
3. OK opens "Display over other apps". The user picks Rafiq and turns the switch on.
4. Android 15 and later, installed from a file, if the switch is blocked: Settings > Apps > Rafiq > ⋮ >
   "Allow restricted settings", then step 1 again. The explanation names this path on those versions.
5. Back in Rafiq, the grant is noticed and the window appears. Without the grant nothing happens and nothing is
   asked again until the user taps the button.

The tile is added by the user from Quick Settings' own edit screen. Rafiq does not prompt for it.
