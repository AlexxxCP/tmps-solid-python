# TMPS Laboratory Report 2: Structural Design Patterns

## Student Information

This report was prepared by **Luchiciov Alexei** (group **FAF-241**) for
**Software Design Techniques and Mechanisms (TMPS)**. The instructor is
**Istrati Daniel**. The project is **MiniShop**, implemented in **Java**.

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
    CartEntry <|.. Item
    CartEntry <|.. Bundle
    Bundle --> CartEntry : contains
~~~

[Source code](src/lab2/composite/Bundle.java)

~~~java
import java.util.ArrayList;
import java.util.List;

public final class Bundle implements CartEntry {
    private final CartEntry[] entries;

    public Bundle(CartEntry... entries) {
        this.entries = entries.clone();
    }

    @Override
    public List<Integer> prices() {
        List<Integer> prices = new ArrayList<>();
        for (CartEntry entry : entries) {
            prices.addAll(entry.prices());
        }
        return prices;
    }
}
~~~

The loop uses the same method for an individual item and a nested bundle.

- `compositeSameInterface` checks both entry types.
- `compositeNestedBundles` checks nested prices.

## 2. Decorator

A delivery decorator wraps any `Delivery` and adds a fee to its cost.
Insurance and gift wrapping can be used separately or together.

~~~mermaid
classDiagram
    class Delivery {
        <<Component>>
        +getCost()
    }
    class ExpressDelivery {
        <<ConcreteComponent>>
    }
    class DeliveryDecorator {
        <<Decorator>>
        +getCost()
        +extraCost()
    }
    class InsuredDelivery {
        <<ConcreteDecorator>>
    }
    class GiftWrappedDelivery {
        <<ConcreteDecorator>>
    }
    Delivery <|.. ExpressDelivery
    Delivery <|.. DeliveryDecorator
    DeliveryDecorator <|-- InsuredDelivery
    DeliveryDecorator <|-- GiftWrappedDelivery
    DeliveryDecorator --> Delivery : wraps
~~~

[Source code](src/lab2/decorator/DeliveryDecorator.java)

~~~java
import lab2.domain.Delivery;

public abstract class DeliveryDecorator implements Delivery {
    private final Delivery delivery;

    protected DeliveryDecorator(Delivery delivery) {
        this.delivery = delivery;
    }

    protected abstract int extraCost();

    @Override
    public int getCost() {
        return delivery.getCost() + extraCost();
    }
}
~~~

Since the wrapper also implements `Delivery`, another decorator can wrap it.

- `decoratorKeepsBaseCost` checks the wrapper and original costs.
- `decoratorsStackBothWays` checks both wrapping orders.

## 3. Facade

`Checkout.createOrder()` gives the caller one operation to turn cart
entries and a delivery into an order. It delegates order creation to
the Builder ported from Lab 1.

~~~mermaid
classDiagram
    class Checkout {
        <<Facade>>
        +createOrder(cart, delivery) Order
    }
    class OrderBuilder {
        +addItem(price)
        +setDelivery(delivery)
        +build() Order
    }
    class CartEntry {
        +prices()
    }
    Checkout ..> OrderBuilder : uses
    Checkout ..> CartEntry : reads prices
~~~

[Source code](src/lab2/facade/Checkout.java)

~~~java
import lab2.composite.CartEntry;
import lab2.domain.Delivery;
import lab2.domain.Order;
import lab2.domain.OrderBuilder;

public final class Checkout {
    public Order createOrder(CartEntry cart, Delivery delivery) {
        OrderBuilder builder = new OrderBuilder();
        for (int price : cart.prices()) {
            builder.addItem(price);
        }
        builder.setDelivery(delivery);
        return builder.build();
    }
}
~~~

The facade passes the cart prices and delivery to the builder. The
finished order asks its delivery object for the cost when calculating its total.

- `facadeAcceptsSingleItemAndPickup` checks that checkout works with one item and free pickup.
- `facadeCombinesBundleAndExtras` checks the combined total.

## How the Patterns Work Together

Checkout reads prices from a bundle, gives them to the Java port of the Lab 1 builder, and
passes it the decorated express delivery. The returned order calculates
`100 + 200 + 60 + 10 + 5 = 375 MDL`. A new decorator class can provide another
fee without editing checkout, the builder, or the existing delivery classes.

## Other Structural Patterns

- **Adapter** translates between incompatible interfaces.
- **Bridge** separates two dimensions that need to vary independently.
- **Flyweight** shares common data among many objects.
- **Proxy** stands in for another object to control access to it.

## Test Results

See [run instructions](README.md) and [test source](src/lab2/PatternTests.java).

~~~text
compositeSameInterface ... OK
compositeNestedBundles ... OK
decoratorKeepsBaseCost ... OK
decoratorsStackBothWays ... OK
facadeAcceptsSingleItemAndPickup ... OK
facadeCombinesBundleAndExtras ... OK
~~~

## Conclusion

The main design choice was keeping delivery extras composable. By making
wrappers implement the same interface as the base delivery, the order
calculation can use any combination of extras. If MiniShop later needs to
print line items with names and quantities, each cart entry should return
line items instead of just their prices.
