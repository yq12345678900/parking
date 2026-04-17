package com.parking.common.cache;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.parking.common.pojo.PaymentRecord;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;

import java.util.concurrent.TimeUnit;

@Slf4j
@Component
public class PaymentRecordCache {

    @Autowired
    private StringRedisTemplate stringRedisTemplate;

    @Autowired
    private ObjectMapper objectMapper;

    private static final String PAYMENTRECORD_KEY_PREFIX = "paymentRecord:";

    /**
     * 存储 PaymentRecord 对象
     */
    public void savePaymentRecord(PaymentRecord paymentRecord) {
        if (paymentRecord == null || paymentRecord.getId() == null) {
            throw new IllegalArgumentException("PaymentRecord不能为空");
        }

        String keyId = buildPaymentRecordKey(paymentRecord.getId());
        try {
            String json = objectMapper.writeValueAsString(paymentRecord);
            // 存储24小时
            stringRedisTemplate.opsForValue().set(keyId, json, 24, TimeUnit.HOURS);
            log.info("PaymentRecord缓存成功，key: {} ", paymentRecord.getId());
        } catch (JsonProcessingException e) {
            log.error("PaymentRecord序列化失败，key: {} ", paymentRecord.getId(), e);
            throw new RuntimeException("序列化失败", e);
        }
    }

    /**
     * 获取 PaymentRecord 对象
     */
    public PaymentRecord getPaymentRecord(Integer id) {
        if (id == null) {
            return null;
        }

        String key = buildPaymentRecordKey(id);
        String json = stringRedisTemplate.opsForValue().get(key);

        if (json == null || json.trim().isEmpty()) {
            return null;
        }

        try {
            return objectMapper.readValue(json, PaymentRecord.class);
        } catch (JsonProcessingException e) {
            log.error("PaymentRecord反序列化失败，ID: {}, JSON: {}", id, json, e);
            // 删除脏数据
            stringRedisTemplate.delete(key);
            return null;
        }
    }

    /**
     * 删除 PaymentRecord 缓存
     */
    public void deletePaymentRecord(String id) {
        if (id == null) return;
        String key = buildPaymentRecordKey(id);
        stringRedisTemplate.delete(key);
        log.info("PaymentRecord缓存删除，ID: {}", id);
    }

    /**
     * 更新 PaymentRecord 缓存
     */
    public void updatePaymentRecord(PaymentRecord paymentRecord) {
        deletePaymentRecord(paymentRecord.getBizUuid());
        savePaymentRecord(paymentRecord);
    }

    /**
     * 检查缓存是否存在
     */
    public boolean hasPaymentRecord(Integer id) {
        if (id == null) return false;
        String key = buildPaymentRecordKey(id);
        Boolean exists = stringRedisTemplate.hasKey(key);
        return exists != null && exists;
    }

    /**
     * 获取剩余过期时间（秒）
     */
    public Long getPaymentRecordTtl(Integer id) {
        if (id == null) return null;
        String key = buildPaymentRecordKey(id);
        return stringRedisTemplate.getExpire(key, TimeUnit.SECONDS);
    }

    private String buildPaymentRecordKey(Integer id) {
        return PAYMENTRECORD_KEY_PREFIX + id;
    }

    private String buildPaymentRecordKey(String id) {
        return PAYMENTRECORD_KEY_PREFIX + id;
    }
}