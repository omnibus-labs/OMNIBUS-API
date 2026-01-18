package umonaz.omnibus.data.config.blocking;

import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Import;
import org.springframework.context.annotation.Profile;
import org.springframework.data.redis.connection.RedisConnectionFactory;
import org.springframework.data.redis.connection.RedisStandaloneConfiguration;
import org.springframework.data.redis.connection.lettuce.LettuceClientConfiguration;
import org.springframework.data.redis.connection.lettuce.LettuceConnectionFactory;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.serializer.GenericJackson2JsonRedisSerializer;
import org.springframework.data.redis.serializer.RedisSerializationContext;
import org.springframework.data.redis.serializer.StringRedisSerializer;
import io.lettuce.core.ClientOptions;
import lombok.extern.slf4j.Slf4j;
import umonaz.omnibus.data.config.RedisPropertiesConfig;
import umonaz.omnibus.data.properties.RedisProperties;


@Configuration
@Import( RedisPropertiesConfig.class )
@Profile("blocking")
@Slf4j
public class RedisConfig {

    @Bean
    @ConditionalOnMissingBean( RedisConnectionFactory.class)
    RedisConnectionFactory redisConnectionFactory( final RedisProperties redisProperties) {
        RedisStandaloneConfiguration configuration = new RedisStandaloneConfiguration();
        configuration.setHostName( redisProperties.host() );
        configuration.setPort( redisProperties.port() );
        configuration.setUsername( redisProperties.userName() );
        configuration.setPassword( redisProperties.password() );

        log.info("[API: Redis 연결 설정이 되어있지 않습니다. 로컬로 진행합니다]");
        log.info("[API: Redis 정보] username: {}, url: {}", redisProperties.userName(), redisProperties.host() );

        LettuceClientConfiguration clientConfiguration = LettuceClientConfiguration.builder()
                                                                                   .clientOptions( 
                                                                                        ClientOptions.builder()
                                                                                                     .autoReconnect(true)
                                                                                                     .build() 
                                                                                    )
                                                                                   .build();
        return new LettuceConnectionFactory(configuration, clientConfiguration);
    }

    @Bean
    @ConditionalOnMissingBean( RedisTemplate.class )
    RedisTemplate<String, Object> redisTemplate( final RedisConnectionFactory redisConnectionFactory, final RedisSerializationContext<String,Object> redisSerializationContext ) {
        RedisTemplate<String, Object> template = new RedisTemplate<>();
        template.setConnectionFactory( redisConnectionFactory );
        template.setKeySerializer( new StringRedisSerializer() );
        template.setValueSerializer( new GenericJackson2JsonRedisSerializer() );
        template.setHashKeySerializer( new StringRedisSerializer() );
        template.setHashValueSerializer( new GenericJackson2JsonRedisSerializer() );
        return template;
    }
}
