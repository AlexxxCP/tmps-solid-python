package lab3;

import lab2.composite.Bundle;
import lab2.composite.Item;
import lab2.domain.Order;
import lab2.domain.StandardDelivery;
import lab2.facade.Checkout;
import lab3.domain.OrderPricing;
import lab3.command.*;
import lab3.observer.*;
import lab3.strategy.*;

public final class Main {
    public static void main(String[] args) {
        String option = args.length == 0 ? "10" : args[0];
        if (args.length > 1 || (!option.equals("10") && !option.equals("none"))) {
            throw new IllegalArgumentException("Discount option must be 10 or none.");
        }
        Discount chosen = option.equals("10") ? new TenPercentDiscount() : new NoDiscount();
        Order order = new Checkout().createOrder(new Bundle(new Item(100), new Item(200)), new StandardDelivery());
        OrderPricing pricing = new OrderPricing(order, new NoDiscount());
        PriceHistory history = new PriceHistory();
        pricing.subscribe(new PriceDisplay());
        pricing.subscribe(history);

        CheckoutActions actions = new CheckoutActions();
        System.out.println("Starting total: " + pricing.total() + " MDL");
        System.out.println("Applying discount option: " + option);
        actions.run(new ChangeDiscount(pricing, chosen));
        System.out.println("Undoing the discount change");
        actions.undo();
        System.out.println("Recorded totals: " + history.totals());
    }
}
