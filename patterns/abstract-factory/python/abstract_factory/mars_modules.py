from abstract_factory.modules import Comms, Engine, LifeSupport, Site


class DustFilteredEngine:
    site = Site.MARS
    description = "dust-filtered ion engine"


class DryAirRecycler:
    site = Site.MARS
    description = "dry-air recycler"


class StormProofRelay:
    site = Site.MARS
    description = "storm-proof relay"


class MarsModules:
    def engine(self) -> Engine:
        return DustFilteredEngine()

    def life_support(self) -> LifeSupport:
        return DryAirRecycler()

    def comms(self) -> Comms:
        return StormProofRelay()
