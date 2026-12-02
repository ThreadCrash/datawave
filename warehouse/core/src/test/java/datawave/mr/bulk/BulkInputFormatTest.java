package datawave.mr.bulk;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.io.DataOutputStream;
import java.io.EOFException;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;

import org.apache.commons.codec.binary.Base64;
import org.apache.hadoop.conf.Configuration;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

public class BulkInputFormatTest {

    private static final byte[] PASSWORD = "secret".getBytes(StandardCharsets.UTF_8);

    @TempDir
    File tempDir;

    @Test
    public void testGetPasswordFromFile() throws IOException {
        byte[] encoded = Base64.encodeBase64(PASSWORD);
        Configuration conf = writePasswordFile(encoded.length, encoded);
        assertArrayEquals(PASSWORD, BulkInputFormat.getPassword(conf));
    }

    @Test
    public void testGetPasswordFromTruncatedFile() throws IOException {
        byte[] encoded = Base64.encodeBase64(PASSWORD);
        byte[] truncated = new byte[encoded.length - 2];
        System.arraycopy(encoded, 0, truncated, 0, truncated.length);
        Configuration conf = writePasswordFile(encoded.length, truncated);
        assertThrows(EOFException.class, () -> BulkInputFormat.getPassword(conf));
    }

    private Configuration writePasswordFile(int length, byte[] contents) throws IOException {
        File file = new File(tempDir, "job.pw");
        try (DataOutputStream out = new DataOutputStream(new FileOutputStream(file))) {
            out.writeInt(length);
            out.write(contents);
        }
        Configuration conf = new Configuration();
        conf.set(BulkInputFormat.PASSWORD_PATH, file.toURI().toString());
        return conf;
    }
}
