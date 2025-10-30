package com.omnibus.infrastructure.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestTemplate;

/**
 * Web 관련 설정
 */
@Configuration
public class WebConfig {

    /**
     * RestTemplate Bean 등록
     * HTTP 클라이언트로 외부 API 호출 시 사용
     * 
     * @return RestTemplate 인스턴스
     */
    @Bean
    public RestTemplate restTemplate() {
        return new RestTemplate();
    }
}