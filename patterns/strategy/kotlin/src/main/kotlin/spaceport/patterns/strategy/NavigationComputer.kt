package spaceport.patterns.strategy

class NavigationComputer(private val chart: StarChart, var strategy: RouteStrategy) {

    fun plot(from: Place, to: Place): Route {
        val candidates = chart.routesBetween(from, to)
        require(candidates.isNotEmpty()) { "No route from $from to $to" }
        return strategy.choose(candidates)
    }
}
