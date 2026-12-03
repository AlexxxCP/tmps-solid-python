# TMPS Laboratory Report 2: Structural Design Patterns

## Student Information

This report was prepared by **Luchiciov Alexei** (group **FAF-241**) for
**Software Design Techniques and Mechanisms (TMPS)**. The instructor is
**Istrati Daniel**. The project is **MiniShop**, implemented in **Python**.

The assignment PDF excludes Python. This implementation uses the requested
Python language and requires instructor approval for submission.

## Objective and Application

MiniShop continues [Lab 0](../Lab0/README.md) and [Lab 1](../Lab1/README.md).
The same two items cost 100 and 200 MDL. Checkout can accept a single item
or a bundle. It supports the same delivery options and can combine
insurance (10 MDL) and gift wrapping (5 MDL) on express delivery.

## 1. Composite

An `Item` returns one price. A `Bundle` returns the prices from all its
entries. Both implement `CartEntry`, so a bundle can contain other bundles.

~~~mermaid
classDiagram
    class CartEntry {
        <<Component>>
        +prices()
    }
    class Item {
        <<Leaf>>
        +prices()
    }
    class Bundle {
        <<Composite>>
        +prices()
    }
    CartEntry <|-- Item
    CartEntry <|-- Bundle
    Bundle --> CartEntry : contains
~~~

[Source code](domain/cart.py)

~~~python
class Item(CartEntry):
    def __init__(self, price: int):
        self._price = price

    def prices(self) -> list[int]:
        return [self._price]


class Bundle(CartEntry):
    def __init__(self, *entries: CartEntry):
        self._entries = entries

    def prices(self) -> list[int]:
        prices = []
        for entry in self._entries:
            prices.extend(entry.prices())
        return prices
~~~

The loop uses the same method for an individual item and a nested bundle.

- `test_item_and_bundle_share_the_same_interface` checks both entry types.
- `test_bundle_can_contain_another_bundle` checks nested prices.

## 2. Decorator

A delivery decorator wraps any `Delivery` and adds a fee to its cost.
Insurance and gift wrapping can be used separately or together.

~~~mermaid
classDiagram
    class Delivery {
        <<Component>>
        +get_cost()
    }
    class ExpressDelivery {
        <<ConcreteComponent>>
    }
    class DeliveryDecorator {
        <<Decorator>>
        +get_cost()
        +extra_cost()
    }
    class InsuredDelivery {
        <<ConcreteDecorator>>
    }
    class GiftWrappedDelivery {
        <<ConcreteDecorator>>
    }
    Delivery <|-- ExpressDelivery
    Delivery <|-- DeliveryDecorator
    DeliveryDecorator <|-- InsuredDelivery
    DeliveryDecorator <|-- GiftWrappedDelivery
    DeliveryDecorator --> Delivery : wraps
~~~

[Source code](patterns/delivery.py)

~~~python
class DeliveryDecorator(Delivery):
    def __init__(self, delivery: Delivery):
        self._delivery = delivery

    @abstractmethod
    def extra_cost(self) -> int:
        pass

    def get_cost(self) -> int:
        return self._delivery.get_cost() + self.extra_cost()
~~~

Since the wrapper also implements `Delivery`, another decorator can wrap it.

- `test_decorator_adds_fee_and_keeps_base_cost` checks the wrapper and original costs.
- `test_decorators_stack_in_either_order` checks both wrapping orders.

## 3. Facade

`Checkout.create_order()` gives the caller one operation to turn cart
entries and a delivery into an order. It delegates order creation to
the Builder from Lab 1.

~~~mermaid
classDiagram
    class Checkout {
        <<Facade>>
        +create_order(cart, delivery) Order
    }
    class OrderBuilder {
        +add_item(price)
        +set_delivery(delivery)
        +build() Order
    }
    class CartEntry {
        +prices()
    }
    Checkout ..> OrderBuilder : uses
    Checkout ..> CartEntry : reads prices
~~~

[Source code](patterns/checkout.py)

~~~python
from Lab1.main import Delivery, Order, OrderBuilder
from Lab2.domain.cart import CartEntry


class Checkout:
    def create_order(self, cart: CartEntry, delivery: Delivery) -> Order:
        builder = OrderBuilder()
        for price in cart.prices():
            builder.add_item(price)

        builder.set_delivery(delivery)
        return builder.build()
~~~

The facade passes the cart prices and delivery to the builder. The
finished order asks its delivery object for the cost when calculating its total.

- `test_facade_delegates_in_order` checks the sequence of builder calls.
- `test_facade_combines_cart_bundle_and_decorated_delivery` checks the combined total.

## How the Patterns Work Together

Checkout reads prices from a bundle, gives them to the Lab 1 builder, and
passes it the decorated express delivery. The returned order calculates
`100 + 200 + 60 + 10 + 5 = 375 MDL`. A new decorator class can provide another
fee without editing checkout, the builder, or the existing delivery classes.

## Other Structural Patterns

- **Adapter** translates between incompatible interfaces.
- **Bridge** separates two dimensions that need to vary independently.
- **Flyweight** shares common data among many objects.
- **Proxy** stands in for another object to control access to it.

## Test Results

See [run instructions](README.md) and [test source](test_patterns.py).

~~~text
test_bundle_can_contain_another_bundle (Lab2.test_patterns.StructuralPatternsTest.test_bundle_can_contain_another_bundle) ... ok
test_decorator_adds_fee_and_keeps_base_cost (Lab2.test_patterns.StructuralPatternsTest.test_decorator_adds_fee_and_keeps_base_cost) ... ok
test_decorators_stack_in_either_order (Lab2.test_patterns.StructuralPatternsTest.test_decorators_stack_in_either_order) ... ok
test_facade_combines_cart_bundle_and_decorated_delivery (Lab2.test_patterns.StructuralPatternsTest.test_facade_combines_cart_bundle_and_decorated_delivery) ... ok
test_facade_delegates_in_order (Lab2.test_patterns.StructuralPatternsTest.test_facade_delegates_in_order) ... ok
test_item_and_bundle_share_the_same_interface (Lab2.test_patterns.StructuralPatternsTest.test_item_and_bundle_share_the_same_interface) ... ok

----------------------------------------------------------------------
Ran 6 tests in 0.002s

OK
~~~

## Conclusion

The main design choice was keeping delivery extras composable. By making
wrappers implement the same interface as the base delivery, the order
calculation can use any combination of extras. If MiniShop later needs to
print line items with names and quantities, each cart entry should return
line items instead of just their prices.
