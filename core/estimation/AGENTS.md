# core/estimation

Pure Kotlin/JVM. This module must stay free of Android dependencies so its tests run in milliseconds on the JVM.
Do not add `android.*`, AndroidX or any Android-only library to `build.gradle.kts`.

- One estimator per file: a pure function or a small class with explicit state (e.g. a Kalman filter's mean and covariance).
- Inputs use the value classes from `core/model` or unit-suffixed names; convert to SI doubles internally.
- Outputs always include a central value, an uncertainty (standard deviation or credible interval, stated which),
  and the signals that drove the estimate.
- Tests use JUnit Jupiter. Generate synthetic data with a known ground truth and a fixed random seed; assert the
  estimate recovers the truth within the reported uncertainty. Prefer `@ParameterizedTest` over noise levels and
  sample sizes. Where an interval is claimed, check empirical coverage over many seeds in at least one test.
- If a fixture was designed in `analysis/`, keep the Python and Kotlin versions in step (same parameters, same expected values).
