package spaceport.patterns.visitor

fun insuranceQuote(cargo: Cargo): Int = when (cargo) {
    is BulkCargo -> cargo.weightTonnes * 2
    is HazardousCargo -> cargo.weightTonnes * 10 * cargo.hazardClass
    is PerishableCargo -> cargo.weightTonnes * 5 + 500
}

fun totalInsurance(manifest: List<Cargo>): Int = manifest.sumOf(::insuranceQuote)
