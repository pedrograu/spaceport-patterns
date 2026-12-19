package spaceport.patterns.strategy

import spaceport.patterns.strategy.Place.LUNA
import spaceport.patterns.strategy.Place.MARS

fun main() {
    val chart = StarChart(
        listOf(
            Route("Direct burn", LUNA, MARS, travelDays = 70, fuelTonnes = 900, risk = Risk.MEDIUM),
            Route("Venus flyby", LUNA, MARS, travelDays = 180, fuelTonnes = 250, risk = Risk.HIGH),
            Route("Hohmann transfer", LUNA, MARS, travelDays = 260, fuelTonnes = 400, risk = Risk.LOW),
        )
    )

    val courier = NavigationComputer(chart, fastest)
    val hauler = NavigationComputer(chart, fuelEfficient)

    report("Courier", courier.plot(LUNA, MARS))
    report("Hauler", hauler.plot(LUNA, MARS))

    println("Solar storm warning: the hauler switches to the safest route.")
    hauler.strategy = safest
    report("Hauler", hauler.plot(LUNA, MARS))
}

private fun report(ship: String, route: Route) {
    println("%-8s -> %s (%d days, %d t of fuel, %s risk)".format(ship, route.name, route.travelDays, route.fuelTonnes, route.risk))
}
