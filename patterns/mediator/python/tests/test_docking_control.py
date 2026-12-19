import pytest


class TestWhenAPadAndATugAreFree:
    def test_docks_the_ship_at_the_pad_with_the_tug(self, a_docking_control, a_pad, a_tug, a_ship, log):
        under_test = a_docking_control(pads=[a_pad("Pad 1")], tugs=[a_tug("Tug 1")], log=log.append)

        under_test.request_docking(a_ship("Swift", under_test))

        assert log == ["Swift asks to dock", "Swift docks at Pad 1, guided by Tug 1"]

    def test_occupies_the_pad(self, a_docking_control, a_pad, a_ship):
        pad = a_pad("Pad 1")
        under_test = a_docking_control(pads=[pad])

        under_test.request_docking(a_ship("Swift", under_test))

        assert not pad.is_free

    def test_assigns_the_tug(self, a_docking_control, a_tug, a_ship):
        tug = a_tug("Tug 1")
        under_test = a_docking_control(tugs=[tug])

        under_test.request_docking(a_ship("Swift", under_test))

        assert not tug.is_free


class TestWhenSomePadsAreTaken:
    def test_docks_the_ship_at_the_first_free_pad(self, a_docking_control, a_pad, a_tug, a_ship, log):
        under_test = a_docking_control(
            pads=[a_pad("Pad 1"), a_pad("Pad 2")],
            tugs=[a_tug("Tug 1"), a_tug("Tug 2")],
            log=log.append,
        )
        under_test.request_docking(a_ship("Swift", under_test))

        under_test.request_docking(a_ship("Ore Mule", under_test))

        assert log[-1] == "Ore Mule docks at Pad 2, guided by Tug 2"


class TestWhenNothingIsFree:
    def test_puts_the_ship_in_line_when_no_pad_is_free(self, a_docking_control, a_pad, a_tug, a_ship, log):
        under_test = a_docking_control(pads=[a_pad("Pad 1")], tugs=[a_tug("Tug 1"), a_tug("Tug 2")], log=log.append)
        under_test.request_docking(a_ship("Swift", under_test))

        under_test.request_docking(a_ship("Ore Mule", under_test))

        assert log[-1] == "Ore Mule waits in line, position 1"

    def test_puts_the_ship_in_line_when_no_tug_is_free(self, a_docking_control, a_pad, a_tug, a_ship, log):
        under_test = a_docking_control(pads=[a_pad("Pad 1"), a_pad("Pad 2")], tugs=[a_tug("Tug 1")], log=log.append)
        under_test.request_docking(a_ship("Swift", under_test))

        under_test.request_docking(a_ship("Ore Mule", under_test))

        assert log[-1] == "Ore Mule waits in line, position 1"

    def test_gives_each_waiting_ship_its_place_in_line(self, a_docking_control, a_ship, log):
        under_test = a_docking_control(log=log.append)
        under_test.request_docking(a_ship("Swift", under_test))
        under_test.request_docking(a_ship("Ore Mule", under_test))

        under_test.request_docking(a_ship("Ice Breaker", under_test))

        assert log[-1] == "Ice Breaker waits in line, position 2"


class TestWhenAShipDeparts:
    @pytest.fixture
    def pad(self, a_pad):
        return a_pad("Pad 1")

    @pytest.fixture
    def tug(self, a_tug):
        return a_tug("Tug 1")

    @pytest.fixture
    def under_test(self, a_docking_control, pad, tug, log):
        return a_docking_control(pads=[pad], tugs=[tug], log=log.append)

    @pytest.fixture
    def swift(self, a_ship, under_test):
        return a_ship("Swift", under_test)

    def test_frees_the_pad_and_the_tug(self, under_test, swift, pad, tug):
        under_test.request_docking(swift)

        under_test.departed(swift)

        assert pad.is_free and tug.is_free

    def test_logs_the_departure(self, under_test, swift, log):
        under_test.request_docking(swift)

        under_test.departed(swift)

        assert log[-1] == "Swift leaves Pad 1 with Tug 1"

    def test_docks_the_next_ship_in_line(self, under_test, swift, a_ship, log):
        under_test.request_docking(swift)
        under_test.request_docking(a_ship("Ore Mule", under_test))

        under_test.departed(swift)

        assert log[-1] == "Ore Mule docks at Pad 1, guided by Tug 1"

    def test_docks_waiting_ships_in_the_order_they_asked(self, under_test, swift, a_ship, log):
        ore_mule = a_ship("Ore Mule", under_test)
        under_test.request_docking(swift)
        under_test.request_docking(ore_mule)
        under_test.request_docking(a_ship("Ice Breaker", under_test))

        under_test.departed(swift)
        under_test.departed(ore_mule)

        assert [line for line in log if " docks at " in line] == [
            "Swift docks at Pad 1, guided by Tug 1",
            "Ore Mule docks at Pad 1, guided by Tug 1",
            "Ice Breaker docks at Pad 1, guided by Tug 1",
        ]


class TestOnError:
    def test_rejects_a_departure_from_a_ship_that_is_not_docked(self, a_docking_control, a_ship):
        under_test = a_docking_control()
        swift = a_ship("Swift", under_test)

        with pytest.raises(RuntimeError, match="^Swift is not docked$"):
            under_test.departed(swift)

    def test_rejects_a_departure_from_a_ship_still_in_line(self, a_docking_control, a_ship):
        under_test = a_docking_control()
        under_test.request_docking(a_ship("Swift", under_test))
        ore_mule = a_ship("Ore Mule", under_test)
        under_test.request_docking(ore_mule)

        with pytest.raises(RuntimeError, match="^Ore Mule is not docked$"):
            under_test.departed(ore_mule)

    def test_rejects_a_second_request_from_a_docked_ship(self, a_docking_control, a_ship):
        under_test = a_docking_control()
        swift = a_ship("Swift", under_test)
        under_test.request_docking(swift)

        with pytest.raises(RuntimeError, match="^Swift has already asked to dock$"):
            under_test.request_docking(swift)

    def test_rejects_a_second_request_from_a_ship_in_line(self, a_docking_control, a_ship):
        under_test = a_docking_control()
        under_test.request_docking(a_ship("Swift", under_test))
        ore_mule = a_ship("Ore Mule", under_test)
        under_test.request_docking(ore_mule)

        with pytest.raises(RuntimeError, match="^Ore Mule has already asked to dock$"):
            under_test.request_docking(ore_mule)

    def test_rejects_a_control_with_no_pads(self, a_docking_control):
        with pytest.raises(ValueError, match="^Docking control needs at least one pad$"):
            a_docking_control(pads=[])

    def test_rejects_a_control_with_no_tugs(self, a_docking_control):
        with pytest.raises(ValueError, match="^Docking control needs at least one tug$"):
            a_docking_control(tugs=[])
