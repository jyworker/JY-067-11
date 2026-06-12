package com.github.houbb.nlp.hanzi.similar.support.cache;

import com.github.houbb.nlp.hanzi.similar.api.CacheStats;

import java.util.concurrent.atomic.AtomicLong;

public class DefaultCacheStats implements CacheStats {

    private final AtomicLong hitCount = new AtomicLong(0);

    private final AtomicLong missCount = new AtomicLong(0);

    private final AtomicLong evictionCount = new AtomicLong(0);

    @Override
    public long hitCount() {
        return hitCount.get();
    }

    @Override
    public long missCount() {
        return missCount.get();
    }

    @Override
    public long evictionCount() {
        return evictionCount.get();
    }

    @Override
    public long requestCount() {
        return hitCount.get() + missCount.get();
    }

    @Override
    public double hitRate() {
        long requests = requestCount();
        if (requests == 0) {
            return 0.0;
        }
        return (double) hitCount.get() / requests;
    }

    @Override
    public void recordHit() {
        hitCount.incrementAndGet();
    }

    @Override
    public void recordMiss() {
        missCount.incrementAndGet();
    }

    @Override
    public void recordEviction() {
        evictionCount.incrementAndGet();
    }

    @Override
    public void reset() {
        hitCount.set(0);
        missCount.set(0);
        evictionCount.set(0);
    }

}
