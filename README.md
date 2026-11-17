# FactScan AI - Android Client

FactScan AI is a state-of-the-art mobile fact-checking application built with Jetpack Compose, Material 3, and advanced AI reasoning capabilities.

## Key Features

1. **Zero-Boilerplate Dynamic Claim Evaluation**:
   - Completely eliminates static template fallback messages.
   - Every input (Enter URL, Paste Text, Upload Article) receives dynamic, claim-specific factual rationales citing empirical evidence and recognized wire sources.

2. **Multimodal Ingestion**:
   - **Enter URL**: Intelligent URL schema validation, automatic HTTPS normalization, and domain reputation analysis for dynamic or protected articles.
   - **Paste Text**: Dynamic NLP claim extraction and Bayesian feature breakdown.
   - **Upload Article**: Integrated Google ML Kit OCR for documents, photos, and camera scans, with extraction progress safeguards.

3. **Gemini 2.0 Reasoning Architecture**:
   - Zero-shot claim thesis extraction.
   - Multi-source cross-referencing and consensus scoring.
   - Clear and unambiguous `REAL` or `FAKE` verdicts.

4. **Resilient Network Layer**:
   - Extended Retrofit OkHttp connect/read/write timeouts (35s) to guarantee deep multi-source cross-referencing completes without premature offline fallback.
   - Dynamic offline Bayesian engine providing claim-specific findings in low-connectivity conditions.

## Build & Test Status

- **Build**: `./gradlew.bat assembleDebug` — `BUILD SUCCESSFUL` (0 errors).
- **Target SDK**: Android 34 / 35.
- **Language**: Kotlin 2.0.x with Jetpack Compose.
