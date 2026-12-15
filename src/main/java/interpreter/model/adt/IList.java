package interpreter.model.adt;

import interpreter.exceptions.ADTException;

import java.util.List;

public interface IList<T> {
    void add(T value);

    T get(int index) throws ADTException;

    List<T> toList();

    int size();

    boolean isEmpty();
}