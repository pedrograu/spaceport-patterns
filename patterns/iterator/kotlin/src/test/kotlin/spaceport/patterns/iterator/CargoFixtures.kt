package spaceport.patterns.iterator

fun anyShipment() = aShipment()

fun aShipment(
    name: String = "any-shipment",
    weightTonnes: Int = 10,
    destination: Place = Place.MARS,
) = Shipment(name = name, weightTonnes = weightTonnes, destination = destination)

fun aSlottedCargoBayHolding(shipments: List<Shipment>) =
    SlottedCargoBay(shipments.size * 2 + 1).apply {
        shipments.forEachIndexed { i, shipment -> load(i * 2 + 1, shipment) }
    }

fun aPriorityCargoBayHolding(shipments: List<Shipment>) =
    PriorityCargoBay().apply {
        shipments.forEachIndexed { i, shipment -> load(i % 2 + 1, shipment) }
    }
