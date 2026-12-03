package lab2.domain;

import java.util.Objects;

public final class OrderBuilder {
    private int subtotal;
    private Delivery delivery;

    public void addItem(int price) {
        subtotal += price;
    }

    public void setDelivery(Delivery delivery) {
        this.delivery = Objects.requireNonNull(delivery);
    }

    public Order build() {
        if (delivery == null) {
            throw new IllegalStateException("Choose a delivery first.");
        }
        return new Order(subtotal, delivery);
    }
}
