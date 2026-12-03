from abc import ABC, abstractmethod
from collections.abc import Callable

from Lab3.domain.pricing import OrderPricing
from Lab3.patterns.discount import Discount


class Command(ABC):
    @abstractmethod
    def execute(self) -> Callable[[], None]:
        pass


class ChangeDiscount(Command):
    def __init__(self, pricing: OrderPricing, discount: Discount):
        self._pricing = pricing
        self._discount = discount

    def execute(self) -> Callable[[], None]:
        previous = self._pricing.set_discount(self._discount)

        def undo() -> None:
            self._pricing.set_discount(previous)

        return undo


class CheckoutActions:
    def __init__(self):
        self._history: list[Callable[[], None]] = []

    def run(self, command: Command) -> None:
        self._history.append(command.execute())

    def undo(self) -> None:
        if self._history:
            self._history.pop()()
