package spaceport.patterns.flyweight

fun main() {
    val chart = StarChart(MarkerTypes())
    val keys = listOf("hazard", "waypoint", "refuelling")
    repeat(10_000) { i ->
        chart.place(keys[i % keys.size], i * 7 % 1000, i * 13 % 1000)
    }

    val markers = chart.markers
    println("Placed ${chart.markerCount} markers on the star chart")
    println("Marker type objects in memory: ${chart.typeCount}")
    markers.take(3).forEach { println(it.render()) }
    val shared = markers[0].type === markers[3].type
    println("Markers 0 and 3 share one type object: ${if (shared) "yes" else "no"}")
}
