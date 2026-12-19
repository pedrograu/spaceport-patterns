import pytest

from flyweight.marker_type import MarkerType
from flyweight.marker_types import MarkerTypes
from flyweight.star_chart import StarChart


@pytest.fixture
def any_marker_type() -> MarkerType:
    return MarkerType("Hazard buoy", "!", "red", "any-description")


@pytest.fixture
def a_star_chart() -> StarChart:
    return StarChart(MarkerTypes())
