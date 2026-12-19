import pytest

from composite.groups import Ship, Squadron


@pytest.fixture(params=["ship_module", "ship", "empty_squadron", "nested_squadron"])
def under_test(request, a_module, any_module):
    parts = {
        "ship_module": lambda: any_module,
        "ship": lambda: Ship("Swift", a_module("Engine", 60), a_module("Comms", 10)),
        "empty_squadron": lambda: Squadron("Lunar Freight"),
        "nested_squadron": lambda: Squadron(
            "Orbital Freight", Squadron("Lunar Freight", Ship("Swift", any_module)), any_module
        ),
    }
    return parts[request.param]()


class TestContract:
    def test_starts_its_description_with_its_name_and_mass(self, under_test):
        assert under_test.describe()[0] == f"{under_test.name}: {under_test.mass_tonnes} t"

    def test_indents_every_line_after_the_first(self, under_test):
        assert all(line.startswith("  ") for line in under_test.describe()[1:])

    def test_never_weighs_less_than_nothing(self, under_test):
        assert under_test.mass_tonnes >= 0
