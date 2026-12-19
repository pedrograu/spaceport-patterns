package spaceport.patterns.abstractfactory

enum class Site { MARS, EUROPA }

interface Engine {
    val site: Site
    val description: String
}

interface LifeSupport {
    val site: Site
    val description: String
}

interface Comms {
    val site: Site
    val description: String
}
