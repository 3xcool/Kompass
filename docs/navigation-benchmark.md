# Navigation benchmark

This branch contains an Android-only comparison harness for Kompass and Jetpack Navigation 3.
The benchmark app lives in `:navigationBenchmark`; the Macrobenchmark tests live in
`:navigationBenchmarkMacrobenchmark`. The `:kompass` module is consumed as a dependency and is not
modified by the harness.

Both implementations render the same minimal flow:

`Home -> Detail -> Back`

The measured metric is `FrameTimingMetric`. Each implementation has an independent test so the
results can be compared under the same device, Android version, build variant, and iteration count.

## Build

```shell
./gradlew :navigationBenchmark:assembleBenchmark \
  :navigationBenchmarkMacrobenchmark:assemble
```

## Run on a device or emulator

Use an API 34+ device where possible and keep the device state fixed between runs:

```shell
./gradlew :navigationBenchmarkMacrobenchmark:connectedCheck
```

The generated Macrobenchmark JSON and trace files are the source of truth. A JVM test or a debug
build is not a substitute for these measurements because it does not exercise Android frame timing.
