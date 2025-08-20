package com.omnibus.service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.omnibus.domain.Advertisement;
import com.omnibus.domain.Door;
import com.omnibus.domain.DoorHandle;
import com.omnibus.domain.DoorPattern;
import com.omnibus.dto.door.DecorationItemsResponse;
import com.omnibus.dto.door.DoorDecorationUpdateRequest;
import com.omnibus.dto.door.DoorDetailResponse;
import com.omnibus.dto.doodle.DoodleResponseInfo;
import com.omnibus.dto.doodle.DoodleCoordinate;
import com.omnibus.exception.NotFoundException;
import com.omnibus.repository.AdvertisementRepository;
import com.omnibus.repository.DoorHandleRepository;
import com.omnibus.repository.DoorPatternRepository;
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
    private final DoorPatternRepository doorPatternRepository;
    private final DoorHandleRepository doorHandleRepository;
    private final AdvertisementRepository advertisementRepository;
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
     * 내 문 정보 조회
     * 현재 로그인한 사용자의 문에 대한 모든 정보를 반환
     * 
     * @param currentUserId 현재 로그인한 사용자 ID
     * @return 내 문 상세 정보
     * @throws NotFoundException 해당 사용자의 문이 없는 경우
     */
    public DoorDetailResponse getMyDoorDetail(String currentUserId) {
        // 현재 사용자의 문 조회 (기존 메서드 재사용)
        return getDoorDetailByUserId(currentUserId);
    }
    
    /**
     * 문 꾸미기 아이템 목록 조회
     * 문 꾸미기 UI에 필요한 모든 선택 가능 아이템(패턴, 손잡이 등)의 목록을 조회
     * 
     * @return 꾸미기 아이템 목록
     */
    public DecorationItemsResponse getDecorationItems() {
        // 활성화된 패턴 목록 조회
        List<DoorPattern> activePatterns = doorPatternRepository.findActivePatterns();
        List<DecorationItemsResponse.PatternItem> patternItems = activePatterns.stream()
                .map(this::convertToPatternItem)
                .toList();
        
        // 활성화된 손잡이 목록 조회
        List<DoorHandle> activeHandles = doorHandleRepository.findActiveHandles();
        List<DecorationItemsResponse.HandleItem> handleItems = activeHandles.stream()
                .map(this::convertToHandleItem)
                .toList();
        
        return DecorationItemsResponse.builder()
                .patterns(patternItems)
                .handles(handleItems)
                .build();
    }
    
    /**
     * 내 문 꾸미기 수정
     * 현재 로그인한 사용자의 문의 기본 꾸미기 정보(색상, 패턴, 손잡이)를 업데이트
     * 
     * @param currentUserId 현재 로그인한 사용자 ID
     * @param updateRequest 수정할 꾸미기 정보
     * @return 수정된 문 상세 정보
     * @throws NotFoundException 해당 사용자의 문이 없거나 패턴/손잡이를 찾을 수 없는 경우
     */
    @Transactional
    public DoorDetailResponse updateMyDoorDecoration(String currentUserId, DoorDecorationUpdateRequest updateRequest) {
        UUID userUuid;
        try {
            userUuid = UUID.fromString(currentUserId);
        } catch (IllegalArgumentException e) {
            throw new NotFoundException("잘못된 사용자 ID 형식입니다: " + currentUserId);
        }
        
        // 현재 사용자의 문 조회
        Door door = doorRepository.findByUserId(userUuid);
        if (door == null) {
            throw new NotFoundException("해당 사용자의 문을 찾을 수 없습니다: " + currentUserId);
        }
        
        // 패턴 유효성 검증 및 설정
        DoorPattern newPattern = null;
        if (updateRequest.getPatternId() != null && !updateRequest.getPatternId().trim().isEmpty()) {
            UUID patternUuid;
            try {
                patternUuid = UUID.fromString(updateRequest.getPatternId().trim());
            } catch (IllegalArgumentException e) {
                throw new NotFoundException("잘못된 패턴 ID 형식입니다: " + updateRequest.getPatternId());
            }
            
            newPattern = doorPatternRepository.findById(patternUuid)
                    .orElseThrow(() -> new NotFoundException("해당 패턴을 찾을 수 없습니다: " + updateRequest.getPatternId()));
            
            if (!newPattern.getIsActive()) {
                throw new NotFoundException("비활성화된 패턴입니다: " + updateRequest.getPatternId());
            }
        }
        
        // 손잡이 유효성 검증 및 설정
        DoorHandle newHandle = null;
        if (updateRequest.getHandleId() != null && !updateRequest.getHandleId().trim().isEmpty()) {
            UUID handleUuid;
            try {
                handleUuid = UUID.fromString(updateRequest.getHandleId().trim());
            } catch (IllegalArgumentException e) {
                throw new NotFoundException("잘못된 손잡이 ID 형식입니다: " + updateRequest.getHandleId());
            }
            
            newHandle = doorHandleRepository.findById(handleUuid)
                    .orElseThrow(() -> new NotFoundException("해당 손잡이를 찾을 수 없습니다: " + updateRequest.getHandleId()));
            
            if (!newHandle.getIsActive()) {
                throw new NotFoundException("비활성화된 손잡이입니다: " + updateRequest.getHandleId());
            }
        }
        
        // 문 꾸미기 정보 업데이트
        door.updateDecoration(updateRequest.getColor(), newPattern, newHandle);
        
        // 업데이트된 문 저장
        doorRepository.save(door);
        
        // 업데이트된 문 정보 반환
        return convertToDoorDetailResponse(door);
    }
    
    /**
     * DoorPattern 엔티티를 PatternItem DTO로 변환
     * 
     * @param pattern DoorPattern 엔티티
     * @return PatternItem DTO
     */
    private DecorationItemsResponse.PatternItem convertToPatternItem(DoorPattern pattern) {
        return DecorationItemsResponse.PatternItem.builder()
                .id(pattern.getId().toString())
                .name(pattern.getName())
                .imageUrl(pattern.getImageUrl())
                .price(pattern.getPrice())
                .build();
    }
    
    /**
     * DoorHandle 엔티티를 HandleItem DTO로 변환
     * 
     * @param handle DoorHandle 엔티티
     * @return HandleItem DTO
     */
    private DecorationItemsResponse.HandleItem convertToHandleItem(DoorHandle handle) {
        return DecorationItemsResponse.HandleItem.builder()
                .id(handle.getId().toString())
                .name(handle.getName())
                .imageUrl(handle.getImageUrl())
                .price(handle.getPrice())
                .build();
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
    private List<DoodleResponseInfo> parseDoodles(String doodlesJson) {
        if (doodlesJson == null || doodlesJson.trim().isEmpty()) {
            return new ArrayList<>();
        }
        
        try {
            // Doodle 객체 배열로 파싱 (낙서 생성/수정 API에서 저장한 형태)
            List<DoodleData> doodleDataList = objectMapper.readValue(
                doodlesJson, 
                new TypeReference<List<DoodleData>>() {}
            );
            
            // 각 Doodle의 doodleLines를 개별 DoodleResponseInfo로 변환
            List<DoodleResponseInfo> result = new ArrayList<>();
            for (DoodleData doodle : doodleDataList) {
                if (doodle.getDoodleLines() != null) {
                    for (DoodleLineData line : doodle.getDoodleLines()) {
                        // DoodleCoordinate 리스트로 변환
                        List<DoodleCoordinate> coordinates = line.getPath().stream()
                                .map(coord -> new DoodleCoordinate(coord.getDx(), coord.getDy()))
                                .toList();
                        
                        result.add(new DoodleResponseInfo(
                                doodle.getAuthorUserId(),
                                coordinates,
                                line.getColor(),
                                line.getWidth()
                        ));
                    }
                }
            }
            
            return result;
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
                            .authorUserId(data.getAuthorUserId())
                            .authorUserName(data.getAuthorUserName())
                            .authorUserProfileImageUrl(data.getAuthorUserProfileImageUrl())
                            .message(data.getMessage())
                            .color(data.getColor())
                            .position(DoorDetailResponse.PostitInfo.Position.builder()
                                    .dx(data.getPosition().getDx())
                                    .dy(data.getPosition().getDy())
                                    .build())
                            .hiddenRanges(data.getHiddenRanges().stream()
                                    .map(range -> DoorDetailResponse.PostitInfo.HiddenRange.builder()
                                            .start(range.getStart())
                                            .end(range.getEnd())
                                            .build())
                                    .toList())
                            .createdAt(data.getCreatedAt())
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
                            .adImageId(data.getAdImageId())
                            .imageUrl(data.getImageUrl())
                            .linkUrl(data.getLinkUrl())
                            .position(DoorDetailResponse.AdInfo.Position.builder()
                                    .positionX(data.getPositionX())
                                    .positionY(data.getPositionY())
                                    .build())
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
        private String id;
        private String authorUserId;
        private List<DoodleLineData> doodleLines;
        private String createdAt;
        
        public String getId() { return id; }
        public String getAuthorUserId() { return authorUserId; }
        public List<DoodleLineData> getDoodleLines() { return doodleLines; }
        public String getCreatedAt() { return createdAt; }
        public void setId(String id) { this.id = id; }
        public void setAuthorUserId(String authorUserId) { this.authorUserId = authorUserId; }
        public void setDoodleLines(List<DoodleLineData> doodleLines) { this.doodleLines = doodleLines; }
        public void setCreatedAt(String createdAt) { this.createdAt = createdAt; }
    }
    
    /**
     * JSON 파싱용 낙서 선 데이터 클래스
     */
    private static class DoodleLineData {
        private List<CoordinateData> path;
        private String color;
        private Double width;
        
        public List<CoordinateData> getPath() { return path; }
        public String getColor() { return color; }
        public Double getWidth() { return width; }
        public void setPath(List<CoordinateData> path) { this.path = path; }
        public void setColor(String color) { this.color = color; }
        public void setWidth(Double width) { this.width = width; }
    }
    
    /**
     * JSON 파싱용 좌표 데이터 클래스
     */
    private static class CoordinateData {
        private Double dx;
        private Double dy;
        
        public Double getDx() { return dx; }
        public Double getDy() { return dy; }
        public void setDx(Double dx) { this.dx = dx; }
        public void setDy(Double dy) { this.dy = dy; }
    }
    
    /**
     * JSON 파싱용 포스트잇 데이터 클래스
     */
    private static class PostitData {
        private String id;
        private String doorOwnerId;
        private String authorUserId;
        private String authorUserName;
        private String authorUserProfileImageUrl;
        private String message;
        private String color;
        private Position position;
        private List<HiddenRange> hiddenRanges;
        private LocalDateTime createdAt;
        
        public String getId() { return id; }
        public String getDoorOwnerId() { return doorOwnerId; }
        public String getAuthorUserId() { return authorUserId; }
        public String getAuthorUserName() { return authorUserName; }
        public String getAuthorUserProfileImageUrl() { return authorUserProfileImageUrl; }
        public String getMessage() { return message; }
        public String getColor() { return color; }
        public Position getPosition() { return position; }
        public List<HiddenRange> getHiddenRanges() { return hiddenRanges; }
        public LocalDateTime getCreatedAt() { return createdAt; }
        
        public void setId(String id) { this.id = id; }
        public void setDoorOwnerId(String doorOwnerId) { this.doorOwnerId = doorOwnerId; }
        public void setAuthorUserId(String authorUserId) { this.authorUserId = authorUserId; }
        public void setAuthorUserName(String authorUserName) { this.authorUserName = authorUserName; }
        public void setAuthorUserProfileImageUrl(String authorUserProfileImageUrl) { this.authorUserProfileImageUrl = authorUserProfileImageUrl; }
        public void setMessage(String message) { this.message = message; }
        public void setColor(String color) { this.color = color; }
        public void setPosition(Position position) { this.position = position; }
        public void setHiddenRanges(List<HiddenRange> hiddenRanges) { this.hiddenRanges = hiddenRanges; }
        public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
        
        public static class Position {
            private Double dx;
            private Double dy;
            
            public Double getDx() { return dx; }
            public Double getDy() { return dy; }
            public void setDx(Double dx) { this.dx = dx; }
            public void setDy(Double dy) { this.dy = dy; }
        }
        
        public static class HiddenRange {
            private Integer start;
            private Integer end;
            
            public Integer getStart() { return start; }
            public Integer getEnd() { return end; }
            public void setStart(Integer start) { this.start = start; }
            public void setEnd(Integer end) { this.end = end; }
        }
    }
    
    /**
     * JSON 파싱용 광고 데이터 클래스
     */
    private static class AdData {
        private String id;
        private String adImageId;
        private String imageUrl;
        private String linkUrl;
        private Integer positionX;
        private Integer positionY;
        
        public String getId() { return id; }
        public String getAdImageId() { return adImageId; }
        public String getImageUrl() { return imageUrl; }
        public String getLinkUrl() { return linkUrl; }
        public Integer getPositionX() { return positionX; }
        public Integer getPositionY() { return positionY; }
        
        public void setId(String id) { this.id = id; }
        public void setAdImageId(String adImageId) { this.adImageId = adImageId; }
        public void setImageUrl(String imageUrl) { this.imageUrl = imageUrl; }
        public void setLinkUrl(String linkUrl) { this.linkUrl = linkUrl; }
        public void setPositionX(Integer positionX) { this.positionX = positionX; }
        public void setPositionY(Integer positionY) { this.positionY = positionY; }
    }
}