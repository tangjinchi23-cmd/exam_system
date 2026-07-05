package com.atguigu.exam.utils;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.core.ZSetOperations;
import org.springframework.stereotype.Component;

import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.TimeUnit;

/**
 * Redis utility class
 * Wraps RedisTemplate operations to provide a more convenient API
 */
@Component
public class RedisUtils {

    @Autowired
    private RedisTemplate<String, Object> redisTemplate;

    /**
     * Set a cache value
     * @param key the cache key
     * @param value the cache value
     */
    public void set(String key, Object value) {
        redisTemplate.opsForValue().set(key, value);
    }

    /**
     * Set a cache value with an expiration time
     * @param key the cache key
     * @param value the cache value
     * @param timeout the expiration time (seconds)
     */
    public void set(String key, Object value, long timeout) {
        redisTemplate.opsForValue().set(key, value, timeout, TimeUnit.SECONDS);
    }

    /**
     * Get a cache value
     * @param key the cache key
     * @return the cache value
     */
    public Object get(String key) {
        return redisTemplate.opsForValue().get(key);
    }

    /**
     * Delete a cache value
     * @param key the cache key
     */
    public void delete(String key) {
        redisTemplate.delete(key);
    }

    /**
     * Delete cache values in batch
     * @param keys the collection of cache keys
     */
    public void delete(Collection<String> keys) {
        redisTemplate.delete(keys);
    }

    /**
     * Set an expiration time
     * @param key the cache key
     * @param timeout the expiration time (seconds)
     * @return whether it succeeded
     */
    public Boolean expire(String key, long timeout) {
        return redisTemplate.expire(key, timeout, TimeUnit.SECONDS);
    }

    /**
     * Determine whether a key exists
     * @param key the cache key
     * @return whether it exists
     */
    public Boolean hasKey(String key) {
        return redisTemplate.hasKey(key);
    }

    /**
     * Get all keys matching a prefix
     * @param pattern the key prefix
     * @return the set of matching keys
     */
    public Set<String> keys(String pattern) {
        return redisTemplate.keys(pattern);
    }

    /**
     * Delete all keys matching a prefix
     * @param pattern the key prefix
     */
    public void deleteByPattern(String pattern) {
        Set<String> keys = redisTemplate.keys(pattern);
        if (keys != null && !keys.isEmpty()) {
            redisTemplate.delete(keys);
        }
    }

    /**
     * Set a Hash cache value
     * @param key the cache key
     * @param hashKey the Hash key
     * @param value the Hash value
     */
    public void hSet(String key, String hashKey, Object value) {
        redisTemplate.opsForHash().put(key, hashKey, value);
    }

    /**
     * Get a Hash cache value
     * @param key the cache key
     * @param hashKey the Hash key
     * @return the Hash value
     */
    public Object hGet(String key, String hashKey) {
        return redisTemplate.opsForHash().get(key, hashKey);
    }

    /**
     * Set an entire Hash cache
     * @param key the cache key
     * @param map the Hash table
     */
    public void hSetAll(String key, Map<String, Object> map) {
        redisTemplate.opsForHash().putAll(key, map);
    }

    /**
     * Get an entire Hash cache
     * @param key the cache key
     * @return the Hash table
     */
    public Map<Object, Object> hGetAll(String key) {
        return redisTemplate.opsForHash().entries(key);
    }

    /**
     * Delete a key from the Hash cache
     * @param key the cache key
     * @param hashKey the Hash key
     */
    public void hDelete(String key, Object... hashKey) {
        redisTemplate.opsForHash().delete(key, hashKey);
    }

    /**
     * Determine whether a key exists in the Hash cache
     * @param key the cache key
     * @param hashKey the Hash key
     * @return whether it exists
     */
    public Boolean hHasKey(String key, String hashKey) {
        return redisTemplate.opsForHash().hasKey(key, hashKey);
    }

    /**
     * Push a value into the list cache
     * @param key the cache key
     * @param value the list value
     * @return the list length
     */
    public Long lPush(String key, Object value) {
        return redisTemplate.opsForList().rightPush(key, value);
    }

