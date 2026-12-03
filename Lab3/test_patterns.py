import unittest
from unittest.mock import patch

from Lab1.main import StandardDelivery
from Lab2.domain.cart import Bundle, Item
from Lab2.patterns.checkout import Checkout
from Lab3.domain.pricing import OrderPricing
from Lab3.patterns.command import ChangeDiscount, CheckoutActions
from Lab3.patterns.discount import NoDiscount, TenPercentDiscount
from Lab3.patterns.observer import PriceDisplay, PriceHistory


class BehavioralPatternsTest(unittest.TestCase):
    def setUp(self):
        order = Checkout().create_order(Bundle(Item(100), Item(200)), StandardDelivery())
        self.pricing = OrderPricing(order, NoDiscount())

    def test_discount_strategies_produce_expected_totals(self):
        self.assertEqual(NoDiscount().apply(330), 330)
        self.assertEqual(TenPercentDiscount().apply(330), 297)

    def test_context_can_switch_strategy(self):
        self.assertEqual(self.pricing.total(), 330)
        self.pricing.set_discount(TenPercentDiscount())
        self.assertEqual(self.pricing.total(), 297)

    def test_both_observers_receive_the_new_total(self):
        history = PriceHistory()
        self.pricing.subscribe(history)
        self.pricing.subscribe(PriceDisplay())
        with patch("builtins.print") as output:
            self.pricing.set_discount(TenPercentDiscount())
        output.assert_called_once_with("Current total: 297 MDL")
        self.assertEqual(history.totals, [297])

    def test_unsubscribed_observer_stops_receiving_totals(self):
        removed = PriceHistory()
        remaining = PriceHistory()
        self.pricing.subscribe(removed)
        self.pricing.subscribe(remaining)
        self.pricing.unsubscribe(removed)
        self.pricing.set_discount(TenPercentDiscount())
        self.assertEqual(removed.totals, [])
        self.assertEqual(remaining.totals, [297])

    def test_command_applies_and_undoes_discount(self):
        actions = CheckoutActions()
        history = PriceHistory()
        self.pricing.subscribe(history)
        actions.run(ChangeDiscount(self.pricing, TenPercentDiscount()))
        self.assertEqual(self.pricing.total(), 297)
        actions.undo()
        self.assertEqual(self.pricing.total(), 330)
        self.assertEqual(history.totals, [297, 330])

    def test_undo_replays_history_in_reverse_order(self):
        actions = CheckoutActions()
        actions.run(ChangeDiscount(self.pricing, TenPercentDiscount()))
        actions.run(ChangeDiscount(self.pricing, NoDiscount()))
        actions.undo()
        self.assertEqual(self.pricing.total(), 297)
        actions.undo()
        self.assertEqual(self.pricing.total(), 330)
