package spaceport.patterns.mediator

class Ship(val name: String, private val control: DockingControl) {

    fun requestDocking() = control.requestDocking(this)

    fun depart() = control.departed(this)
}

class DockingPad(val name: String) {

    var isFree = true
        private set

    fun occupy() {
        check(isFree) { "$name is already occupied" }
        isFree = false
    }

    fun release() {
        check(!isFree) { "$name is not occupied" }
        isFree = true
    }
}

class Tug(val name: String) {

    var isFree = true
        private set

    fun assign() {
        check(isFree) { "$name is already busy" }
        isFree = false
    }

    fun release() {
        check(!isFree) { "$name is not busy" }
        isFree = true
    }
}
