package lab2.decorator;

import lab2.domain.Delivery;

public final class InsuredDelivery extends DeliveryDecorator {
    public InsuredDelivery(Delivery delivery) {
        super(delivery);
    }

    @Override
    protected int extraCost() {
        return 10;
    }
}
