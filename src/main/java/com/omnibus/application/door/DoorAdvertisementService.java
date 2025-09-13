package com.omnibus.application.door;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.omnibus.domain.advertisement.Advertisement;
import com.omnibus.domain.door.Door;
import com.omnibus.domain.users.Users;
import com.omnibus.infra.repository.AdvertisementRepository;
import com.omnibus.infra.repository.DoorRepository;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

/**
 * 문과 광고 전단지 연동 서비스
 * Door의 ads_json 필드를 Advertisement 엔티티와 동기화
 */
@Service
@RequiredArgsConstructor
@Slf4j
@Transactional(readOnly = true)
public class DoorAdvertisementService {

    private final DoorRepository doorRepository;
    private final AdvertisementRepository advertisementRepository;
    private final ObjectMapper objectMapper;

    /**
     * 사용자의 문에 활성화된 광고들을 JSON으로 업데이트
     * 
     * @param user 사용자
     */
    @Transactional
    public void updateDoorAdvertisements(Users user) {
        try {
            // 사용자의 문 조회
            Door door = doorRepository.findByUser(user)
                    .orElseThrow(() -> new RuntimeException("Door not found for user: " + user.getId()));

            // 활성화된 광고 목록 조회
            List<Advertisement> activeAds = advertisementRepository.findByUserAndIsActiveTrueOrderByPriorityDesc(user);

            // 광고 정보를 JSON 형태로 변환
            String adsJson = convertAdvertisementsToJson(activeAds);

            // Door의 ads_json 필드 업데이트
            door.updateAdsJson(adsJson);
            doorRepository.save(door);

            log.info("Updated {} advertisements for user {}'s door", activeAds.size(), user.getId());

        } catch (Exception e) {
            log.error("Failed to update door advertisements for user {}: {}", user.getId(), e.getMessage(), e);
        }
    }

    /**
     * 광고 목록을 JSON 문자열로 변환
     * 
     * @param advertisements 광고 목록
     * @return JSON 문자열
     */
    private String convertAdvertisementsToJson(List<Advertisement> advertisements) {
        if (advertisements == null || advertisements.isEmpty()) {
            return "[]";
        }

        try {
            // 광고 정보를 간단한 DTO 형태로 변환
            List<AdJsonDto> adDtos = advertisements.stream()
                    .map(ad -> AdJsonDto.builder()
                            .id(ad.getId().toString())
                            .adImageId(ad.getImageUrl()) // 이미지 URL을 adImageId로 사용
                            .imageUrl(ad.getImageUrl())
                            .linkUrl(ad.getLinkUrl())
                            .positionX(ad.getPositionX())
                            .positionY(ad.getPositionY())
                            .build())
                    .toList();

            return objectMapper.writeValueAsString(adDtos);

        } catch (JsonProcessingException e) {
            log.error("Failed to convert advertisements to JSON: {}", e.getMessage());
            return "[]";
        }
    }

    /**
     * 광고 JSON DTO
     */
    @lombok.Builder
    @lombok.Getter
    private static class AdJsonDto {
        private String id;
        private String adImageId;
        private String imageUrl;
        private String linkUrl;
        private Integer positionX;
        private Integer positionY;
    }
}