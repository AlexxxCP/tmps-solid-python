import unittest
from unittest.mock import patch

from Lab1.main import ExpressDelivery, PickupDelivery, StandardDelivery
from Lab2.domain.cart import Bundle, CartEntry, Item
from Lab2.patterns.checkout import Checkout
from Lab2.patterns.delivery import GiftWrappedDelivery, InsuredDelivery


class StructuralPatternsTest(unittest.TestCase):
    def test_item_and_bundle_share_the_same_interface(self):
        for entry, expected in [(Item(100), [100]), (Bundle(Item(100)), [100])]:
            self.assertIsInstance(entry, CartEntry)
            self.assertEqual(entry.prices(), expected)

    def test_bundle_can_contain_another_bundle(self):
        cart = Bundle(Item(100), Bundle(Item(200), Item(50)))
        self.assertEqual(cart.prices(), [100, 200, 50])

    def test_decorator_adds_fee_and_keeps_base_cost(self):
        base = StandardDelivery()
        self.assertEqual(InsuredDelivery(base).get_cost(), 40)
        self.assertEqual(base.get_cost(), 30)

    def test_decorators_stack_in_either_order(self):
        base = ExpressDelivery()
        self.assertEqual(GiftWrappedDelivery(InsuredDelivery(base)).get_cost(), 75)
        self.assertEqual(InsuredDelivery(GiftWrappedDelivery(base)).get_cost(), 75)

    @patch("Lab2.patterns.checkout.OrderBuilder")
    def test_facade_delegates_in_order(self, builder_class):
        from unittest.mock import call

        builder = builder_class.return_value
        delivery = PickupDelivery()
        result = Checkout().create_order(Bundle(Item(100), Item(200)), delivery)
        self.assertEqual(builder.method_calls, [
            call.add_item(100), call.add_item(200), call.set_delivery(delivery),
            call.build(),
        ])
        self.assertIs(result, builder.build.return_value)

    def test_facade_combines_cart_bundle_and_decorated_delivery(self):
        cart = Bundle(Item(100), Bundle(Item(200)))
        delivery = GiftWrappedDelivery(InsuredDelivery(ExpressDelivery()))
        self.assertEqual(Checkout().create_order(cart, delivery).total(), 375)
