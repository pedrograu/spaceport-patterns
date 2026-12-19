from functools import singledispatch

from visitor.cargo import BulkCargo, HazardousCargo, PerishableCargo


@singledispatch
def customs_inspection(cargo: object) -> str:
    raise TypeError(f"Customs inspection has no rule for {type(cargo).__name__}")


@customs_inspection.register
def _(cargo: BulkCargo) -> str:
    return "cleared"


@customs_inspection.register
def _(cargo: HazardousCargo) -> str:
    return "cleared" if cargo.permit_on_board else "held (no hazard permit)"


@customs_inspection.register
def _(cargo: PerishableCargo) -> str:
    return "cleared" if cargo.temperature_logged else "held (no temperature log)"
