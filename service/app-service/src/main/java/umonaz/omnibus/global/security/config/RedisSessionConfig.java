package umonaz.omnibus.global.security.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.session.data.redis.config.annotation.web.http.EnableRedisHttpSession;
import org.springframework.session.web.http.CompositeHttpSessionIdResolver;
import org.springframework.session.web.http.CookieHttpSessionIdResolver;
import org.springframework.session.web.http.HeaderHttpSessionIdResolver;
import org.springframework.session.web.http.HttpSessionIdResolver;

/** 세션은 마지막 요청 뒤 60분 동안 유효하다 */
@Configuration
@EnableRedisHttpSession(maxInactiveIntervalInSeconds = 3600)
public class RedisSessionConfig {

    @Bean
    HttpSessionIdResolver httpSessionIdResolver() {
        return new CompositeHttpSessionIdResolver(
                HeaderHttpSessionIdResolver.xAuthToken(), new CookieHttpSessionIdResolver());
    }
}
