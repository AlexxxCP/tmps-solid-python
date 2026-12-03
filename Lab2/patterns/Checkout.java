package lab2.patterns;

import lab2.domain.CartEntry;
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
