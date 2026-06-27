package com.sansaweigh.client;

import com.sansaweigh.domain.ScaleSpecification;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.core.ValueOperations;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.client.ResourceAccessException;

import java.util.concurrent.TimeUnit;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ExternalScaleClientTest {

    @Mock
    private RestTemplate restTemplate;

    @Mock
    private RedisTemplate<String, ScaleSpecification> redisTemplate;

    @Mock
    private ValueOperations<String, ScaleSpecification> valueOperations;

    private ExternalScaleClient client;

    private ScaleSpecification testSpec;

    @BeforeEach
    void setUp() {
        client = new ExternalScaleClient(restTemplate, redisTemplate);
        ReflectionTestUtils.setField(client, "baseUrl", "http://localhost:8081/api/scales");

        testSpec = ScaleSpecification.builder()
                .id("101")
                .name("Balanza Central Sur")
                .brand("SansaScale-Pro")
                .maxCapacity(150.0)
                .precision(0.01)
                .lastCalibrationOffset(-0.05)
                .build();
    }

    @Test
    void getScaleSpecification_success_shouldCacheAndReturn() {
        when(restTemplate.getForObject("http://localhost:8081/api/scales/101", ScaleSpecification.class))
                .thenReturn(testSpec);
        when(redisTemplate.opsForValue()).thenReturn(valueOperations);

        ScaleSpecification result = client.getScaleSpecification("101");

        assertThat(result).isEqualTo(testSpec);
        verify(valueOperations).set("scale:101", testSpec, 120, TimeUnit.SECONDS);
    }

    @Test
    void getScaleSpecification_nullResponse_shouldNotCache() {
        when(restTemplate.getForObject("http://localhost:8081/api/scales/101", ScaleSpecification.class))
                .thenReturn(null);

        ScaleSpecification result = client.getScaleSpecification("101");

        assertThat(result).isNull();
        verify(redisTemplate, never()).opsForValue();
    }

    @Test
    void fallback_cachedExists_shouldReturnCached() throws Exception {
        when(redisTemplate.opsForValue()).thenReturn(valueOperations);
        when(valueOperations.get("scale:101")).thenReturn(testSpec);

        java.lang.reflect.Method fallbackMethod = ExternalScaleClient.class
                .getDeclaredMethod("fallback", String.class, Exception.class);
        fallbackMethod.setAccessible(true);

        ScaleSpecification result = (ScaleSpecification) fallbackMethod.invoke(
                client, "101", new ResourceAccessException("Connection refused"));

        assertThat(result).isEqualTo(testSpec);
    }

    @Test
    void fallback_noCache_shouldReturnDefaultFromRedis() throws Exception {
        ScaleSpecification defaultSpec = ScaleSpecification.builder()
                .id("-1").name("Default").brand("Unknown")
                .maxCapacity(1000.0).precision(0.1).lastCalibrationOffset(0.0)
                .build();

        when(redisTemplate.opsForValue()).thenReturn(valueOperations);
        when(valueOperations.get("scale:101")).thenReturn(null);
        when(valueOperations.get("scale:-1")).thenReturn(defaultSpec);

        java.lang.reflect.Method fallbackMethod = ExternalScaleClient.class
                .getDeclaredMethod("fallback", String.class, Exception.class);
        fallbackMethod.setAccessible(true);

        ScaleSpecification result = (ScaleSpecification) fallbackMethod.invoke(
                client, "101", new ResourceAccessException("Connection refused"));

        assertThat(result).isEqualTo(defaultSpec);
    }

    @Test
    void fallback_noCacheNoDefault_shouldReturnHardcoded() throws Exception {
        when(redisTemplate.opsForValue()).thenReturn(valueOperations);
        when(valueOperations.get("scale:101")).thenReturn(null);
        when(valueOperations.get("scale:-1")).thenReturn(null);

        java.lang.reflect.Method fallbackMethod = ExternalScaleClient.class
                .getDeclaredMethod("fallback", String.class, Exception.class);
        fallbackMethod.setAccessible(true);

        ScaleSpecification result = (ScaleSpecification) fallbackMethod.invoke(
                client, "101", new ResourceAccessException("Connection refused"));

        assertThat(result.getId()).isEqualTo("-1");
        assertThat(result.getName()).isEqualTo("Default");
        assertThat(result.getMaxCapacity()).isEqualTo(1000.0);
    }
}
