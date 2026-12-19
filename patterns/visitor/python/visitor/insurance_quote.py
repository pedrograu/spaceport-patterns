from functools import singledispatch

from visitor.cargo import BulkCargo, Cargo, HazardousCargo, PerishableCargo


@singledispatch
def insurance_quote(cargo: object) -> int:
    raise TypeError(f"Insurance quote has no rate for {type(cargo).__name__}")


@insurance_quote.register
def _(cargo: BulkCargo) -> int:
    return cargo.weight_tonnes * 2


@insurance_quote.register
def _(cargo: HazardousCargo) -> int:
    return cargo.weight_tonnes * 10 * cargo.hazard_class


@insurance_quote.register
def _(cargo: PerishableCargo) -> int:
    return cargo.weight_tonnes * 5 + 500


def total_insurance(manifest: list[Cargo]) -> int:
    return sum(insurance_quote(cargo) for cargo in manifest)
