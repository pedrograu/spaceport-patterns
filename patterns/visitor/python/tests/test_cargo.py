import pytest


class TestOnError:
    def test_rejects_bulk_cargo_with_a_weight_that_is_not_positive(self, a_bulk_cargo):
        with pytest.raises(ValueError, match="^Weight must be positive: 0 t$"):
            a_bulk_cargo(weight_tonnes=0)

    def test_rejects_hazardous_cargo_with_a_weight_that_is_not_positive(self, a_hazardous_cargo):
        with pytest.raises(ValueError, match="^Weight must be positive: -5 t$"):
            a_hazardous_cargo(weight_tonnes=-5)

    def test_rejects_perishable_cargo_with_a_weight_that_is_not_positive(self, a_perishable_cargo):
        with pytest.raises(ValueError, match="^Weight must be positive: 0 t$"):
            a_perishable_cargo(weight_tonnes=0)

    def test_rejects_a_hazard_class_below_1(self, a_hazardous_cargo):
        with pytest.raises(ValueError, match="^Hazard class must be between 1 and 9: 0$"):
            a_hazardous_cargo(hazard_class=0)

    def test_rejects_a_hazard_class_above_9(self, a_hazardous_cargo):
        with pytest.raises(ValueError, match="^Hazard class must be between 1 and 9: 10$"):
            a_hazardous_cargo(hazard_class=10)
