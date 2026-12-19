import pytest

from chain_of_responsibility.alert import Alert, Severity
from chain_of_responsibility.alert_chain import AlertChain
from chain_of_responsibility.alert_handler import crew, director, mission_control, onboard_computer


def _an_alert(ship: str = "any-ship", description: str = "any-description", severity: Severity = Severity.MINOR) -> Alert:
    return Alert(ship, description, severity)


@pytest.fixture
def an_alert():
    return _an_alert


@pytest.fixture
def a_crewed_ship_chain() -> AlertChain:
    return AlertChain(onboard_computer, crew, mission_control, director)


@pytest.fixture
def a_probe_chain() -> AlertChain:
    return AlertChain(onboard_computer, mission_control, director)
