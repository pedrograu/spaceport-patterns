package spaceport.patterns.iterator

class SlottedCargoBay(slotCount: Int) : Iterable<Shipment> {

    private val slots = arrayOfNulls<Shipment>(slotCount)

    fun load(slot: Int, shipment: Shipment) {
        require(slot in slots.indices) { "No slot $slot in a bay of ${slots.size} slots" }
        slots[slot] = shipment
    }

    override fun iterator(): Iterator<Shipment> = iterator {
        for (shipment in slots) {
            if (shipment != null) yield(shipment)
        }
    }
}
