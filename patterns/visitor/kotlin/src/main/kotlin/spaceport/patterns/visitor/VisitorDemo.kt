package spaceport.patterns.visitor

fun main() {
    val manifest = listOf(
        BulkCargo("Iron ore", 400),
        HazardousCargo("Rocket fuel", 50, hazardClass = 3, permitOnBoard = true),
        PerishableCargo("Fresh produce", 20, temperatureLogged = false),
    )

    println("Customs inspection of the Ore Mule:")
    manifest.forEach { println("  ${it.name}: ${customsInspection(it)}") }
    println("Insurance quote: ${totalInsurance(manifest)} cr")
}
