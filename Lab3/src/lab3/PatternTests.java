package lab3;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.util.Arrays;
import java.util.Collections;
import lab2.composite.Bundle;
import lab2.composite.Item;
import lab2.domain.*;
import lab2.facade.Checkout;
import lab3.domain.OrderPricing;
import lab3.command.*;
import lab3.observer.*;
import lab3.strategy.*;

public final class PatternTests {
    private static void check(String name, Object expected, Object actual) {
        if (!expected.equals(actual)) {
            throw new AssertionError(name + ": expected " + expected + ", got " + actual);
        }
        System.out.println(name + " ... OK");
    }

    private static OrderPricing createPricing() {
        Order order = new Checkout().createOrder(
                new Bundle(new Item(100), new Item(200)), new StandardDelivery());
        return new OrderPricing(order, new NoDiscount());
    }

    public static void main(String[] args) {
        check("strategiesCalculateTotals", Arrays.asList(330, 297),
                Arrays.asList(new NoDiscount().apply(330), new TenPercentDiscount().apply(330)));
        OrderPricing pricing = createPricing();
        int before = pricing.total();
        pricing.setDiscount(new TenPercentDiscount());
        check("contextSwitchesStrategy", Arrays.asList(330, 297), Arrays.asList(before, pricing.total()));

        PriceHistory history = new PriceHistory();
        PriceDisplay display = new PriceDisplay();
        pricing.subscribe(history);
        pricing.subscribe(display);
        ByteArrayOutputStream output = new ByteArrayOutputStream();
        PrintStream original = System.out;
        try (PrintStream capture = new PrintStream(output)) {
            System.setOut(capture);
            pricing.setDiscount(new NoDiscount());
        } finally {
            System.setOut(original);
        }
        check("bothObserversReceiveTotal", Arrays.asList(Collections.singletonList(330), "Current total: 330 MDL"),
                Arrays.asList(history.totals(), output.toString().trim()));
        pricing.unsubscribe(display);
        pricing.unsubscribe(history);
        PriceHistory remaining = new PriceHistory();
        pricing.subscribe(remaining);
        pricing.setDiscount(new TenPercentDiscount());
        check("unsubscribedObserverStopsReceivingTotals", Arrays.asList(Arrays.asList(330), Arrays.asList(297)),
                Arrays.asList(history.totals(), remaining.totals()));

        pricing = createPricing();
        history = new PriceHistory();
        pricing.subscribe(history);
        CheckoutActions actions = new CheckoutActions();
        actions.run(new ChangeDiscount(pricing, new TenPercentDiscount()));
        actions.undo();
        check("commandAppliesAndUndoesDiscount", Arrays.asList(297, 330), history.totals());
        actions.run(new ChangeDiscount(pricing, new TenPercentDiscount()));
        actions.run(new ChangeDiscount(pricing, new NoDiscount()));
        actions.undo();
        int firstUndo = pricing.total();
        actions.undo();
        check("undoFollowsReverseOrder", Arrays.asList(297, 330), Arrays.asList(firstUndo, pricing.total()));
    }
}
