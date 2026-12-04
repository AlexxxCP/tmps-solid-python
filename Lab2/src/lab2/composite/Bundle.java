package lab2.composite;

import java.util.ArrayList;
import java.util.List;

public final class Bundle implements CartEntry {
    private final CartEntry[] entries;

    public Bundle(CartEntry... entries) {
        this.entries = entries.clone();
    }

    @Override
    public List<Integer> prices() {
        List<Integer> prices = new ArrayList<>();
        for (CartEntry entry : entries) {
            prices.addAll(entry.prices());
        }
        return prices;
    }
}
