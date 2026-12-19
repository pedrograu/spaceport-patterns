import pytest

from memento.flight_recorder import FlightRecorder


@pytest.fixture
def log() -> list[str]:
    return []


@pytest.fixture
def computer(a_navigation_computer):
    return a_navigation_computer(position="Luna orbit", heading=90, fuel=120)


@pytest.fixture
def under_test(computer, log) -> FlightRecorder:
    return FlightRecorder(computer, log.append)


class TestWhenSaving:
    def test_logs_the_save(self, under_test, log):
        under_test.save()

        assert log == ["Recorder: course saved"]


class TestWhenRestoring:
    def test_restores_the_saved_course(self, under_test, computer):
        under_test.save()
        computer.correct_course(new_heading=135, burn_tonnes=50)

        under_test.restore_last()

        assert computer.status == "Luna orbit, heading 090, fuel 120 t"

    def test_restores_courses_from_newest_to_oldest(self, under_test, computer):
        under_test.save()
        computer.correct_course(new_heading=135, burn_tonnes=50)
        under_test.save()
        computer.correct_course(new_heading=200, burn_tonnes=30)

        under_test.restore_last()
        after_first_restore = computer.status
        under_test.restore_last()

        assert [after_first_restore, computer.status] == [
            "Luna orbit, heading 135, fuel 70 t",
            "Luna orbit, heading 090, fuel 120 t",
        ]

    def test_logs_the_restore(self, under_test, log):
        under_test.save()
        log.clear()

        under_test.restore_last()

        assert log == ["Recorder: course restored"]


class TestOnError:
    def test_rejects_a_restore_before_any_save(self, under_test):
        with pytest.raises(RuntimeError, match="^No saved course to restore$"):
            under_test.restore_last()

    def test_rejects_a_restore_once_every_snapshot_is_used(self, under_test):
        under_test.save()
        under_test.restore_last()

        with pytest.raises(RuntimeError, match="^No saved course to restore$"):
            under_test.restore_last()
