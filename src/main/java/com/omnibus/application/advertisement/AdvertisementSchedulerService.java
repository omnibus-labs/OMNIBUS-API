package com.omnibus.application.advertisement;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.omnibus.application.door.DoorAdvertisementService;
import com.omnibus.domain.users.Users;
import com.omnibus.infra.repository.UserRepository;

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
    
    @Value("${scheduler.advertisement.batch-size:100}")
    private int batchSize;
    
    @Value("${scheduler.advertisement.max-retry-count:3}")
    private int maxRetryCount;

    /**
     * 매일 오전 9시에 실행
     * 1일 이상 미접속한 사용자에게 광고 전단지 생성
     */
    @Scheduled(cron = "0 0 9 * * *")
    public void createAdvertisementsForInactiveUsers() {
        log.info("비활성 사용자 광고 생성 작업을 시작합니다");
        
        LocalDateTime oneDayAgo = LocalDateTime.now().minusDays(1);
        
        try {
            int totalCreatedCount = 0;
            int totalProcessedUsers = 0;
            int totalFailedUsers = 0;
            int pageNumber = 0;
            Page<Users> inactiveUsersPage = null;
            
            do {
                Pageable pageable = PageRequest.of(pageNumber, batchSize);
                
                try {
                    inactiveUsersPage = userRepository.findUsersInactiveForDays(oneDayAgo, pageable);
                    
                    if (inactiveUsersPage.hasContent()) {
                        log.info("배치 {} 처리 중: {} 명 사용자 (전체: {} 명, 배치 크기: {})", 
                                pageNumber + 1, inactiveUsersPage.getNumberOfElements(), 
                                inactiveUsersPage.getTotalElements(), batchSize);
                        
                        BatchResult batchResult = processBatch(inactiveUsersPage.getContent());
                        totalCreatedCount += batchResult.createdCount;
                        totalFailedUsers += batchResult.failedCount;
                        totalProcessedUsers += inactiveUsersPage.getNumberOfElements();
                        
                        log.info("배치 {} 완료: 광고 {} 개 생성, {} 명 실패, 총 {} 명 처리", 
                                pageNumber + 1, batchResult.createdCount, batchResult.failedCount, 
                                inactiveUsersPage.getNumberOfElements());
                        
                        if (batchResult.failedCount > 0) {
                            log.warn("배치 {} 에서 {} 명 중 {} 명 처리 실패", 
                                    pageNumber + 1, inactiveUsersPage.getNumberOfElements(), batchResult.failedCount);
                        }
                    }
                    
                } catch (Exception e) {
                    log.error("배치 {} 처리 실패: {}. 다음 배치로 건너뜁니다.", pageNumber + 1, e.getMessage(), e);
                    totalFailedUsers += batchSize; // 전체 배치 실패로 간주
                }
                
                pageNumber++;
                
            } while (inactiveUsersPage != null && inactiveUsersPage.hasNext());
            
            log.info("광고 생성 작업 완료. 총 {} 개 광고 생성, {} 명 처리, {} 명 실패", 
                    totalCreatedCount, totalProcessedUsers, totalFailedUsers);
            
            if (totalFailedUsers > 0) {
                log.warn("작업이 {} 명의 실패와 함께 완료되었습니다. 위의 개별 에러 로그를 확인하세요.", totalFailedUsers);
            }
                    
        } catch (Exception e) {
            log.error("광고 생성 작업에서 치명적 오류 발생. 작업이 예기치 않게 종료됨: {}", e.getMessage(), e);
            throw e; // 크리티컬 에러는 상위로 전파
        }
    }
    
    @Transactional
    private BatchResult processBatch(List<Users> users) {
        int createdCount = 0;
        int failedCount = 0;
        
        for (Users user : users) {
            try {
                if (advertisementService.createAdvertisementForUser(user) != null) {
                    // 광고 생성 후 Door의 ads_json 업데이트
                    doorAdvertisementService.updateDoorAdvertisements(user);
                    createdCount++;
                    log.debug("사용자 {} 광고 생성 성공", user.getId());
                } else {
                    log.warn("사용자 {} 광고 생성 결과가 null입니다 (오늘 이미 생성되었을 가능성)", user.getId());
                }
            } catch (Exception e) {
                failedCount++;
                log.error("사용자 {} 광고 생성 실패: {} - {}", 
                         user.getId(), e.getClass().getSimpleName(), e.getMessage());
                
                // 스택 트레이스는 DEBUG 레벨에서만 출력
                if (log.isDebugEnabled()) {
                    log.debug("사용자 {} 실패 상세 스택 트레이스:", user.getId(), e);
                }
            }
        }
        
        return new BatchResult(createdCount, failedCount);
    }
    
    private static class BatchResult {
        final int createdCount;
        final int failedCount;
        
        BatchResult(int createdCount, int failedCount) {
            this.createdCount = createdCount;
            this.failedCount = failedCount;
        }
    }

    /**
     * 매일 자정에 실행
     * 만료된 광고 비활성화
     */
    @Scheduled(cron = "0 0 0 * * *")
    @Transactional
    public void cleanupExpiredAdvertisements() {
        log.info("만료된 광고 정리 작업을 시작합니다");
        
        try {
            long startTime = System.currentTimeMillis();
            advertisementService.deactivateExpiredAdvertisements();
            long endTime = System.currentTimeMillis();
            
            log.info("만료된 광고 정리 작업이 {} ms 만에 성공적으로 완료되었습니다", endTime - startTime);
            
        } catch (Exception e) {
            log.error("만료된 광고 정리 작업 실패: {} - {}", 
                     e.getClass().getSimpleName(), e.getMessage(), e);
            throw e; // 크리티컬 에러는 상위로 전파
        }
    }

    /**
     * 개발/테스트용: 수동으로 광고 생성 작업 실행
     */
    public void runAdvertisementCreationManually() {
        log.info("관리자/개발자가 광고 생성 작업을 수동으로 실행합니다");
        try {
            createAdvertisementsForInactiveUsers();
            log.info("수동 광고 생성 작업이 성공적으로 완료되었습니다");
        } catch (Exception e) {
            log.error("수동 광고 생성 작업 실패: {} - {}", 
                     e.getClass().getSimpleName(), e.getMessage(), e);
            throw e;
        }
    }
}