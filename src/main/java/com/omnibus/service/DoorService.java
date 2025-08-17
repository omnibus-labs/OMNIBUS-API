package com.omnibus.service;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.omnibus.domain.Door;
import com.omnibus.dto.door.DoorDetailResponse;
import com.omnibus.exception.NotFoundException;
import com.omnibus.repository.DoorRepository;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

/**
 * 문 관련 비즈니스 로직을 처리하는 서비스
 * 문 상세 정보 조회 등을 담당
 */
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
@Slf4j
public class DoorService {
    
    private final DoorRepository doorRepository;
    private final ObjectMapper objectMapper;
    
    /**
     * 사용자별 문 상세 정보 조회
     * 특정 사용자의 문에 대한 모든 상세 정보를 반환
     * 
     * @param userId 조회할 문 주인의 사용자 ID
     * @return 문 상세 정보
     * @throws NotFoundException 해당 사용자의 문이 없는 경우
     */
    public DoorDetailResponse getDoorDetailByUserId(String userId) {
        UUID userUuid;
        try {
            userUuid = UUID.fromString(userId);
        } catch (IllegalArgumentException e) {
            throw new NotFoundException("잘못된 사용자 ID 형식입니다: " + userId);
        }
        
        Door door = doorRepository.findByUserId(userUuid);
        if (door == null) {
            throw new NotFoundException("해당 사용자의 문을 찾을 수 없습니다: " + userId);
        }
        
        return convertToDoorDetailResponse(door);
    }
    
    /**
     * Door 엔티티를 DoorDetailResponse DTO로 변환
     * 
     * @param door Door 엔티티
     * @return DoorDetailResponse DTO
     */
    private DoorDetailResponse convertToDoorDetailResponse(Door door) {
        return DoorDetailResponse.builder()
                .userId(door.getUser().getId().toString())
                .userName(door.getUser().getName())
                .userCode(door.getUser().getPublicIdentifier())
                .profileImageUrl(door.getUser().getProfileImageUrl())
                .color(door.getColor())
                .patternId(door.getPattern() != null ? door.getPattern().getId().toString() : null)
                .handleId(door.getHandle() != null ? door.getHandle().getId().toString() : null)
                .doodles(parseDoodles(door.getDoodlesJson()))
                .postits(parsePostits(door.getPostitsJson()))
                .ads(parseAds(door.getAdsJson()))
                .build();
    }
    
    /**
     * JSON 문자열을 낙서 정보 리스트로 파싱
     * 
     * @param doodlesJson JSON 문자열
     * @return 낙서 정보 리스트
     */
    private List<DoorDetailResponse.DoodleInfo> parseDoodles(String doodlesJson) {
        if (doodlesJson == null || doodlesJson.trim().isEmpty()) {
            return new ArrayList<>();
        }
        
        try {
            List<DoodleData> doodleDataList = objectMapper.readValue(
                doodlesJson, 
                new TypeReference<List<DoodleData>>() {}
            );
            
            return doodleDataList.stream()
                    .map(data -> DoorDetailResponse.DoodleInfo.builder()
                            .authorUserId(data.getAuthorUserId())
                            .path(data.getPath())
                            .build())
                    .toList();
        } catch (Exception e) {
            log.warn("낙서 JSON 파싱 실패: {}", e.getMessage());
            return new ArrayList<>();
        }
    }
    
    /**
     * JSON 문자열을 포스트잇 정보 리스트로 파싱
     * 
     * @param postitsJson JSON 문자열
     * @return 포스트잇 정보 리스트
     */
    private List<DoorDetailResponse.PostitInfo> parsePostits(String postitsJson) {
        if (postitsJson == null || postitsJson.trim().isEmpty()) {
            return new ArrayList<>();
        }
        
        try {
            List<PostitData> postitDataList = objectMapper.readValue(
                postitsJson, 
                new TypeReference<List<PostitData>>() {}
            );
            
            return postitDataList.stream()
                    .map(data -> DoorDetailResponse.PostitInfo.builder()
                            .id(data.getId())
                            .authorUserName(data.getAuthorUserName())
                            .message(data.getMessage())
                            .authorUserProfileImageUrl(data.getAuthorUserProfileImageUrl())
                            .build())
                    .toList();
        } catch (Exception e) {
            log.warn("포스트잇 JSON 파싱 실패: {}", e.getMessage());
            return new ArrayList<>();
        }
    }
    
    /**
     * JSON 문자열을 광고 정보 리스트로 파싱
     * 
     * @param adsJson JSON 문자열
     * @return 광고 정보 리스트
     */
    private List<DoorDetailResponse.AdInfo> parseAds(String adsJson) {
        if (adsJson == null || adsJson.trim().isEmpty()) {
            return new ArrayList<>();
        }
        
        try {
            List<AdData> adDataList = objectMapper.readValue(
                adsJson, 
                new TypeReference<List<AdData>>() {}
            );
            
            return adDataList.stream()
                    .map(data -> DoorDetailResponse.AdInfo.builder()
                            .id(data.getId())
                            .imageUrl(data.getImageUrl())
                            .build())
                    .toList();
        } catch (Exception e) {
            log.warn("광고 JSON 파싱 실패: {}", e.getMessage());
            return new ArrayList<>();
        }
    }
    
    /**
     * JSON 파싱용 낙서 데이터 클래스
     */
    private static class DoodleData {
        private String authorUserId;
        private Object path;
        
        public String getAuthorUserId() { return authorUserId; }
        public Object getPath() { return path; }
        public void setAuthorUserId(String authorUserId) { this.authorUserId = authorUserId; }
        public void setPath(Object path) { this.path = path; }
    }
    
    /**
     * JSON 파싱용 포스트잇 데이터 클래스
     */
    private static class PostitData {
        private String id;
        private String authorUserName;
        private String message;
        private String authorUserProfileImageUrl;
        
        public String getId() { return id; }
        public String getAuthorUserName() { return authorUserName; }
        public String getMessage() { return message; }
        public String getAuthorUserProfileImageUrl() { return authorUserProfileImageUrl; }
        public void setId(String id) { this.id = id; }
        public void setAuthorUserName(String authorUserName) { this.authorUserName = authorUserName; }
        public void setMessage(String message) { this.message = message; }
        public void setAuthorUserProfileImageUrl(String authorUserProfileImageUrl) { this.authorUserProfileImageUrl = authorUserProfileImageUrl; }
    }
    
    /**
     * JSON 파싱용 광고 데이터 클래스
     */
    private static class AdData {
        private String id;
        private String imageUrl;
        
        public String getId() { return id; }
        public String getImageUrl() { return imageUrl; }
        public void setId(String id) { this.id = id; }
        public void setImageUrl(String imageUrl) { this.imageUrl = imageUrl; }
    }
}