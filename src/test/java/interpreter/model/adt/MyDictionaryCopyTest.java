package interpreter.model.adt;

import interpreter.exceptions.ADTException;
import interpreter.model.value.IValue;
import interpreter.model.value.IntValue;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

// A5 (§2.4, §3.1): Step 4 verification that copy() isolates updates between parent and child dictionaries
class MyDictionaryCopyTest {

    @Test
    void copyCreatesIndependentDictionaryWithSameEntries() throws ADTException {
        IDictionary<String, IValue> original = new MyDictionary<>();
        original.put("v", new IntValue(10));

        IDictionary<String, IValue> copied = original.copy();
        assertNotSame(original, copied);
        assertEquals(new IntValue(10), copied.lookup("v"));

        copied.update("v", new IntValue(32));
        copied.put("extra", new IntValue(99));

        assertEquals(new IntValue(32), copied.lookup("v"));
        assertEquals(new IntValue(10), original.lookup("v"));
        assertFalse(original.isDefined("extra"));
    }
}