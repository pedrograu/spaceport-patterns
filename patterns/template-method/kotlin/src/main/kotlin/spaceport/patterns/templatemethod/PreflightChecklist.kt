package spaceport.patterns.templatemethod

abstract class PreflightChecklist(private val ship: String, private val log: (String) -> Unit) {

    fun run() {
        checkHull()
        checkFuel()
        checkCargo()
        if (needsCrewBriefing()) {
            briefCrew()
        }
        record("cleared for launch")
    }

    protected abstract fun checkCargo()

    protected open fun needsCrewBriefing() = true

    protected fun record(step: String) = log("$ship: $step")

    private fun checkHull() = record("hull sealed")

    private fun checkFuel() = record("fuel tanks full")

    private fun briefCrew() = record("crew briefed")
}

class HaulerPreflight(log: (String) -> Unit = ::println) : PreflightChecklist("Hauler", log) {
    override fun checkCargo() = record("bulk cargo strapped down")
}

class CourierPreflight(log: (String) -> Unit = ::println) : PreflightChecklist("Courier", log) {
    override fun checkCargo() = record("valuables locked in the safe")
}

class ProbePreflight(log: (String) -> Unit = ::println) : PreflightChecklist("Probe", log) {
    override fun checkCargo() = record("instruments stowed")

    override fun needsCrewBriefing() = false
}
