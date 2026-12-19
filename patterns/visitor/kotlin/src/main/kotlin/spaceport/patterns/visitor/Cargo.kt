package spaceport.patterns.visitor

sealed interface Cargo {
    val name: String
    val weightTonnes: Int
}

data class BulkCargo(override val name: String, override val weightTonnes: Int) : Cargo {
    init {
        requirePositiveWeight(weightTonnes)
    }
}

data class HazardousCargo(
    override val name: String,
    override val weightTonnes: Int,
    val hazardClass: Int,
    val permitOnBoard: Boolean,
) : Cargo {
    init {
        requirePositiveWeight(weightTonnes)
        require(hazardClass in 1..9) { "Hazard class must be between 1 and 9: $hazardClass" }
    }
}

data class PerishableCargo(
    override val name: String,
    override val weightTonnes: Int,
    val temperatureLogged: Boolean,
) : Cargo {
    init {
        requirePositiveWeight(weightTonnes)
    }
}

private fun requirePositiveWeight(weightTonnes: Int) =
    require(weightTonnes > 0) { "Weight must be positive: $weightTonnes t" }
