# 0012 - The calm principle: a dhikr companion, not an app you have to keep opening

Status: product direction given by the owner, 2026-12-23. Every later item on Rafiq is judged against it.

## The owner's words

Rafiq is a dhikr companion, very calm and as dynamic as possible, part of the user's day, that trains him to remember God and turn to Him. It must not be a nagging app that you have to keep opening. Think of it as a personal assistant for adhkar.

## The rules that follow

1. **No streaks, no badges, no points, no levels, no "you missed".** Nothing that turns worship into a score or a debt.
2. **Few notifications, and the default is quiet.** The app speaks rarely; the user can ask for more, never the other way round.
3. **Nothing requires opening the app to stay on top of it.** If something would be lost, forgotten or broken unless the user opens the app, the design is wrong. Suggestions, approvals and reviews wait without penalty and without a count.
4. **Personalization happens quietly in the background.** The app adapts (timing, modes, ordering, which approved content fits the day) without asking the user to configure it and without reporting what it learned unless asked.
5. **Calm and dynamic are not in tension.** Dynamic means it fits today, not that it asks today.
6. **Guilt-free wording is a rule, not a style.** No wording that implies a missed duty, a broken chain, a disappointment or an obligation to catch up.
7. **Zero-setup usable.** Language and prayer location aside, the app must be usable and calm on defaults; a user who never opens Settings must not get a worse or noisier experience.

## Where the plan already enforces this

- Section 1's product promise: "calm and respectful: no guilt, no competition, no punitive streaks".
- Section 19 quiet hours: nothing is shown, due items are dropped unless the user asked to catch up, and one merged notification at most when the window ends.
- Section 19 conflict resolution: items in the same ten-minute slot are merged into one notification; a collection once per occasion per day; the same text at most once in four hours; the lowest priority class is dropped first.
- Section 19 snooze: at most two, then the item is dismissed for that occasion "without comment", and "no guilt wording appears anywhere".
- Section 19 user limits: the user can lower the daily and hourly caps and switch a schedule off, and AI proposals must stay inside them.
- Section 9/16 display rules: recommendation labels are "short plain lines in small type, not badges or cards"; Today shows prayer times as "a quiet single line".
- Section 18 travel question: asked once per change, never silently.
- Section 22 backup reminder: calm, dismissible, can be turned off.

## Where the plan would produce the nagging he does not want

These are the items to change or re-decide. None of them is changed by this record; each needs the owner or a phase decision. Two of them - the mood question's re-offer and the notification defaults - were answered by the owner on 2026-12-23 in `docs/DECISIONS/0013`, which supersedes those two entries below.

- **The daily mood question's re-offer rule (12.4).** After three skips it comes back in three days, after six in seven. That is the app returning to a user who said nothing. Under this principle it should be offered, never re-solicited: the question appears when the user is in the app anyway, and stops for good if he stops answering.
- **The notification defaults (19).** Eight a day and two an hour are a scheduler's defaults, not a companion's. A calm default is nearer three a day and one an hour, with the user raising it.
- **Default time-anchored occasions (19, P3).** Morning, evening and before-sleep items on by default make a fixed daily rhythm of pings. They should start off, or start as one merged daily line, and be switched on by the user.
- **Level 2 approval screens and the suggestions history (11, 6d).** Approval is the right model for authority, but a queue of pending approvals is exactly "something you have to keep opening". Proposals must wait indefinitely without a badge, a count or a reminder, and nothing about them may imply the app is waiting on him.
- **The "not delivered" list on the Today screen (19.1).** Honest, but it is a visible backlog of failures. It belongs behind a quiet status line, not on the first screen.
- **In-app battery-settings guidance (19.1).** A chore the user must act on. Keep it available, never push it.
- **The backup reminder (22.7).** It is the one place the plan deliberately reminds; keep it dismissible, once per update, and never on a screen the user did not open.
- **The tasbeeh totals feeding relevance (13).** Harmless as data; the risk is display. No total, milestone or "best day" may surface.
- **Settings surface (6, 16).** Modes, quiet hours, priority classes and per-schedule switches are a lot of configuration. They stay available, but the app must never need them to be calm.

## How this is applied

- Every Rafiq item sent for implementation carries this principle, and any item that contradicts it is flagged to the owner rather than built as written.
- A phase's acceptance adds one question: does this make the app speak more, or ask the user to come back? If yes, it needs a reason that survives this record.
