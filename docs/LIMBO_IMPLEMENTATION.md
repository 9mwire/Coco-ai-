# Coco AI Limbo Module — implementation notes

## Scope
Add Limbo as an independent analytics module inside the existing Android application. Preserve the Crash module and existing local data. Work only on `feature/limbo-module-rebuild` until tests pass and a pull request is reviewed.

## Repository audit (initial)
- Android app uses Kotlin and Jetpack Compose; application package is `com.aistudio.cocopredictor.txgmbm`.
- Existing app entry point: `app/src/main/java/com/example/MainActivity.kt`.
- Main navigation currently exposes Dashboard and Crash; `MainScreen.kt` routes Dashboard, Crash, Chat and History.
- Existing Room database is `CocoDatabase`, currently version 1 with `PredictionEntity` and `ChatEntity`.
- IMPORTANT DATA-SAFETY ISSUE: `CocoDatabase.kt` currently calls `fallbackToDestructiveMigration()`. Do not add schema changes until a non-destructive migration is implemented and existing user data preservation is tested.
- Existing deterministic descriptive analytics are in `data/analytics/CrashAnalytics.kt`, with unit tests in `app/src/test/java/com/example/data/analytics/CrashAnalyticsTest.kt`.
- Existing Gemini proxy is in `backend/worker.js`; API key is expected to remain a Cloudflare Worker secret.
- Existing GitHub Actions workflow builds the debug APK and runs `testDebugUnitTest`; recent workflow run #38 on the existing Crash storage branch completed successfully. This is not proof that every current branch or the Limbo work builds.
- Current backend README describes the Gemini proxy, not a Limbo result feed. No verified live Limbo results endpoint has yet been identified.

## Official Limbo fairness algorithm reference
Use BC.GAME's published Limbo documentation as the source of truth:
https://bcgame.com/help/provably-fair/limbo

Published calculation:
1. Calculate HMAC-SHA256 with message `clientSeed:nonce` and key `serverSeed` (the BC.GAME notation is HMAC_SHA256(clientSeed:nonce, serverSeed)).
2. Take the first 13 hexadecimal characters as a 52-bit integer.
3. Divide by `2^52` (4,503,599,627,370,496), matching the numeric denominator in BC.GAME's worked example, to obtain X in [0,1). The page's hexadecimal maximum notation is inconsistent with its decimal worked example, so retain a regression test against the published worked example.
4. Calculate raw multiplier `98 / (1 - X)`.
5. Clamp values below 100 to 100 (the published page expresses multiplier in hundredths).
6. Round down to the integer hundredths value and divide by 100 for the displayed multiplier, as shown by BC.GAME's published example.

For theoretical target probabilities, the 1.00x floor is guaranteed: P(result >= 1.00x) = 1. For target t > 1.00x, the continuous model is approximately 0.98/t; displayed two-decimal rounding can affect exact boundary cases.

Implement with careful integer/decimal handling and tests copied from official published vectors. Never use this algorithm to claim future outcomes can be predicted. Verification requires the correct revealed server seed, client seed and nonce.

## Proposed data model
Create separate Limbo tables/entities; do not reuse Crash round entities:
- `LimboResultEntity`: local primary key; stable source result ID (unique when available); multiplier stored as decimal-safe representation; source timestamp; ingestion timestamp; source identifier; verification status; optional client seed, revealed server seed, server-seed hash and nonce.
- `LimboCollectionStateEntity`: source ID, enabled state, last successful poll, last result cursor/ID, last error, health status.
- Add indices for source ID, source result ID and timestamps.
- Keep at least 10,000 records; do not silently delete older records. Any retention policy must be explicit and configurable.

## Collector requirements
- Do not scrape behind authentication, bypass access controls, reverse-engineer private endpoints, or automate account sessions.
- First establish a documented, permitted, stable source or official export/API access.
- If no source is available, show `Not connected — no verified source configured`; never generate fake live results.
- Use WorkManager for resilient periodic background checks. Android periodic work is not guaranteed to run every few seconds; expose actual last-poll time and do not promise real-time collection.
- Validate schema, timestamps, multiplier bounds, source IDs, duplicate IDs and ordering.
- Record gaps and source errors. Never fill gaps with invented results.
- Support explicit CSV/JSON historical import as a fallback, with preview and duplicate handling.

## Analytics requirements
- Keep deterministic calculations independent of AI.
- Report sample size, target-hit frequency, empirical rates at thresholds, median, quantiles and rolling windows.
- Compare observed rates with theoretical probabilities and show uncertainty/sample-size warnings.
- Do not interpret streaks as making the next independent result due.
- Gemini may explain computed statistics but must not invent numbers or claim predictive certainty.

## UI requirements
- Add a Limbo entry alongside Crash on the home/dashboard screen.
- Limbo screens: Overview, History, Analytics, Fairness Verification, Collection Status, Import/Export.
- Display data-source status and last successful collection prominently.
- Keep Crash navigation and Crash data untouched.

## Acceptance gates
1. Existing Crash tests and app build pass before schema work.
2. Room migration preserves pre-existing records; no destructive fallback.
3. Limbo fairness implementation passes official test vectors.
4. Unit tests cover invalid inputs, edge values, rounding and probability calculations.
5. Duplicate imports do not create duplicate records.
6. Collector tests use mocked documented source responses; no credentials in source or APK.
7. No-live-source state is correctly displayed when source discovery fails.
8. Full debug APK build and tests pass on the feature branch.
9. Open a draft PR; do not merge into main until review and acceptance tests pass.

## Current blocker
Automatic live collection is not implementable responsibly until a legitimate accessible BC.Game Limbo results source is verified. Research this separately from the fairness verifier; the public fairness page explains how to verify a bet but is not itself a live results feed.
