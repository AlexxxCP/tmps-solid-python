package lab3.strategy;

public final class NoDiscount implements Discount {
    @Override
    public int apply(int total) {
        return total;
    }
}
