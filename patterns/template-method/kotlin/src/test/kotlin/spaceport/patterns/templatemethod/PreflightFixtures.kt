package spaceport.patterns.templatemethod

fun anyChecklist(log: (String) -> Unit = {}) = aChecklist(log = log)

fun aChecklist(
    ship: String = "any-ship",
    cargoStep: String = "any-cargo-step",
    crewed: Boolean = true,
    log: (String) -> Unit = {},
) = object : PreflightChecklist(ship, log) {
    override fun checkCargo() = record(cargoStep)

    override fun needsCrewBriefing() = crewed
}
