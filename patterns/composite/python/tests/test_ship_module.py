import pytest


class TestOnSuccess:
    def test_weighs_its_own_mass(self, a_module):
        under_test = a_module(name="Engine", mass_tonnes=300)

        assert under_test.mass_tonnes == 300

    def test_describes_itself_on_one_line(self, a_module):
        under_test = a_module(name="Engine", mass_tonnes=300)

        assert under_test.describe() == ["Engine: 300 t"]


class TestOnError:
    def test_rejects_a_mass_that_is_not_positive(self, a_module):
        with pytest.raises(ValueError, match="^Mass must be positive: 0 t$"):
            a_module(name="Engine", mass_tonnes=0)
