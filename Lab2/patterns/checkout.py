from Lab1.main import Delivery, Order, OrderBuilder
from Lab2.domain.cart import CartEntry


class Checkout:
    def create_order(self, cart: CartEntry, delivery: Delivery) -> Order:
        builder = OrderBuilder()
        for price in cart.prices():
            builder.add_item(price)

        builder.set_delivery(delivery)
        return builder.build()
