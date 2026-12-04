package lab3.strategy;

public final class TenPercentDiscount implements Discount {
    @Override
    public int apply(int total) {
        return total - total / 10;
    }
}
