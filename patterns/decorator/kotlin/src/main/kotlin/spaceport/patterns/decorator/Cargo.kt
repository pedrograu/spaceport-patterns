package spaceport.patterns.decorator

interface Cargo {
    fun price(): Int
    fun description(): String
}

data class BasicShipment(val weightTonnes: Int) : Cargo {

    init {
        require(weightTonnes > 0) { "Weight must be positive: $weightTonnes t" }
    }

    override fun price() = weightTonnes * PRICE_PER_TONNE

    override fun description() = "Basic shipment ($weightTonnes t)"

    private companion object {
        const val PRICE_PER_TONNE = 100
    }
}
