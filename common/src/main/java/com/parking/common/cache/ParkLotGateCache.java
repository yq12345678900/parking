package com.parking.common.cache;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.parking.common.pojo.ParkLotGate;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;

import java.util.concurrent.TimeUnit;

@Slf4j
@Component
public class ParkLotGateCache {
    @Autowired
    private StringRedisTemplate stringRedisTemplate;

    @Autowired
    private ObjectMapper objectMapper;

    private static final String PARKLOTGATE_KEY_PREFIX = "parkLotGate:";

    /**
     * 存储 ParkLotGate 对象
     */
    public void saveParkLotGate(ParkLotGate parkLotGate) {
        if (parkLotGate == null || parkLotGate.getId() == null) {
            throw new IllegalArgumentException("ParkLotGate不能为空");
        }
        String keyId = buildParkLotGateKey(parkLotGate.getId());
        try {
            String json = objectMapper.writeValueAsString(parkLotGate);
            // 存储24小时
            stringRedisTemplate.opsForValue().set(keyId, json, 24, TimeUnit.HOURS);
            log.info("ParkLotGate缓存成功，key: {}", parkLotGate.getId());
        } catch (JsonProcessingException e) {
            log.error("ParkLotGate序列化失败，key: {}", parkLotGate.getId(), e);
            throw new RuntimeException("序列化失败", e);
        }
    }

    /**
     * 获取 ParkLotGate 对象
     */
    public ParkLotGate getParkLotGate(Integer id) {
        if (id == null) {
            return null;
        }

        String key = buildParkLotGateKey(id);
        String json = stringRedisTemplate.opsForValue().get(key);

        if (json == null || json.trim().isEmpty()) {
            return null;
        }

        try {
            return objectMapper.readValue(json, ParkLotGate.class);
        } catch (JsonProcessingException e) {
            log.error("ParkLotGate反序列化失败，ID: {}, JSON: {}", id, json, e);
            // 删除脏数据
            stringRedisTemplate.delete(key);
            return null;
        }
    }

    /**
     * 删除 ParkLotGate 缓存
     */
    public void deleteParkLotGate(Integer id) {
        if (id == null) return;
        String key = buildParkLotGateKey(id);
        stringRedisTemplate.delete(key);
        log.info("ParkLotGate缓存删除，ID: {}", id);
    }

    /**
     * 更新 ParkLotGate 缓存
     */
    public void updateParkLotGate(ParkLotGate parkLotGate) {
        deleteParkLotGate(parkLotGate.getId());
        saveParkLotGate(parkLotGate);
    }

    /**
     * 检查缓存是否存在
     */
    public boolean hasParkLotGate(Integer id) {
        if (id == null) return false;
        String key = buildParkLotGateKey(id);
        Boolean exists = stringRedisTemplate.hasKey(key);
        return exists != null && exists;
    }

    /**
     * 获取剩余过期时间（秒）
     */
    public Long getParkLotGateTtl(Integer id) {
        if (id == null) return null;
        String key = buildParkLotGateKey(id);
        return stringRedisTemplate.getExpire(key, TimeUnit.SECONDS);
    }

    private String buildParkLotGateKey(Integer id) {
        return PARKLOTGATE_KEY_PREFIX + id;
    }

}
