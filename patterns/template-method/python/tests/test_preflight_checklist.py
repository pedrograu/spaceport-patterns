import pytest

from template_method.preflight_checklist import (
    CourierPreflight,
    HaulerPreflight,
    ProbePreflight,
)


class TestWithACrew:
    def test_runs_every_step_in_order(self, a_checklist):
        steps = []
        under_test = a_checklist(ship="Tug", cargo_step="tow cable coiled", log=steps.append)

        under_test.run()

        assert steps == [
            "Tug: hull sealed",
            "Tug: fuel tanks full",
            "Tug: tow cable coiled",
            "Tug: crew briefed",
            "Tug: cleared for launch",
        ]

    def test_briefs_the_crew_by_default(self, any_checklist):
        steps = []
        under_test = any_checklist(steps.append)

        under_test.run()

        assert "any-ship: crew briefed" in steps


class TestWithoutACrew:
    def test_skips_the_crew_briefing(self, a_checklist):
        steps = []
        under_test = a_checklist(
            ship="Tug", cargo_step="tow cable coiled", crewed=False, log=steps.append
        )

        under_test.run()

        assert steps == [
            "Tug: hull sealed",
            "Tug: fuel tanks full",
            "Tug: tow cable coiled",
            "Tug: cleared for launch",
        ]


class TestOnEveryRun:
    def test_repeats_the_whole_checklist(self, any_checklist):
        steps = []
        under_test = any_checklist(steps.append)

        under_test.run()
        under_test.run()

        assert len(steps) == 10


class TestHaulerPreflight:
    def test_straps_down_bulk_cargo(self):
        steps = []
        under_test = HaulerPreflight(log=steps.append)

        under_test.run()

        assert "Hauler: bulk cargo strapped down" in steps

    def test_briefs_the_crew(self):
        steps = []
        under_test = HaulerPreflight(log=steps.append)

        under_test.run()

        assert "Hauler: crew briefed" in steps


class TestCourierPreflight:
    def test_locks_valuables_in_the_safe(self):
        steps = []
        under_test = CourierPreflight(log=steps.append)

        under_test.run()

        assert "Courier: valuables locked in the safe" in steps

    def test_briefs_the_crew(self):
        steps = []
        under_test = CourierPreflight(log=steps.append)

        under_test.run()

        assert "Courier: crew briefed" in steps


class TestProbePreflight:
    def test_stows_its_instruments(self):
        steps = []
        under_test = ProbePreflight(log=steps.append)

        under_test.run()

        assert "Probe: instruments stowed" in steps

    def test_has_no_crew_to_brief(self):
        steps = []
        under_test = ProbePreflight(log=steps.append)

        under_test.run()

        assert "Probe: crew briefed" not in steps


CHECKLISTS = pytest.mark.parametrize(
    "checklist",
    [HaulerPreflight, CourierPreflight, ProbePreflight],
    ids=["hauler", "courier", "probe"],
)


class TestContract:
    @CHECKLISTS
    def test_checks_hull_then_fuel_first(self, checklist):
        steps = []
        under_test = checklist(log=steps.append)

        under_test.run()

        assert steps[:2] == [
            f"{under_test.ship}: hull sealed",
            f"{under_test.ship}: fuel tanks full",
        ]

    @CHECKLISTS
    def test_ends_with_clearance_for_launch(self, checklist):
        steps = []
        under_test = checklist(log=steps.append)

        under_test.run()

        assert steps[-1] == f"{under_test.ship}: cleared for launch"
