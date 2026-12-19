from chain_of_responsibility.alert import Severity
from chain_of_responsibility.alert_handler import crew, director, mission_control, onboard_computer


class TestOnboardComputer:
    def test_handles_a_minor_alert(self, an_alert):
        under_test = onboard_computer

        assert under_test(an_alert(severity=Severity.MINOR)).handled_by == "Onboard computer"

    def test_passes_on_a_moderate_alert(self, an_alert):
        under_test = onboard_computer

        assert under_test(an_alert(severity=Severity.MODERATE)) is None


class TestCrew:
    def test_handles_a_moderate_alert(self, an_alert):
        under_test = crew

        assert under_test(an_alert(severity=Severity.MODERATE)).handled_by == "Crew"

    def test_passes_on_a_serious_alert(self, an_alert):
        under_test = crew

        assert under_test(an_alert(severity=Severity.SERIOUS)) is None


class TestMissionControl:
    def test_handles_a_serious_alert(self, an_alert):
        under_test = mission_control

        assert under_test(an_alert(severity=Severity.SERIOUS)).handled_by == "Mission control"

    def test_passes_on_an_emergency(self, an_alert):
        under_test = mission_control

        assert under_test(an_alert(severity=Severity.EMERGENCY)) is None


class TestDirector:
    def test_handles_an_emergency(self, an_alert):
        under_test = director

        assert under_test(an_alert(severity=Severity.EMERGENCY)).handled_by == "Director"
