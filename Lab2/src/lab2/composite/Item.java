package lab2.composite;

import java.util.Collections;
import java.util.List;

public final class Item implements CartEntry {
    private final int price;

    public Item(int price) {
        this.price = price;
    }

    @Override
    public List<Integer> prices() {
        return Collections.singletonList(price);
    }
}
