package interpreter.model.adt;

import interpreter.model.value.IntValue;
import org.junit.jupiter.api.Test;

import java.util.concurrent.Executors;
import java.util.stream.IntStream;

import static org.junit.jupiter.api.Assertions.assertEquals;

// A5 (§3.1, §3.2): Step 4 concurrency test verifying no heap allocations collide or get lost
class MyHeapConcurrencyTest {

    @Test
    void concurrentAllocationsGetDistinctAddresses() {
        IHeap heap = new MyHeap();
        try (var executor = Executors.newFixedThreadPool(8)) {
            IntStream.range(0, 10_000).forEach(i ->
                    executor.submit(() -> heap.allocate(new IntValue(i))));
        }
        assertEquals(10_000, heap.getContent().size());
    }

    @Test
    void concurrentListAddsDoNotLoseElements() {
        IList<Integer> out = new MyList<>();
        try (var executor = Executors.newFixedThreadPool(8)) {
            IntStream.range(0, 10_000).forEach(i ->
                    executor.submit(() -> out.add(i)));
        }
        assertEquals(10_000, out.size());
    }
}