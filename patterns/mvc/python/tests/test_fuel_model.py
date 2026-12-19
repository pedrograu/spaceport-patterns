import pytest


@pytest.fixture
def under_test(a_model, a_ship):
    return a_model(
        a_ship(name="Swift", fuel_percent=40, priority=1),
        a_ship(name="Ore Mule", fuel_percent=35, priority=2),
    )


class TestOnSuccess:
    def test_lists_the_ships_in_the_order_they_were_given(self, under_test):
        assert [s.name for s in under_test.ships] == ["Swift", "Ore Mule"]

    def test_fills_the_tank_when_refuelling(self, under_test):
        under_test.refuel("Ore Mule")

        assert under_test.ship("Ore Mule").fuel_percent == 100

    def test_moves_the_ship_one_step_up_when_raising_its_priority(self, under_test):
        under_test.raise_priority("Ore Mule")

        assert under_test.ship("Ore Mule").priority == 1


class TestWhenSubscribed:
    def test_notifies_the_listener_after_a_refuel(self, under_test):
        calls = []
        under_test.subscribe(lambda: calls.append("changed"))

        under_test.refuel("Swift")

        assert calls == ["changed"]

    def test_notifies_the_listener_after_a_priority_change(self, under_test):
        calls = []
        under_test.subscribe(lambda: calls.append("changed"))

        under_test.raise_priority("Ore Mule")

        assert calls == ["changed"]

    def test_lets_the_listener_read_the_new_state(self, under_test):
        seen = []
        under_test.subscribe(lambda: seen.append(under_test.ship("Swift").fuel_percent))

        under_test.refuel("Swift")

        assert seen == [100]

    def test_stays_silent_when_a_change_is_rejected(self, under_test):
        calls = []
        under_test.subscribe(lambda: calls.append("changed"))

        with pytest.raises(ValueError):
            under_test.raise_priority("Swift")

        assert calls == []


class TestOnError:
    def test_rejects_an_unknown_ship(self, under_test):
        with pytest.raises(ValueError, match="^Unknown ship: Lookout$"):
            under_test.refuel("Lookout")

    def test_rejects_raising_a_ship_already_at_the_top(self, under_test):
        with pytest.raises(ValueError, match="^Swift already has priority 1$"):
            under_test.raise_priority("Swift")

    def test_rejects_the_same_ship_tracked_twice(self, a_model, a_ship):
        with pytest.raises(ValueError, match="^Ship tracked twice: Swift$"):
            a_model(a_ship(name="Swift"), a_ship(name="Swift"))


class TestShipStatusValidation:
    def test_rejects_fuel_below_empty(self, a_ship):
        with pytest.raises(ValueError, match=r"^Fuel must be between 0 and 100%: -1%$"):
            a_ship(fuel_percent=-1)

    def test_rejects_fuel_above_full(self, a_ship):
        with pytest.raises(ValueError, match=r"^Fuel must be between 0 and 100%: 101%$"):
            a_ship(fuel_percent=101)

    def test_rejects_a_priority_below_one(self, a_ship):
        with pytest.raises(ValueError, match="^Priority must be at least 1: 0$"):
            a_ship(priority=0)
