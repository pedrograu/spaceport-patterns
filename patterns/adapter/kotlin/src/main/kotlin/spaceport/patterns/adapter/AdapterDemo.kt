package spaceport.patterns.adapter

fun main() {
    val swift = ShipComputer("Swift", fuelPercent = 82, hullKelvin = 640)
    val lantern = LegacyProbe("Lantern", "FUEL=40;TEMP=-63")

    println("Lantern transmits: ${lantern.transmit()}")

    val dashboard = Dashboard(listOf(swift, lantern.asTelemetrySource()), ::println)

    println("Mission control dashboard:")
    dashboard.refresh()
}
