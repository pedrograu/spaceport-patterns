from visitor.cargo import BulkCargo, Cargo, HazardousCargo, PerishableCargo
from visitor.customs_inspection import customs_inspection
from visitor.insurance_quote import total_insurance


def main() -> None:
    manifest: list[Cargo] = [
        BulkCargo("Iron ore", 400),
        HazardousCargo("Rocket fuel", 50, hazard_class=3, permit_on_board=True),
        PerishableCargo("Fresh produce", 20, temperature_logged=False),
    ]

    print("Customs inspection of the Ore Mule:")
    for cargo in manifest:
        print(f"  {cargo.name}: {customs_inspection(cargo)}")
    print(f"Insurance quote: {total_insurance(manifest)} cr")


if __name__ == "__main__":
    main()
