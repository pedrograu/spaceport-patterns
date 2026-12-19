from facade.subsystems import Comms, DockingClamps, FlightComputer, FuelSystem


class TestFuelSystemOnItsOwn:
    def test_fills_the_tanks(self, screen):
        under_test = FuelSystem(screen.append)

        under_test.fill("Swift")

        assert screen == ["Fuel system     | Swift: tanks filled"]

    def test_drains_the_tanks(self, screen):
        under_test = FuelSystem(screen.append)

        under_test.drain("Swift")

        assert screen == ["Fuel system     | Swift: tanks drained"]


class TestCommsOnItsOwn:
    def test_checks_the_link_to_launch_control(self, screen):
        under_test = Comms(screen.append)

        under_test.check_link("Swift")

        assert screen == ["Comms           | Swift: link to launch control checked"]


class TestFlightComputerOnItsOwn:
    def test_loads_the_course(self, screen):
        under_test = FlightComputer(screen.append)

        under_test.load_course("Swift")

        assert screen == ["Flight computer | Swift: course loaded"]

    def test_ignites_the_engines(self, screen):
        under_test = FlightComputer(screen.append)

        under_test.ignite("Swift")

        assert screen == ["Flight computer | Swift: engines ignited"]

    def test_shuts_down_the_engines(self, screen):
        under_test = FlightComputer(screen.append)

        under_test.shut_down("Swift")

        assert screen == ["Flight computer | Swift: engines shut down"]


class TestDockingClampsOnTheirOwn:
    def test_releases_the_ship(self, screen):
        under_test = DockingClamps(screen.append)

        under_test.release("Swift")

        assert screen == ["Docking clamps  | Swift: released"]

    def test_locks_the_ship(self, screen):
        under_test = DockingClamps(screen.append)

        under_test.lock("Swift")

        assert screen == ["Docking clamps  | Swift: locked"]
