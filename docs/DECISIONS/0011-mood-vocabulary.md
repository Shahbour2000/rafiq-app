# 0011 - Mood vocabulary: five states and skip

Status: decided by the owner, 2026-12-23. Replaces the choice list in plan section 12.4.

## The decision

The daily question offers **five states and a skip**. There is no "other".

| Code | Arabic label | English label | Note |
| --- | --- | --- | --- |
| `content` | مرتاح | Content | At ease, settled |
| `grateful` | شاكر | Grateful | Thankful |
| `sad` | حزين | Sad | Low, sorrowful |
| `anxious` | قلق | Anxious | Worried, uneasy |
| `overwhelmed` | مضغوط | Overwhelmed | Under pressure. **Not fear and not grief** - the owner drew that line explicitly |

- Skipping is always allowed and stores nothing.
- The Arabic labels are the owner's own words and stay plain everyday Arabic. Nothing clinical, no transliterated terms, no adjectives a person would not use about himself.
- The five codes are the same everywhere: the on-device state selection (Phase 3, stores nothing), the stored daily answer and the mood histogram (Phase 5), the content tags that a unit_context row can carry, and the `stateCode` field of the observation digest (`shared/contracts/schemas/digest.schema.json`, a free `code` there, so the vocabulary is fixed here and in `shared/contracts/docs/MOOD_STATES.md`, not by the schema).
- Adding a sixth state later is a new code plus a migration of the histogram buckets, not a schema change; it is the owner's call.

## What this replaces

Plan section 12.4 offered "such as happy, sad, anxious, distressed, grateful, seeking reassurance, other": seven values, two of which (`happy`, `content`) overlapped, `distressed` sat between sadness and anxiety, and `other` invited free-text in disguise. The owner settled it on 2026-12-23 with the five above.

## What it does not change

- The question stays optional, once a day at most, never inferred from usage, and it is only asked from Phase 5, after the consent, privacy and retention screens exist.
- The answer is still routine data: 90 days of detail, then a date-free histogram.
- It is still part of the digest only under the general AI analysis consent, and an AI output that cites a state must cite one the user declared.
- The re-offer rule after repeated skips (plan 12.4) is **not** confirmed by this decision; it is reviewed against the calm principle in `docs/DECISIONS/0012`.

## Tests this creates

- The state list has exactly five codes plus skip, in both locales, checked by a tool test rather than by reading the screen.
- No screen, string or schema accepts a sixth state or an "other".
- A stored answer round-trips as a code, never as free text.
