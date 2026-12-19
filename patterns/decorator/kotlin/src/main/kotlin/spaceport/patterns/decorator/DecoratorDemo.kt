package spaceport.patterns.decorator

fun main() {
    val basic = BasicShipment(12)
    val insured = Insurance(basic)
    val fullService = PriorityHandling(Insurance(CryoStorage(basic)))
    val insuredBeforeCryo = CryoStorage(Insurance(basic))

    listOf(basic, insured, fullService, insuredBeforeCryo).forEach(::report)
}

private fun report(cargo: Cargo) {
    println("${cargo.description()}: ${cargo.price()} cr")
}
