package spaceport.patterns.command

fun anyCommand() = aCommand("any-command", mutableListOf())

fun aCommand(description: String, calls: MutableList<String>) = object : Command {
    override val description = description

    override fun execute() {
        calls += "execute $description"
    }

    override fun undo() {
        calls += "undo $description"
    }
}

class ShipSystems {
    val panels = SolarPanels()
    val bay = CargoBay()
    val thrusters = Thrusters()

    fun snapshot() = listOf(panels.isDeployed, bay.isOpen, thrusters.speed)
}

fun aShipWithSystemsOff() = ShipSystems()

fun aShipWithSystemsOn() = ShipSystems().apply {
    panels.deploy()
    bay.open()
    thrusters.fire(20)
}
