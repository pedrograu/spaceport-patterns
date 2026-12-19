package spaceport.patterns.flyweight

class MarkerTypes {

    private val created = mutableMapOf<String, MarkerType>()

    operator fun get(key: String): MarkerType = created.getOrPut(key) { create(key) }

    val count: Int
        get() = created.size

    private fun create(key: String) = when (key) {
        "hazard" -> MarkerType(
            "Hazard buoy", "!", "red",
            "Debris or radiation ahead. Keep at least 50 km clear and report any change to mission control.",
        )
        "waypoint" -> MarkerType(
            "Waypoint", "*", "blue",
            "A fixed point on a published route. Pass within 5 km and log the time of passing.",
        )
        "refuelling" -> MarkerType(
            "Refuelling station", "F", "green",
            "Sells fuel to passing ships. Request a docking slot before approaching.",
        )
        else -> throw IllegalArgumentException("Unknown marker type: $key")
    }
}
