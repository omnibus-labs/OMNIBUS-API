package com.omnibus.service;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.omnibus.domain.me.User;
import com.omnibus.repository.UserRepository;
import com.omnibus.service.DoorAdvertisementService;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

/**
 * 광고 전단지 스케줄러 서비스
 * 1일 이상 미접속한 사용자에게 자동으로 광고를 생성
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class AdvertisementSchedulerService {

    private final UserRepository userRepository;
    private final AdvertisementService advertisementService;
    private final DoorAdvertisementService doorAdvertisementService;

    /**
     * 매일 오전 9시에 실행
     * 1일 이상 미접속한 사용자에게 광고 전단지 생성
     */
    @Scheduled(cron = "0 0 9 * * *")
    @Transactional
    public void createAdvertisementsForInactiveUsers() {
        log.info("Starting advertisement creation job for inactive users");
        
        LocalDateTime oneDayAgo = LocalDateTime.now().minusDays(1);
        
        try {
            // 1일 이상 미접속한 사용자 조회
            List<User> inactiveUsers = userRepository.findUsersInactiveForDays(oneDayAgo);
            
            log.info("Found {} inactive users", inactiveUsers.size());
            
            int createdCount = 0;
            for (User user : inactiveUsers) {
                try {
                    if (advertisementService.createAdvertisementForUser(user) != null) {
                        // 광고 생성 후 Door의 ads_json 업데이트
                        doorAdvertisementService.updateDoorAdvertisements(user);
                        createdCount++;
                    }
                } catch (Exception e) {
                    log.error("Failed to create advertisement for user {}: {}", user.getId(), e.getMessage());
                }
            }
            
            log.info("Advertisement creation job completed. Created {} advertisements for {} inactive users", 
                    createdCount, inactiveUsers.size());
                    
        } catch (Exception e) {
            log.error("Advertisement creation job failed: {}", e.getMessage(), e);
        }
    }

    /**
     * 매일 자정에 실행
     * 만료된 광고 비활성화
     */
    @Scheduled(cron = "0 0 0 * * *")
    @Transactional
    public void cleanupExpiredAdvertisements() {
        log.info("Starting expired advertisement cleanup job");
        
        try {
            advertisementService.deactivateExpiredAdvertisements();
            log.info("Expired advertisement cleanup job completed");
        } catch (Exception e) {
            log.error("Expired advertisement cleanup job failed: {}", e.getMessage(), e);
        }
    }

    /**
     * 개발/테스트용: 수동으로 광고 생성 작업 실행
     */
    public void runAdvertisementCreationManually() {
        log.info("Manually triggering advertisement creation job");
        createAdvertisementsForInactiveUsers();
    }
}