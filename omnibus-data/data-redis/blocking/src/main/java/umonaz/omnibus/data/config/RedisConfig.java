package umonaz.omnibus.data.config;

import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Import;
import org.springframework.data.redis.connection.RedisStandaloneConfiguration;
import org.springframework.data.redis.connection.lettuce.LettuceClientConfiguration;
import org.springframework.data.redis.connection.lettuce.LettuceConnectionFactory;
import io.lettuce.core.ClientOptions;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.RedisKeyValueAdapter;
import org.springframework.data.redis.repository.configuration.EnableRedisRepositories;
import umonaz.omnibus.data.properties.RedisProperties;

@Configuration
@Import( RedisPropertiesConfig.class )
@RequiredArgsConstructor
@Slf4j
public class RedisConfig {

    private final RedisProperties redisProperties;

    @Bean
    @ConditionalOnMissingBean( LettuceConnectionFactory.class)
    LettuceConnectionFactory redisConnectionFactory( ) {
        RedisStandaloneConfiguration configuration = new RedisStandaloneConfiguration();
        configuration.setHostName( redisProperties.host() );
        configuration.setPort( redisProperties.port() );
        configuration.setUsername( redisProperties.userName() );
        configuration.setPassword( redisProperties.password() );
        
        log.info("[Redis 연결 설정이 되어있지 않습니다. 로컬로 진행합니다]");
        log.info("[Redis 정보] username: {}, url: {}", redisProperties.userName(), redisProperties.host() );

        LettuceClientConfiguration clientConfiguration = LettuceClientConfiguration.builder()
                                                                                   .clientOptions( 
                                                                                        ClientOptions.builder()
                                                                                                     .autoReconnect(true)
                                                                                                     .build() 
                                                                                    )
                                                                                   .build();
        return new LettuceConnectionFactory(configuration, clientConfiguration);
    }
}
