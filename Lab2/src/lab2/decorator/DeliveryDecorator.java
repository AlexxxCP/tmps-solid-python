package lab2.decorator;

import lab2.domain.Delivery;

public abstract class DeliveryDecorator implements Delivery {
    private final Delivery delivery;

    protected DeliveryDecorator(Delivery delivery) {
        this.delivery = delivery;
    }

    protected abstract int extraCost();

    @Override
    public int getCost() {
        return delivery.getCost() + extraCost();
    }
}
