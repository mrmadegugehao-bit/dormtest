package com.company.housing.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.redis.connection.RedisConnectionFactory;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.serializer.GenericJackson2JsonRedisSerializer;
import org.springframework.data.redis.serializer.StringRedisSerializer;

/**
 * Redis 設定
 * <p>
 * RedisTemplate のシリアライズ方式を設定し、
 * キーは文字列、値は JSON 形式で保存する。
 *
 * @author Housing Team
 * @date 2026-06-06
 */
@Configuration
public class RedisConfig {

    /**
     * RedisTemplate Bean 定義
     * <p>
     * キー: StringRedisSerializer
     * 値: GenericJackson2JsonRedisSerializer（JSON シリアライズ）
     */
    @Bean
    public RedisTemplate<String, Object> redisTemplate(RedisConnectionFactory factory) {
        RedisTemplate<String, Object> template = new RedisTemplate<>();
        template.setConnectionFactory(factory);

        // キーのシリアライズ方式
        StringRedisSerializer stringSerializer = new StringRedisSerializer();
        template.setKeySerializer(stringSerializer);
        template.setHashKeySerializer(stringSerializer);

        // 値のシリアライズ方式（JSON）
        GenericJackson2JsonRedisSerializer jsonSerializer = new GenericJackson2JsonRedisSerializer();
        template.setValueSerializer(jsonSerializer);
        template.setHashValueSerializer(jsonSerializer);

        template.afterPropertiesSet();
        return template;
    }
}
