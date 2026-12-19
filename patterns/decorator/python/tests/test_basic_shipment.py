import pytest

from decorator.cargo import BasicShipment


class TestOnSuccess:
    def test_charges_one_hundred_credits_per_tonne(self):
        under_test = BasicShipment(12)

        assert under_test.price() == 1200

    def test_describes_itself_with_its_weight(self):
        under_test = BasicShipment(12)

        assert under_test.description() == "Basic shipment (12 t)"


class TestOnError:
    def test_rejects_a_weight_that_is_not_positive(self):
        with pytest.raises(ValueError, match="^Weight must be positive: 0 t$"):
            BasicShipment(0)
