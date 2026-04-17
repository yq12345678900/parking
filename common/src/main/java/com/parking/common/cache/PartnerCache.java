package com.parking.common.cache;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.parking.common.pojo.Partner;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;

import java.util.concurrent.TimeUnit;

@Slf4j
@Component
public class PartnerCache {

    @Autowired
    private StringRedisTemplate stringRedisTemplate;

    @Autowired
    private ObjectMapper objectMapper;

    private static final String PARTNER_KEY_PREFIX = "partner:";

    /**
     * 存储 Partner 对象
     */
    public void savePartner(Partner partner) {
        if (partner == null || partner.getId() == null) {
            throw new IllegalArgumentException("Partner不能为空");
        }

        String keyId = buildPartnerKey(partner.getId());
        String keyCode = buildPartnerKey(partner.getCode());
        try {
            String json = objectMapper.writeValueAsString(partner);
            // 存储24小时
            stringRedisTemplate.opsForValue().set(keyId, json, 24, TimeUnit.HOURS);
            stringRedisTemplate.opsForValue().set(keyCode, json, 24, TimeUnit.HOURS);
            log.info("Partner缓存成功，key: {} {}", partner.getId(), partner.getCode());
        } catch (JsonProcessingException e) {
            log.error("Partner序列化失败，key: {} {}", partner.getId(), partner.getCode(), e);
            throw new RuntimeException("序列化失败", e);
        }
    }

    /**
     * 获取 Partner 对象
     */
    public Partner getPartner(Integer id) {
        if (id == null) {
            return null;
        }

        String key = buildPartnerKey(id);
        String json = stringRedisTemplate.opsForValue().get(key);

        if (json == null || json.trim().isEmpty()) {
            return null;
        }

        try {
            return objectMapper.readValue(json, Partner.class);
        } catch (JsonProcessingException e) {
            log.error("Partner反序列化失败，ID: {}, JSON: {}", id, json, e);
            // 删除脏数据
            stringRedisTemplate.delete(key);
            return null;
        }
    }

    /**
     * 删除 Partner 缓存
     */
    public void deletePartner(Integer id) {
        if (id == null) return;
        String key = buildPartnerKey(id);
        stringRedisTemplate.delete(key);
        log.info("Partner缓存删除，ID: {}", id);
    }

    /**
     * 更新 Partner 缓存
     */
    public void updatePartner(Partner partner) {
        deletePartner(partner.getId());
        savePartner(partner);
    }

    /**
     * 检查缓存是否存在
     */
    public boolean hasPartner(Integer id) {
        if (id == null) return false;
        String key = buildPartnerKey(id);
        Boolean exists = stringRedisTemplate.hasKey(key);
        return exists != null && exists;
    }

    /**
     * 获取剩余过期时间（秒）
     */
    public Long getPartnerTtl(Integer id) {
        if (id == null) return null;
        String key = buildPartnerKey(id);
        return stringRedisTemplate.getExpire(key, TimeUnit.SECONDS);
    }

    private String buildPartnerKey(Integer id) {
        return PARTNER_KEY_PREFIX + id;
    }

    private String buildPartnerKey(String id) {
        return PARTNER_KEY_PREFIX + id;
    }
}