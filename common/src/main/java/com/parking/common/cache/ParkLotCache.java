package com.parking.common.cache;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.parking.common.pojo.ParkLot;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;

import java.util.concurrent.TimeUnit;

@Slf4j
@Component
public class ParkLotCache {

    @Autowired
    private StringRedisTemplate stringRedisTemplate;

    @Autowired
    private ObjectMapper objectMapper;

    private static final String PARKLOT_KEY_PREFIX = "parkLot:";

    /**
     * 存储 ParkLot 对象
     */
    public void saveParkLot(ParkLot parkLot) {
        if (parkLot == null || parkLot.getId() == null) {
            throw new IllegalArgumentException("ParkLot不能为空");
        }

        String keyId = buildParkLotKey(parkLot.getId());
        String keyCode = buildParkLotKey(parkLot.getCode());
        try {
            String json = objectMapper.writeValueAsString(parkLot);
            // 存储24小时
            stringRedisTemplate.opsForValue().set(keyId, json, 24, TimeUnit.HOURS);
            stringRedisTemplate.opsForValue().set(keyCode, json, 24, TimeUnit.HOURS);
            log.info("ParkLot缓存成功，key: {} {}", parkLot.getId(), parkLot.getCode());
        } catch (JsonProcessingException e) {
            log.error("ParkLot序列化失败，key: {} {}", parkLot.getId(), parkLot.getCode(), e);
            throw new RuntimeException("序列化失败", e);
        }
    }

    /**
     * 获取 ParkLot 对象
     */
    public ParkLot getParkLot(Integer id) {
        if (id == null) {
            return null;
        }

        String key = buildParkLotKey(id);
        String json = stringRedisTemplate.opsForValue().get(key);

        if (json == null || json.trim().isEmpty()) {
            return null;
        }

        try {
            return objectMapper.readValue(json, ParkLot.class);
        } catch (JsonProcessingException e) {
            log.error("ParkLot反序列化失败，ID: {}, JSON: {}", id, json, e);
            // 删除脏数据
            stringRedisTemplate.delete(key);
            return null;
        }
    }

    /**
     * 删除 ParkLot 缓存
     */
    public void deleteParkLot(Integer id) {
        if (id == null) return;
        String key = buildParkLotKey(id);
        stringRedisTemplate.delete(key);
        log.info("ParkLot缓存删除，ID: {}", id);
    }

    /**
     * 更新 ParkLot 缓存
     */
    public void updateParkLot(ParkLot parkLot) {
        deleteParkLot(parkLot.getId());
        saveParkLot(parkLot);
    }

    /**
     * 检查缓存是否存在
     */
    public boolean hasParkLot(Integer id) {
        if (id == null) return false;
        String key = buildParkLotKey(id);
        Boolean exists = stringRedisTemplate.hasKey(key);
        return exists != null && exists;
    }

    /**
     * 获取剩余过期时间（秒）
     */
    public Long getParkLotTtl(Integer id) {
        if (id == null) return null;
        String key = buildParkLotKey(id);
        return stringRedisTemplate.getExpire(key, TimeUnit.SECONDS);
    }

    private String buildParkLotKey(Integer id) {
        return PARKLOT_KEY_PREFIX + id;
    }

    private String buildParkLotKey(String id) {
        return PARKLOT_KEY_PREFIX + id;
    }
}