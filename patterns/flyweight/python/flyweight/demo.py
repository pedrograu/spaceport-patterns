from flyweight.marker_types import MarkerTypes
from flyweight.star_chart import StarChart


def main() -> None:
    chart = StarChart(MarkerTypes())
    keys = ["hazard", "waypoint", "refuelling"]
    for i in range(10_000):
        chart.place(keys[i % len(keys)], i * 7 % 1000, i * 13 % 1000)

    markers = chart.markers()
    print(f"Placed {chart.marker_count()} markers on the star chart")
    print(f"Marker type objects in memory: {chart.type_count()}")
    for marker in markers[:3]:
        print(marker.render())
    shared = markers[0].type is markers[3].type
    print(f"Markers 0 and 3 share one type object: {'yes' if shared else 'no'}")


if __name__ == "__main__":
    main()
