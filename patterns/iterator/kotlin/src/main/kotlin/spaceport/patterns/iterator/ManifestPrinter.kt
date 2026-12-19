package spaceport.patterns.iterator

class ManifestPrinter(private val screen: (String) -> Unit) {

    fun print(ship: String, cargo: Iterable<Shipment>) {
        screen("$ship manifest:")
        var empty = true
        for (shipment in cargo) {
            screen("  %-16s %3d t -> %s".format(shipment.name, shipment.weightTonnes, shipment.destination))
            empty = false
        }
        if (empty) screen("  (empty)")
    }
}
