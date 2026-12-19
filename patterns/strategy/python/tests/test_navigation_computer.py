import pytest

from strategy.navigation_computer import NavigationComputer
from strategy.route import Place, Risk
from strategy.route_strategy import fastest, safest


class TestOnSuccess:
    def test_offers_the_strategy_only_the_routes_between_the_places(self, a_route, a_star_chart):
        offered = []

        def recording_strategy(candidates):
            offered.extend(candidates)
            return candidates[0]

        under_test = NavigationComputer(
            a_star_chart(
                a_route(name="Direct burn", origin=Place.LUNA, destination=Place.MARS),
                a_route(name="Ice run", origin=Place.LUNA, destination=Place.EUROPA),
                a_route(name="Hohmann transfer", origin=Place.LUNA, destination=Place.MARS),
            ),
            recording_strategy,
        )

        under_test.plot(Place.LUNA, Place.MARS)

        assert [r.name for r in offered] == ["Direct burn", "Hohmann transfer"]

    def test_returns_the_route_the_strategy_chooses(self, a_route, a_star_chart):
        under_test = NavigationComputer(
            a_star_chart(a_route(name="Direct burn"), a_route(name="Hohmann transfer")),
            lambda candidates: candidates[-1],
        )

        plotted = under_test.plot(Place.LUNA, Place.MARS)

        assert plotted.name == "Hohmann transfer"

    def test_uses_the_new_strategy_after_a_switch(self, a_route, a_star_chart):
        under_test = NavigationComputer(
            a_star_chart(
                a_route(name="Direct burn", travel_days=70, risk=Risk.MEDIUM),
                a_route(name="Hohmann transfer", travel_days=260, risk=Risk.LOW),
            ),
            fastest,
        )

        under_test.strategy = safest
        plotted = under_test.plot(Place.LUNA, Place.MARS)

        assert plotted.name == "Hohmann transfer"


class TestOnError:
    def test_rejects_a_journey_with_no_known_route(self, any_route, a_star_chart):
        under_test = NavigationComputer(a_star_chart(any_route), fastest)

        with pytest.raises(ValueError, match="^No route from MARS to EUROPA$"):
            under_test.plot(Place.MARS, Place.EUROPA)
