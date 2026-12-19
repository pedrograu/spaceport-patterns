import pytest

from singleton.mission_clock import mission_clock


class TestOnSuccess:
    def test_adds_the_advance_to_the_elapsed_time(self):
        under_test = mission_clock
        before = under_test.elapsed_seconds()

        under_test.advance(30)

        assert under_test.elapsed_seconds() == before + 30

    def test_reads_the_elapsed_time_as_mission_time(self):
        under_test = mission_clock

        under_test.advance(15)

        assert under_test.reading() == f"T+{under_test.elapsed_seconds()} s"


class TestOnError:
    def test_rejects_a_negative_advance(self):
        under_test = mission_clock

        with pytest.raises(ValueError, match="^The mission clock cannot run backwards$"):
            under_test.advance(-1)

    def test_keeps_the_elapsed_time_after_a_rejected_advance(self):
        under_test = mission_clock
        before = under_test.elapsed_seconds()

        with pytest.raises(ValueError):
            under_test.advance(-1)

        assert under_test.elapsed_seconds() == before
