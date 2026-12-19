from typing import Protocol

from abstract_factory.modules import Comms, Engine, LifeSupport


class ModuleSupplier(Protocol):
    def engine(self) -> Engine: ...

    def life_support(self) -> LifeSupport: ...

    def comms(self) -> Comms: ...
