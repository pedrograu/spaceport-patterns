package spaceport.patterns.builder

fun aCrewedShip(crew: Int = 2) = Ship(name = "any-ship", crew = crew, lifeSupport = true)
