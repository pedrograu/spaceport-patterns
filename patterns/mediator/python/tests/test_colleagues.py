import pytest

from mediator.colleagues import Ship


class TestShip:
    @pytest.fixture
    def under_test(self, a_docking_control, a_pad, a_tug, log):
        control = a_docking_control(pads=[a_pad("Pad 1")], tugs=[a_tug("Tug 1")], log=log.append)
        return Ship("Swift", control)

    def test_asks_docking_control_to_dock(self, under_test, log):
        under_test.request_docking()

        assert log == ["Swift asks to dock", "Swift docks at Pad 1, guided by Tug 1"]

    def test_tells_docking_control_when_it_departs(self, under_test, log):
        under_test.request_docking()

        under_test.depart()

        assert log[-1] == "Swift leaves Pad 1 with Tug 1"


class TestDockingPad:
    @pytest.fixture
    def under_test(self, a_pad):
        return a_pad("Pad 1")

    def test_starts_free(self, under_test):
        assert under_test.is_free

    def test_is_not_free_once_occupied(self, under_test):
        under_test.occupy()

        assert not under_test.is_free

    def test_is_free_again_once_released(self, under_test):
        under_test.occupy()

        under_test.release()

        assert under_test.is_free

    def test_rejects_occupying_an_occupied_pad(self, under_test):
        under_test.occupy()

        with pytest.raises(RuntimeError, match="^Pad 1 is already occupied$"):
            under_test.occupy()

    def test_rejects_releasing_a_free_pad(self, under_test):
        with pytest.raises(RuntimeError, match="^Pad 1 is not occupied$"):
            under_test.release()


class TestTug:
    @pytest.fixture
    def under_test(self, a_tug):
        return a_tug("Tug 1")

    def test_starts_free(self, under_test):
        assert under_test.is_free

    def test_is_not_free_once_assigned(self, under_test):
        under_test.assign()

        assert not under_test.is_free

    def test_is_free_again_once_released(self, under_test):
        under_test.assign()

        under_test.release()

        assert under_test.is_free

    def test_rejects_assigning_a_busy_tug(self, under_test):
        under_test.assign()

        with pytest.raises(RuntimeError, match="^Tug 1 is already busy$"):
            under_test.assign()

    def test_rejects_releasing_a_free_tug(self, under_test):
        with pytest.raises(RuntimeError, match="^Tug 1 is not busy$"):
            under_test.release()
