package spaceport.patterns.interpreter

fun main() {
    val parser = RuleParser()
    val rules = listOf("fuel < 20 or hull > 1000", "fuel < 50 and hull > 800")
    val expressions = rules.map(parser::parse)
    rules.forEachIndexed { i, rule -> println("Rule ${i + 1}: $rule") }

    listOf(
        TelemetryReading("Swift", fuelPercent = 82, hullKelvin = 640),
        TelemetryReading("Swift", fuelPercent = 45, hullKelvin = 900),
        TelemetryReading("Swift", fuelPercent = 15, hullKelvin = 700),
    ).forEach { reading ->
        val fired = expressions.indices.filter { expressions[it].interpret(reading) }.map { "rule ${it + 1}" }
        val alert = if (fired.isEmpty()) "no alert" else fired.joinToString(", ")
        println("${reading.ship}, fuel ${reading.fuelPercent}%, hull ${reading.hullKelvin} K -> $alert")
    }

    try {
        parser.parse("fuel < 20 and")
    } catch (e: IllegalArgumentException) {
        println("Rejected \"fuel < 20 and\": ${e.message}")
    }
}
