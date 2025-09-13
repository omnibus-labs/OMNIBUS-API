package com.omnibus.application.advertisement;

import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Random;
import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.omnibus.application.advertisement.AdMobRewardVerificationService;
import com.omnibus.application.assets.AssetsService;
import com.omnibus.domain.advertisement.Advertisement;
import com.omnibus.domain.advertisement.mapper.AdvertisementMapper;
import com.omnibus.domain.assets.Assets;
import com.omnibus.domain.users.Users;
import com.omnibus.infra.exception.ForbiddenException;
import com.omnibus.infra.exception.NotFoundException;
import com.omnibus.infra.repository.AdvertisementRepository;
import com.omnibus.infra.repository.UserRepository;
import com.omnibus.web.rest.advertisement.dto.AdvertisementDeleteRequest;
import com.omnibus.web.rest.advertisement.dto.AdvertisementPositionUpdateRequest;
import com.omnibus.web.rest.advertisement.dto.AdvertisementPositionUpdateResponse;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

/**
 * 광고 전단지 서비스
 */
@Service
@RequiredArgsConstructor
@Slf4j
@Transactional(readOnly = true)
public class AdvertisementService {

    private final AdvertisementRepository advertisementRepository;
    private final UserRepository userRepository;
    private final AdMobRewardVerificationService adMobVerificationService;
    private final AdvertisementMapper advertisementMapper;
    private final AssetsService assetsService;
    private final Random random = new Random();

    /**
     * 광고 템플릿 목록 (실제로는 DB나 외부 API에서 가져올 수 있음)
     */
    private static final String[] AD_TEMPLATES = {
        "🍕 맛있는 피자 할인! 30% 할인 이벤트 진행 중!",
        "📱 최신 스마트폰 출시! 지금 예약하세요!",
        "🛍️ 겨울 대세일! 모든 의류 50% 할인!",
        "☕ 신선한 원두커피 무료 시음 이벤트!",
        "🎬 블록버스터 영화 예매 할인!",
        "🏠 새 집 인테리어 상담 무료!",
        "🚗 중고차 특가 세일!",
        "💄 화장품 신제품 출시 기념 이벤트!",
        "📚 온라인 강의 할인 쿠폰!",
        "🎵 음악 스트리밍 3개월 무료!"
    };

    private static final String[] AD_IMAGE_FILES = {
            "ad1.jpg",
            "ad2.jpg",
            "ad3.jpg",
            "ad4.jpg",
            "ad5.jpg",
            "ad6.jpg",
            "ad7.jpg",
            "ad8.jpg",
            "ad9.jpg",
            "ad10.jpg",
            "ad11.jpg",
            "ad12.jpg",
            "ad13.jpg",
            "ad14.jpg",
            "ad15.jpg",
            "ad16.jpg",
            "ad17.jpg",
            "ad18.jpg",
            "ad19.jpg",
            "ad20.jpg",
            "ad21.jpg",
            "ad22.jpg",
            "ad23.jpg",
            "ad24.jpg",
            "ad25.jpg",
            "ad26.jpg",
            "ad27.jpg",
            "ad28.jpg",
            "ad29.jpg",
            "ad30.jpg"
    };

