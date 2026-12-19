package spaceport.patterns.state

class Ship(val name: String) {

    private var state: ShipState = Docked

    val status get() = state.status

    fun launch() { state = state.launch(this) }

    fun reachOrbit() { state = state.reachOrbit(this) }

    fun beginLanding() { state = state.beginLanding(this) }

    fun touchDown() { state = state.touchDown(this) }
}
