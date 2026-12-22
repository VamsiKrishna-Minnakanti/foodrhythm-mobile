package app.fittrack.mobile

import com.getcapacitor.JSArray
import com.getcapacitor.JSObject
import com.getcapacitor.Plugin
import com.getcapacitor.PluginCall
import com.getcapacitor.PluginMethod
import com.getcapacitor.annotation.CapacitorPlugin
import io.github.vamsikrishna.verisync.health.MealEpistemicAdapter
import io.github.vamsikrishna.verisync.health.MealRecord
import io.github.vamsikrishna.verisync.provenance.ExportDecision
import io.github.vamsikrishna.verisync.telemetry.VeriSyncTelemetry
import kotlinx.coroutines.runBlocking
import kotlinx.serialization.json.Json

/**
 * Native Android Capacitor bridge exposing VeriSync v0.1.0 epistemic provenance gating
 * and zero-PII aggregate telemetry directly to the FoodRhythm mobile shell.
 */
@CapacitorPlugin(name = "VeriSync")
class VeriSyncPlugin : Plugin() {

    private val json = Json { ignoreUnknownKeys = true }
    private val telemetry = VeriSyncTelemetry()
    private val adapter = MealEpistemicAdapter(telemetry = telemetry)

    @PluginMethod
    fun evaluateMealExport(call: PluginCall) {
        val mealJson = call.getString("mealJson")
        if (mealJson.isNullOrBlank()) {
            call.reject("Missing required 'mealJson' parameter")
            return
        }
        try {
            val meal = json.decodeFromString(MealRecord.serializer(), mealJson)
            val eval = runBlocking { adapter.evaluateForHealthExport(meal) }

            val result = JSObject().apply {
                put("kcalLower", eval.kcalInterval.lower)
                put("kcalExpected", eval.kcalInterval.expected)
                put("kcalUpper", eval.kcalInterval.upper)
                put("relativeUncertainty", eval.kcalInterval.relativeHalfWidth)
                put("unverifiedAxes", JSArray(eval.epistemicRecord.unverifiedAiAxes.map { it.name }))

                when (val decision = eval.decision) {
                    is ExportDecision.AllowVerified -> {
                        put("decision", "ALLOW_VERIFIED")
                        put("reasons", JSArray())
                    }
                    is ExportDecision.AllowWithUncertaintyTag -> {
                        put("decision", "ALLOW_WITH_TAG")
                        put("reasons", JSArray())
                    }
                    is ExportDecision.Quarantine -> {
                        put("decision", "QUARANTINE")
                        put("reasons", JSArray(decision.reasons.map { it.name }))
                    }
                }
            }
            call.resolve(result)
        } catch (e: Exception) {
            call.reject("Failed to evaluate meal export: ${e.message}", e)
        }
    }

    @PluginMethod
    fun recordAiCorrection(call: PluginCall) {
        val beforeJson = call.getString("beforeMealJson")
        val afterJson = call.getString("afterMealJson")
        if (beforeJson.isNullOrBlank() || afterJson.isNullOrBlank()) {
            call.reject("Missing required 'beforeMealJson' or 'afterMealJson' parameter")
            return
        }
        try {
            val beforeMeal = json.decodeFromString(MealRecord.serializer(), beforeJson)
            val afterMeal = json.decodeFromString(MealRecord.serializer(), afterJson)
            runBlocking { adapter.recordUserCorrection(beforeMeal, afterMeal) }
            call.resolve(buildTelemetryJson())
        } catch (e: Exception) {
            call.reject("Failed to record AI correction: ${e.message}", e)
        }
    }

    @PluginMethod
    fun getTelemetrySnapshot(call: PluginCall) {
        call.resolve(buildTelemetryJson())
    }

    private fun buildTelemetryJson(): JSObject {
        val snap = telemetry.snapshot.value
        return JSObject().apply {
            put("clinicalExportsAllowed", snap.clinicalExportsAllowed)
            put("clinicalExportsQuarantined", snap.clinicalExportsQuarantined)
            put("quarantineRatePct", snap.quarantineRatePct)
            put("aiCorrectionEvents", snap.aiCorrectionEvents)
            put("meanAbsoluteCorrectionDelta", snap.meanAbsoluteCorrectionDelta)
            put("offlineMutationsQueued", snap.offlineMutationsQueued)
            put("offlineMutationsSynced", snap.offlineMutationsSynced)
            put("staleAcksFenced", snap.staleAcksFenced)
            put("crossAccountResponsesDiscarded", snap.crossAccountResponsesDiscarded)
            put("authExpiredPreservedEvents", snap.authExpiredPreservedEvents)
        }
    }
}
