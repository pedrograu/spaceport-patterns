package spaceport.patterns.abstractfactory

class DustFilteredEngine : Engine {
    override val site = Site.MARS
    override val description = "dust-filtered ion engine"
}

class DryAirRecycler : LifeSupport {
    override val site = Site.MARS
    override val description = "dry-air recycler"
}

class StormProofRelay : Comms {
    override val site = Site.MARS
    override val description = "storm-proof relay"
}

object MarsModules : ModuleSupplier {
    override fun engine(): Engine = DustFilteredEngine()
    override fun lifeSupport(): LifeSupport = DryAirRecycler()
    override fun comms(): Comms = StormProofRelay()
}
