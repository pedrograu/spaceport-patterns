package spaceport.patterns.iterator

class PriorityCargoBay : Iterable<Shipment> {

    private val byPriority = sortedMapOf<Int, MutableList<Shipment>>()

    fun load(priority: Int, shipment: Shipment) {
        byPriority.getOrPut(priority) { mutableListOf() } += shipment
    }

    override fun iterator(): Iterator<Shipment> = byPriority.values.flatten().iterator()
}