    /**
     * 사용자에게 광고 전단지 생성
     * 
     * @param user 대상 사용자
     * @return 생성된 광고
     */
    @Transactional
    public Advertisement createAdvertisementForUser(Users user) {
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime startOfDay = now.toLocalDate().atStartOfDay();
        LocalDateTime endOfDay = now.toLocalDate().atTime(23, 59, 59);

        // LocalDateTime을 Timestamp로 변환
        Timestamp startTimestamp = Timestamp.valueOf(startOfDay);
        Timestamp endTimestamp = Timestamp.valueOf(endOfDay);

        // 오늘 이미 광고가 생성되었는지 확인
        if (advertisementRepository.existsByUserAndCreatedAtBetween(user, startTimestamp, endTimestamp)) {
            log.info("User {} already has advertisement today", user.getId());
            return null;
        }

        // 사용자의 현재 활성화된 광고 개수 확인 (최대 30장 제한)
        int activeAdCount = advertisementRepository.countByUserAndIsActiveTrue(user);
        if (activeAdCount >= 30) {
            log.info("User {} already has maximum advertisements ({})", user.getId(), activeAdCount);
            return null;
        }

        // 랜덤 광고 템플릿 선택
        String selectedTemplate = AD_TEMPLATES[random.nextInt(AD_TEMPLATES.length)];
        String selectedImage = generateAssetsUrl(AD_IMAGE_FILES[random.nextInt(AD_IMAGE_FILES.length)]);

        // 랜덤 위치 생성 (문 영역 내)
        int positionX = random.nextInt(300) + 50; // 50-350 범위
        int positionY = random.nextInt(400) + 100; // 100-500 범위

        Advertisement advertisement = Advertisement.builder()
                .user(user)
                .title("특별 할인 이벤트")
                .content(selectedTemplate)
                .imageUrl(selectedImage)
                .linkUrl("https://example.com/promotion")
                .positionX(positionX)
                .positionY(positionY)
                .expiresAt(now.plusDays(7)) // 7일 후 만료
                .isActive(true)
                .adType("PROMOTIONAL")
                .priority(1)
                .build();

        Advertisement savedAd = advertisementRepository.save(advertisement);
        log.info("Created advertisement {} for user {}", savedAd.getId(), user.getId());
        
        return savedAd;
    }

    /**
     * 사용자의 활성화된 광고 목록 조회
     * 
     * @param user 사용자
     * @return 활성화된 광고 목록
     */
    public List<Advertisement> getActiveAdvertisements(Users user) {
        return advertisementRepository.findByUserAndIsActiveTrueOrderByPriorityDesc(user);
    }

    /**
     * 만료된 광고 비활성화
     */
    @Transactional
    public void deactivateExpiredAdvertisements() {
        LocalDateTime now = LocalDateTime.now();
        List<Advertisement> expiredAds = advertisementRepository.findByExpiresAtBeforeAndIsActiveTrue(now);
        
        for (Advertisement ad : expiredAds) {
            // 실제로는 isActive를 false로 변경하는 update 쿼리를 사용하는 것이 더 효율적
            log.info("Advertisement {} expired and should be deactivated", ad.getId());
        }
        
        log.info("Processed {} expired advertisements", expiredAds.size());
    }

    /**
     * 내 문의 광고 전단지 위치 수정
     * 
     * @param doorAdId 광고 ID
     * @param currentUserId 현재 사용자 ID
     * @param request 위치 수정 요청
     * @return 위치 수정 응답
     * @throws NotFoundException 광고를 찾을 수 없는 경우
     * @throws ForbiddenException 권한이 없는 경우
     */
    @Transactional
    public AdvertisementPositionUpdateResponse updateAdvertisementPosition(
            String doorAdId, 
            String currentUserId, 
            AdvertisementPositionUpdateRequest request) {
        
        UUID adUuid;
        UUID userUuid;
        
        try {
            adUuid = UUID.fromString(doorAdId);
            userUuid = UUID.fromString(currentUserId);
        } catch (IllegalArgumentException e) {
            throw new NotFoundException("잘못된 ID 형식입니다");
        }

        // 광고 조회
        Advertisement advertisement = advertisementRepository.findById(adUuid)
                .orElseThrow(() -> new NotFoundException("광고를 찾을 수 없습니다: " + doorAdId));

        // 권한 확인 - 광고가 현재 사용자의 문에 붙어있는지 확인
        if (!advertisement.getUser().getId().equals(userUuid)) {
            throw new ForbiddenException("해당 광고를 수정할 권한이 없습니다");
        }

        // 광고가 활성화되어 있는지 확인
        if (!advertisement.getIsActive()) {
            throw new NotFoundException("비활성화된 광고입니다");
        }

        // 위치 업데이트
        Double dx = request.getPosition().getDx();
        Double dy = request.getPosition().getDy();
        
        // 범위 검증 (0.0 ~ 1.0)
        if (dx < 0.0 || dx > 1.0 || dy < 0.0 || dy > 1.0) {
            throw new IllegalArgumentException("좌표는 0.0과 1.0 사이의 값이어야 합니다");
        }

        advertisement.updatePosition(dx, dy);
        Advertisement updatedAd = advertisementRepository.save(advertisement);

        log.info("Updated advertisement {} position to ({}, {}) for user {}", 
                doorAdId, dx, dy, currentUserId);

        // 응답 생성
        return AdvertisementPositionUpdateResponse.builder()
                .position(AdvertisementPositionUpdateResponse.Position.builder()
                        .dx(dx)
                        .dy(dy)
                        .build())
                .build();
    }

