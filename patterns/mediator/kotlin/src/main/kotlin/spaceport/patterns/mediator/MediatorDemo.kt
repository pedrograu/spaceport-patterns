package spaceport.patterns.mediator

fun main() {
    val control = DockingControl(
        pads = listOf(DockingPad("Pad 1")),
        tugs = listOf(Tug("Tug 1")),
        log = ::println,
    )

    val swift = Ship("Swift", control)
    val oreMule = Ship("Ore Mule", control)

    swift.requestDocking()
    oreMule.requestDocking()
    swift.depart()
}
