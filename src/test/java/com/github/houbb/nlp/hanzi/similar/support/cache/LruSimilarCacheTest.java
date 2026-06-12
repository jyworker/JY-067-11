package com.github.houbb.nlp.hanzi.similar.support.cache;

import com.github.houbb.nlp.hanzi.similar.api.CacheStats;
import org.junit.Test;

import static org.junit.Assert.*;

public class LruSimilarCacheTest {

    @Test
    public void basicPutAndGetTest() {
        CacheConfig config = CacheConfig.newInstance().capacity(10);
        LruSimilarCache cache = new LruSimilarCache(config);

        assertNull(cache.get("test"));
        assertEquals(1, cache.stats().missCount());

        cache.put("test", 0.85);
        Double result = cache.get("test");
        assertNotNull(result);
        assertEquals(0.85, result, 0.001);
        assertEquals(1, cache.stats().hitCount());
        assertEquals(1, cache.stats().missCount());
    }

    @Test
    public void capacityAndEvictionTest() {
        CacheConfig config = CacheConfig.newInstance().capacity(3);
        LruSimilarCache cache = new LruSimilarCache(config);

        cache.put("a", 0.1);
        cache.put("b", 0.2);
        cache.put("c", 0.3);

        assertEquals(3, cache.size());
        assertEquals(0, cache.stats().evictionCount());

        cache.put("d", 0.4);

        assertEquals(3, cache.size());
        assertEquals(1, cache.stats().evictionCount());
        assertNull(cache.get("a"));
        assertNotNull(cache.get("b"));
        assertNotNull(cache.get("c"));
        assertNotNull(cache.get("d"));
    }

    @Test
    public void lruOrderTest() {
        CacheConfig config = CacheConfig.newInstance().capacity(3);
        LruSimilarCache cache = new LruSimilarCache(config);

        cache.put("a", 0.1);
        cache.put("b", 0.2);
        cache.put("c", 0.3);

        cache.get("a");

        cache.put("d", 0.4);

        assertNotNull(cache.get("a"));
        assertNull(cache.get("b"));
        assertNotNull(cache.get("c"));
        assertNotNull(cache.get("d"));
    }

    @Test
    public void hitRateTest() {
        CacheConfig config = CacheConfig.newInstance().capacity(10);
        LruSimilarCache cache = new LruSimilarCache(config);

        cache.put("a", 0.1);
        cache.put("b", 0.2);

        cache.get("a");
        cache.get("a");
        cache.get("b");
        cache.get("c");

        CacheStats stats = cache.stats();
        assertEquals(3, stats.hitCount());
        assertEquals(1, stats.missCount());
        assertEquals(4, stats.requestCount());
        assertEquals(0.75, stats.hitRate(), 0.001);
    }

    @Test
    public void resetStatsTest() {
        CacheConfig config = CacheConfig.newInstance().capacity(10);
        LruSimilarCache cache = new LruSimilarCache(config);

        cache.put("a", 0.1);
        cache.get("a");
        cache.get("b");

        assertEquals(1, cache.stats().hitCount());
        assertEquals(1, cache.stats().missCount());

        cache.stats().reset();

        assertEquals(0, cache.stats().hitCount());
        assertEquals(0, cache.stats().missCount());
        assertEquals(0, cache.stats().evictionCount());
    }

    @Test
    public void invalidateTest() {
        CacheConfig config = CacheConfig.newInstance().capacity(10);
        LruSimilarCache cache = new LruSimilarCache(config);

        cache.put("a", 0.1);
        cache.put("b", 0.2);

        cache.invalidate("a");

        assertNull(cache.get("a"));
        assertNotNull(cache.get("b"));
    }

    @Test
    public void invalidateAllTest() {
        CacheConfig config = CacheConfig.newInstance().capacity(10);
        LruSimilarCache cache = new LruSimilarCache(config);

        cache.put("a", 0.1);
        cache.put("b", 0.2);

        cache.invalidateAll();

        assertEquals(0, cache.size());
    }

    @Test
    public void timeExpireTest() throws InterruptedException {
        CacheConfig config = CacheConfig.newInstance()
                .capacity(10)
                .expirePolicy(ExpirePolicy.TIME)
                .expireTimeMillis(100);

        LruSimilarCache cache = new LruSimilarCache(config);

        cache.put("test", 0.5);
        assertNotNull(cache.get("test"));

        Thread.sleep(150);

        assertNull(cache.get("test"));
        assertEquals(1, cache.stats().evictionCount());
    }

    @Test
    public void accessFrequencyExpireTest() {
        CacheConfig config = CacheConfig.newInstance()
                .capacity(10)
                .expirePolicy(ExpirePolicy.ACCESS_FREQUENCY)
                .maxAccessCount(2);

        LruSimilarCache cache = new LruSimilarCache(config);

        cache.put("test", 0.5);
        assertNotNull(cache.get("test"));
        assertNotNull(cache.get("test"));

        assertNull(cache.get("test"));
    }

    @Test
    public void cleanUpTest() {
        CacheConfig config = CacheConfig.newInstance()
                .capacity(10)
                .expirePolicy(ExpirePolicy.ACCESS_FREQUENCY)
                .maxAccessCount(1);

        LruSimilarCache cache = new LruSimilarCache(config);

        cache.put("a", 0.1);
        cache.put("b", 0.2);
        cache.put("c", 0.3);

        cache.get("a");
        cache.get("b");

        cache.cleanUp();

        assertEquals(1, cache.size());
    }

}
