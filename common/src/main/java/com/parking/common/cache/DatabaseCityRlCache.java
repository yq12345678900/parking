package com.parking.common.cache;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.parking.common.pojo.DatabaseCityRl;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;

import java.util.concurrent.TimeUnit;

@Slf4j
@Component
public class DatabaseCityRlCache {
    @Autowired
    private StringRedisTemplate stringRedisTemplate;

    @Autowired
    private ObjectMapper objectMapper;

    private static final String DATABASECITYRL_KEY_PREFIX = "databaseCityRl:";

    /**
     * 存储 DatabaseCityRl 对象
     */
    public void saveDatabaseCityRl(DatabaseCityRl databaseCityRl) {
        if (databaseCityRl == null || databaseCityRl.getId() == null) {
            throw new IllegalArgumentException("DatabaseCityRl不能为空");
        }
        String keyId = buildDatabaseCityRlKey(databaseCityRl.getId());
        try {
            String json = objectMapper.writeValueAsString(databaseCityRl);
            // 存储24小时
            stringRedisTemplate.opsForValue().set(keyId, json, 24, TimeUnit.HOURS);
            log.info("DatabaseCityRl缓存成功，key: {}", databaseCityRl.getId());
        } catch (JsonProcessingException e) {
            log.error("DatabaseCityRl序列化失败，key: {}", databaseCityRl.getId(), e);
            throw new RuntimeException("序列化失败", e);
        }
    }

    /**
     * 获取 DatabaseCityRl 对象
     */
    public DatabaseCityRl getDatabaseCityRl(Integer id) {
        if (id == null) {
            return null;
        }

        String key = buildDatabaseCityRlKey(id);
        String json = stringRedisTemplate.opsForValue().get(key);

        if (json == null || json.trim().isEmpty()) {
            return null;
        }

        try {
            return objectMapper.readValue(json, DatabaseCityRl.class);
        } catch (JsonProcessingException e) {
            log.error("DatabaseCityRl反序列化失败，ID: {}, JSON: {}", id, json, e);
            // 删除脏数据
            stringRedisTemplate.delete(key);
            return null;
        }
    }

    /**
     * 删除 DatabaseCityRl 缓存
     */
    public void deleteDatabaseCityRl(Integer id) {
        if (id == null) return;
        String key = buildDatabaseCityRlKey(id);
        stringRedisTemplate.delete(key);
        log.info("DatabaseCityRl缓存删除，ID: {}", id);
    }

    /**
     * 更新 DatabaseCityRl 缓存
     */
    public void updateDatabaseCityRl(DatabaseCityRl databaseCityRl) {
        deleteDatabaseCityRl(databaseCityRl.getId());
        saveDatabaseCityRl(databaseCityRl);
    }

    /**
     * 检查缓存是否存在
     */
    public boolean hasDatabaseCityRl(Integer id) {
        if (id == null) return false;
        String key = buildDatabaseCityRlKey(id);
        Boolean exists = stringRedisTemplate.hasKey(key);
        return exists != null && exists;
    }

    /**
     * 获取剩余过期时间（秒）
     */
    public Long getDatabaseCityRlTtl(Integer id) {
        if (id == null) return null;
        String key = buildDatabaseCityRlKey(id);
        return stringRedisTemplate.getExpire(key, TimeUnit.SECONDS);
    }

    private String buildDatabaseCityRlKey(Integer id) {
        return DATABASECITYRL_KEY_PREFIX + id;
    }

}
