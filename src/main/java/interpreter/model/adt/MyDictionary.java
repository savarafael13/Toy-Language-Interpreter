package interpreter.model.adt;

import interpreter.exceptions.ADTException;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;

// A5 (§2.4, §2.5): thread-safe dictionary with shallow copy()
public class MyDictionary<K, V> implements IDictionary<K, V> {
    private final Map<K, V> map = new LinkedHashMap<>();

    @Override
    public synchronized boolean isDefined(K key) {
        return map.containsKey(key);
    }

    @Override
    public synchronized V lookup(K key) throws ADTException {
        if (!map.containsKey(key)) {
            throw new ADTException("Key '" + key + "' is not defined");
        }
        return map.get(key);
    }

    @Override
    public synchronized void put(K key, V value) {
        map.put(key, value);
    }

    @Override
    public synchronized void update(K key, V value) throws ADTException {
        if (!map.containsKey(key)) {
            throw new ADTException("Key '" + key + "' is not defined");
        }
        map.put(key, value);
    }

    @Override
    public synchronized void remove(K key) throws ADTException {
        if (!map.containsKey(key)) {
            throw new ADTException("Key '" + key + "' is not defined");
        }
        map.remove(key);
    }

    @Override
    public synchronized Set<K> keys() {
        return Set.copyOf(map.keySet());
    }

    @Override
    public synchronized Map<K, V> toMap() {
        return Map.copyOf(map);
    }

    @Override
    public synchronized IDictionary<K, V> copy() {
        MyDictionary<K, V> cloned = new MyDictionary<>();
        cloned.map.putAll(this.map);
        return cloned;
    }

    @Override
    public synchronized String toString() {
        StringBuilder sb = new StringBuilder("{");
        for (Map.Entry<K, V> e : map.entrySet()) {
            if (sb.length() > 1) {
                sb.append(", ");
            }
            sb.append(e.getKey()).append(" -> ").append(e.getValue());
        }
        return sb.append("}").toString();
    }
}