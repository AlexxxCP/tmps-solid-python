package lab3.command;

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
