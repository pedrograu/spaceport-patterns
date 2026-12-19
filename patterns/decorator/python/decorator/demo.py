from decorator.add_ons import CryoStorage, Insurance, PriorityHandling
from decorator.cargo import BasicShipment, Cargo


def main() -> None:
    basic = BasicShipment(12)
    insured = Insurance(basic)
    full_service = PriorityHandling(Insurance(CryoStorage(basic)))
    insured_before_cryo = CryoStorage(Insurance(basic))

    for cargo in (basic, insured, full_service, insured_before_cryo):
        report(cargo)


def report(cargo: Cargo) -> None:
    print(f"{cargo.description()}: {cargo.price()} cr")


if __name__ == "__main__":
    main()
