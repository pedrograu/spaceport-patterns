import pytest


class TestPositionBeacon:
    def test_sends_the_ship_and_its_position(self, a_position_beacon, a_recording_transmitter):
        transmitter = a_recording_transmitter()
        under_test = a_position_beacon(transmitter, ship="Swift", position="2 days out of Luna")

        under_test.broadcast()

        assert transmitter.sent == ["POSITION Swift: 2 days out of Luna"]

    def test_rejects_a_blank_ship_name(self, a_position_beacon):
        with pytest.raises(ValueError, match="^A beacon needs a ship name$"):
            a_position_beacon(ship=" ")

    def test_rejects_a_blank_position(self, a_position_beacon):
        with pytest.raises(ValueError, match="^A position beacon needs a position$"):
            a_position_beacon(position="")


class TestDistressBeacon:
    def test_sends_a_mayday_with_the_ship_and_its_problem(self, a_distress_beacon, a_recording_transmitter):
        transmitter = a_recording_transmitter()
        under_test = a_distress_beacon(transmitter, ship="Swift", problem="hull breach")

        under_test.broadcast()

        assert transmitter.sent == ["MAYDAY Swift: hull breach"]

    def test_rejects_a_blank_ship_name(self, a_distress_beacon):
        with pytest.raises(ValueError, match="^A beacon needs a ship name$"):
            a_distress_beacon(ship="")

    def test_rejects_a_blank_problem(self, a_distress_beacon):
        with pytest.raises(ValueError, match="^A distress beacon needs a problem$"):
            a_distress_beacon(problem=" ")


BEACONS = pytest.mark.parametrize("beacon", ["a_position_beacon", "a_distress_beacon"])


class TestContract:
    @BEACONS
    def test_sends_one_message_per_broadcast(self, beacon, request, a_recording_transmitter):
        transmitter = a_recording_transmitter()
        under_test = request.getfixturevalue(beacon)(transmitter)

        under_test.broadcast()
        under_test.broadcast()

        assert len(transmitter.sent) == 2

    @BEACONS
    def test_sends_through_the_new_transmitter_after_a_switch(self, beacon, request, a_recording_transmitter):
        laser = a_recording_transmitter()
        under_test = request.getfixturevalue(beacon)(a_recording_transmitter())

        under_test.transmitter = laser
        under_test.broadcast()

        assert len(laser.sent) == 1

    @BEACONS
    def test_sends_nothing_through_the_old_transmitter_after_a_switch(self, beacon, request, a_recording_transmitter):
        radio = a_recording_transmitter()
        under_test = request.getfixturevalue(beacon)(radio)

        under_test.transmitter = a_recording_transmitter()
        under_test.broadcast()

        assert radio.sent == []
