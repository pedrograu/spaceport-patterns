package spaceport.patterns.strategy

class StarChart(private val routes: List<Route>) {

    fun routesBetween(from: Place, to: Place): List<Route> =
        routes.filter { it.from == from && it.to == to }
}
