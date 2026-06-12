package com.github.houbb.nlp.hanzi.similar.support.cache;

public class CacheEntry<V> {

    private final V value;

    private final long createTime;

    private long lastAccessTime;

    private int accessCount;

    public CacheEntry(V value) {
        this.value = value;
        this.createTime = System.currentTimeMillis();
        this.lastAccessTime = this.createTime;
        this.accessCount = 0;
    }

    public V value() {
        return value;
    }

    public long createTime() {
        return createTime;
    }

    public long lastAccessTime() {
        return lastAccessTime;
    }

    public int accessCount() {
        return accessCount;
    }

    public void recordAccess() {
        this.lastAccessTime = System.currentTimeMillis();
        this.accessCount++;
    }

}
