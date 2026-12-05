package datawave.query.jexl.lookups;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;

import org.junit.jupiter.api.Test;

public class IndexLookupMapTest {

    @Test
    public void testEquals() {
        IndexLookupMap map = createMap(500, 5000);
        IndexLookupMap same = createMap(500, 5000);

        assertEquals(map, map);
        assertEquals(map, same);
        assertEquals(map.hashCode(), same.hashCode());
        assertNotEquals(map, createMap(400, 5000));
        assertNotEquals(map, createMap(500, 4000));
    }

    @Test
    public void testEqualsWithExceededValueThreshold() {
        IndexLookupMap map = createMap(10, 1);
        IndexLookupMap same = createMap(10, 1);

        assertEquals(map, map);
        assertEquals(map, same);
        assertNotEquals(map, createMap(10, 2));
    }

    private IndexLookupMap createMap(int keyThreshold, int valueThreshold) {
        IndexLookupMap map = new IndexLookupMap(keyThreshold, valueThreshold);
        map.put("FIELD_A", "value1");
        map.put("FIELD_A", "value2");
        map.put("FIELD_B", "value3");
        return map;
    }
}
