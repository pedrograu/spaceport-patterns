package spaceport.patterns.flyweight

data class Marker(val type: MarkerType, val x: Int, val y: Int) {

    fun render() = type.render(x, y)
}
