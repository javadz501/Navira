package kenzo.app.navira.core.nav

/**
 * Timing and de-duplication for audible speed-hump warnings.
 *
 * This is deliberately independent of map-layer visibility: the caller supplies the route
 * corridor's speed-hump positions whether or not their map markers are enabled.
 */
object SpeedHumpAlerts {
    const val LEAD_SECONDS = 7.0
    const val MIN_LEAD_M = 60.0
    const val MAX_LEAD_M = 150.0
    const val MOVING_FLOOR_MPS = 2.0
    const val GROUP_DISTANCE_M = 40.0

    /** The speed-scaled warning distance, bounded to avoid late or excessively early alerts. */
    fun leadDistanceM(speedMps: Double): Double =
        if (!speedMps.isFinite()) MIN_LEAD_M
        else (speedMps.coerceAtLeast(0.0) * LEAD_SECONDS).coerceIn(MIN_LEAD_M, MAX_LEAD_M)

    /** Merge nearby mapped nodes into one physical speed-hump warning. */
    fun group(sortedMeters: List<Double>, joinM: Double = GROUP_DISTANCE_M): List<Double> {
        if (sortedMeters.isEmpty()) return emptyList()
        val out = ArrayList<Double>()
        var first = sortedMeters.first()
        var last = first
        for (m in sortedMeters.drop(1)) {
            if (m - last > joinM) {
                out.add(first)
                first = m
            }
            last = m
        }
        out.add(first)
        return out
    }

    /**
     * Returns the nearest unannounced speed hump inside the adaptive lead distance.
     * [humpMeters] must be sorted by distance along the route.
     */
    fun due(
        humpMeters: List<Double>,
        traveledM: Double,
        speedMps: Double,
        announced: Set<Int>,
    ): Int? {
        if (!speedMps.isFinite() || speedMps < MOVING_FLOOR_MPS) return null
        val lead = leadDistanceM(speedMps)
        var best: Int? = null
        var bestAhead = Double.MAX_VALUE
        for (i in humpMeters.indices) {
            if (i in announced) continue
            val ahead = humpMeters[i] - traveledM
            if (ahead <= 0.0 || ahead > lead) continue
            if (ahead < bestAhead) {
                best = i
                bestAhead = ahead
            }
        }
        return best
    }

    /**
     * Driving mode rebuilds its straight-ahead scan periodically, so stable point keys rather
     * than list indices preserve the once-per-hump guarantee between scans.
     */
    fun dueKeyed(
        ahead: List<Pair<String, Double>>,
        sinceM: Double,
        speedMps: Double,
        announced: Set<String>,
    ): String? {
        if (!speedMps.isFinite() || speedMps < MOVING_FLOOR_MPS) return null
        val lead = leadDistanceM(speedMps)
        return ahead.asSequence()
            .filter { it.first !in announced }
            .map { it.first to (it.second - sinceM) }
            .filter { it.second > 0.0 && it.second <= lead }
            .minByOrNull { it.second }
            ?.first
    }

    /** Group keyed scan results without losing the first point's stable key. */
    fun groupKeyed(
        sortedAhead: List<Pair<String, Double>>,
        joinM: Double = GROUP_DISTANCE_M,
    ): List<Pair<String, Double>> {
        if (sortedAhead.isEmpty()) return emptyList()
        val out = ArrayList<Pair<String, Double>>()
        var first = sortedAhead.first()
        var lastM = first.second
        for (item in sortedAhead.drop(1)) {
            if (item.second - lastM > joinM) {
                out.add(first)
                first = item
            }
            lastM = item.second
        }
        out.add(first)
        return out
    }
}
