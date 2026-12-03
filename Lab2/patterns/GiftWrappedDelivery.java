package lab2.patterns;

import lab2.domain.Delivery;

public final class GiftWrappedDelivery extends DeliveryDecorator {
    public GiftWrappedDelivery(Delivery delivery) {
        super(delivery);
    }

    @Override
    protected int extraCost() {
        return 5;
    }
}
