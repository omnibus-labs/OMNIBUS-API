package com.omnibus.infrastructure.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableScheduling;

/**
 * 스케줄러 설정
 * 광고 전단지 자동 생성을 위한 스케줄링 기능 활성화
 */
@Configuration
@EnableScheduling
public class SchedulerConfig {
    
}