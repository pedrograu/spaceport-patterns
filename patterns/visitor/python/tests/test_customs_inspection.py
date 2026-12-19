from visitor.customs_inspection import customs_inspection


class TestForBulkCargo:
    def test_clears_it(self, any_bulk_cargo):
        under_test = customs_inspection

        assert under_test(any_bulk_cargo) == "cleared"


class TestForHazardousCargo:
    def test_clears_it_with_a_permit_on_board(self, a_hazardous_cargo):
        under_test = customs_inspection

        assert under_test(a_hazardous_cargo(permit_on_board=True)) == "cleared"

    def test_holds_it_without_a_permit(self, a_hazardous_cargo):
        under_test = customs_inspection

        assert under_test(a_hazardous_cargo(permit_on_board=False)) == "held (no hazard permit)"


class TestForPerishableCargo:
    def test_clears_it_with_a_temperature_log(self, a_perishable_cargo):
        under_test = customs_inspection

        assert under_test(a_perishable_cargo(temperature_logged=True)) == "cleared"

    def test_holds_it_without_a_temperature_log(self, a_perishable_cargo):
        under_test = customs_inspection

        assert under_test(a_perishable_cargo(temperature_logged=False)) == "held (no temperature log)"
