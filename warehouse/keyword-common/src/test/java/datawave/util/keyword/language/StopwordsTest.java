package datawave.util.keyword.language;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.ArrayList;
import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Set;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

import org.junit.jupiter.api.Test;

public class StopwordsTest {

    @Test
    public void testConcurrentLoadsShareOneInstance() throws Exception {
        String language = "german";
        YakeLanguage.Stopwords.stopwordCache.remove(language);

        int threads = 16;
        ExecutorService executor = Executors.newFixedThreadPool(threads);
        try {
            CountDownLatch start = new CountDownLatch(1);
            List<Future<Set<String>>> results = new ArrayList<>();
            for (int i = 0; i < threads; i++) {
                results.add(executor.submit(() -> {
                    start.await();
                    return YakeLanguage.Stopwords.loadDefaultStopWords(language);
                }));
            }
            start.countDown();

            Set<Set<String>> loaded = Collections.newSetFromMap(new IdentityHashMap<>());
            for (Future<Set<String>> result : results) {
                loaded.add(result.get());
            }
            assertEquals(1, loaded.size(), "every caller should get the same cached stopword set");
            assertFalse(loaded.iterator().next().isEmpty());
        } finally {
            executor.shutdownNow();
        }
    }

    @Test
    public void testMissingLanguageFailureIsCached() {
        String language = "no-such-language";
        assertThrows(IllegalStateException.class, () -> YakeLanguage.Stopwords.loadDefaultStopWords(language));
        assertSame(YakeLanguage.Stopwords.FAIL_MARKER, YakeLanguage.Stopwords.stopwordCache.get(language));
        assertThrows(IllegalStateException.class, () -> YakeLanguage.Stopwords.loadDefaultStopWords(language));
    }
}
