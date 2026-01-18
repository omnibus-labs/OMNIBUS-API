package umonaz.omnibus.data.config;

import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Configuration;
import umonaz.omnibus.data.properties.RedisProperties;

@Configuration
@EnableConfigurationProperties(RedisProperties.class)
public record RedisPropertiesConfig() {} 
