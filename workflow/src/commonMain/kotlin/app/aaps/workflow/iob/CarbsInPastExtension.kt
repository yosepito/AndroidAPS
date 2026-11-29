package app.aaps.workflow.iob

import app.aaps.core.data.model.CA
import app.aaps.core.interfaces.aps.AutosensData
import app.aaps.core.interfaces.logging.AAPSLogger
import app.aaps.core.interfaces.logging.LTag
import app.aaps.core.interfaces.utils.DateUtil
import app.aaps.core.keys.DoubleKey
import app.aaps.core.keys.interfaces.Preferences

fun fromCarbs(
    t: CA,
    isOref1: Boolean,
    isAAPSOrWeighted: Boolean,
    sens: Double,
    ic: Double,
    aapsLogger: AAPSLogger,
    dateUtil: DateUtil,
    preferences: Preferences,
    simulationRateGramsPerHour: Double = 0.0
): AutosensData.CarbsInPast {
    val time = t.timestamp
    val carbs = t.amount
    val remaining = t.amount
    val min5minCarbImpact: Double
    if (isAAPSOrWeighted) {
        val maxAbsorptionHours = preferences.get(DoubleKey.AbsorptionMaxTime)
        min5minCarbImpact = t.amount / (maxAbsorptionHours * 60 / 5) * sens / ic
        aapsLogger.debug(LTag.AUTOSENS, "Min 5m carbs impact for ${carbs}g @${dateUtil.dateAndTimeString(t.timestamp)} for ${maxAbsorptionHours}h calculated to $min5minCarbImpact ISF: $sens IC: $ic")
    } else {
        min5minCarbImpact = if (isOref1) {
            simulationFallbackImpact(preferences.get(DoubleKey.ApsSmbMin5MinCarbsImpact), simulationRateGramsPerHour, sens, ic)
        } else preferences.get(DoubleKey.ApsAmaMin5MinCarbsImpact)
    }
    return AutosensData.CarbsInPast(time, carbs, min5minCarbImpact, remaining)
}

/** Virtual-only experimental unit conversion; zero and invalid inputs retain the original fallback. */
internal fun simulationFallbackImpact(original: Double, gramsPerHour: Double, sensMgdlPerUnit: Double, icGramsPerUnit: Double): Double {
    if (!gramsPerHour.isFinite() || gramsPerHour <= 0.0 || gramsPerHour > 40.0 ||
        !sensMgdlPerUnit.isFinite() || sensMgdlPerUnit <= 0.0 ||
        !icGramsPerUnit.isFinite() || icGramsPerUnit <= 0.0
    ) return original
    val impact = (gramsPerHour / 12.0) * (sensMgdlPerUnit / icGramsPerUnit)
    return if (impact.isFinite()) impact else original
}
