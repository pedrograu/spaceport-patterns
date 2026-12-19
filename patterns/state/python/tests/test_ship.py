import pytest

from state.ship_state import InvalidAction


class TestWhenNew:
    def test_is_docked(self, any_ship):
        under_test = any_ship

        assert under_test.status == "docked"


class TestOnAnAllowedAction:
    def test_moves_to_the_next_state(self, any_ship):
        under_test = any_ship

        under_test.launch()

        assert under_test.status == "launching"

    def test_returns_to_dock_after_a_full_lifecycle(self, any_ship):
        under_test = any_ship

        under_test.launch()
        under_test.reach_orbit()
        under_test.begin_landing()
        under_test.touch_down()

        assert under_test.status == "docked"


class TestOnARejectedAction:
    def test_explains_why(self, a_ship):
        under_test = a_ship("Swift")

        with pytest.raises(InvalidAction, match="^Swift cannot begin landing: it is docked$"):
            under_test.begin_landing()

    def test_stays_in_the_same_state(self, any_ship):
        under_test = any_ship

        with pytest.raises(InvalidAction):
            under_test.touch_down()

        assert under_test.status == "docked"
