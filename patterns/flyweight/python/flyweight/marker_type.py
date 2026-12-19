from dataclasses import dataclass


@dataclass(frozen=True, slots=True)
class MarkerType:
    name: str
    symbol: str
    colour: str
    description: str

    def render(self, x: int, y: int) -> str:
        return f"[{self.symbol}] {self.name} ({self.colour}) at ({x}, {y})"
