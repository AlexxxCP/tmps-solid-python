package lab3.domain;

import java.util.ArrayList;
import java.util.List;
import lab2.domain.Order;
import lab3.patterns.Discount;
import lab3.patterns.PriceObserver;

public final class OrderPricing {
    private final Order order;
    private Discount discount;
    private final List<PriceObserver> observers = new ArrayList<>();

    public OrderPricing(Order order, Discount discount) {
        this.order = order;
        this.discount = discount;
    }

    public int total() {
        return discount.apply(order.total());
    }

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
}
