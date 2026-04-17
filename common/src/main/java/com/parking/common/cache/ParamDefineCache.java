package com.parking.common.cache;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.parking.common.pojo.ParamDefine;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;

import java.util.concurrent.TimeUnit;

@Slf4j
@Component
public class ParamDefineCache {
    @Autowired
    private StringRedisTemplate stringRedisTemplate;

    @Autowired
    private ObjectMapper objectMapper;

    private static final String PARAMDEFINE_KEY_PREFIX = "paramDefine:";

    /**
     * 存储 ParamDefine 对象
     */
    public void saveParamDefine(ParamDefine paramDefine) {
        if (paramDefine == null || paramDefine.getId() == null) {
            throw new IllegalArgumentException("ParamDefine不能为空");
        }
        String keyId = buildParamDefineKey(paramDefine.getId());
        try {
            String json = objectMapper.writeValueAsString(paramDefine);
            // 存储24小时
            stringRedisTemplate.opsForValue().set(keyId, json, 24, TimeUnit.HOURS);
            log.info("ParamDefine缓存成功，key: {}", paramDefine.getId());
        } catch (JsonProcessingException e) {
            log.error("ParamDefine序列化失败，key: {}", paramDefine.getId(), e);
            throw new RuntimeException("序列化失败", e);
        }
    }

    /**
     * 获取 ParamDefine 对象
     */
    public ParamDefine getParamDefine(Integer id) {
        if (id == null) {
            return null;
        }

        String key = buildParamDefineKey(id);
        String json = stringRedisTemplate.opsForValue().get(key);

        if (json == null || json.trim().isEmpty()) {
            return null;
        }

        try {
            return objectMapper.readValue(json, ParamDefine.class);
        } catch (JsonProcessingException e) {
            log.error("ParamDefine反序列化失败，ID: {}, JSON: {}", id, json, e);
            // 删除脏数据
            stringRedisTemplate.delete(key);
            return null;
        }
    }

    /**
     * 删除 ParamDefine 缓存
     */
    public void deleteParamDefine(Integer id) {
        if (id == null) return;
        String key = buildParamDefineKey(id);
        stringRedisTemplate.delete(key);
        log.info("ParamDefine缓存删除，ID: {}", id);
    }

    /**
     * 更新 ParamDefine 缓存
     */
    public void updateParamDefine(ParamDefine paramDefine) {
        deleteParamDefine(paramDefine.getId());
        saveParamDefine(paramDefine);
    }

    /**
     * 检查缓存是否存在
     */
    public boolean hasParamDefine(Integer id) {
        if (id == null) return false;
        String key = buildParamDefineKey(id);
        Boolean exists = stringRedisTemplate.hasKey(key);
        return exists != null && exists;
    }

    /**
     * 获取剩余过期时间（秒）
     */
    public Long getParamDefineTtl(Integer id) {
        if (id == null) return null;
        String key = buildParamDefineKey(id);
        return stringRedisTemplate.getExpire(key, TimeUnit.SECONDS);
    }

    private String buildParamDefineKey(Integer id) {
        return PARAMDEFINE_KEY_PREFIX + id;
    }

}
