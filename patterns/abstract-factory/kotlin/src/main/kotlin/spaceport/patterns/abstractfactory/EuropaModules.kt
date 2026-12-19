package spaceport.patterns.abstractfactory

class ShieldedEngine : Engine {
    override val site = Site.EUROPA
    override val description = "radiation-shielded ion engine"
}

class HeatedAirRecycler : LifeSupport {
    override val site = Site.EUROPA
    override val description = "heated air recycler"
}

class HardenedTransceiver : Comms {
    override val site = Site.EUROPA
    override val description = "radiation-hardened transceiver"
}

object EuropaModules : ModuleSupplier {
    override fun engine(): Engine = ShieldedEngine()
    override fun lifeSupport(): LifeSupport = HeatedAirRecycler()
    override fun comms(): Comms = HardenedTransceiver()
}
