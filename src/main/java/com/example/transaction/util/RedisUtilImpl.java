package com.example.transaction.util;

import com.fasterxml.jackson.databind.ObjectMapper;
import io.lettuce.core.SetArgs;
import io.lettuce.core.api.StatefulRedisConnection;
import jakarta.inject.Singleton;

import java.util.UUID;

@Singleton
public class RedisUtilImpl implements RedisUtil {

    private final StatefulRedisConnection<String, String> connection;
    private final ObjectMapper objectMapper;

    public RedisUtilImpl(StatefulRedisConnection<String, String> connection,
                         ObjectMapper objectMapper) {
        this.connection = connection;
        this.objectMapper = objectMapper;
    }

    @Override
    public <T> void set(String key, T value, long ttlSeconds) {
        try {
            String json = objectMapper.writeValueAsString(value);
            connection.sync().setex(key, ttlSeconds, json);
        } catch (Exception e) {
            throw new RuntimeException("Redis SET failed", e);
        }
    }

    @Override
    public <T> T get(String key, Class<T> type) {
        try {
            String value = connection.sync().get(key);
            if (value == null) return null;
            return objectMapper.readValue(value, type);
        } catch (Exception e) {
            throw new RuntimeException("Redis GET failed", e);
        }
    }

    @Override
    public void delete(String key) {
        connection.sync().del(key);
    }

    @Override
    public boolean exists(String key) {
        return connection.sync().exists(key) > 0;
    }

    @Override
    public Long increment(String key, long ttlSeconds) {
        Long count = connection.sync().incr(key);
        if (count == 1) {
            connection.sync().expire(key, ttlSeconds);
        }
        return count;
    }

    @Override
    public String tryLockWithValue(String key, long ttlMillis) {

        String lockValue = UUID.randomUUID().toString();

        String result = connection.sync().set(
                key,
                lockValue,
                SetArgs.Builder.nx().px(ttlMillis)
        );

        return "OK".equals(result) ? lockValue : null;
    }

    @Override
    public boolean releaseLock(String key, String lockValue) {

        String currentValue = connection.sync().get(key);

        if (lockValue.equals(currentValue)) {
            connection.sync().del(key);
            return true;
        }
        return false;
    }
}