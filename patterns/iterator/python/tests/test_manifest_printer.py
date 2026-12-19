from iterator.manifest_printer import ManifestPrinter
from iterator.shipment import Place


class TestWithCargo:
    def test_prints_the_header_and_one_line_per_shipment(self, a_shipment):
        screen = []
        under_test = ManifestPrinter(screen.append)

        under_test.print("Hauler", [
            a_shipment(name="Water ice", weight_tonnes=55, destination=Place.EARTH),
            a_shipment(name="Mining drills", weight_tonnes=30, destination=Place.MARS),
        ])

        assert screen == [
            "Hauler manifest:",
            "  Water ice         55 t -> EARTH",
            "  Mining drills     30 t -> MARS",
        ]


class TestWithoutCargo:
    def test_says_the_bay_is_empty(self):
        screen = []
        under_test = ManifestPrinter(screen.append)

        under_test.print("Courier Swift", [])

        assert screen == ["Courier Swift manifest:", "  (empty)"]
