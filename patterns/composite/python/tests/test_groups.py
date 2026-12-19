import pytest

from composite.groups import Ship, Squadron


class TestShipWithModules:
    @pytest.fixture
    def under_test(self, a_module):
        return Ship("Swift", a_module("Engine", 60), a_module("Comms", 10))

    def test_weighs_as_much_as_its_modules(self, under_test):
        assert under_test.mass_tonnes == 70

    def test_lists_its_modules_indented_under_its_name(self, under_test):
        assert under_test.describe() == [
            "Swift: 70 t",
            "  Engine: 60 t",
            "  Comms: 10 t",
        ]


class TestSquadronWithShips:
    @pytest.fixture
    def under_test(self, a_module):
        return Squadron(
            "Lunar Freight",
            Ship("Dust Runner", a_module("Cargo bay", 850)),
            Ship("Swift", a_module("Engine", 60)),
        )

    def test_weighs_as_much_as_its_ships(self, under_test):
        assert under_test.mass_tonnes == 910

    def test_lists_each_ship_with_its_modules(self, under_test):
        assert under_test.describe() == [
            "Lunar Freight: 910 t",
            "  Dust Runner: 850 t",
            "    Cargo bay: 850 t",
            "  Swift: 60 t",
            "    Engine: 60 t",
        ]


class TestWhenNested:
    @pytest.fixture
    def under_test(self, a_module):
        return Squadron(
            "Orbital Freight",
            Squadron("Lunar Freight", Ship("Swift", a_module("Engine", 60))),
            Ship("Dust Runner", a_module("Cargo bay", 850)),
        )

    def test_includes_the_mass_of_the_squadrons_inside(self, under_test):
        assert under_test.mass_tonnes == 910

    def test_indents_each_level_one_step_further(self, under_test):
        assert under_test.describe() == [
            "Orbital Freight: 910 t",
            "  Lunar Freight: 60 t",
            "    Swift: 60 t",
            "      Engine: 60 t",
            "  Dust Runner: 850 t",
            "    Cargo bay: 850 t",
        ]


class TestWhenEmpty:
    def test_weighs_nothing(self):
        under_test = Squadron("Lunar Freight")

        assert under_test.mass_tonnes == 0

    def test_describes_only_itself(self):
        under_test = Squadron("Lunar Freight")

        assert under_test.describe() == ["Lunar Freight: 0 t"]
