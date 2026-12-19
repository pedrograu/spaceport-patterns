from dataclasses import dataclass


@dataclass
class Ship:
    name: str
    crew: int
    modules: list[str]

    def __post_init__(self) -> None:
        _require_name(self.name)
        self.modules = list(self.modules)

    def copy(self) -> "Ship":
        return Ship(self.name, self.crew, list(self.modules))

    def rename(self, name: str) -> None:
        _require_name(name)
        self.name = name

    def add_module(self, module: str) -> None:
        self.modules.append(module)


def _require_name(name: str) -> None:
    if not name.strip():
        raise ValueError("A ship needs a name")
