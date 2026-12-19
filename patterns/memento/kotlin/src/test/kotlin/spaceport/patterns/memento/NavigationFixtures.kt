package spaceport.patterns.memento

fun anyNavigationComputer() = aNavigationComputer()

fun aNavigationComputer(
    position: String = "any-position",
    heading: Int = 90,
    fuel: Int = 100,
) = NavigationComputer(position = position, heading = heading, fuel = fuel)
