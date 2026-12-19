import pytest

from mvc.panels import ShipPanel, SummaryPanel


class TestShipPanelForAKnownShip:
    def test_shows_only_its_ship(self, a_ship):
        under_test = ShipPanel("Ore Mule")

        lines = under_test.render([
            a_ship(name="Swift", fuel_percent=100, priority=1),
            a_ship(name="Ore Mule", fuel_percent=35, priority=2),
        ])

        assert lines == ["Ore Mule |  35% fuel | priority 2"]


class TestShipPanelForAnUnknownShip:
    def test_rejects_the_ship(self, a_ship):
        under_test = ShipPanel("Lookout")

        with pytest.raises(ValueError, match="^Unknown ship: Lookout$"):
            under_test.render([a_ship(name="Swift")])


class TestSummaryPanel:
    def test_counts_the_ships_below_half_a_tank(self, a_ship):
        under_test = SummaryPanel()

        lines = under_test.render([a_ship(fuel_percent=40), a_ship(fuel_percent=35), a_ship(fuel_percent=80)])

        assert lines == ["Fuel dashboard | low on fuel: 2 of 3"]

    def test_does_not_count_a_ship_at_exactly_half_a_tank(self, a_ship):
        under_test = SummaryPanel()

        lines = under_test.render([a_ship(fuel_percent=50)])

        assert lines == ["Fuel dashboard | low on fuel: 0 of 1"]
