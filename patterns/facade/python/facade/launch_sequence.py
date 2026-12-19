from facade.subsystems import Comms, DockingClamps, FlightComputer, FuelSystem, Screen


class LaunchSequence:
    def __init__(self, fuel: FuelSystem, comms: Comms, flight_computer: FlightComputer, clamps: DockingClamps) -> None:
        self.fuel = fuel
        self.comms = comms
        self.flight_computer = flight_computer
        self.clamps = clamps

    @classmethod
    def on(cls, screen: Screen) -> "LaunchSequence":
        return cls(FuelSystem(screen), Comms(screen), FlightComputer(screen), DockingClamps(screen))

    def launch(self, ship: str) -> None:
        self.fuel.fill(ship)
        self.comms.check_link(ship)
        self.flight_computer.load_course(ship)
        self.clamps.release(ship)
        self.flight_computer.ignite(ship)

    def abort(self, ship: str) -> None:
        self.flight_computer.shut_down(ship)
        self.clamps.lock(ship)
        self.fuel.drain(ship)
