import pytest

from state.ship_state import Docked, InOrbit, InvalidAction, Landing, Launching, ShipState


class TestDocked:
    under_test = Docked()

    def test_launching_starts_the_launch(self, any_ship):
        assert isinstance(self.under_test.launch(any_ship), Launching)

    def test_cannot_reach_orbit(self, a_ship):
        with pytest.raises(InvalidAction, match="^Swift cannot reach orbit: it is docked$"):
            self.under_test.reach_orbit(a_ship("Swift"))

    def test_cannot_begin_landing(self, a_ship):
        with pytest.raises(InvalidAction, match="^Swift cannot begin landing: it is docked$"):
            self.under_test.begin_landing(a_ship("Swift"))

    def test_cannot_touch_down(self, a_ship):
        with pytest.raises(InvalidAction, match="^Swift cannot touch down: it is docked$"):
            self.under_test.touch_down(a_ship("Swift"))


class TestLaunching:
    under_test = Launching()

    def test_reaching_orbit_puts_the_ship_in_orbit(self, any_ship):
        assert isinstance(self.under_test.reach_orbit(any_ship), InOrbit)

    def test_cannot_launch(self, a_ship):
        with pytest.raises(InvalidAction, match="^Swift cannot launch: it is launching$"):
            self.under_test.launch(a_ship("Swift"))

    def test_cannot_begin_landing(self, a_ship):
        with pytest.raises(InvalidAction, match="^Swift cannot begin landing: it is launching$"):
            self.under_test.begin_landing(a_ship("Swift"))

    def test_cannot_touch_down(self, a_ship):
        with pytest.raises(InvalidAction, match="^Swift cannot touch down: it is launching$"):
            self.under_test.touch_down(a_ship("Swift"))


class TestInOrbit:
    under_test = InOrbit()

    def test_beginning_the_landing_starts_the_landing(self, any_ship):
        assert isinstance(self.under_test.begin_landing(any_ship), Landing)

    def test_cannot_launch(self, a_ship):
        with pytest.raises(InvalidAction, match="^Swift cannot launch: it is in orbit$"):
            self.under_test.launch(a_ship("Swift"))

    def test_cannot_reach_orbit(self, a_ship):
        with pytest.raises(InvalidAction, match="^Swift cannot reach orbit: it is in orbit$"):
            self.under_test.reach_orbit(a_ship("Swift"))

    def test_cannot_touch_down(self, a_ship):
        with pytest.raises(InvalidAction, match="^Swift cannot touch down: it is in orbit$"):
            self.under_test.touch_down(a_ship("Swift"))


class TestLanding:
    under_test = Landing()

    def test_touching_down_docks_the_ship(self, any_ship):
        assert isinstance(self.under_test.touch_down(any_ship), Docked)

    def test_cannot_launch(self, a_ship):
        with pytest.raises(InvalidAction, match="^Swift cannot launch: it is landing$"):
            self.under_test.launch(a_ship("Swift"))

    def test_cannot_reach_orbit(self, a_ship):
        with pytest.raises(InvalidAction, match="^Swift cannot reach orbit: it is landing$"):
            self.under_test.reach_orbit(a_ship("Swift"))

    def test_cannot_begin_landing(self, a_ship):
        with pytest.raises(InvalidAction, match="^Swift cannot begin landing: it is landing$"):
            self.under_test.begin_landing(a_ship("Swift"))


ACTIONS = ["launch", "reach_orbit", "begin_landing", "touch_down"]

STATES = pytest.mark.parametrize(
    "under_test", [Docked(), Launching(), InOrbit(), Landing()], ids=["docked", "launching", "in_orbit", "landing"]
)


def _allowed(state: ShipState, ship) -> list[ShipState]:
    outcomes = []
    for action in ACTIONS:
        try:
            outcomes.append(getattr(state, action)(ship))
        except InvalidAction:
            pass
    return outcomes


class TestContract:
    @STATES
    def test_allows_exactly_one_action(self, under_test, any_ship):
        assert len(_allowed(under_test, any_ship)) == 1

    @STATES
    def test_leads_to_a_different_state(self, under_test, any_ship):
        [next_state] = _allowed(under_test, any_ship)

        assert next_state.status != under_test.status
