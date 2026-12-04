# TMPS Laboratory Report 3: Behavioral Design Patterns

## Student Information

This report was prepared by **Luchiciov Alexei** (group **FAF-241**) for
**Software Design Techniques and Mechanisms (TMPS)**. The instructor is
**Istrati Daniel**. The project is **MiniShop**, implemented in **Java**.

## Objective and Application

MiniShop reuses [Lab 2 checkout](../Lab2/REPORT.md) to build the same order
of 100 and 200 MDL with standard delivery for 30 MDL. The lab adds a
discount choice, a way to undo it, and observers that receive the updated price.

## 1. Strategy

`OrderPricing` delegates the discount calculation to a `Discount` object.
The caller chooses either `NoDiscount` or `TenPercentDiscount` with
the argument `none` or `10`. The percentage uses whole MDL and
rounds the discount amount down.

~~~mermaid
classDiagram
    class OrderPricing {
        <<Context>>
        +total()
        +setDiscount(discount)
    }
    class Discount {
        <<Strategy>>
        +apply(total)
    }
    class NoDiscount
    class TenPercentDiscount
    OrderPricing --> Discount : uses
    Discount <|.. NoDiscount
    Discount <|.. TenPercentDiscount
~~~

[Source code](src/lab3/strategy/TenPercentDiscount.java)

~~~java
public interface Discount {
    int apply(int total);
}

public final class TenPercentDiscount implements Discount {
    @Override
    public int apply(int total) {
        return total - total / 10;
    }
}
~~~

Both strategies accept the same total. The pricing context can replace one
strategy with another while the application is running.

- `strategiesCalculateTotals` checks both calculations.
- `contextSwitchesStrategy` changes the strategy on the same context.

## 2. Observer

`OrderPricing` notifies its subscribers after setting a discount.
`PriceDisplay` prints the new total and `PriceHistory` records it.

~~~mermaid
classDiagram
    class OrderPricing {
        <<Subject>>
        +subscribe(observer)
        +unsubscribe(observer)
        +setDiscount(discount)
    }
    class PriceObserver {
        <<Observer>>
        +update(total)
    }
    class PriceDisplay
    class PriceHistory
    OrderPricing --> PriceObserver : notifies
    PriceObserver <|.. PriceDisplay
    PriceObserver <|.. PriceHistory
~~~

[Source code](src/lab3/domain/OrderPricing.java)

~~~java
    public void subscribe(PriceObserver observer) {
        observers.add(observer);
    }

    public void unsubscribe(PriceObserver observer) {
        observers.remove(observer);
    }

    public Discount setDiscount(Discount discount) {
        Discount previous = this.discount;
        this.discount = discount;
        int total = total();
        for (PriceObserver observer : new ArrayList<>(observers)) {
            observer.update(total);
        }
        return previous;
    }
~~~

The subject only calls `update(total)`. Each subscriber decides what to do
with that number.

- `bothObserversReceiveTotal` checks output and history.
- `unsubscribedObserverStopsReceivingTotals` checks runtime removal.

## 3. Command

`ChangeDiscount` represents a request to change the discount.
`CheckoutActions` runs the command and saves its undo function.

~~~mermaid
classDiagram
    class CheckoutActions {
        <<Invoker>>
        +run(command)
        +undo()
    }
    class Command {
        +execute()
    }
    class ChangeDiscount {
        <<ConcreteCommand>>
        +execute()
    }
    class OrderPricing {
        <<Receiver>>
        +setDiscount(discount)
    }
    CheckoutActions ..> Command : executes
    Command <|.. ChangeDiscount
    ChangeDiscount --> OrderPricing : changes discount
~~~

[Source code](src/lab3/command/ChangeDiscount.java)

~~~java
import lab3.domain.OrderPricing;
import lab3.strategy.Discount;

public final class ChangeDiscount implements Command {
    private final OrderPricing pricing;
    private final Discount discount;

    public ChangeDiscount(OrderPricing pricing, Discount discount) {
        this.pricing = pricing;
        this.discount = discount;
    }

    @Override
    public Runnable execute() {
        Discount previous = pricing.setDiscount(discount);
        return () -> pricing.setDiscount(previous);
    }
}
~~~

Each execution captures the strategy it replaced. Undo uses the same
receiver method, so observers are notified when the previous price returns.

- `commandAppliesAndUndoesDiscount` checks apply, undo, and both notifications.
- `undoFollowsReverseOrder` checks two consecutive commands.

## How the Patterns Work Together

The command changes the strategy from no discount to 10% off. The strategy
calculates 297 MDL and the observers receive that total. Undo reinstates
the previous strategy, so checkout returns to 330 MDL and both observers
receive another update. New strategy or observer classes can be supplied
through the existing interfaces.

## Other Behavioral Patterns

- **Chain of Responsibility** passes a request through a sequence of handlers.
- **Interpreter** evaluates expressions defined by a small grammar.
- **Iterator** visits items one at a time while hiding how they are stored.
- **Mediator** coordinates communication among objects.
- **Memento** saves internal state so it can be restored later.
- **State** delegates behavior to an object representing the current state.
- **Template Method** defines fixed steps and lets subclasses customize some of them.
- **Visitor** adds operations that visit different element types.

## Test Results

See [run instructions](README.md) and [test source](src/lab3/PatternTests.java).

~~~text
strategiesCalculateTotals ... OK
contextSwitchesStrategy ... OK
bothObserversReceiveTotal ... OK
unsubscribedObserverStopsReceivingTotals ... OK
commandAppliesAndUndoesDiscount ... OK
undoFollowsReverseOrder ... OK
~~~

## Conclusion

Undo was the main design challenge because it must both restore the old
discount and notify subscribers. Reusing `setDiscount()` keeps those two
actions together. If discounts later require fractions of a leu, pricing
should use bani as its integer unit and define the rounding rule explicitly.
