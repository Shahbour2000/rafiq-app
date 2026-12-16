# AiProvider interface and Mock provider (design, Phase 0)

Status: design only. No provider is called in Phase 0; no key exists anywhere.

```kotlin
// :core:domain (pure Kotlin). The phone and the backend share the same JSON contract; the provider is replaceable.
interface AiProvider {
    val id: String                       // "mock", later a verified free provider
    suspend fun analyze(request: AnalysisRequest): AnalysisResult
}
data class AnalysisRequest(val digestJson: String, val kind: AnalysisKind, val maxResponseBytes: Int)
sealed interface AnalysisResult {
    data class Answer(val json: String, val provider: String, val model: String) : AnalysisResult
    data class Unavailable(val reason: Reason) : AnalysisResult   // OFFLINE, RATE_LIMITED, DISABLED, TIMEOUT
}
```
Rules:
- The app never depends on a result: `Unavailable` leaves everything as it was; on-device rules continue.
- `json` is untrusted: schema validation, size check and the guard predicates run before anything is stored (see `GUARD_PREDICATES.md`).
- Provider id, model and `digestId` are stored with every inference and recommendation, so switching provider keeps all learning data (it lives in Rafiq's database).
- Credentials are backend-only (Phase 6); the APK contains none.

## Mock provider
Deterministic, offline, used in tests and in the app when AI is off or unavailable:
- Reads the digest, finds the longest usage-free/charging window per `dayKind` from the histograms and returns `rest_window` and `routine_pattern` inferences with evidence computed from the digest itself.
- Supports scripted behaviours for tests: `ok`, `timeout`, `rate_limited`, `garbage` (invalid JSON), `free_text` (adds a forbidden field), `unknown_digest_id`, `overclaim` (confidence above what the evidence supports). Each must be rejected or downgraded by the guard exactly as `GUARD_PREDICATES.md` says.
- Uses only synthetic digests (`shared/contracts/fixtures`).
