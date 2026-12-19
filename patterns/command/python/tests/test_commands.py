import pytest

from command.commands import DeploySolarPanels, FireThrusters, MacroCommand, OpenCargoBay
from command.hauler_systems import CargoBay, SolarPanels, Thrusters


class TestDeploySolarPanels:
    def test_deploys_the_panels(self):
        panels = SolarPanels()
        under_test = DeploySolarPanels(panels)

        under_test.execute()

        assert panels.is_deployed

    def test_retracts_panels_it_deployed_when_undone(self):
        panels = SolarPanels()
        under_test = DeploySolarPanels(panels)
        under_test.execute()

        under_test.undo()

        assert not panels.is_deployed

    def test_leaves_deployed_panels_that_were_already_deployed_when_undone(self):
        panels = SolarPanels()
        panels.deploy()
        under_test = DeploySolarPanels(panels)
        under_test.execute()

        under_test.undo()

        assert panels.is_deployed

    def test_describes_itself(self):
        under_test = DeploySolarPanels(SolarPanels())

        assert under_test.description == "Deploy solar panels"


class TestOpenCargoBay:
    def test_opens_the_bay(self):
        bay = CargoBay()
        under_test = OpenCargoBay(bay)

        under_test.execute()

        assert bay.is_open

    def test_closes_a_bay_it_opened_when_undone(self):
        bay = CargoBay()
        under_test = OpenCargoBay(bay)
        under_test.execute()

        under_test.undo()

        assert not bay.is_open

    def test_leaves_open_a_bay_that_was_already_open_when_undone(self):
        bay = CargoBay()
        bay.open()
        under_test = OpenCargoBay(bay)
        under_test.execute()

        under_test.undo()

        assert bay.is_open

    def test_describes_itself(self):
        under_test = OpenCargoBay(CargoBay())

        assert under_test.description == "Open cargo bay"


class TestFireThrusters:
    def test_gains_one_metre_per_second_for_each_second_of_burn(self):
        thrusters = Thrusters()
        under_test = FireThrusters(thrusters, seconds=10)

        under_test.execute()

        assert thrusters.speed == 10

    def test_undoes_the_burn_with_a_reverse_burn_of_the_same_length(self):
        thrusters = Thrusters()
        thrusters.fire(5)
        under_test = FireThrusters(thrusters, seconds=10)
        under_test.execute()

        under_test.undo()

        assert thrusters.speed == 5

    def test_describes_the_length_of_the_burn(self):
        under_test = FireThrusters(Thrusters(), seconds=10)

        assert under_test.description == "Fire thrusters for 10 s"

    def test_rejects_a_burn_shorter_than_one_second(self):
        with pytest.raises(ValueError, match="^A burn must last at least 1 s$"):
            FireThrusters(Thrusters(), seconds=0)


class TestMacroCommandOfTwo:
    def test_executes_every_command_in_order(self, a_command):
        calls = []
        under_test = MacroCommand("Prepare for docking", a_command("open bay", calls), a_command("fire thrusters", calls))

        under_test.execute()

        assert calls == ["execute open bay", "execute fire thrusters"]

    def test_undoes_every_command_in_reverse_order(self, a_command):
        calls = []
        under_test = MacroCommand("Prepare for docking", a_command("open bay", calls), a_command("fire thrusters", calls))

        under_test.undo()

        assert calls == ["undo fire thrusters", "undo open bay"]

    def test_uses_its_own_description(self, any_command):
        under_test = MacroCommand("Prepare for docking", any_command)

        assert under_test.description == "Prepare for docking"
