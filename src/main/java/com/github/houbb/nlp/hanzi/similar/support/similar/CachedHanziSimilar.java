package com.github.houbb.nlp.hanzi.similar.support.similar;

import com.github.houbb.heaven.util.common.ArgUtil;
import com.github.houbb.nlp.hanzi.similar.api.IHanziSimilar;
import com.github.houbb.nlp.hanzi.similar.api.IHanziSimilarContext;
import com.github.houbb.nlp.hanzi.similar.api.CacheStats;
import com.github.houbb.nlp.hanzi.similar.support.cache.LruSimilarCache;
import com.github.houbb.nlp.hanzi.similar.support.cache.CacheConfig;

public class CachedHanziSimilar implements IHanziSimilar {

    private final IHanziSimilar delegate;

    private final LruSimilarCache cache;

    public CachedHanziSimilar(IHanziSimilar delegate, CacheConfig cacheConfig) {
        ArgUtil.notNull(delegate, "delegate");
        ArgUtil.notNull(cacheConfig, "cacheConfig");
        this.delegate = delegate;
        this.cache = new LruSimilarCache(cacheConfig);
    }

    public CachedHanziSimilar(IHanziSimilar delegate, int capacity) {
        this(delegate, CacheConfig.newInstance().capacity(capacity));
    }

    @Override
    public double similar(IHanziSimilarContext similarContext, String charOne, String charTwo) {
        String cacheKey = normalizeKey(charOne, charTwo);
        Double cachedValue = cache.get(cacheKey);
        if (cachedValue != null) {
            return cachedValue;
        }
        double result = delegate.similar(similarContext, charOne, charTwo);
        cache.put(cacheKey, result);
        return result;
    }

    public CacheStats stats() {
        return cache.stats();
    }

    public LruSimilarCache cache() {
        return cache;
    }

    private String normalizeKey(String charOne, String charTwo) {
        if (charOne.compareTo(charTwo) <= 0) {
            return charOne + charTwo;
        }
        return charTwo + charOne;
    }

}
