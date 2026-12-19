import pytest

from decorator.add_ons import CryoStorage, Insurance, PriorityHandling


class TestCryoStorage:
    def test_adds_a_fixed_fee_of_three_hundred_credits(self, a_cargo):
        under_test = CryoStorage(a_cargo(price=1000))

        assert under_test.price() == 1300

    def test_appends_cryo_storage_to_the_description(self, a_cargo):
        under_test = CryoStorage(a_cargo(description="Ice cores"))

        assert under_test.description() == "Ice cores, cryo-storage"


class TestInsurance:
    def test_adds_ten_percent_of_the_wrapped_price(self, a_cargo):
        under_test = Insurance(a_cargo(price=1000))

        assert under_test.price() == 1100

    def test_appends_insurance_to_the_description(self, a_cargo):
        under_test = Insurance(a_cargo(description="Ice cores"))

        assert under_test.description() == "Ice cores, insurance"

    def test_drops_fractions_of_a_credit(self, a_cargo):
        under_test = Insurance(a_cargo(price=1005))

        assert under_test.price() == 1105


class TestPriorityHandling:
    def test_adds_half_of_the_wrapped_price(self, a_cargo):
        under_test = PriorityHandling(a_cargo(price=1000))

        assert under_test.price() == 1500

    def test_appends_priority_to_the_description(self, a_cargo):
        under_test = PriorityHandling(a_cargo(description="Ice cores"))

        assert under_test.description() == "Ice cores, priority"


class TestWhenStacked:
    def test_prices_each_add_on_on_top_of_everything_it_wraps(self, a_basic_shipment):
        under_test = PriorityHandling(Insurance(CryoStorage(a_basic_shipment(12))))

        assert under_test.price() == 2475

    def test_lists_the_add_ons_in_the_order_they_were_added(self, a_basic_shipment):
        under_test = PriorityHandling(Insurance(CryoStorage(a_basic_shipment(12))))

        assert under_test.description() == "Basic shipment (12 t), cryo-storage, insurance, priority"

    def test_insures_only_what_it_wraps(self, a_basic_shipment):
        under_test = CryoStorage(Insurance(a_basic_shipment(12)))

        assert under_test.price() == 1620


ADD_ONS = pytest.mark.parametrize(
    "add_on", [CryoStorage, Insurance, PriorityHandling], ids=["cryo_storage", "insurance", "priority_handling"]
)


class TestContract:
    @ADD_ONS
    def test_keeps_the_wrapped_description_as_a_prefix(self, add_on, a_cargo):
        under_test = add_on(a_cargo(description="Ice cores"))

        assert under_test.description().startswith("Ice cores, ")

    @ADD_ONS
    def test_never_lowers_the_price(self, add_on, any_cargo):
        under_test = add_on(any_cargo)

        assert under_test.price() > any_cargo.price()

    @ADD_ONS
    def test_wraps_another_add_on(self, add_on, a_cargo):
        under_test = add_on(CryoStorage(a_cargo(description="Ice cores")))

        assert under_test.description().startswith("Ice cores, cryo-storage, ")
