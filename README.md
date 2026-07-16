# PassGuard — Offline Password Risk Analyzer

> Jetpack Compose Android app that analyzes password strength entirely on-device — entropy, brute-force crack time estimates across multiple attack scenarios, and pattern-based risk flags. No network calls, no telemetry.

[![License: MIT](https://img.shields.io/badge/License-MIT-green?style=flat-square)](LICENSE)
[![Kotlin](https://img.shields.io/badge/Kotlin-Jetpack%20Compose-7F52FF?style=flat-square&logo=kotlin&logoColor=white)](https://kotlinlang.org)
[![Offline](https://img.shields.io/badge/Network-none-brightgreen?style=flat-square)](#)

Your password never leaves the device. Every calculation — entropy, crack-time estimation, weak-pattern detection — runs locally against a bundled wordlist.

---

## What it analyzes

- **Entropy** — bits of randomness based on character set and length
- **Brute-force crack time** — estimated time-to-crack under multiple attack scenarios (offline slow hash, offline fast hash, online throttled, GPU cluster, etc.)
- **Pattern risk flags** — detects dictionary words, keyboard walks, common substitutions, and matches against a bundled common-password wordlist
- **Password generator** — generates strong random passwords as a healthier alternative

## Architecture

```
domain/
├── entropy/EntropyCalculator.kt      Shannon entropy from charset + length
├── brute/BruteForceEstimator.kt      Crack-time estimation per attack scenario
├── pattern/PatternDetector.kt        Dictionary/keyboard-walk/common-password detection
├── generator/PasswordGenerator.kt    Strong password generation
└── PasswordRiskAnalyzer.kt           Combines the above into PasswordAnalysisResult

data/AssetWordlistLoader.kt           Loads the bundled common-password wordlist from assets
ui/                                   Jetpack Compose screen + ViewModel
```

## Building

```bash
./gradlew assembleDebug
```

Requires Android SDK, `minSdk 24`, `compileSdk/targetSdk 36`.

## License

MIT — See [LICENSE](LICENSE)

---

> Built by [Ali Kesik](https://github.com/alikesk222)
