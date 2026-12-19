from abc import ABC, abstractmethod

from decorator.cargo import Cargo


class AddOn(ABC):
    name: str

    def __init__(self, cargo: Cargo) -> None:
        self.cargo = cargo

    def description(self) -> str:
        return f"{self.cargo.description()}, {self.name}"

    @abstractmethod
    def price(self) -> int: ...


class CryoStorage(AddOn):
    name = "cryo-storage"

    def price(self) -> int:
        return self.cargo.price() + 300


class Insurance(AddOn):
    name = "insurance"

    def price(self) -> int:
        return self.cargo.price() + self.cargo.price() // 10


class PriorityHandling(AddOn):
    name = "priority"

    def price(self) -> int:
        return self.cargo.price() + self.cargo.price() // 2
