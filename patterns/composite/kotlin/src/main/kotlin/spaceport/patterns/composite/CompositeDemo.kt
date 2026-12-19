package spaceport.patterns.composite

fun main() {
    val fleet: FleetPart = Squadron(
        "Lunar Freight",
        Ship(
            "Dust Runner",
            ShipModule("Engine", 300),
            ShipModule("Life support", 40),
            ShipModule("Cargo bay", 850),
        ),
        Ship(
            "Swift",
            ShipModule("Engine", 60),
            ShipModule("Life support", 8),
            ShipModule("Comms", 10),
        ),
    )

    fleet.describe().forEach(::println)
    println("Total mass: ${fleet.massTonnes} t")
}
