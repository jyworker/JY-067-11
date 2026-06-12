package com.github.houbb.nlp.hanzi.similar.support.cache;

public class CacheConfig {

    private int capacity = 1024;

    private ExpirePolicy expirePolicy = ExpirePolicy.NONE;

    private long expireTimeMillis = -1;

    private int maxAccessCount = -1;

    public static CacheConfig newInstance() {
        return new CacheConfig();
    }

    public CacheConfig capacity(int capacity) {
        this.capacity = capacity;
        return this;
    }

    public CacheConfig expirePolicy(ExpirePolicy expirePolicy) {
        this.expirePolicy = expirePolicy;
        return this;
    }

    public CacheConfig expireTimeMillis(long expireTimeMillis) {
        this.expireTimeMillis = expireTimeMillis;
        return this;
    }

    public CacheConfig maxAccessCount(int maxAccessCount) {
        this.maxAccessCount = maxAccessCount;
        return this;
    }

    public int capacity() {
        return capacity;
    }

    public ExpirePolicy expirePolicy() {
        return expirePolicy;
    }

    public long expireTimeMillis() {
        return expireTimeMillis;
    }

    public int maxAccessCount() {
        return maxAccessCount;
    }

}
