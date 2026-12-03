from abc import ABC, abstractmethod


class PriceObserver(ABC):
    @abstractmethod
    def update(self, total: int) -> None:
        pass


class PriceDisplay(PriceObserver):
    def update(self, total: int) -> None:
        print(f"Current total: {total} MDL")


class PriceHistory(PriceObserver):
    def __init__(self):
        self.totals: list[int] = []

    def update(self, total: int) -> None:
        self.totals.append(total)
