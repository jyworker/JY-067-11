package com.github.houbb.nlp.hanzi.similar.support.cache;

import com.github.houbb.nlp.hanzi.similar.api.CacheStats;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.concurrent.locks.ReentrantLock;

public class LruSimilarCache {

    private final CacheConfig config;

    private final CacheStats stats;

    private final LinkedHashMap<String, CacheEntry<Double>> cacheMap;

    private final ReentrantLock lock = new ReentrantLock();

    public LruSimilarCache(CacheConfig config) {
        this(config, new DefaultCacheStats());
    }

    public LruSimilarCache(CacheConfig config, CacheStats stats) {
        this.config = config;
        this.stats = stats;
        final int capacity = config.capacity();
        this.cacheMap = new LinkedHashMap<String, CacheEntry<Double>>(capacity, 0.75f, true) {
            @Override
            protected boolean removeEldestEntry(Map.Entry<String, CacheEntry<Double>> eldest) {
                boolean shouldRemove = size() > capacity;
                if (shouldRemove) {
                    stats.recordEviction();
                }
                return shouldRemove;
            }
        };
    }

    public Double get(String key) {
        lock.lock();
        try {
            CacheEntry<Double> entry = cacheMap.get(key);
            if (entry == null) {
                stats.recordMiss();
                return null;
            }
            if (isExpired(entry)) {
                cacheMap.remove(key);
                stats.recordEviction();
                stats.recordMiss();
                return null;
            }
            entry.recordAccess();
            stats.recordHit();
            return entry.value();
        } finally {
            lock.unlock();
        }
    }

    public void put(String key, Double value) {
        lock.lock();
        try {
            cacheMap.put(key, new CacheEntry<>(value));
        } finally {
            lock.unlock();
        }
    }

    public void invalidate(String key) {
        lock.lock();
        try {
            cacheMap.remove(key);
        } finally {
            lock.unlock();
        }
    }

    public void invalidateAll() {
        lock.lock();
        try {
            cacheMap.clear();
        } finally {
            lock.unlock();
        }
    }

    public long size() {
        lock.lock();
        try {
            return cacheMap.size();
        } finally {
            lock.unlock();
        }
    }

    public CacheStats stats() {
        return stats;
    }

    public CacheConfig config() {
        return config;
    }

    private boolean isExpired(CacheEntry<Double> entry) {
        ExpirePolicy policy = config.expirePolicy();
        if (policy == ExpirePolicy.NONE) {
            return false;
        }
        if (policy == ExpirePolicy.TIME) {
            long expireTime = config.expireTimeMillis();
            if (expireTime <= 0) {
                return false;
            }
            long elapsed = System.currentTimeMillis() - entry.lastAccessTime();
            return elapsed > expireTime;
        }
        if (policy == ExpirePolicy.ACCESS_FREQUENCY) {
            int maxAccess = config.maxAccessCount();
            if (maxAccess <= 0) {
                return false;
            }
            return entry.accessCount() >= maxAccess;
        }
        return false;
    }

    public void cleanUp() {
        lock.lock();
        try {
            if (config.expirePolicy() == ExpirePolicy.NONE) {
                return;
            }
            java.util.Iterator<Map.Entry<String, CacheEntry<Double>>> iterator = cacheMap.entrySet().iterator();
            while (iterator.hasNext()) {
                Map.Entry<String, CacheEntry<Double>> entry = iterator.next();
                if (isExpired(entry.getValue())) {
                    iterator.remove();
                    stats.recordEviction();
                }
            }
        } finally {
            lock.unlock();
        }
    }

}
