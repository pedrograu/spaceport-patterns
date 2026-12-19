import pytest

from facade.launch_sequence import LaunchSequence


@pytest.fixture
def under_test(screen, a_launch_sequence) -> LaunchSequence:
    return a_launch_sequence(screen.append)


class TestWhenLaunching:
    def test_runs_the_launch_steps_in_order(self, under_test, screen):
        under_test.launch("Swift")

        assert screen == [
            "Fuel system     | Swift: tanks filled",
            "Comms           | Swift: link to launch control checked",
            "Flight computer | Swift: course loaded",
            "Docking clamps  | Swift: released",
            "Flight computer | Swift: engines ignited",
        ]

    def test_applies_every_step_to_the_given_ship(self, under_test, screen, any_ship):
        under_test.launch(any_ship)

        assert len(screen) == 5
        assert all("| any-ship: " in line for line in screen)


class TestWhenAborting:
    def test_runs_the_abort_steps_in_order(self, under_test, screen):
        under_test.abort("Swift")

        assert screen == [
            "Flight computer | Swift: engines shut down",
            "Docking clamps  | Swift: locked",
            "Fuel system     | Swift: tanks drained",
        ]

    def test_applies_every_step_to_the_given_ship(self, under_test, screen, any_ship):
        under_test.abort(any_ship)

        assert len(screen) == 3
        assert all("| any-ship: " in line for line in screen)
