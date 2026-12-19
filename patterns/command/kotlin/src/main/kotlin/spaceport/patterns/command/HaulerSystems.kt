package spaceport.patterns.command

class SolarPanels {
    var isDeployed = false
        private set

    fun deploy() {
        isDeployed = true
    }

    fun retract() {
        isDeployed = false
    }
}

class CargoBay {
    var isOpen = false
        private set

    fun open() {
        isOpen = true
    }

    fun close() {
        isOpen = false
    }
}

class Thrusters {
    var speed = 0
        private set

    fun fire(seconds: Int) {
        speed += seconds
    }

    fun fireReverse(seconds: Int) {
        speed -= seconds
    }
}
