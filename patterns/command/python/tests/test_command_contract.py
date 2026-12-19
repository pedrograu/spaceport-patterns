import pytest

from command.commands import DeploySolarPanels, FireThrusters, MacroCommand, OpenCargoBay

COMMANDS = pytest.mark.parametrize(
    "command",
    [
        lambda ship: DeploySolarPanels(ship.panels),
        lambda ship: OpenCargoBay(ship.bay),
        lambda ship: FireThrusters(ship.thrusters, seconds=10),
        lambda ship: MacroCommand("Prepare for docking", OpenCargoBay(ship.bay), FireThrusters(ship.thrusters, seconds=5)),
    ],
    ids=["DeploySolarPanels", "OpenCargoBay", "FireThrusters", "MacroCommand"],
)


class TestContract:
    @COMMANDS
    def test_changes_the_ship_when_executed(self, command, a_ship_with_systems_off):
        before = a_ship_with_systems_off.snapshot()
        under_test = command(a_ship_with_systems_off)

        under_test.execute()

        assert a_ship_with_systems_off.snapshot() != before

    @COMMANDS
    def test_undo_restores_a_ship_with_systems_off(self, command, a_ship_with_systems_off):
        before = a_ship_with_systems_off.snapshot()
        under_test = command(a_ship_with_systems_off)

        under_test.execute()
        under_test.undo()

        assert a_ship_with_systems_off.snapshot() == before

    @COMMANDS
    def test_undo_restores_a_ship_with_systems_on(self, command, a_ship_with_systems_on):
        before = a_ship_with_systems_on.snapshot()
        under_test = command(a_ship_with_systems_on)

        under_test.execute()
        under_test.undo()

        assert a_ship_with_systems_on.snapshot() == before

    @COMMANDS
    def test_has_a_description(self, command, a_ship_with_systems_off):
        under_test = command(a_ship_with_systems_off)

        assert under_test.description.strip()
