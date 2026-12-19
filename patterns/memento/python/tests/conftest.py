import pytest

from memento.navigation_computer import NavigationComputer


def _a_navigation_computer(position: str = "any-position", heading: int = 90, fuel: int = 100) -> NavigationComputer:
    return NavigationComputer(position, heading, fuel)


@pytest.fixture
def a_navigation_computer():
    return _a_navigation_computer


@pytest.fixture
def any_navigation_computer() -> NavigationComputer:
    return _a_navigation_computer()
