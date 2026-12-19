package spaceport.patterns.iterator

import spaceport.patterns.iterator.Place.EARTH
import spaceport.patterns.iterator.Place.EUROPA
import spaceport.patterns.iterator.Place.MARS

fun main() {
    val hauler = SlottedCargoBay(5)
    hauler.load(0, Shipment("Mining drills", 30, MARS))
    hauler.load(2, Shipment("Water ice", 55, EARTH))
    hauler.load(4, Shipment("Habitat panels", 20, EUROPA))

    val courier = PriorityCargoBay()
    courier.load(2, Shipment("Survey drones", 3, MARS))
    courier.load(1, Shipment("Medical supplies", 2, EUROPA))
    courier.load(1, Shipment("Lab samples", 1, EARTH))

    val printer = ManifestPrinter(::println)
    printer.print("Hauler", hauler)
    printer.print("Courier Swift", courier)
}
