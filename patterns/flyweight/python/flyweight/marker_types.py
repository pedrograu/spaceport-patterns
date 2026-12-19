from flyweight.marker_type import MarkerType


class MarkerTypes:
    def __init__(self) -> None:
        self._created: dict[str, MarkerType] = {}

    def __getitem__(self, key: str) -> MarkerType:
        if key not in self._created:
            self._created[key] = _create(key)
        return self._created[key]

    def __len__(self) -> int:
        return len(self._created)


def _create(key: str) -> MarkerType:
    match key:
        case "hazard":
            return MarkerType(
                "Hazard buoy", "!", "red",
                "Debris or radiation ahead. Keep at least 50 km clear and report any change to mission control.",
            )
        case "waypoint":
            return MarkerType(
                "Waypoint", "*", "blue",
                "A fixed point on a published route. Pass within 5 km and log the time of passing.",
            )
        case "refuelling":
            return MarkerType(
                "Refuelling station", "F", "green",
                "Sells fuel to passing ships. Request a docking slot before approaching.",
            )
        case _:
            raise ValueError(f"Unknown marker type: {key}")
