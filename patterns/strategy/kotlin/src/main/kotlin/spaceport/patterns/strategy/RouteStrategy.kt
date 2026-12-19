package spaceport.patterns.strategy

fun interface RouteStrategy {
    fun choose(candidates: List<Route>): Route
}

val fastest = RouteStrategy { routes -> routes.minBy { it.travelDays } }

val fuelEfficient = RouteStrategy { routes -> routes.minBy { it.fuelTonnes } }

val safest = RouteStrategy { routes -> routes.minWith(compareBy({ it.risk }, { it.travelDays })) }
