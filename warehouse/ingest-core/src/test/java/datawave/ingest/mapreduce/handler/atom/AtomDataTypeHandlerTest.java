package datawave.ingest.mapreduce.handler.atom;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import org.apache.accumulo.core.data.Key;
import org.apache.accumulo.core.data.Value;
import org.apache.accumulo.core.security.ColumnVisibility;
import org.apache.hadoop.conf.Configuration;
import org.apache.hadoop.io.Text;
import org.apache.hadoop.mapreduce.TaskAttemptID;
import org.apache.hadoop.mapreduce.task.TaskAttemptContextImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.google.common.collect.HashMultimap;
import com.google.common.collect.Multimap;

import datawave.ingest.data.RawRecordContainer;
import datawave.ingest.data.Type;
import datawave.ingest.data.TypeRegistry;
import datawave.ingest.data.config.NormalizedContentInterface;
import datawave.ingest.data.config.NormalizedFieldAndValue;
import datawave.ingest.data.config.ingest.IngestHelperInterface;
import datawave.ingest.mapreduce.job.BulkIngestKey;
import datawave.ingest.mapreduce.job.writer.ContextWriter;

public class AtomDataTypeHandlerTest {

    private Configuration conf;

    @BeforeEach
    public void setup() {
        conf = new Configuration();
        conf.set(AtomDataTypeHandler.ATOM_TABLE_NAME, "atom");
        conf.set(AtomDataTypeHandler.ATOM_TYPES_TO_PROCESS, "testdatatype");
        conf.set(AtomDataTypeHandler.ATOM_FIELD_NAMES, "FIELD_A,FIELD_B");
        conf.set(AtomDataTypeHandler.ATOM_FIELD_ALIASES, ",");
        conf.set(AtomDataTypeHandler.ATOM_FIELD_VALUE_OVERRIDES, ",OVERRIDE");
        conf.set(AtomDataTypeHandler.ATOM_CATEGORY_SUB_FIELD, "FIELD_A:x");

        TypeRegistry.reset();
    }

    @Test
    public void testFieldValueOverride() throws Exception {
        AtomDataTypeHandler<Text,BulkIngestKey,Value> handler = new AtomDataTypeHandler<>();
        handler.setup(new TaskAttemptContextImpl(conf, new TaskAttemptID()));

        Type type = mock(Type.class);
        when(type.getIngestHelper(any())).thenReturn(mock(IngestHelperInterface.class));

        RawRecordContainer event = mock(RawRecordContainer.class);
        when(event.getDataType()).thenReturn(type);
        when(event.getAltIds()).thenReturn(Collections.singletonList("uuid"));
        when(event.getVisibility()).thenReturn(new ColumnVisibility("PUBLIC"));
        when(event.getTimestamp()).thenReturn(1000L);

        Multimap<String,NormalizedContentInterface> fields = HashMultimap.create();
        fields.put("FIELD_B", new NormalizedFieldAndValue("FIELD_B", "original"));

        List<BulkIngestKey> written = new ArrayList<>();
        ContextWriter<BulkIngestKey,Value> writer = mock(ContextWriter.class);
        doAnswer(invocation -> written.add(invocation.getArgument(0))).when(writer).write(any(BulkIngestKey.class), any(), any());

        long count = handler.process(new Text("key"), event, fields, null, writer);

        // one entry for the overridden value and one for its category
        assertEquals(2, count);
        Key key = written.get(0).getKey();
        assertEquals("atom", written.get(0).getTableName().toString());
        assertEquals("OVERRIDE\0uuid", key.getColumnFamily().toString());
        assertEquals("PUBLIC", key.getColumnQualifier().toString());
        assertEquals("atomCategories", written.get(1).getTableName().toString());
    }

    @Test
    public void testMismatchedOverridesRejected() {
        conf.set(AtomDataTypeHandler.ATOM_FIELD_VALUE_OVERRIDES, "OVERRIDE");
        AtomDataTypeHandler<Text,BulkIngestKey,Value> handler = new AtomDataTypeHandler<>();
        assertThrows(IllegalArgumentException.class, () -> handler.setup(new TaskAttemptContextImpl(conf, new TaskAttemptID())));
    }
}
