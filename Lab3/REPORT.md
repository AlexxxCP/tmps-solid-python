# TMPS Laboratory Report 3: Behavioral Design Patterns

## Student Information

This report was prepared by **Luchiciov Alexei** (group **FAF-241**) for
**Software Design Techniques and Mechanisms (TMPS)**. The instructor is
**Istrati Daniel**. The project is **MiniShop**, implemented in **Python**.

The assignment PDF excludes Python. This implementation uses the requested
Python language and requires instructor approval for submission.

## Objective and Application

MiniShop reuses [Lab 2 checkout](../Lab2/REPORT.md) to build the same order
of 100 and 200 MDL with standard delivery for 30 MDL. The lab adds a
discount choice, a way to undo it, and observers that receive the updated price.

## 1. Strategy

`OrderPricing` delegates the discount calculation to a `Discount` object.
The caller chooses either `NoDiscount` or `TenPercentDiscount` with
`--discount none` or `--discount 10`. The percentage uses whole MDL and
rounds the discount amount down.

~~~mermaid
classDiagram
    class OrderPricing {
        <<Context>>
        +total()
        +set_discount(discount)
    }
    class Discount {
        <<Strategy>>
        +apply(total)
    }
    class NoDiscount
    class TenPercentDiscount
    OrderPricing --> Discount : uses
    Discount <|-- NoDiscount
    Discount <|-- TenPercentDiscount
~~~

[Source code](patterns/discount.py)

~~~python
class Discount(ABC):
    @abstractmethod
    def apply(self, total: int) -> int:
        pass


class NoDiscount(Discount):
    def apply(self, total: int) -> int:
        return total


class TenPercentDiscount(Discount):
    def apply(self, total: int) -> int:
        return total - total // 10
~~~

Both strategies accept the same total. The pricing context can replace one
strategy with another while the application is running.

- `test_discount_strategies_produce_expected_totals` checks both calculations.
- `test_context_can_switch_strategy` changes the strategy on the same context.

## 2. Observer

`OrderPricing` notifies its subscribers after setting a discount.
`PriceDisplay` prints the new total and `PriceHistory` records it.

~~~mermaid
classDiagram
    class OrderPricing {
        <<Subject>>
        +subscribe(observer)
        +unsubscribe(observer)
        +set_discount(discount)
    }
    class PriceObserver {
        <<Observer>>
        +update(total)
    }
    class PriceDisplay
    class PriceHistory
    OrderPricing --> PriceObserver : notifies
    PriceObserver <|-- PriceDisplay
    PriceObserver <|-- PriceHistory
~~~

[Source code](domain/pricing.py)

~~~python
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
~~~

The subject only calls `update(total)`. Each subscriber decides what to do
with that number.

- `test_both_observers_receive_the_new_total` checks output and history.
- `test_unsubscribed_observer_stops_receiving_totals` checks runtime removal.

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
        +set_discount(discount)
    }
    CheckoutActions ..> Command : executes
    Command <|-- ChangeDiscount
    ChangeDiscount --> OrderPricing : changes discount
~~~

[Source code](patterns/command.py)

~~~python
class ChangeDiscount(Command):
    def __init__(self, pricing: OrderPricing, discount: Discount):
        self._pricing = pricing
        self._discount = discount

    def execute(self) -> Callable[[], None]:
        previous = self._pricing.set_discount(self._discount)

        def undo() -> None:
            self._pricing.set_discount(previous)

        return undo
~~~

Each execution captures the strategy it replaced. Undo uses the same
receiver method, so observers are notified when the previous price returns.

- `test_command_applies_and_undoes_discount` checks apply, undo, and both notifications.
- `test_undo_replays_history_in_reverse_order` checks two consecutive commands.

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

See [run instructions](README.md) and [test source](test_patterns.py).

~~~text
test_both_observers_receive_the_new_total (Lab3.test_patterns.BehavioralPatternsTest.test_both_observers_receive_the_new_total) ... ok
test_command_applies_and_undoes_discount (Lab3.test_patterns.BehavioralPatternsTest.test_command_applies_and_undoes_discount) ... ok
test_context_can_switch_strategy (Lab3.test_patterns.BehavioralPatternsTest.test_context_can_switch_strategy) ... ok
test_discount_strategies_produce_expected_totals (Lab3.test_patterns.BehavioralPatternsTest.test_discount_strategies_produce_expected_totals) ... ok
test_undo_replays_history_in_reverse_order (Lab3.test_patterns.BehavioralPatternsTest.test_undo_replays_history_in_reverse_order) ... ok
test_unsubscribed_observer_stops_receiving_totals (Lab3.test_patterns.BehavioralPatternsTest.test_unsubscribed_observer_stops_receiving_totals) ... ok

----------------------------------------------------------------------
Ran 6 tests in 0.001s

OK
~~~

## Conclusion

Undo was the main design challenge because it must both restore the old
discount and notify subscribers. Reusing `set_discount()` keeps those two
actions together. If discounts later require fractions of a leu, pricing
should use bani as its integer unit and define the rounding rule explicitly.
