package com.ecommerce.util;

import redis.clients.jedis.Jedis;
import redis.clients.jedis.JedisPool;
import redis.clients.jedis.JedisPoolConfig;

public class RedisUtil {

    // Local Redis runs on localhost:6379 by default, no password needed.
    private static final JedisPool pool;

    static {
        JedisPoolConfig config = new JedisPoolConfig();
        config.setMaxTotal(20);
        config.setMaxIdle(5);
        config.setMinIdle(2);
        pool = new JedisPool(config, "localhost", 6379, 2000);
        System.out.println("Redis connection pool created.");
    }

    /**
     * Returns a Jedis connection from the pool.
     * Must be closed after use, preferably with try-with-resources.
     */
    public static Jedis getJedis() {
        return pool.getResource();
    }

   
    public static void cacheData(String key, String value, int ttlSeconds) {
        try (Jedis jedis = getJedis()) {
            jedis.setex(key, ttlSeconds, value);
        } catch (Exception e) {
            System.err.println("Redis cache error: " + e.getMessage());
        }
    }

    public static String getCachedData(String key) {
        try (Jedis jedis = getJedis()) {
            return jedis.get(key);
        } catch (Exception e) {
            System.err.println("Redis get error: " + e.getMessage());
            return null;
        }
    }

    public static void deleteCache(String key) {
        try (Jedis jedis = getJedis()) {
            jedis.del(key);
        } catch (Exception e) {
            System.err.println("Redis delete error: " + e.getMessage());
        }
    }



}