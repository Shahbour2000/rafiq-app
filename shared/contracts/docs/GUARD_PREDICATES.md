# Guard predicates and `digest_id` (plan 12.6, 12.7, 12.9, 12.10)

Status: Phase 0 contract. Implemented in Phase 6 on the phone (pure Kotlin in `:core:domain`, unit-tested with the fixtures in `shared/contracts/fixtures`). Providers are untrusted: every answer passes these predicates before anything is stored or applied.

## `digest_id`
- The phone creates a UUID per digest and stores `(digest_id, reference_date, kind, sent_at)` locally. It is the only link between a request and an answer.
- An answer whose `digestId` is unknown, already answered, or older than the retention window is **rejected** (nothing stored, event logged locally).
- Answer `kind` must equal the stored digest kind.

## Evidence predicate (every inference and proposal)
Each item cites `evidence.dayOffsets` (days relative to the reference date, <= 0) and `observationCount`. The phone verifies deterministically, from its own data:
1. every cited day offset exists in the digest it sent (the ids it can verify are the ones it put in);
2. `observationCount` equals the count recomputed locally for that pattern (+/- 0 for counts, histogram cells are not accepted as evidence);
3. the number of distinct cited days and the span in weeks meet the level claimed (below).

## Levels (shared thresholds, plan 12.6 and 12.7)
| Level | Needs |
|---|---|
| Insufficient | fewer than 8 observations or less than 2 weeks |
| Tentative | >= 8 observations, >= 2 weeks, >= 60 % consistent |
| Stable | >= 12 observations, >= 3 weeks, >= 70 % consistent |
| Exception | fewer than 3 of the last 5 eligible days match |
| Possible change | >= 3 of the last 5 eligible days differ, over >= 2 weeks |
| Ignores | >= 5 ignores in the same slot across >= 3 weeks |
Rest window additionally needs >= 10 usable nights over >= 2 weeks.

Confidence (provider-stated, then capped by the local level): insufficient < 0.40, low 0.40-0.59, medium 0.60-0.79, high >= 0.80. A **proposal** needs confidence >= medium **and** a locally verified Stable pattern.

## Failure handling (never silent)
- Evidence cannot be verified, or the cited level is higher than the local level: store the inference at the level the local data supports, mark it `tentative`, keep the provider's claim in the inference record for audit, do **not** create a proposal.
- Schema violation, unknown ids, size over limit, free text: reject the whole answer, store nothing from it, record a local rejection event.
- Proposal outside the user's limits (min/max shift, quiet hours, frequency): reject that proposal only; the app validates and applies within user-defined limits.
- Content ordering may only use keys that were in `candidateContent`; unknown keys are dropped. No answer field can carry religious text (the schema has no free-text field).

## Inference record (plan 12.10)
`id, kind, value (coded), dayKind, confidence_provider, confidence_local, level, evidence (offsets, count), digest_id, provider, model, status (active|superseded|rejected|confirmed|expired), created_at, last_confirmed_at`. Stored in Rafiq's own database, independent of any provider.