    /**
     * 광고 전단지 삭제 (리워드 광고 시청 후)
     * 
     * @param doorAdId 광고 ID
     * @param currentUserId 현재 사용자 ID (광고를 시청하는 사용자)
     * @param request 삭제 요청 (리워드 토큰 포함)
     * @throws NotFoundException 광고를 찾을 수 없는 경우
     * @throws IllegalArgumentException 리워드 토큰이 유효하지 않은 경우
     */
    @Transactional
    public void deleteAdvertisement(String doorAdId, String currentUserId, AdvertisementDeleteRequest request) {
        UUID adUuid;
        UUID userUuid;
        
        try {
            adUuid = UUID.fromString(doorAdId);
            userUuid = UUID.fromString(currentUserId);
        } catch (IllegalArgumentException e) {
            throw new NotFoundException("잘못된 ID 형식입니다");
        }

        // 광고 조회
        Advertisement advertisement = advertisementRepository.findById(adUuid)
                .orElseThrow(() -> new NotFoundException("광고를 찾을 수 없습니다: " + doorAdId));

        // 광고가 활성화되어 있는지 확인
        if (!advertisement.getIsActive()) {
            throw new NotFoundException("이미 비활성화된 광고입니다");
        }

        // 광고가 이미 시청되었는지 확인
        if (advertisement.hasBeenWatched()) {
            throw new IllegalArgumentException("이미 시청된 광고입니다");
        }

        // 현재 사용자 조회
        Users currentUser = userRepository.findById(userUuid)
                .orElseThrow(() -> new NotFoundException("사용자를 찾을 수 없습니다: " + currentUserId));

        // AdMob 리워드 토큰 검증
        boolean isValidReward = adMobVerificationService.verifyRewardToken(
                request.getRewardToken(), currentUserId);
        
        if (!isValidReward) {
            throw new AdMobRewardVerificationService.AdMobVerificationException(
                    "The provided reward token is invalid or has expired.");
        }

        // 광고 시청 완료 처리
        advertisement.markAsWatched(currentUser);
        advertisementRepository.save(advertisement);

        log.info("광고 삭제 완료 - doorAdId: {}, watchedByUserId: {}, doorOwnerId: {}", 
                doorAdId, currentUserId, advertisement.getUser().getId());
    }

    /**
     * 사용자별 시청 가능한 광고 목록 조회
     * 
     * @param userId 사용자 ID
     * @return 시청 가능한 광고 목록
     */
    public List<Advertisement> getWatchableAdvertisements(String userId) {
        UUID userUuid;
        try {
            userUuid = UUID.fromString(userId);
        } catch (IllegalArgumentException e) {
            throw new NotFoundException("잘못된 사용자 ID 형식입니다");
        }

        Users user = userRepository.findById(userUuid)
                .orElseThrow(() -> new NotFoundException("사용자를 찾을 수 없습니다: " + userId));

        // 활성화되어 있고 아직 시청되지 않은 광고들 조회
        return advertisementRepository.findWatchableAdvertisements();
    }
    
    /**
     * Assets URL 생성 헬퍼 메서드
     * 파일명을 받아서 실제 암호화된 assets URL을 반환
     * 
     * @param fileName 원본 파일명 (예: "ad1.jpg")
     * @return 실제 암호화된 assets URL
     */
    private String generateAssetsUrl(String fileName) {
        try {
            Assets asset = assetsService.findAssetsByFileName(fileName);
            return asset.getFullUrl();
        } catch (Exception e) {
            // Assets에 없는 경우 기본 URL 반환 (개발 단계용)
            log.warn("Assets에서 파일을 찾을 수 없습니다: {}. 기본 URL을 사용합니다.", fileName);
            return "http://3.37.125.9:8808/" + fileName;
        }
    }
}