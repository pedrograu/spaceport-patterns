import pytest

from visitor.cargo import BulkCargo, HazardousCargo, PerishableCargo


def _a_bulk_cargo(name: str = "any-bulk-cargo", weight_tonnes: int = 100) -> BulkCargo:
    return BulkCargo(name, weight_tonnes)


def _a_hazardous_cargo(
    name: str = "any-hazardous-cargo",
    weight_tonnes: int = 10,
    hazard_class: int = 1,
    permit_on_board: bool = True,
) -> HazardousCargo:
    return HazardousCargo(name, weight_tonnes, hazard_class, permit_on_board)


def _a_perishable_cargo(
    name: str = "any-perishable-cargo",
    weight_tonnes: int = 10,
    temperature_logged: bool = True,
) -> PerishableCargo:
    return PerishableCargo(name, weight_tonnes, temperature_logged)


@pytest.fixture
def a_bulk_cargo():
    return _a_bulk_cargo


@pytest.fixture
def a_hazardous_cargo():
    return _a_hazardous_cargo


@pytest.fixture
def a_perishable_cargo():
    return _a_perishable_cargo


@pytest.fixture
def any_bulk_cargo() -> BulkCargo:
    return _a_bulk_cargo()


@pytest.fixture(
    params=[_a_bulk_cargo, _a_hazardous_cargo, _a_perishable_cargo],
    ids=["BulkCargo", "HazardousCargo", "PerishableCargo"],
)
def any_cargo(request):
    return request.param()
