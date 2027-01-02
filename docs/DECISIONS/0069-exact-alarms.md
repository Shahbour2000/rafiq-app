# 0069: exact alarms (B22)


Date: 2027-01-02. The owner closed B22 and left the choice of permission here. Plan 19.1; replaces Option A of 0007.

- **`SCHEDULE_EXACT_ALARM`**, which the user grants and may take back. `USE_EXACT_ALARM` is for apps whose core function needs precise timing; Google's examples are alarm, timer and calendar apps, it is reviewed, and an app that does not qualify is refused publication. A dhikr companion is not clearly one of them. Google sends other exact-timing needs to `SCHEDULE_EXACT_ALARM`; what Play asks for at listing time is to be read then.
- **Cost:** a new install on Android 14 or later, or a restore onto it, does not have it until the user allows it. On 12 it is given at install; before 12 none is needed.
- **Without it** reminders are armed inexactly, as before. An inexact alarm is armed beside the exact one, because taking the permission back cancels exact alarms only.
- **Said on the Reminders screen**, and only there, once a reminder is on: no dialog at launch, no notification, no badge. Notifications being off is said first.
- **No promise:** neither permission guarantees delivery.

## Interface text

Wording settled on 2027-01-02 (Instinct picks interface text on the owner's standing instruction). The button reuses `reminders_open_settings`.

| Key | Arabic | English |
| --- | --- | --- |
| `reminders_may_be_late` | قد يتأخر التذكير قليلًا. السماح لرفيق بـ«المنبّهات والتذكيرات» يجعله في وقته. | Reminders may arrive a little late. Allow “Alarms & reminders” for Rafiq to keep them on time. |

## Not covered

- That the inexact alarm survives the permission being taken back: the platform's documentation names only exact alarms as cancelled, and it has not been seen on a device.
- Nothing has been built or run on a phone or emulator; lateness with and without the permission is T13.
- The class of the next wake is not passed to `arm`: when P3 to P5 reminders exist, they should stay inexact.
