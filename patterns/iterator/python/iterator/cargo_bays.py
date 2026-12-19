from collections.abc import Iterator

from iterator.shipment import Shipment


class SlottedCargoBay:
    def __init__(self, slot_count: int) -> None:
        self._slots: list[Shipment | None] = [None] * slot_count

    def load(self, slot: int, shipment: Shipment) -> None:
        if not 0 <= slot < len(self._slots):
            raise ValueError(f"No slot {slot} in a bay of {len(self._slots)} slots")
        self._slots[slot] = shipment

    def __iter__(self) -> Iterator[Shipment]:
        for shipment in self._slots:
            if shipment is not None:
                yield shipment


class PriorityCargoBay:
    def __init__(self) -> None:
        self._by_priority: dict[int, list[Shipment]] = {}

    def load(self, priority: int, shipment: Shipment) -> None:
        self._by_priority.setdefault(priority, []).append(shipment)

    def __iter__(self) -> Iterator[Shipment]:
        for priority in sorted(self._by_priority):
            yield from self._by_priority[priority]
