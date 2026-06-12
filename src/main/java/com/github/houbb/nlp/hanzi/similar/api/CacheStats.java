package com.github.houbb.nlp.hanzi.similar.api;

public interface CacheStats {

    long hitCount();

    long missCount();

    long evictionCount();

    long requestCount();

    double hitRate();

    void recordHit();

    void recordMiss();

    void recordEviction();

    void reset();

}
