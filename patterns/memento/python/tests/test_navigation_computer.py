import pytest


class TestWhenCorrectingCourse:
    def test_turns_to_the_new_heading_and_burns_the_fuel(self, a_navigation_computer):
        under_test = a_navigation_computer(position="Luna orbit", heading=90, fuel=120)

        under_test.correct_course(new_heading=135, burn_tonnes=50)

        assert under_test.status == "Luna orbit, heading 135, fuel 70 t"


class TestWhenRestoring:
    def test_returns_to_the_saved_course(self, a_navigation_computer):
        under_test = a_navigation_computer(position="Luna orbit", heading=90, fuel=120)
        snapshot = under_test.save()
        under_test.correct_course(new_heading=135, burn_tonnes=50)

        under_test.restore(snapshot)

        assert under_test.status == "Luna orbit, heading 090, fuel 120 t"

    def test_keeps_the_snapshot_unchanged_by_later_corrections(self, a_navigation_computer):
        under_test = a_navigation_computer(position="Luna orbit", heading=90, fuel=120)
        snapshot = under_test.save()
        under_test.correct_course(new_heading=135, burn_tonnes=50)
        under_test.restore(snapshot)
        under_test.correct_course(new_heading=200, burn_tonnes=30)

        under_test.restore(snapshot)

        assert under_test.status == "Luna orbit, heading 090, fuel 120 t"

    def test_offers_a_snapshot_that_cannot_be_changed(self, any_navigation_computer):
        snapshot = any_navigation_computer.save()

        with pytest.raises(AttributeError):
            snapshot._fuel = 999


class TestOnError:
    def test_rejects_a_heading_outside_the_compass(self, a_navigation_computer):
        with pytest.raises(ValueError, match="^Heading must be between 0 and 359, was 360$"):
            a_navigation_computer(heading=360)

    def test_rejects_negative_fuel(self, a_navigation_computer):
        with pytest.raises(ValueError, match="^Fuel cannot be negative, was -5 t$"):
            a_navigation_computer(fuel=-5)

    def test_rejects_a_burn_that_uses_no_fuel(self, any_navigation_computer):
        under_test = any_navigation_computer

        with pytest.raises(ValueError, match="^A burn must use at least 1 t of fuel, was 0 t$"):
            under_test.correct_course(new_heading=135, burn_tonnes=0)

    def test_rejects_a_burn_larger_than_the_fuel_left(self, a_navigation_computer):
        under_test = a_navigation_computer(fuel=70)

        with pytest.raises(ValueError, match="^Not enough fuel for a 90 t burn: 70 t left$"):
            under_test.correct_course(new_heading=135, burn_tonnes=90)

    def test_keeps_the_course_when_a_correction_is_rejected(self, a_navigation_computer):
        under_test = a_navigation_computer(position="Luna orbit", heading=90, fuel=70)

        with pytest.raises(ValueError):
            under_test.correct_course(new_heading=135, burn_tonnes=90)

        assert under_test.status == "Luna orbit, heading 090, fuel 70 t"
