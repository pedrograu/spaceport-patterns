import pytest


class TestOnSuccess:
    def test_counts_every_placed_marker(self, a_star_chart):
        under_test = a_star_chart
        under_test.place("hazard", 0, 0)
        under_test.place("waypoint", 5, 5)
        under_test.place("hazard", 9, 9)

        assert under_test.marker_count() == 3

    def test_gives_markers_of_the_same_type_one_shared_type_object(self, a_star_chart):
        under_test = a_star_chart

        first = under_test.place("waypoint", 0, 0)
        second = under_test.place("waypoint", 50, 80)

        assert second.type is first.type

    def test_keeps_one_type_object_per_type_however_many_markers(self, a_star_chart):
        under_test = a_star_chart

        for i in range(1000):
            under_test.place("hazard" if i % 2 == 0 else "refuelling", i, i)

        assert under_test.type_count() == 2

    def test_renders_each_marker_at_its_own_position(self, a_star_chart):
        under_test = a_star_chart
        under_test.place("refuelling", 3, 4)

        marker = under_test.place("refuelling", 120, 75)

        assert marker.render() == "[F] Refuelling station (green) at (120, 75)"


class TestOnError:
    def test_rejects_a_marker_of_an_unknown_type(self, a_star_chart):
        under_test = a_star_chart

        with pytest.raises(ValueError, match="^Unknown marker type: comet$"):
            under_test.place("comet", 0, 0)

    def test_places_nothing_when_the_type_is_unknown(self, a_star_chart):
        under_test = a_star_chart

        with pytest.raises(ValueError):
            under_test.place("comet", 0, 0)

        assert under_test.marker_count() == 0
