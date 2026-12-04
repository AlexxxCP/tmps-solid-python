package lab2;

import lab2.composite.Bundle;
import lab2.composite.CartEntry;
import lab2.composite.Item;
import lab2.domain.*;
import lab2.facade.Checkout;
import lab2.decorator.GiftWrappedDelivery;
import lab2.decorator.InsuredDelivery;

public final class Main {
    public static void main(String[] args) {
        CartEntry cart = new Bundle(new Item(100), new Item(200));
        Checkout checkout = new Checkout();
        Delivery express = new GiftWrappedDelivery(new InsuredDelivery(new ExpressDelivery()));

        System.out.println("Standard delivery: " + checkout.createOrder(cart, new StandardDelivery()).total() + " MDL");
        System.out.println("Express with insurance and gift wrap: " + checkout.createOrder(cart, express).total() + " MDL");
        System.out.println("Free pickup: " + checkout.createOrder(cart, new PickupDelivery()).total() + " MDL");
    }
}
