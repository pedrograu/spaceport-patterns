import pytest

from interpreter.expressions import And, Constant, Fuel, GreaterThan, Hull, LessThan, Or
from interpreter.rule_parser import RuleParser


@pytest.fixture
def under_test() -> RuleParser:
    return RuleParser()


class TestOnSuccess:
    def test_parses_a_less_than_comparison(self, under_test):
        assert under_test.parse("fuel < 20") == LessThan(Fuel(), Constant(20))

    def test_parses_a_greater_than_comparison(self, under_test):
        assert under_test.parse("hull > 1000") == GreaterThan(Hull(), Constant(1000))

    def test_joins_comparisons_with_and(self, under_test):
        assert under_test.parse("fuel < 50 and hull > 800") == And(
            LessThan(Fuel(), Constant(50)),
            GreaterThan(Hull(), Constant(800)),
        )

    def test_joins_comparisons_with_or(self, under_test):
        assert under_test.parse("fuel < 20 or hull > 1000") == Or(
            LessThan(Fuel(), Constant(20)),
            GreaterThan(Hull(), Constant(1000)),
        )

    def test_groups_connectives_from_left_to_right(self, under_test):
        assert under_test.parse("fuel < 20 or fuel > 90 and hull > 1000") == And(
            Or(LessThan(Fuel(), Constant(20)), GreaterThan(Fuel(), Constant(90))),
            GreaterThan(Hull(), Constant(1000)),
        )

    def test_ignores_extra_spaces(self, under_test):
        assert under_test.parse("  fuel   <  20 ") == LessThan(Fuel(), Constant(20))

    def test_builds_a_rule_that_interprets_a_reading(self, under_test, a_reading):
        rule = under_test.parse("fuel < 20 or hull > 1000")

        assert rule.interpret(a_reading(fuel_percent=80, hull_kelvin=1180)) is True


class TestOnError:
    def test_rejects_an_empty_rule(self, under_test):
        with pytest.raises(ValueError, match="^Rule is empty$"):
            under_test.parse("   ")

    def test_rejects_an_unknown_variable(self, under_test):
        with pytest.raises(ValueError, match="^Unknown variable 'speed'$"):
            under_test.parse("speed > 10")

    def test_rejects_a_missing_comparison(self, under_test):
        with pytest.raises(ValueError, match="^Expected '<' or '>' after 'fuel'$"):
            under_test.parse("fuel")

    def test_rejects_an_unknown_comparison(self, under_test):
        with pytest.raises(ValueError, match="^Expected '<' or '>' but found '='$"):
            under_test.parse("fuel = 20")

    def test_rejects_a_missing_number(self, under_test):
        with pytest.raises(ValueError, match="^Expected a number after '<'$"):
            under_test.parse("fuel <")

    def test_rejects_a_word_in_place_of_a_number(self, under_test):
        with pytest.raises(ValueError, match="^Expected a number but found 'low'$"):
            under_test.parse("fuel < low")

    def test_rejects_a_dangling_connective(self, under_test):
        with pytest.raises(ValueError, match="^Expected a variable after 'and'$"):
            under_test.parse("fuel < 20 and")

    def test_rejects_an_unknown_connective(self, under_test):
        with pytest.raises(ValueError, match="^Expected 'and' or 'or' but found 'xor'$"):
            under_test.parse("fuel < 20 xor hull > 1000")
