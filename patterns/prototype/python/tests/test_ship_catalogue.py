import pytest

from prototype.ship_catalogue import ShipCatalogue


@pytest.fixture
def under_test() -> ShipCatalogue:
    return ShipCatalogue()


class TestOnSuccess:
    def test_creates_a_copy_of_the_registered_template(self, under_test, a_ship):
        template = a_ship(name="Standard courier")
        under_test.register("standard courier", template)

        ship = under_test.create("standard courier")

        assert ship == template
        assert ship is not template

    def test_creates_a_new_ship_on_every_call(self, under_test, any_ship):
        under_test.register("standard courier", any_ship)

        first = under_test.create("standard courier")
        second = under_test.create("standard courier")

        assert first is not second

    def test_creates_from_the_template_registered_under_the_key(self, under_test, a_ship):
        under_test.register("standard courier", a_ship(name="Standard courier"))
        under_test.register("ore hauler", a_ship(name="Ore hauler"))

        ship = under_test.create("ore hauler")

        assert ship.name == "Ore hauler"


class TestOnError:
    def test_rejects_an_unknown_key(self, under_test, any_ship):
        under_test.register("standard courier", any_ship)

        with pytest.raises(ValueError, match="^No template named heavy tug$"):
            under_test.create("heavy tug")

    def test_rejects_a_key_that_is_already_registered(self, under_test, any_ship):
        under_test.register("standard courier", any_ship)

        with pytest.raises(ValueError, match="^A template named standard courier is already registered$"):
            under_test.register("standard courier", any_ship)
