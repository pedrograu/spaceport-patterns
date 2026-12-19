import pytest

from iterator.cargo_bays import PriorityCargoBay, SlottedCargoBay
from iterator.shipment import Place, Shipment


def _a_shipment(name: str = "any-shipment", weight_tonnes: int = 10, destination: Place = Place.MARS) -> Shipment:
    return Shipment(name, weight_tonnes, destination)


def _a_slotted_cargo_bay_holding(shipments: list[Shipment]) -> SlottedCargoBay:
    bay = SlottedCargoBay(len(shipments) * 2 + 1)
    for i, shipment in enumerate(shipments):
        bay.load(i * 2 + 1, shipment)
    return bay


def _a_priority_cargo_bay_holding(shipments: list[Shipment]) -> PriorityCargoBay:
    bay = PriorityCargoBay()
    for i, shipment in enumerate(shipments):
        bay.load(i % 2 + 1, shipment)
    return bay


@pytest.fixture
def a_shipment():
    return _a_shipment


@pytest.fixture
def any_shipment() -> Shipment:
    return _a_shipment()


@pytest.fixture(
    params=[_a_slotted_cargo_bay_holding, _a_priority_cargo_bay_holding],
    ids=["SlottedCargoBay", "PriorityCargoBay"],
)
def a_bay_holding(request):
    return request.param
