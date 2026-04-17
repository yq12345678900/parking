package com.parking.common.cache;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.parking.common.pojo.Division;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;

import java.util.concurrent.TimeUnit;

@Slf4j
@Component
public class DivisionCache {
    @Autowired
    private StringRedisTemplate stringRedisTemplate;

    @Autowired
    private ObjectMapper objectMapper;

    private static final String DIVISION_KEY_PREFIX = "division:";

    /**
     * 存储 Division 对象
     */
    public void saveDivision(Division division) {
        if (division == null || division.getId() == null) {
            throw new IllegalArgumentException("Division不能为空");
        }
        String keyId = buildDivisionKey(division.getId());
        try {
            String json = objectMapper.writeValueAsString(division);
            // 存储24小时
            stringRedisTemplate.opsForValue().set(keyId, json, 24, TimeUnit.HOURS);
            log.info("Division缓存成功，key: {}", division.getId());
        } catch (JsonProcessingException e) {
            log.error("Division序列化失败，key: {}", division.getId(), e);
            throw new RuntimeException("序列化失败", e);
        }
    }

    /**
     * 获取 Division 对象
     */
    public Division getDivision(Integer id) {
        if (id == null) {
            return null;
        }

        String key = buildDivisionKey(id);
        String json = stringRedisTemplate.opsForValue().get(key);

        if (json == null || json.trim().isEmpty()) {
            return null;
        }

        try {
            return objectMapper.readValue(json, Division.class);
        } catch (JsonProcessingException e) {
            log.error("Division反序列化失败，ID: {}, JSON: {}", id, json, e);
            // 删除脏数据
            stringRedisTemplate.delete(key);
            return null;
        }
    }

    /**
     * 删除 Division 缓存
     */
    public void deleteDivision(Integer id) {
        if (id == null) return;
        String key = buildDivisionKey(id);
        stringRedisTemplate.delete(key);
        log.info("Division缓存删除，ID: {}", id);
    }

    /**
     * 更新 Division 缓存
     */
    public void updateDivision(Division division) {
        deleteDivision(division.getId());
        saveDivision(division);
    }

    /**
     * 检查缓存是否存在
     */
    public boolean hasDivision(Integer id) {
        if (id == null) return false;
        String key = buildDivisionKey(id);
        Boolean exists = stringRedisTemplate.hasKey(key);
        return exists != null && exists;
    }

    /**
     * 获取剩余过期时间（秒）
     */
    public Long getDivisionTtl(Integer id) {
        if (id == null) return null;
        String key = buildDivisionKey(id);
        return stringRedisTemplate.getExpire(key, TimeUnit.SECONDS);
    }

    private String buildDivisionKey(Integer id) {
        return DIVISION_KEY_PREFIX + id;
    }

}
