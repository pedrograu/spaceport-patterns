import pytest

from factory_method.ship import DustRunner, IceBreaker
from factory_method.shipyard import EuropaShipyard, MarsShipyard


class TestOnDelivery:
    def test_assembles_tests_and_fuels_the_ship_it_builds(self, a_shipyard, a_ship):
        steps = []
        under_test = a_shipyard(
            name="Tycho shipyard",
            ship=a_ship(name="Test hull", feature="checked for leaks"),
            log=steps.append,
        )

        under_test.deliver()

        assert steps == [
            "Tycho shipyard: assembling Test hull",
            "Tycho shipyard: testing Test hull, checked for leaks",
            "Tycho shipyard: Test hull fuelled and delivered",
        ]

    def test_returns_the_ship_it_builds(self, a_shipyard, any_ship):
        under_test = a_shipyard(ship=any_ship)

        assert under_test.deliver() is any_ship


class TestMarsShipyard:
    def test_delivers_a_dust_runner(self):
        under_test = MarsShipyard(log=lambda step: None)

        assert isinstance(under_test.deliver(), DustRunner)

    def test_tests_the_ship_against_dust_storms(self):
        steps = []
        under_test = MarsShipyard(log=steps.append)

        under_test.deliver()

        assert "Mars shipyard: testing Dust Runner, sealed against dust storms" in steps


class TestEuropaShipyard:
    def test_delivers_an_ice_breaker(self):
        under_test = EuropaShipyard(log=lambda step: None)

        assert isinstance(under_test.deliver(), IceBreaker)

    def test_tests_the_ship_against_the_ice(self):
        steps = []
        under_test = EuropaShipyard(log=steps.append)

        under_test.deliver()

        assert "Europa shipyard: testing Ice Breaker, hull heated against the ice" in steps


SHIPYARDS = pytest.mark.parametrize(
    "shipyard", [MarsShipyard, EuropaShipyard], ids=["mars", "europa"]
)


class TestContract:
    @SHIPYARDS
    def test_assembles_tests_and_fuels_in_that_order(self, shipyard):
        steps = []
        under_test = shipyard(log=steps.append)

        ship = under_test.deliver()

        assert steps == [
            f"{under_test.name}: assembling {ship.name}",
            f"{under_test.name}: testing {ship.name}, {ship.feature}",
            f"{under_test.name}: {ship.name} fuelled and delivered",
        ]

    @SHIPYARDS
    def test_builds_a_new_ship_for_every_delivery(self, shipyard):
        under_test = shipyard(log=lambda step: None)

        assert under_test.deliver() is not under_test.deliver()
