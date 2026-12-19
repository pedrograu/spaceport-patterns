import pytest

from singleton.docking_control import DockingControl
from singleton.launch_control import LaunchControl


@pytest.fixture
def a_launch_control() -> LaunchControl:
    return LaunchControl()


@pytest.fixture
def a_docking_control() -> DockingControl:
    return DockingControl()
