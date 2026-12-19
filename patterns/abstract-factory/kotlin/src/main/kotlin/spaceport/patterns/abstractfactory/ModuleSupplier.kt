package spaceport.patterns.abstractfactory

interface ModuleSupplier {
    fun engine(): Engine
    fun lifeSupport(): LifeSupport
    fun comms(): Comms
}
