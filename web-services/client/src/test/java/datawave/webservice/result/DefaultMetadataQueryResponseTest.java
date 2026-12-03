package datawave.webservice.result;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.Collections;

import org.junit.jupiter.api.Test;

import datawave.webservice.metadata.DefaultMetadataField;
import io.protostuff.LinkedBuffer;
import io.protostuff.ProtobufIOUtil;

public class DefaultMetadataQueryResponseTest {

    @Test
    public void testProtobufRoundTrip() {
        DefaultMetadataField field = new DefaultMetadataField();
        field.setFieldName("FIELD_A");
        field.setDataType("csv");
        field.setLastUpdated("20260101");
        DefaultMetadataQueryResponse response = new DefaultMetadataQueryResponse(Collections.singletonList(field));

        byte[] bytes = ProtobufIOUtil.toByteArray(response, response.cachedSchema(), LinkedBuffer.allocate());
        DefaultMetadataQueryResponse restored = new DefaultMetadataQueryResponse();
        ProtobufIOUtil.mergeFrom(bytes, restored, restored.cachedSchema());

        assertEquals(1, restored.getTotalResults());
        assertEquals(Collections.singletonList(field), restored.getFields());
    }
}
