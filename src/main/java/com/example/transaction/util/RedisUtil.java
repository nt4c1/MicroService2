package com.example.transaction.util;


public interface RedisUtil {

    <T> void set(String key, T value, long ttlSeconds);

    <T> T get(String key, Class<T> type);

    void delete(String key);

    boolean exists(String key);

    Long increment(String key, long ttlSeconds);

    String tryLockWithValue(String key, long ttlMillis);

    boolean releaseLock(String key, String lockValue);
}