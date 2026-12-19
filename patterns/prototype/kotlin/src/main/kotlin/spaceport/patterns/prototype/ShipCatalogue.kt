package spaceport.patterns.prototype

class ShipCatalogue {

    private val templates = mutableMapOf<String, Ship>()

    fun register(key: String, prototype: Ship) {
        require(key !in templates) { "A template named $key is already registered" }
        templates[key] = prototype
    }

    fun create(key: String): Ship {
        val prototype = requireNotNull(templates[key]) { "No template named $key" }
        return prototype.copy()
    }
}
