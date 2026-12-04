package lab3.observer;

public final class PriceDisplay implements PriceObserver {
    @Override
    public void update(int total) {
        System.out.println("Current total: " + total + " MDL");
    }
}
