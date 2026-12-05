package datawave.query.jexl.lookups;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;

import org.junit.jupiter.api.Test;

public class ValueSetTest {

    @Test
    public void testEquals() {
        ValueSet values = createValueSet(5, "a", "b");
        ValueSet same = createValueSet(5, "b", "a");

        assertEquals(values, same);
        assertEquals(values.hashCode(), same.hashCode());
        assertNotEquals(values, createValueSet(5, "a"));
        assertNotEquals(values, createValueSet(6, "a", "b"));
    }

    @Test
    public void testEqualsAfterThresholdExceeded() {
        ValueSet exceeded = createValueSet(1, "a", "b");
        ValueSet sameExceeded = createValueSet(1, "c", "d");
        ValueSet notExceeded = createValueSet(1, "a");

        assertEquals(exceeded, exceeded);
        assertEquals(exceeded, sameExceeded);
        assertEquals(exceeded.hashCode(), sameExceeded.hashCode());
        assertNotEquals(exceeded, notExceeded);
        assertNotEquals(notExceeded, exceeded);
    }

    private ValueSet createValueSet(int threshold, String... values) {
        ValueSet valueSet = new ValueSet(threshold);
        for (String value : values) {
            valueSet.add(value);
        }
        return valueSet;
    }
}
