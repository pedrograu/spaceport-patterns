from dataclasses import dataclass

from abstract_factory.module_supplier import ModuleSupplier
from abstract_factory.modules import Comms, Engine, LifeSupport


@dataclass(frozen=True)
class Hauler:
    engine: Engine
    life_support: LifeSupport
    comms: Comms


class ShipAssembly:
    def __init__(self, supplier: ModuleSupplier) -> None:
        self.supplier = supplier

    def build_hauler(self) -> Hauler:
        return Hauler(self.supplier.engine(), self.supplier.life_support(), self.supplier.comms())
