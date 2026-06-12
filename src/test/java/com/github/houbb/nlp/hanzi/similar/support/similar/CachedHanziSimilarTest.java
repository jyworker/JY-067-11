package com.github.houbb.nlp.hanzi.similar.support.similar;

import com.github.houbb.nlp.hanzi.similar.api.CacheStats;
import com.github.houbb.nlp.hanzi.similar.api.IHanziSimilar;
import com.github.houbb.nlp.hanzi.similar.bs.HanziSimilarBs;
import com.github.houbb.nlp.hanzi.similar.core.HanziSimilar;
import com.github.houbb.nlp.hanzi.similar.support.cache.CacheConfig;
import com.github.houbb.nlp.hanzi.similar.support.cache.ExpirePolicy;
import org.junit.Test;

import static org.junit.Assert.*;

public class CachedHanziSimilarTest {

    @Test
    public void basicCacheTest() {
        HanziSimilarBs bs = HanziSimilarBs.newInstance()
                .cacheEnabled(true)
                .cacheCapacity(100)
                .init();

        double result1 = bs.similar('测', '试');
        CacheStats stats = bs.cacheStats();
        assertEquals(0, stats.hitCount());
        assertEquals(1, stats.missCount());

        double result2 = bs.similar('测', '试');
        assertEquals(result1, result2, 0.0001);
        assertEquals(1, stats.hitCount());
        assertEquals(1, stats.missCount());
    }

    @Test
    public void symmetricKeyTest() {
        HanziSimilarBs bs = HanziSimilarBs.newInstance()
                .cacheEnabled(true)
                .cacheCapacity(100)
                .init();

        double result1 = bs.similar('天', '地');
        CacheStats stats = bs.cacheStats();
        assertEquals(1, stats.missCount());

        double result2 = bs.similar('地', '天');
        assertEquals(result1, result2, 0.0001);
        assertEquals(1, stats.hitCount());
        assertEquals(1, stats.missCount());
    }

    @Test
    public void cacheDisabledTest() {
        HanziSimilarBs bs = HanziSimilarBs.newInstance()
                .cacheEnabled(false)
                .init();

        bs.similar('测', '试');
        bs.similar('测', '试');

        assertNull(bs.cacheStats());
    }

    @Test
    public void cacheCapacityEvictionTest() {
        HanziSimilarBs bs = HanziSimilarBs.newInstance()
                .cacheEnabled(true)
                .cacheCapacity(2)
                .init();

        bs.similar('一', '二');
        bs.similar('三', '四');

        CachedHanziSimilar cached = getCachedFromBs(bs);
        assertEquals(2, cached.cache().size());

        bs.similar('五', '六');

        assertEquals(2, cached.cache().size());
        assertEquals(1, cached.stats().evictionCount());
    }

    private CachedHanziSimilar getCachedFromBs(HanziSimilarBs bs) {
        try {
            java.lang.reflect.Field field = HanziSimilarBs.class.getDeclaredField("cachedHanziSimilar");
            field.setAccessible(true);
            return (CachedHanziSimilar) field.get(bs);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    @Test
    public void cachedHanziSimilarFactoryTest() {
        IHanziSimilar delegate = new HanziSimilar();
        CachedHanziSimilar cached = HanziSimilars.cached(delegate, 50);

        assertNotNull(cached);
        assertEquals(0, cached.stats().hitCount());
    }

    @Test
    public void cacheStatsTest() {
        HanziSimilarBs bs = HanziSimilarBs.newInstance()
                .cacheEnabled(true)
                .cacheCapacity(100)
                .init();

        for (int i = 0; i < 10; i++) {
            bs.similar('汉', '字');
        }

        CacheStats stats = bs.cacheStats();
        assertEquals(9, stats.hitCount());
        assertEquals(1, stats.missCount());
        assertEquals(10, stats.requestCount());
        assertEquals(0.9, stats.hitRate(), 0.001);
    }

    @Test
    public void timeExpireIntegrationTest() throws InterruptedException {
        CacheConfig config = CacheConfig.newInstance()
                .capacity(100)
                .expirePolicy(ExpirePolicy.TIME)
                .expireTimeMillis(100);

        HanziSimilarBs bs = HanziSimilarBs.newInstance()
                .cacheEnabled(true)
                .cacheConfig(config)
                .init();

        bs.similar('天', '地');
        CacheStats stats = bs.cacheStats();
        assertEquals(1, stats.missCount());

        bs.similar('天', '地');
        assertEquals(1, stats.hitCount());

        Thread.sleep(150);

        bs.similar('天', '地');
        assertEquals(2, stats.missCount());
    }

}
