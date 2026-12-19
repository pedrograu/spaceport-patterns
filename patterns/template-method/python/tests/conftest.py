from typing import Callable

import pytest

from template_method.preflight_checklist import PreflightChecklist


def _a_checklist(
    ship: str = "any-ship",
    cargo_step: str = "any-cargo-step",
    crewed: bool = True,
    log: Callable[[str], None] = lambda step: None,
) -> PreflightChecklist:
    ship_name = ship

    class _TestChecklist(PreflightChecklist):
        ship = ship_name

        def check_cargo(self) -> None:
            self.record(cargo_step)

        def needs_crew_briefing(self) -> bool:
            return crewed

    return _TestChecklist(log)


@pytest.fixture
def a_checklist():
    return _a_checklist


@pytest.fixture
def any_checklist():
    return lambda log: _a_checklist(log=log)
