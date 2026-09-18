package com.tekmoon.navigationbenchmark.macrobenchmark

import androidx.benchmark.macro.CompilationMode
import androidx.benchmark.macro.FrameTimingMetric
import androidx.benchmark.macro.StartupMode
import androidx.benchmark.macro.junit4.MacrobenchmarkRule
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.uiautomator.By
import androidx.test.uiautomator.Until
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class NavigationBenchmark {
    @get:Rule
    val benchmarkRule = MacrobenchmarkRule()

    @Test
    fun kompass_push_and_pop() = benchmark("kompass", "kompass_push", "kompass_pop")

    @Test
    fun navigation3_push_and_pop() = benchmark("nav3", "nav3_push", "nav3_pop")

    private fun benchmark(mode: String, pushTag: String, popTag: String) =
        benchmarkRule.measureRepeated(
            packageName = TARGET_PACKAGE,
            metrics = listOf(FrameTimingMetric()),
            iterations = 5,
            compilationMode = CompilationMode.Partial(),
            startupMode = StartupMode.COLD,
            setupBlock = {
                device.pressHome()
                device.executeShellCommand("am force-stop $TARGET_PACKAGE")
            },
        ) {
            val activity = if (mode == "kompass") "KompassActivity" else "MainActivity"
            device.executeShellCommand("am start -n $TARGET_PACKAGE/.$activity")
            check(device.wait(Until.hasObject(By.pkg(TARGET_PACKAGE)), 10_000)) {
                "Could not start target package: $TARGET_PACKAGE"
            }
            check(device.wait(Until.hasObject(By.text(pushTag)), 10_000)) {
                "Could not find measured push control: $pushTag"
            }
            device.findObject(By.text(pushTag)).click()
            check(device.wait(Until.hasObject(By.text(popTag)), 10_000)) {
                "Could not find pop control: $popTag"
            }
            device.findObject(By.text(popTag)).click()
        }

    private companion object {
        const val TARGET_PACKAGE = "com.tekmoon.navigationbenchmark"
    }
}
