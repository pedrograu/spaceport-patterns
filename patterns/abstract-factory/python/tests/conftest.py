from dataclasses import dataclass

import pytest

from abstract_factory.modules import Comms, Engine, LifeSupport, Site
from abstract_factory.ship_assembly import Hauler


@dataclass(frozen=True, eq=False)
class FakeModule:
    site: Site
    description: str


class FakeSupplier:
    def __init__(self, engine: Engine, life_support: LifeSupport, comms: Comms) -> None:
        self._engine = engine
        self._life_support = life_support
        self._comms = comms

    def engine(self) -> Engine:
        return self._engine

    def life_support(self) -> LifeSupport:
        return self._life_support

    def comms(self) -> Comms:
        return self._comms


@pytest.fixture
def any_engine() -> Engine:
    return FakeModule(Site.MARS, "any-engine")


@pytest.fixture
def any_life_support() -> LifeSupport:
    return FakeModule(Site.MARS, "any-life-support")


@pytest.fixture
def any_comms() -> Comms:
    return FakeModule(Site.MARS, "any-comms")


@pytest.fixture
def a_supplier(any_engine, any_life_support, any_comms):
    def _a_supplier(
        engine: Engine = any_engine,
        life_support: LifeSupport = any_life_support,
        comms: Comms = any_comms,
    ) -> FakeSupplier:
        return FakeSupplier(engine, life_support, comms)

    return _a_supplier


@pytest.fixture
def sites_of():
    def _sites_of(hauler: Hauler) -> list[Site]:
        return [hauler.engine.site, hauler.life_support.site, hauler.comms.site]

    return _sites_of
