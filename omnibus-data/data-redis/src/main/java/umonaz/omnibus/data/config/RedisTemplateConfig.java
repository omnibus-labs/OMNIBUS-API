package umonaz.omnibus.data.config;

import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RedisTemplateConfig {

    @Bean
    @ConditionalOnMissingBean( )
    
}
