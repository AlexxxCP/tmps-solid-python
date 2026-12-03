package lab3.patterns;

import java.util.ArrayDeque;
import java.util.Deque;

public final class CheckoutActions {
    private final Deque<Runnable> history = new ArrayDeque<>();

    public void run(Command command) {
        history.push(command.execute());
    }

    public void undo() {
        if (!history.isEmpty()) {
            history.pop().run();
        }
    }
}
