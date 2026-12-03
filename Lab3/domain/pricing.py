from Lab1.main import Order
from Lab3.patterns.discount import Discount
from Lab3.patterns.observer import PriceObserver


class OrderPricing:
    def __init__(self, order: Order, discount: Discount):
        self._order = order
        self._discount = discount
        self._observers: list[PriceObserver] = []

    def total(self) -> int:
        return self._discount.apply(self._order.total())

    def subscribe(self, observer: PriceObserver) -> None:
        self._observers.append(observer)

    def unsubscribe(self, observer: PriceObserver) -> None:
        self._observers.remove(observer)

    def set_discount(self, discount: Discount) -> Discount:
        previous = self._discount
        self._discount = discount
        total = self.total()
        for observer in self._observers.copy():
            observer.update(total)
        return previous
