package lab3.patterns;

public final class NoDiscount implements Discount {
    @Override
    public int apply(int total) {
        return total;
    }
}
