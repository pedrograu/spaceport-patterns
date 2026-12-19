package spaceport.patterns.builder

enum class Engine(val label: String) { CHEMICAL("chemical"), ION("ion") }

enum class Comms(val label: String) { SHORT_RANGE("short-range"), DEEP_SPACE("deep-space") }

data class Ship(
    val name: String,
    val engine: Engine = Engine.ION,
    val cargoTonnes: Int = 0,
    val crew: Int = 0,
    val lifeSupport: Boolean = false,
    val comms: Comms = Comms.SHORT_RANGE,
) {
    init {
        require(name.isNotBlank()) { "A ship needs a name" }
        require(cargoTonnes >= 0) { "Cargo capacity cannot be negative" }
        require(crew >= 0) { "Crew cannot be negative" }
        require(crew == 0 || lifeSupport) { "A crewed ship needs life support" }
    }
}
