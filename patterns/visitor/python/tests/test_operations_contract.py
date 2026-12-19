import pytest

from visitor.customs_inspection import customs_inspection
from visitor.insurance_quote import insurance_quote

OPERATIONS = pytest.mark.parametrize(
    "operation", [customs_inspection, insurance_quote], ids=["customs_inspection", "insurance_quote"]
)


class TestContract:
    @OPERATIONS
    def test_every_operation_answers_for_every_cargo(self, operation, any_cargo):
        under_test = operation

        assert under_test(any_cargo) is not None


class TestOnUnknownCargo:
    def test_customs_inspection_rejects_a_kind_it_has_no_rule_for(self):
        under_test = customs_inspection

        with pytest.raises(TypeError, match="^Customs inspection has no rule for str$"):
            under_test("Iron ore")

    def test_insurance_quote_rejects_a_kind_it_has_no_rate_for(self):
        under_test = insurance_quote

        with pytest.raises(TypeError, match="^Insurance quote has no rate for str$"):
            under_test("Iron ore")
