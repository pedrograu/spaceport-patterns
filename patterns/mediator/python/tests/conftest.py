import pytest

from mediator.colleagues import DockingPad, Ship, Tug
from mediator.docking_control import DockingControl, Log


def _a_pad(name: str = "any-pad") -> DockingPad:
    return DockingPad(name)


def _a_tug(name: str = "any-tug") -> Tug:
    return Tug(name)


def _a_docking_control(
    pads: list[DockingPad] | None = None,
    tugs: list[Tug] | None = None,
    log: Log = lambda line: None,
) -> DockingControl:
    return DockingControl(
        [_a_pad()] if pads is None else pads,
        [_a_tug()] if tugs is None else tugs,
        log,
    )


@pytest.fixture
def a_pad():
    return _a_pad


@pytest.fixture
def a_tug():
    return _a_tug


@pytest.fixture
def a_ship():
    return Ship


@pytest.fixture
def a_docking_control():
    return _a_docking_control


@pytest.fixture
def log() -> list[str]:
    return []
