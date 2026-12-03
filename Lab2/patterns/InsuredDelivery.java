package lab2.patterns;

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
