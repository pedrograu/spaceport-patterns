package spaceport.patterns.flyweight

data class MarkerType(val name: String, val symbol: String, val colour: String, val description: String) {

    fun render(x: Int, y: Int) = "[$symbol] $name ($colour) at ($x, $y)"
}
