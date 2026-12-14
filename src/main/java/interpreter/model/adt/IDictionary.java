package interpreter.model.adt;

import interpreter.exceptions.ADTException;

import java.util.Map;
import java.util.Set;

// A5 (§2.4, §2.5): adds copy() for forking SymTable
public interface IDictionary<K, V> {
    boolean isDefined(K key);

    V lookup(K key) throws ADTException;

    void put(K key, V value);

    void update(K key, V value) throws ADTException;

    void remove(K key) throws ADTException;

    Set<K> keys();

    Map<K, V> toMap();

    IDictionary<K, V> copy();
}