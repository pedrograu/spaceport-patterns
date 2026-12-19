import pytest

from flyweight.marker_types import MarkerTypes


@pytest.fixture
def under_test() -> MarkerTypes:
    return MarkerTypes()


class TestOnSuccess:
    def test_returns_the_same_instance_for_the_same_key(self, under_test):
        first = under_test["hazard"]
        second = under_test["hazard"]

        assert second is first

    def test_returns_distinct_instances_for_different_keys(self, under_test):
        hazard = under_test["hazard"]
        waypoint = under_test["waypoint"]

        assert waypoint is not hazard

    def test_creates_each_type_only_once(self, under_test):
        under_test["hazard"]
        under_test["hazard"]
        under_test["refuelling"]

        assert len(under_test) == 2


class TestOnError:
    def test_rejects_an_unknown_key(self, under_test):
        with pytest.raises(ValueError, match="^Unknown marker type: comet$"):
            under_test["comet"]

    def test_does_not_count_a_rejected_key(self, under_test):
        with pytest.raises(ValueError):
            under_test["comet"]

        assert len(under_test) == 0
