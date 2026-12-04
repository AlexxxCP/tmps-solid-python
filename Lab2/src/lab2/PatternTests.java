package lab2;

import java.util.Arrays;
import java.util.Collections;
import lab2.domain.*;
import lab2.composite.*;
import lab2.decorator.*;
import lab2.facade.Checkout;

public final class PatternTests {
    private static void check(String name, Object expected, Object actual) {
        if (!expected.equals(actual)) {
            throw new AssertionError(name + ": expected " + expected + ", got " + actual);
        }
        System.out.println(name + " ... OK");
    }

    public static void main(String[] args) {
        CartEntry item = new Item(100);
        CartEntry bundle = new Bundle(item);
        check("compositeSameInterface", Collections.singletonList(100),
                item.prices().equals(bundle.prices()) ? bundle.prices() : null);
        check("compositeNestedBundles", Arrays.asList(100, 200),
                new Bundle(item, new Bundle(new Item(200))).prices());

        Delivery base = new ExpressDelivery();
        Delivery insured = new InsuredDelivery(base);
        check("decoratorKeepsBaseCost", Arrays.asList(60, 70),
                Arrays.asList(base.getCost(), insured.getCost()));
        check("decoratorsStackBothWays", Arrays.asList(75, 75),
                Arrays.asList(new GiftWrappedDelivery(insured).getCost(),
                        new InsuredDelivery(new GiftWrappedDelivery(base)).getCost()));

        Checkout checkout = new Checkout();
        check("facadeAcceptsSingleItemAndPickup", 100, checkout.createOrder(item, new PickupDelivery()).total());
        check("facadeCombinesBundleAndExtras", 375,
                checkout.createOrder(new Bundle(item, new Item(200)), new GiftWrappedDelivery(insured)).total());
    }
}
