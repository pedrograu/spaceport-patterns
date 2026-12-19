from chain_of_responsibility.alert import Severity
from chain_of_responsibility.alert_chain import AlertChain
from chain_of_responsibility.alert_handler import onboard_computer


class TestOnACrewedShip:
    def test_lets_the_onboard_computer_handle_a_minor_alert(self, a_crewed_ship_chain, an_alert):
        under_test = a_crewed_ship_chain

        resolution = under_test.handle(an_alert(severity=Severity.MINOR))

        assert resolution.handled_by == "Onboard computer"

    def test_lets_the_crew_handle_a_moderate_alert(self, a_crewed_ship_chain, an_alert):
        under_test = a_crewed_ship_chain

        resolution = under_test.handle(an_alert(severity=Severity.MODERATE))

        assert resolution.handled_by == "Crew"

    def test_lets_mission_control_handle_a_serious_alert(self, a_crewed_ship_chain, an_alert):
        under_test = a_crewed_ship_chain

        resolution = under_test.handle(an_alert(severity=Severity.SERIOUS))

        assert resolution.handled_by == "Mission control"

    def test_lets_the_director_handle_an_emergency(self, a_crewed_ship_chain, an_alert):
        under_test = a_crewed_ship_chain

        resolution = under_test.handle(an_alert(severity=Severity.EMERGENCY))

        assert resolution.handled_by == "Director"


class TestOnAProbe:
    def test_sends_a_moderate_alert_straight_to_mission_control(self, a_probe_chain, an_alert):
        under_test = a_probe_chain

        resolution = under_test.handle(an_alert(severity=Severity.MODERATE))

        assert resolution.handled_by == "Mission control"

    def test_still_lets_the_onboard_computer_handle_a_minor_alert(self, a_probe_chain, an_alert):
        under_test = a_probe_chain

        resolution = under_test.handle(an_alert(severity=Severity.MINOR))

        assert resolution.handled_by == "Onboard computer"


class TestWhenNoHandlerTakesTheAlert:
    def test_reports_the_alert_as_unhandled(self, an_alert):
        under_test = AlertChain(onboard_computer)

        resolution = under_test.handle(an_alert(severity=Severity.SERIOUS))

        assert not resolution.handled

    def test_keeps_the_alert_in_the_resolution(self, an_alert):
        under_test = AlertChain(onboard_computer)
        alert = an_alert(ship="Swift", severity=Severity.SERIOUS)

        resolution = under_test.handle(alert)

        assert resolution.alert == alert
