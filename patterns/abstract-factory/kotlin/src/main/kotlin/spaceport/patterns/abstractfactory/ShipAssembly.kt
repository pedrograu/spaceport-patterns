package spaceport.patterns.abstractfactory

data class Hauler(val engine: Engine, val lifeSupport: LifeSupport, val comms: Comms)

class ShipAssembly(private val supplier: ModuleSupplier) {

    fun buildHauler() = Hauler(supplier.engine(), supplier.lifeSupport(), supplier.comms())
}
