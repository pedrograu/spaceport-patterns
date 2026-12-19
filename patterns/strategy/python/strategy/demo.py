from strategy.navigation_computer import NavigationComputer
from strategy.route import Place, Risk, Route
from strategy.route_strategy import fastest, fuel_efficient, safest
from strategy.star_chart import StarChart


def main() -> None:
    chart = StarChart([
        Route("Direct burn", Place.LUNA, Place.MARS, travel_days=70, fuel_tonnes=900, risk=Risk.MEDIUM),
        Route("Venus flyby", Place.LUNA, Place.MARS, travel_days=180, fuel_tonnes=250, risk=Risk.HIGH),
        Route("Hohmann transfer", Place.LUNA, Place.MARS, travel_days=260, fuel_tonnes=400, risk=Risk.LOW),
    ])

    courier = NavigationComputer(chart, fastest)
    hauler = NavigationComputer(chart, fuel_efficient)

    report("Courier", courier.plot(Place.LUNA, Place.MARS))
    report("Hauler", hauler.plot(Place.LUNA, Place.MARS))

    print("Solar storm warning: the hauler switches to the safest route.")
    hauler.strategy = safest
    report("Hauler", hauler.plot(Place.LUNA, Place.MARS))


def report(ship: str, route: Route) -> None:
    print(f"{ship:<8} -> {route.name} ({route.travel_days} days, {route.fuel_tonnes} t of fuel, {route.risk.name} risk)")


if __name__ == "__main__":
    main()
