package interpreter.model.adt;

import java.util.ArrayList;
import java.util.List;

// A5 (§2.5): thread-safe shared output list
public class MyList<T> implements IList<T> {
    private final List<T> list = new ArrayList<>();

    @Override
    public synchronized void add(T value) {
        list.add(value);
    }

    @Override
    public synchronized List<T> toList() {
        return List.copyOf(list);
    }

    @Override
    public synchronized int size() {
        return list.size();
    }

    @Override
    public synchronized boolean isEmpty() {
        return list.isEmpty();
    }

    @Override
    public synchronized String toString() {
        return list.toString();
    }
}