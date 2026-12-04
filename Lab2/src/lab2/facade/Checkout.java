package lab2.facade;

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
