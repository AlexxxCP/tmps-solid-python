package lab2.domain;

public final class Order {
    private final int subtotal;
    private final Delivery delivery;

    Order(int subtotal, Delivery delivery) {
        this.subtotal = subtotal;
        this.delivery = delivery;
    }

    public int total() {
        return subtotal + delivery.getCost();
    }
}
