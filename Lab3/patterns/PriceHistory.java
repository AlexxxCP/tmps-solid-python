package lab3.patterns;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public final class PriceHistory implements PriceObserver {
    private final List<Integer> totals = new ArrayList<>();

    @Override
    public void update(int total) {
        totals.add(total);
    }

    public List<Integer> totals() {
        return Collections.unmodifiableList(totals);
    }
}
