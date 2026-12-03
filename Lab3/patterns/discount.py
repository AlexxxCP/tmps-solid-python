from abc import ABC, abstractmethod


class Discount(ABC):
    @abstractmethod
    def apply(self, total: int) -> int:
        pass


class NoDiscount(Discount):
    def apply(self, total: int) -> int:
        return total


class TenPercentDiscount(Discount):
    def apply(self, total: int) -> int:
        return total - total // 10
