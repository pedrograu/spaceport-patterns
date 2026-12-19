import dataclasses

import pytest

from builder.ship import Comms, Engine, Ship


class TestOnSuccess:
    def test_fills_in_defaults_for_the_parts_not_named(self):
        under_test = Ship(name="Lookout")

        assert under_test.engine == Engine.ION
        assert under_test.cargo_tonnes == 0
        assert under_test.crew == 0
        assert under_test.life_support is False
        assert under_test.comms == Comms.SHORT_RANGE

    def test_keeps_every_part_named(self):
        under_test = Ship(
            name="Swift",
            engine=Engine.CHEMICAL,
            cargo_tonnes=20,
            crew=2,
            life_support=True,
            comms=Comms.DEEP_SPACE,
        )

        assert under_test.name == "Swift"
        assert under_test.engine == Engine.CHEMICAL
        assert under_test.cargo_tonnes == 20
        assert under_test.crew == 2
        assert under_test.life_support is True
        assert under_test.comms == Comms.DEEP_SPACE

    def test_accepts_the_arguments_in_any_order(self):
        under_test = Ship(life_support=True, crew=2, cargo_tonnes=20, name="Swift")

        assert under_test == Ship(name="Swift", cargo_tonnes=20, crew=2, life_support=True)

    def test_replace_leaves_the_original_ship_unchanged(self, a_crewed_ship):
        under_test = a_crewed_ship(crew=2)

        dataclasses.replace(under_test, crew=6)

        assert under_test.crew == 2


class TestOnError:
    def test_rejects_a_blank_name(self):
        with pytest.raises(ValueError, match="^A ship needs a name$"):
            Ship(name="  ")

    def test_rejects_a_negative_cargo_capacity(self):
        with pytest.raises(ValueError, match="^Cargo capacity cannot be negative$"):
            Ship(name="any-ship", cargo_tonnes=-1)

    def test_rejects_a_negative_crew(self):
        with pytest.raises(ValueError, match="^Crew cannot be negative$"):
            Ship(name="any-ship", crew=-1)

    def test_rejects_a_crewed_ship_without_life_support(self):
        with pytest.raises(ValueError, match="^A crewed ship needs life support$"):
            Ship(name="Ore Mule", crew=4)

    def test_rejects_a_replace_that_breaks_a_rule(self, a_crewed_ship):
        under_test = a_crewed_ship()

        with pytest.raises(ValueError, match="^A crewed ship needs life support$"):
            dataclasses.replace(under_test, life_support=False)

    def test_rejects_positional_arguments(self):
        with pytest.raises(TypeError):
            Ship("Swift", Engine.CHEMICAL, 20, 2, True)

    def test_rejects_changing_a_part_after_creation(self, a_crewed_ship):
        under_test = a_crewed_ship()

        with pytest.raises(dataclasses.FrozenInstanceError):
            under_test.crew = 0