    /**
     * Push a value into the list cache
     * @param key the cache key
     * @param value the list value
     * @param timeout the expiration time (seconds)
     * @return the list length
     */
    public Long lPush(String key, Object value, long timeout) {
        Long count = redisTemplate.opsForList().rightPush(key, value);
        expire(key, timeout);
        return count;
    }

    /**
     * Push multiple values into the list cache
     * @param key the cache key
     * @param values the list of values
     * @return the list length
     */
    public Long lPushAll(String key, List<Object> values) {
        return redisTemplate.opsForList().rightPushAll(key, values);
    }

    /**
     * Push multiple values into the list cache and set an expiration time
     * @param key the cache key
     * @param values the list of values
     * @param timeout the expiration time (seconds)
     * @return the list length
     */
    public Long lPushAll(String key, List<Object> values, long timeout) {
        Long count = redisTemplate.opsForList().rightPushAll(key, values);
        expire(key, timeout);
        return count;
    }

    /**
     * Get the list cache
     * @param key the cache key
     * @param start the start index
     * @param end the end index
     * @return the list
     */
    public List<Object> lRange(String key, long start, long end) {
        return redisTemplate.opsForList().range(key, start, end);
    }

    /**
     * Get the list length
     * @param key the cache key
     * @return the list length
     */
    public Long lSize(String key) {
        return redisTemplate.opsForList().size(key);
    }

    /**
     * Get the value at the specified index in the list
     * @param key the cache key
     * @param index the index
     * @return the value
     */
    public Object lIndex(String key, long index) {
        return redisTemplate.opsForList().index(key, index);
    }

    /**
     * Remove a value from the list
     * @param key the cache key
     * @param count the number to remove
     * @param value the value
     * @return the number removed
     */
    public Long lRemove(String key, long count, Object value) {
        return redisTemplate.opsForList().remove(key, count, value);
    }

    /**
     * Add an element to the sorted set, or update its score if it already exists
     * @param key the cache key
     * @param value the value
     * @param score the score
     * @return whether it succeeded
     */
    public Boolean zAdd(String key, Object value, double score) {
        return redisTemplate.opsForZSet().add(key, value, score);
    }

    /**
     * Increment the score of an element in the sorted set
     * @param key the cache key
     * @param value the value
     * @param delta the score to add
     * @return the new score
     */
    public Double zIncrementScore(String key, Object value, double delta) {
        return redisTemplate.opsForZSet().incrementScore(key, value, delta);
    }

    /**
     * Get the score of an element in the sorted set
     * @param key the cache key
     * @param value the value
     * @return the score
     */
    public Double zScore(String key, Object value) {
        return redisTemplate.opsForZSet().score(key, value);
    }

    /**
     * Get the size of the sorted set
     * @param key the cache key
     * @return the set size
     */
    public Long zSize(String key) {
        return redisTemplate.opsForZSet().size(key);
    }

    /**
     * Get the elements of the sorted set within the specified score range
     * @param key the cache key
     * @param min the minimum score
     * @param max the maximum score
     * @return the set of elements
     */
    public Set<Object> zRangeByScore(String key, double min, double max) {
        return redisTemplate.opsForZSet().rangeByScore(key, min, max);
    }

    /**
     * Get the elements of the sorted set within the specified rank range (from high to low)
     * @param key the cache key
     * @param start the start rank (0 means the first)
     * @param end the end rank
     * @return the set of elements
     */
    public Set<Object> zReverseRange(String key, long start, long end) {
        return redisTemplate.opsForZSet().reverseRange(key, start, end);
    }

    /**
     * Get the elements and scores of the sorted set within the specified rank range (from high to low)
     * @param key the cache key
     * @param start the start rank (0 means the first)
     * @param end the end rank
     * @return the set of elements and scores
     */
    public Set<ZSetOperations.TypedTuple<Object>> zReverseRangeWithScores(String key, long start, long end) {
        return redisTemplate.opsForZSet().reverseRangeWithScores(key, start, end);
    }

    /**
     * Remove elements from the sorted set
     * @param key the cache key
     * @param values the elements to remove
     * @return the number removed
     */
    public Long zRemove(String key, Object... values) {
        return redisTemplate.opsForZSet().remove(key, values);
    }
}
