package datawave.ingest.util.io;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.FilterInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.zip.GZIPInputStream;
import java.util.zip.GZIPOutputStream;

import org.junit.jupiter.api.Test;

public class GzipDetectionUtilTest {

    private static final byte[] TEXT = "line one\nline two\n".getBytes(StandardCharsets.UTF_8);

    @Test
    public void testEmptyStream() throws IOException {
        InputStream in = GzipDetectionUtil.decompressTream(new ByteArrayInputStream(new byte[0]));
        assertArrayEquals(new byte[0], in.readAllBytes());
    }

    @Test
    public void testSingleByteStream() throws IOException {
        InputStream in = GzipDetectionUtil.decompressTream(new ByteArrayInputStream(new byte[] {'x'}));
        assertArrayEquals(new byte[] {'x'}, in.readAllBytes());
    }

    @Test
    public void testPlainStream() throws IOException {
        InputStream in = GzipDetectionUtil.decompressTream(new ByteArrayInputStream(TEXT));
        assertArrayEquals(TEXT, in.readAllBytes());
    }

    @Test
    public void testGzipStream() throws IOException {
        InputStream in = GzipDetectionUtil.decompressTream(new ByteArrayInputStream(gzip(TEXT)));
        assertEquals(GZIPInputStream.class, in.getClass());
        assertArrayEquals(TEXT, in.readAllBytes());
    }

    @Test
    public void testStreamReturningOneByteAtATime() throws IOException {
        InputStream plain = GzipDetectionUtil.decompressTream(new OneByteAtATimeInputStream(TEXT));
        assertArrayEquals(TEXT, plain.readAllBytes());

        InputStream gzipped = GzipDetectionUtil.decompressTream(new OneByteAtATimeInputStream(gzip(TEXT)));
        assertEquals(GZIPInputStream.class, gzipped.getClass());
        assertArrayEquals(TEXT, gzipped.readAllBytes());
    }

    private static byte[] gzip(byte[] data) throws IOException {
        ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        try (GZIPOutputStream out = new GZIPOutputStream(bytes)) {
            out.write(data);
        }
        return bytes.toByteArray();
    }

    /**
     * An input stream that returns at most one byte per read call, as some network and HDFS streams may do.
     */
    private static class OneByteAtATimeInputStream extends FilterInputStream {
        OneByteAtATimeInputStream(byte[] data) {
            super(new ByteArrayInputStream(data));
        }

        @Override
        public int read(byte[] b, int off, int len) throws IOException {
            return super.read(b, off, Math.min(len, 1));
        }
    }
}
