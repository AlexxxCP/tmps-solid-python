from abc import abstractmethod

from Lab1.main import Delivery


class DeliveryDecorator(Delivery):
    def __init__(self, delivery: Delivery):
        self._delivery = delivery

    @abstractmethod
    def extra_cost(self) -> int:
        pass

    def get_cost(self) -> int:
        return self._delivery.get_cost() + self.extra_cost()


class InsuredDelivery(DeliveryDecorator):
    def extra_cost(self) -> int:
        return 10


class GiftWrappedDelivery(DeliveryDecorator):
    def extra_cost(self) -> int:
        return 5
