# 0036 - Delivery figures from the log

Status: proposed, 2026-12-30. Applies to plan section 19.1 (owner diagnostics) and test T13; code in `core/domain/.../schedule/DeliveryReport.kt`.

`deliveryReport` reads the notification log and gives, for each priority class: how many were shown, dropped as too late and refused by the system, and the median and worst lateness. It changes nothing and sends nothing.

## Readings

- **No "on time" mark.** The plan fixes no threshold before T13, so lateness is reported as it is.
- **Counted as failures:** `LATE` and `NOT_DELIVERED` only. Limits, allowance and quiet hours are the rules working.
- **Quiet hours.** A time that falls inside them is left out of the lateness. The current quiet hours are used; the log does not keep the ones of that day.
- **Early** (merged under an earlier title) counts as zero.
- **The period** is by the reminder's date; the caller passes the first day (14 days in 19.1).

Not covered: the screen (design, 0028), the standby bucket, exact-alarm access and the last re-arm time, which need Android.
