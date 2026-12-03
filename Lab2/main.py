from Lab1.main import ExpressDelivery, PickupDelivery, StandardDelivery
from Lab2.domain.cart import Bundle, Item
from Lab2.patterns.checkout import Checkout
from Lab2.patterns.delivery import GiftWrappedDelivery, InsuredDelivery


def main() -> None:
    cart = Bundle(Item(100), Item(200))
    checkout = Checkout()
    options = [
        ("Standard delivery", StandardDelivery()),
        ("Express delivery with insurance and gift wrap",
         GiftWrappedDelivery(InsuredDelivery(ExpressDelivery()))),
        ("Free pickup", PickupDelivery()),
    ]

    for name, delivery in options:
        order = checkout.create_order(cart, delivery)
        print(f"{name}: {order.total()} MDL")


if __name__ == "__main__":
    main()
