package spaceport.patterns.command

interface Command {
    val description: String
    fun execute()
    fun undo()
}

class DeploySolarPanels(private val panels: SolarPanels) : Command {
    override val description = "Deploy solar panels"
    private var wereDeployed = false

    override fun execute() {
        wereDeployed = panels.isDeployed
        panels.deploy()
    }

    override fun undo() {
        if (!wereDeployed) panels.retract()
    }
}

class OpenCargoBay(private val bay: CargoBay) : Command {
    override val description = "Open cargo bay"
    private var wasOpen = false

    override fun execute() {
        wasOpen = bay.isOpen
        bay.open()
    }

    override fun undo() {
        if (!wasOpen) bay.close()
    }
}

class FireThrusters(private val thrusters: Thrusters, private val seconds: Int) : Command {
    init {
        require(seconds >= 1) { "A burn must last at least 1 s" }
    }

    override val description = "Fire thrusters for $seconds s"

    override fun execute() = thrusters.fire(seconds)

    override fun undo() = thrusters.fireReverse(seconds)
}

class MacroCommand(override val description: String, vararg commands: Command) : Command {
    private val commands = commands.toList()

    override fun execute() = commands.forEach { it.execute() }

    override fun undo() = commands.asReversed().forEach { it.undo() }
}
