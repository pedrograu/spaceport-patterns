from collections.abc import Callable, Iterable

from iterator.shipment import Shipment

Screen = Callable[[str], None]


class ManifestPrinter:
    def __init__(self, screen: Screen) -> None:
        self.screen = screen

    def print(self, ship: str, cargo: Iterable[Shipment]) -> None:
        self.screen(f"{ship} manifest:")
        empty = True
        for shipment in cargo:
            self.screen(f"  {shipment.name:<16} {shipment.weight_tonnes:>3} t -> {shipment.destination.name}")
            empty = False
        if empty:
            self.screen("  (empty)")
