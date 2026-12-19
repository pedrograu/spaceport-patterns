package spaceport.patterns.flyweight

class StarChart(private val types: MarkerTypes) {

    private val placed = mutableListOf<Marker>()

    val markers: List<Marker>
        get() = placed

    val markerCount: Int
        get() = placed.size

    val typeCount: Int
        get() = types.count

    fun place(typeKey: String, x: Int, y: Int): Marker =
        Marker(types[typeKey], x, y).also { placed += it }
}
