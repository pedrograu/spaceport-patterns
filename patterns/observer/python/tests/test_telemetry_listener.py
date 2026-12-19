from observer.telemetry_listener import FuelGauge, HullTemperatureAlarm, MissionLog


class TestFuelGauge:
    def test_shows_the_fuel_level_of_the_ship(self, a_reading):
        screen = []
        under_test = FuelGauge(screen.append)

        under_test(a_reading(ship="Swift", fuel_percent=82))

        assert screen == ["Fuel gauge  | Swift: 82% fuel"]


class TestHullTemperatureAlarmAboveTheThreshold:
    def test_raises_the_alarm(self, a_reading):
        screen = []
        under_test = HullTemperatureAlarm(threshold_kelvin=1000, screen=screen.append)

        under_test(a_reading(ship="Swift", hull_kelvin=1180))

        assert screen == ["Hull alarm  | Swift: hull at 1180 K, above 1000 K!"]


class TestHullTemperatureAlarmAtOrBelowTheThreshold:
    def test_stays_silent_below_the_threshold(self, a_reading):
        screen = []
        under_test = HullTemperatureAlarm(threshold_kelvin=1000, screen=screen.append)

        under_test(a_reading(hull_kelvin=640))

        assert screen == []

    def test_stays_silent_at_the_threshold(self, a_reading):
        screen = []
        under_test = HullTemperatureAlarm(threshold_kelvin=1000, screen=screen.append)

        under_test(a_reading(hull_kelvin=1000))

        assert screen == []


class TestMissionLog:
    def test_records_every_value_of_the_reading(self, a_reading):
        screen = []
        under_test = MissionLog(screen.append)

        under_test(a_reading(ship="Swift", fuel_percent=79, hull_kelvin=1180))

        assert screen == ["Mission log | Swift: fuel 79%, hull 1180 K"]
