package spaceport.patterns.flyweight

fun anyMarkerType() = aMarkerType()

fun aMarkerType(
    name: String = "Hazard buoy",
    symbol: String = "!",
    colour: String = "red",
    description: String = "any-description",
) = MarkerType(name = name, symbol = symbol, colour = colour, description = description)

fun aStarChart() = StarChart(MarkerTypes())
