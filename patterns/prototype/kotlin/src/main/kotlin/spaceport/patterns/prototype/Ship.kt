package spaceport.patterns.prototype

class Ship(name: String, val crew: Int, modules: List<String>) {

    var name: String = requireName(name)
        set(value) {
            field = requireName(value)
        }

    private val fitted = modules.toMutableList()

    val modules: List<String>
        get() = fitted.toList()

    fun copy() = Ship(name, crew, fitted)

    fun addModule(module: String) {
        fitted += module
    }
}

private fun requireName(name: String): String {
    require(name.isNotBlank()) { "A ship needs a name" }
    return name
}
