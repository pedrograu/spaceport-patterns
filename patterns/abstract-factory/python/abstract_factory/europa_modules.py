from abstract_factory.modules import Comms, Engine, LifeSupport, Site


class ShieldedEngine:
    site = Site.EUROPA
    description = "radiation-shielded ion engine"


class HeatedAirRecycler:
    site = Site.EUROPA
    description = "heated air recycler"


class HardenedTransceiver:
    site = Site.EUROPA
    description = "radiation-hardened transceiver"


class EuropaModules:
    def engine(self) -> Engine:
        return ShieldedEngine()

    def life_support(self) -> LifeSupport:
        return HeatedAirRecycler()

    def comms(self) -> Comms:
        return HardenedTransceiver()
