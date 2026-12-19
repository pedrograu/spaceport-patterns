package spaceport.patterns.strategy

fun anyRoute() = aRoute()

fun aRoute(
    name: String = "any-route",
    from: Place = Place.LUNA,
    to: Place = Place.MARS,
    travelDays: Int = 100,
    fuelTonnes: Int = 500,
    risk: Risk = Risk.MEDIUM,
) = Route(name = name, from = from, to = to, travelDays = travelDays, fuelTonnes = fuelTonnes, risk = risk)

fun aStarChart(vararg routes: Route) = StarChart(routes.toList())
