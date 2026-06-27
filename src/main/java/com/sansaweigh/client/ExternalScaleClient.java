package com.sansaweigh.client;

import com.sansaweigh.domain.ScaleSpecification;
import io.github.resilience4j.retry.annotation.Retry;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.concurrent.TimeUnit;

@Service
public class ExternalScaleClient {

    private final RestTemplate restTemplate;
    private final RedisTemplate<String, ScaleSpecification> redisTemplate;

    @Value("${external.scale.base-url}")
    private String baseUrl;

    private static final long CACHE_TTL = 120;
    private static final String CACHE_PREFIX = "scale:";

    public ExternalScaleClient(RestTemplate restTemplate, RedisTemplate<String, ScaleSpecification> redisTemplate) {
        this.restTemplate = restTemplate;
        this.redisTemplate = redisTemplate;
    }

    @Retry(name = "externalScale", fallbackMethod = "fallback")
    public ScaleSpecification getScaleSpecification(String scaleId) {
        ScaleSpecification spec = restTemplate.getForObject(baseUrl + "/" + scaleId, ScaleSpecification.class);
        if (spec != null) {
            redisTemplate.opsForValue().set(CACHE_PREFIX + scaleId, spec, CACHE_TTL, TimeUnit.SECONDS);
        }
        return spec;
    }

    private ScaleSpecification fallback(String scaleId, Exception ex) {
        ScaleSpecification cached = redisTemplate.opsForValue().get(CACHE_PREFIX + scaleId);
        if (cached != null) {
            return cached;
        }
        ScaleSpecification defaultSpec = redisTemplate.opsForValue().get(CACHE_PREFIX + "-1");
        if (defaultSpec != null) {
            return defaultSpec;
        }
        return ScaleSpecification.builder()
                .id("-1")
                .name("Default")
                .brand("Unknown")
                .maxCapacity(1000.0)
                .precision(0.1)
                .lastCalibrationOffset(0.0)
                .build();
    }
}
