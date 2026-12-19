package spaceport.patterns.mediator

fun anyPad() = aPad()

fun aPad(name: String = "any-pad") = DockingPad(name)

fun anyTug() = aTug()

fun aTug(name: String = "any-tug") = Tug(name)

fun aShip(name: String, control: DockingControl) = Ship(name, control)

fun aDockingControl(
    pads: List<DockingPad> = listOf(anyPad()),
    tugs: List<Tug> = listOf(anyTug()),
    log: (String) -> Unit = {},
) = DockingControl(pads, tugs, log)
