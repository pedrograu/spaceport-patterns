package spaceport.patterns.strategy

enum class Place { EARTH, LUNA, MARS, EUROPA }

enum class Risk { LOW, MEDIUM, HIGH }

data class Route(
    val name: String,
    val from: Place,
    val to: Place,
    val travelDays: Int,
    val fuelTonnes: Int,
    val risk: Risk,
)
