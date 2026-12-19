from __future__ import annotations

from collections import deque
from dataclasses import dataclass
from typing import TYPE_CHECKING, Callable

if TYPE_CHECKING:
    from mediator.colleagues import DockingPad, Ship, Tug

Log = Callable[[str], None]


@dataclass(frozen=True)
class _Berth:
    pad: DockingPad
    tug: Tug


class DockingControl:
    def __init__(self, pads: list[DockingPad], tugs: list[Tug], log: Log) -> None:
        if not pads:
            raise ValueError("Docking control needs at least one pad")
        if not tugs:
            raise ValueError("Docking control needs at least one tug")
        self._pads = list(pads)
        self._tugs = list(tugs)
        self._log = log
        self._waiting: deque[Ship] = deque()
        self._docked: dict[Ship, _Berth] = {}

    def request_docking(self, ship: Ship) -> None:
        if ship in self._docked or ship in self._waiting:
            raise RuntimeError(f"{ship.name} has already asked to dock")
        self._log(f"{ship.name} asks to dock")
        self._waiting.append(ship)
        self._dock_waiting_ships()
        if ship in self._waiting:
            self._log(f"{ship.name} waits in line, position {len(self._waiting)}")

    def departed(self, ship: Ship) -> None:
        berth = self._docked.pop(ship, None)
        if berth is None:
            raise RuntimeError(f"{ship.name} is not docked")
        berth.pad.release()
        berth.tug.release()
        self._log(f"{ship.name} leaves {berth.pad.name} with {berth.tug.name}")
        self._dock_waiting_ships()

    def _dock_waiting_ships(self) -> None:
        while self._waiting:
            pad = next((p for p in self._pads if p.is_free), None)
            tug = next((t for t in self._tugs if t.is_free), None)
            if pad is None or tug is None:
                return
            self._dock(self._waiting.popleft(), pad, tug)

    def _dock(self, ship: Ship, pad: DockingPad, tug: Tug) -> None:
        pad.occupy()
        tug.assign()
        self._docked[ship] = _Berth(pad, tug)
        self._log(f"{ship.name} docks at {pad.name}, guided by {tug.name}")
