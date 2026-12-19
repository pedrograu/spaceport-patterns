package spaceport.patterns.proxy

class CachingProbeLink(
    private val probe: ProbeLink,
    private val missionClock: () -> Long,
    private val windowSeconds: Long,
) : ProbeLink {

    private var cached: ProbeStatus? = null
    private var fetchedAt = 0L

    override fun status(): ProbeStatus {
        val now = missionClock()
        val fresh = cached?.takeIf { now - fetchedAt < windowSeconds }
        return fresh ?: probe.status().also {
            cached = it
            fetchedAt = now
        }
    }
}
