package spaceport.patterns.composite

interface FleetPart {
    val name: String
    val massTonnes: Int
    fun describe(): List<String>

    fun summary() = "$name: $massTonnes t"
}

data class ShipModule(override val name: String, override val massTonnes: Int) : FleetPart {

    init {
        require(massTonnes > 0) { "Mass must be positive: $massTonnes t" }
    }

    override fun describe() = listOf(summary())
}
