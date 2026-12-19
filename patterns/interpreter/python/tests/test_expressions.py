from interpreter.expressions import And, Constant, Fuel, GreaterThan, Hull, LessThan, Or


class TestFuel:
    def test_reads_the_fuel_percent(self, a_reading):
        under_test = Fuel()

        assert under_test.interpret(a_reading(fuel_percent=37)) == 37


class TestHull:
    def test_reads_the_hull_temperature(self, a_reading):
        under_test = Hull()

        assert under_test.interpret(a_reading(hull_kelvin=1180)) == 1180


class TestConstant:
    def test_returns_its_number_whatever_the_reading(self, any_reading):
        under_test = Constant(20)

        assert under_test.interpret(any_reading) == 20


class TestLessThan:
    def test_holds_when_the_left_value_is_smaller(self, any_reading):
        under_test = LessThan(Constant(15), Constant(20))

        assert under_test.interpret(any_reading) is True

    def test_fails_when_the_values_are_equal(self, any_reading):
        under_test = LessThan(Constant(20), Constant(20))

        assert under_test.interpret(any_reading) is False

    def test_fails_when_the_left_value_is_larger(self, any_reading):
        under_test = LessThan(Constant(25), Constant(20))

        assert under_test.interpret(any_reading) is False


class TestGreaterThan:
    def test_holds_when_the_left_value_is_larger(self, any_reading):
        under_test = GreaterThan(Constant(1180), Constant(1000))

        assert under_test.interpret(any_reading) is True

    def test_fails_when_the_values_are_equal(self, any_reading):
        under_test = GreaterThan(Constant(1000), Constant(1000))

        assert under_test.interpret(any_reading) is False

    def test_fails_when_the_left_value_is_smaller(self, any_reading):
        under_test = GreaterThan(Constant(640), Constant(1000))

        assert under_test.interpret(any_reading) is False


class TestAnd:
    def test_holds_when_both_sides_hold(self, always, any_reading):
        under_test = And(always, always)

        assert under_test.interpret(any_reading) is True

    def test_fails_when_the_left_side_fails(self, always, never, any_reading):
        under_test = And(never, always)

        assert under_test.interpret(any_reading) is False

    def test_fails_when_the_right_side_fails(self, always, never, any_reading):
        under_test = And(always, never)

        assert under_test.interpret(any_reading) is False


class TestOr:
    def test_holds_when_the_left_side_holds(self, always, never, any_reading):
        under_test = Or(always, never)

        assert under_test.interpret(any_reading) is True

    def test_holds_when_the_right_side_holds(self, always, never, any_reading):
        under_test = Or(never, always)

        assert under_test.interpret(any_reading) is True

    def test_fails_when_neither_side_holds(self, never, any_reading):
        under_test = Or(never, never)

        assert under_test.interpret(any_reading) is False
