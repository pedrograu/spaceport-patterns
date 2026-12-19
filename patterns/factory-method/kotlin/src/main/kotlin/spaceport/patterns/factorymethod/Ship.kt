package spaceport.patterns.factorymethod

interface Ship {
    val name: String
    val feature: String
}

class DustRunner : Ship {
    override val name = "Dust Runner"
    override val feature = "sealed against dust storms"
}

class IceBreaker : Ship {
    override val name = "Ice Breaker"
    override val feature = "hull heated against the ice"
}
