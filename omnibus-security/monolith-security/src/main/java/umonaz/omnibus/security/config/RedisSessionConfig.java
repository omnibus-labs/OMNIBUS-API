package umonaz.omnibus.security.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.session.data.redis.config.annotation.web.http.EnableRedisHttpSession;
import org.springframework.session.web.http.CompositeHttpSessionIdResolver;
import org.springframework.session.web.http.CookieHttpSessionIdResolver;
import org.springframework.session.web.http.HeaderHttpSessionIdResolver;
import org.springframework.session.web.http.HttpSessionIdResolver;


@Configuration
@EnableRedisHttpSession( maxInactiveIntervalInSeconds = 180 )
public class RedisSessionConfig {

    @Bean
    HttpSessionIdResolver httpSessionIdResolver(){
        return new CompositeHttpSessionIdResolver(
                HeaderHttpSessionIdResolver.xAuthToken(),
                new CookieHttpSessionIdResolver()
        );
    }

}
