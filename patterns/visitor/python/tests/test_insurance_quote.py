from visitor.insurance_quote import insurance_quote, total_insurance


class TestForEachShipment:
    def test_charges_2_credits_per_tonne_of_bulk_cargo(self, a_bulk_cargo):
        under_test = insurance_quote

        assert under_test(a_bulk_cargo(weight_tonnes=400)) == 800

    def test_charges_10_credits_per_tonne_per_hazard_class_of_hazardous_cargo(self, a_hazardous_cargo):
        under_test = insurance_quote

        assert under_test(a_hazardous_cargo(weight_tonnes=50, hazard_class=3)) == 1500

    def test_charges_5_credits_per_tonne_plus_spoilage_cover_for_perishable_cargo(self, a_perishable_cargo):
        under_test = insurance_quote

        assert under_test(a_perishable_cargo(weight_tonnes=20)) == 600


class TestForAManifest:
    def test_adds_up_the_quote_for_every_shipment(self, a_bulk_cargo, a_hazardous_cargo, a_perishable_cargo):
        under_test = total_insurance
        manifest = [
            a_bulk_cargo(weight_tonnes=400),
            a_hazardous_cargo(weight_tonnes=50, hazard_class=3),
            a_perishable_cargo(weight_tonnes=20),
        ]

        assert under_test(manifest) == 2900

    def test_quotes_nothing_for_an_empty_manifest(self):
        under_test = total_insurance

        assert under_test([]) == 0
