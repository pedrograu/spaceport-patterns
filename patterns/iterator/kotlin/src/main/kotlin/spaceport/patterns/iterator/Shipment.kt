package spaceport.patterns.iterator

enum class Place { EARTH, LUNA, MARS, EUROPA }

data class Shipment(val name: String, val weightTonnes: Int, val destination: Place)
