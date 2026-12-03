from abc import ABC, abstractmethod


class CartEntry(ABC):
    @abstractmethod
    def prices(self) -> list[int]:
        pass


class Item(CartEntry):
    def __init__(self, price: int):
        self._price = price

    def prices(self) -> list[int]:
        return [self._price]


class Bundle(CartEntry):
    def __init__(self, *entries: CartEntry):
        self._entries = entries

    def prices(self) -> list[int]:
        prices = []
        for entry in self._entries:
            prices.extend(entry.prices())
        return prices
