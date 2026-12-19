import pytest

from facade.launch_sequence import LaunchSequence


@pytest.fixture
def screen() -> list[str]:
    return []


@pytest.fixture
def any_ship() -> str:
    return "any-ship"


@pytest.fixture
def a_launch_sequence():
    return LaunchSequence.on
