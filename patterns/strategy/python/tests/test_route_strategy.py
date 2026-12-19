import pytest

from strategy.route import Risk
from strategy.route_strategy import fastest, fuel_efficient, safest


class TestFastest:
    def test_chooses_the_route_with_the_fewest_travel_days(self, a_route):
        under_test = fastest

        chosen = under_test([
            a_route(name="Hohmann transfer", travel_days=260),
            a_route(name="Direct burn", travel_days=70),
            a_route(name="Venus flyby", travel_days=180),
        ])

        assert chosen.name == "Direct burn"


class TestFuelEfficient:
    def test_chooses_the_route_that_burns_the_least_fuel(self, a_route):
        under_test = fuel_efficient

        chosen = under_test([
            a_route(name="Direct burn", fuel_tonnes=900),
            a_route(name="Venus flyby", fuel_tonnes=250),
            a_route(name="Hohmann transfer", fuel_tonnes=400),
        ])

        assert chosen.name == "Venus flyby"


class TestSafest:
    def test_chooses_the_route_with_the_lowest_risk(self, a_route):
        under_test = safest

        chosen = under_test([
            a_route(name="Venus flyby", risk=Risk.HIGH),
            a_route(name="Hohmann transfer", risk=Risk.LOW),
            a_route(name="Direct burn", risk=Risk.MEDIUM),
        ])

        assert chosen.name == "Hohmann transfer"

    def test_chooses_the_quicker_route_when_risks_tie(self, a_route):
        under_test = safest

        chosen = under_test([
            a_route(name="Long way round", risk=Risk.LOW, travel_days=300),
            a_route(name="Hohmann transfer", risk=Risk.LOW, travel_days=260),
        ])

        assert chosen.name == "Hohmann transfer"


STRATEGIES = pytest.mark.parametrize(
    "under_test", [fastest, fuel_efficient, safest], ids=["fastest", "fuel_efficient", "safest"]
)


class TestContract:
    @STRATEGIES
    def test_chooses_one_of_the_candidates(self, under_test, a_route):
        candidates = [
            a_route(name="Direct burn", travel_days=70, fuel_tonnes=900, risk=Risk.MEDIUM),
            a_route(name="Venus flyby", travel_days=180, fuel_tonnes=250, risk=Risk.HIGH),
            a_route(name="Hohmann transfer", travel_days=260, fuel_tonnes=400, risk=Risk.LOW),
        ]

        assert under_test(candidates) in candidates

    @STRATEGIES
    def test_chooses_the_only_candidate_when_there_is_one(self, under_test, any_route):
        assert under_test([any_route]) == any_route
