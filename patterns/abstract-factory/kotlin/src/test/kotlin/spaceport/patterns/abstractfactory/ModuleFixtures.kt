package spaceport.patterns.abstractfactory

fun anyEngine(): Engine = FakeEngine(Site.MARS, "any-engine")

fun anyLifeSupport(): LifeSupport = FakeLifeSupport(Site.MARS, "any-life-support")

fun anyComms(): Comms = FakeComms(Site.MARS, "any-comms")

fun aSupplier(
    engine: Engine = anyEngine(),
    lifeSupport: LifeSupport = anyLifeSupport(),
    comms: Comms = anyComms(),
) = object : ModuleSupplier {
    override fun engine() = engine
    override fun lifeSupport() = lifeSupport
    override fun comms() = comms
}

fun sitesOf(hauler: Hauler) = listOf(hauler.engine.site, hauler.lifeSupport.site, hauler.comms.site)

private data class FakeEngine(override val site: Site, override val description: String) : Engine

private data class FakeLifeSupport(override val site: Site, override val description: String) : LifeSupport

private data class FakeComms(override val site: Site, override val description: String) : Comms
