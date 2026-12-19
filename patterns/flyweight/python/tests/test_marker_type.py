import dataclasses

import pytest


class TestMarkerType:
    def test_renders_its_shared_data_at_the_given_position(self, any_marker_type):
        under_test = any_marker_type

        rendered = under_test.render(12, 40)

        assert rendered == "[!] Hazard buoy (red) at (12, 40)"

    def test_cannot_be_changed_once_created(self, any_marker_type):
        under_test = any_marker_type

        with pytest.raises(dataclasses.FrozenInstanceError):
            under_test.colour = "yellow"
