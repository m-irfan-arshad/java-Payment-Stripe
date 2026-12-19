package com.irfan.payment.strip.springbootpaymentstripe.services;

import com.irfan.payment.strip.springbootpaymentstripe.dto.PaymentResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;
import tools.jackson.databind.json.JsonMapper;

import java.time.Duration;

@Service
@RequiredArgsConstructor
public class IdempotencyService {

    private final RedisTemplate<String, Object> redisTemplate;
    private static final String IDEMPOTENCY_KEY_PREFIX = "idempotency:";
    private final JsonMapper jsonMapper = JsonMapper.builder().build();

    public void storeResponse(String idempotencyKey, PaymentResponse response, Duration ttl) throws Exception {
        String json  = jsonMapper.writeValueAsString(response);
        String redisKey = IDEMPOTENCY_KEY_PREFIX + idempotencyKey;
        redisTemplate.opsForValue().set(redisKey, json, ttl);
    }

    public PaymentResponse getResponse(String idempotencyKey) throws Exception {
        String redisKey = IDEMPOTENCY_KEY_PREFIX + idempotencyKey;
        Object json = redisTemplate.opsForValue().get(redisKey);
        if (json != null) {
            return jsonMapper.readValue(json.toString(), PaymentResponse.class);
        }
        return null;
    }
    public void storeCheckoutUrl(String key, String checkoutUrl, Duration ttl) {
        redisTemplate.opsForValue().set(IDEMPOTENCY_KEY_PREFIX + key, checkoutUrl, ttl);
    }

    public String getCheckoutUrl(String key) {
        Object val = redisTemplate.opsForValue().get(IDEMPOTENCY_KEY_PREFIX + key);
        return val != null ? val.toString() : null;
    }

}
