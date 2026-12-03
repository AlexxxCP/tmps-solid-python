from argparse import ArgumentParser

from Lab1.main import StandardDelivery
from Lab2.domain.cart import Bundle, Item
from Lab2.patterns.checkout import Checkout
from Lab3.domain.pricing import OrderPricing
from Lab3.patterns.command import ChangeDiscount, CheckoutActions
from Lab3.patterns.discount import NoDiscount, TenPercentDiscount
from Lab3.patterns.observer import PriceDisplay, PriceHistory


def main() -> None:
    parser = ArgumentParser(description="MiniShop discount demo")
    discounts = {"none": NoDiscount(), "10": TenPercentDiscount()}
    parser.add_argument("--discount", choices=discounts, default="10")
    args = parser.parse_args()

    cart = Bundle(Item(100), Item(200))
    order = Checkout().create_order(cart, StandardDelivery())
    pricing = OrderPricing(order, NoDiscount())
    history = PriceHistory()
    pricing.subscribe(PriceDisplay())
    pricing.subscribe(history)

    actions = CheckoutActions()
    print(f"Starting total: {pricing.total()} MDL")
    print(f"Applying discount option: {args.discount}")
    actions.run(ChangeDiscount(pricing, discounts[args.discount]))
    print("Undoing the discount change")
    actions.undo()
    print(f"Recorded totals: {history.totals}")


if __name__ == "__main__":
    main()
