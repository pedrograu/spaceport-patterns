package spaceport.patterns.decorator

abstract class AddOn(protected val cargo: Cargo, private val name: String) : Cargo by cargo {
    override fun description() = "${cargo.description()}, $name"
}

class CryoStorage(cargo: Cargo) : AddOn(cargo, "cryo-storage") {
    override fun price() = cargo.price() + 300
}

class Insurance(cargo: Cargo) : AddOn(cargo, "insurance") {
    override fun price() = cargo.price() + cargo.price() / 10
}

class PriorityHandling(cargo: Cargo) : AddOn(cargo, "priority") {
    override fun price() = cargo.price() + cargo.price() / 2
}
