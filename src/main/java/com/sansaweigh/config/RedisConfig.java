package com.sansaweigh.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.redis.connection.RedisConnectionFactory;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.serializer.GenericJackson2JsonRedisSerializer;
import org.springframework.data.redis.serializer.StringRedisSerializer;
import com.sansaweigh.domain.ScaleSpecification;

@Configuration
public class RedisConfig {
    @Bean
    public RedisTemplate<String, ScaleSpecification> scaleRedisTemplate(RedisConnectionFactory factory) {
        RedisTemplate<String, ScaleSpecification> template = new RedisTemplate<>();
        template.setConnectionFactory(factory);
        template.setKeySerializer(new StringRedisSerializer());
        template.setValueSerializer(new GenericJackson2JsonRedisSerializer());
        return template;
    }
}
