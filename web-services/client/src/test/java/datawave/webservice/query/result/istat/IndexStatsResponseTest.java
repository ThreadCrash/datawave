package datawave.webservice.query.result.istat;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.List;

import org.junit.jupiter.api.Test;

import io.protostuff.LinkedBuffer;
import io.protostuff.ProtobufIOUtil;

public class IndexStatsResponseTest {

    @Test
    public void testProtobufRoundTrip() {
        IndexStatsResponse response = new IndexStatsResponse();
        response.addFieldStat(fieldStat("FIELD_A", 10, 100, 0.1));
        response.addFieldStat(fieldStat("FIELD_B", 20, 40, 0.5));

        byte[] bytes = ProtobufIOUtil.toByteArray(response, response.cachedSchema(), LinkedBuffer.allocate());
        IndexStatsResponse restored = new IndexStatsResponse();
        ProtobufIOUtil.mergeFrom(bytes, restored, restored.cachedSchema());

        List<FieldStat> stats = restored.getFieldStats();
        assertEquals(2, stats.size());
        assertEquals("FIELD_A", stats.get(0).field);
        assertEquals(10, stats.get(0).unique);
        assertEquals(100, stats.get(0).observed);
        assertEquals(0.1, stats.get(0).selectivity);
        assertEquals("FIELD_B", stats.get(1).field);
        assertEquals(20, stats.get(1).unique);
        assertEquals(40, stats.get(1).observed);
        assertEquals(0.5, stats.get(1).selectivity);
    }

    private static FieldStat fieldStat(String field, long unique, long observed, double selectivity) {
        FieldStat stat = new FieldStat();
        stat.field = field;
        stat.unique = unique;
        stat.observed = observed;
        stat.selectivity = selectivity;
        return stat;
    }
}
