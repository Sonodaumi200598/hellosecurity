package example.hellosecurity.config;

import com.fasterxml.jackson.annotation.JsonAutoDetect;
import com.fasterxml.jackson.annotation.PropertyAccessor;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.jsontype.impl.LaissezFaireSubTypeValidator;
import com.fasterxml.jackson.databind.ObjectMapper.DefaultTyping;
import com.fasterxml.jackson.annotation.JsonTypeInfo.As;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.redis.connection.RedisConnectionFactory;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.serializer.Jackson2JsonRedisSerializer;
import org.springframework.data.redis.serializer.StringRedisSerializer;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;

@Configuration
public class RedisConfig {

    /**
     * This is a mix-in class to tell Jackson how to handle GrantedAuthority.
     * It marks the class for serialization without needing a direct annotation.
     */
    private abstract static class GrantedAuthorityMixin implements GrantedAuthority {}

    @Bean
    public RedisTemplate<String, Object> redisTemplate(RedisConnectionFactory redisConnectionFactory) {
        // 创建 RedisTemplate 实例
        RedisTemplate<String, Object> redisTemplate = new RedisTemplate<>();
        // 关联 RedisConnectionFactory
        redisTemplate.setConnectionFactory(redisConnectionFactory);

        // 创建 Jackson 序列化器
        Jackson2JsonRedisSerializer<Object> jackson2JsonRedisSerializer = new Jackson2JsonRedisSerializer<>(Object.class);

        // 配置 ObjectMapper
        ObjectMapper om = new ObjectMapper();
        // 允许访问所有属性，包括私有字段
        om.setVisibility(PropertyAccessor.ALL, JsonAutoDetect.Visibility.ANY);

        // 关键修复：显式地将类型处理模式设置为 As.PROPERTY
        om.activateDefaultTyping(LaissezFaireSubTypeValidator.instance, DefaultTyping.NON_FINAL, As.PROPERTY);

        // 将自定义的 mix-in 类注册到 ObjectMapper，以确保正确序列化GrantedAuthority
        om.addMixIn(GrantedAuthority.class, GrantedAuthorityMixin.class);
        om.addMixIn(SimpleGrantedAuthority.class, GrantedAuthorityMixin.class);

        jackson2JsonRedisSerializer.setObjectMapper(om);

        // 配置 key 和 value 的序列化器
        StringRedisSerializer stringRedisSerializer = new StringRedisSerializer();

        // 设置 key 的序列化器
        redisTemplate.setKeySerializer(stringRedisSerializer);
        // 设置 value 的序列化器，用于存储对象
        redisTemplate.setValueSerializer(jackson2JsonRedisSerializer);
        // 设置 hash key 的序列化器
        redisTemplate.setHashKeySerializer(stringRedisSerializer);
        // 设置 hash value 的序列化器，用于存储哈希对象中的值
        redisTemplate.setHashValueSerializer(jackson2JsonRedisSerializer);

        // 调用 afterPropertiesSet 来确保所有属性都已设置完毕
        redisTemplate.afterPropertiesSet();

        return redisTemplate;
    }
}
