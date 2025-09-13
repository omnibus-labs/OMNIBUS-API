package com.omnibus.application.door;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.omnibus.application.assets.AssetsService;
import com.omnibus.domain.advertisement.Advertisement;
import com.omnibus.domain.assets.Assets;
import com.omnibus.domain.door.Door;
import com.omnibus.domain.door.DoorHandle;
import com.omnibus.domain.door.DoorPattern;
import com.omnibus.domain.door.mapper.DoorMapper;
import com.omnibus.infra.exception.NotFoundException;
import com.omnibus.infra.repository.AdvertisementRepository;
import com.omnibus.infra.repository.DoorHandleRepository;
import com.omnibus.infra.repository.DoorPatternRepository;
import com.omnibus.infra.repository.DoorRepository;
import com.omnibus.web.rest.doodle.dto.DoodleCoordinate;
import com.omnibus.web.rest.doodle.dto.DoodleResponseInfo;
import com.omnibus.web.rest.door.dto.DecorationItemsResponse;
import com.omnibus.web.rest.door.dto.DoorDecorationUpdateRequest;
import com.omnibus.web.rest.door.dto.DoorDetailResponse;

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
    private final DoorMapper doorMapper;
    private final AssetsService assetsService;
    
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
     * 문 꾸미기 UI에 필요한 모든 선택 가능 아이템(페인트, 손잡이, 사인 등)의 목록을 조회
     * 
     * @return 꾸미기 아이템 목록
     */
    public DecorationItemsResponse getDecorationItems() {
        // TODO: 실제 데이터베이스에서 조회하는 로직으로 교체 필요
        // 현재는 하드코딩된 데이터를 반환
        
        // 페인트 아이템 목록 생성
        List<DecorationItemsResponse.PaintItem> paintItems = createPaintItems();
        
        // 손잡이 아이템 목록 생성
        List<DecorationItemsResponse.HandleItem> handleItems = createHandleItems();
        
        // 사인 아이템 목록 생성
        List<DecorationItemsResponse.SignItem> signItems = createSignItems();
        
        return DecorationItemsResponse.builder()
                .paints(paintItems)
                .handles(handleItems)
                .signs(signItems)
                .build();
    }
    
    /**
     * 페인트 아이템 목록 생성 (하드코딩)
     */
    private List<DecorationItemsResponse.PaintItem> createPaintItems() {
        List<DecorationItemsResponse.PaintItem> paintItems = new ArrayList<>();
        
        // 퍼플 도어
        paintItems.add(DecorationItemsResponse.PaintItem.builder()
                .id("paint_purple")
                .name("퍼플 도어")
                .doorImageUrl(generateAssetsUrl("door_purple.png"))
                .handleColorName("purple")
                .gradient(DecorationItemsResponse.Gradient.builder()
                        .begin(DecorationItemsResponse.Coordinate.builder().x(-1.0).y(-1.0).build())
                        .end(DecorationItemsResponse.Coordinate.builder().x(1.0).y(1.0).build())
                        .stops(List.of(0.0, 0.524038, 0.956731))
                        .colors(List.of("#FFFFFFFF", "#FFE7EAFE", "#FFD9F3F2"))
                        .build())
                .isPaid(false)
                .price(0)
                .build());
        
        // 그린 도어
        paintItems.add(DecorationItemsResponse.PaintItem.builder()
                .id("paint_green")
                .name("그린 도어")
                .doorImageUrl(generateAssetsUrl("door_green.png"))
                .handleColorName("green")
                .gradient(DecorationItemsResponse.Gradient.builder()
                        .begin(DecorationItemsResponse.Coordinate.builder().x(-1.0).y(-1.0).build())
                        .end(DecorationItemsResponse.Coordinate.builder().x(1.0).y(1.0).build())
                        .stops(List.of(0.0, 0.490385, 1.0))
                        .colors(List.of("#FFF9FFFE", "#FFC9F7EB", "#FF7ADCC4"))
                        .build())
                .isPaid(false)
                .price(0)
                .build());
        
        // 우드 도어
        paintItems.add(DecorationItemsResponse.PaintItem.builder()
                .id("paint_wood")
                .name("우드 도어")
                .doorImageUrl(generateAssetsUrl("door_wood.png"))
                .handleColorName("wood")
                .gradient(DecorationItemsResponse.Gradient.builder()
                        .begin(DecorationItemsResponse.Coordinate.builder().x(-1.0).y(-1.0).build())
                        .end(DecorationItemsResponse.Coordinate.builder().x(1.0).y(1.0).build())
                        .stops(List.of(0.0, 1.0))
                        .colors(List.of("#FFFFC789", "#FFE9AA64"))
                        .build())
                .isPaid(false)
                .price(0)
                .build());
        
        return paintItems;
    }
    
    /**
     * 손잡이 아이템 목록 생성 (하드코딩)
     */
    private List<DecorationItemsResponse.HandleItem> createHandleItems() {
        List<DecorationItemsResponse.HandleItem> handleItems = new ArrayList<>();
        
        // 클래식 손잡이
        handleItems.add(DecorationItemsResponse.HandleItem.builder()
                .id("handle_0")
                .name("클래식 손잡이")
                .previewImageUrl(generateAssetsUrl("handle_0_grey.svg"))
                .variants(Map.of(
                        "purple", generateAssetsUrl("handle_0_purple.svg"),
                        "green", generateAssetsUrl("handle_0_green.svg"),
                        "wood", generateAssetsUrl("handle_0_wood.svg")
                ))
                .position(DecorationItemsResponse.Position.builder().top(0.508).left(0.10).build())
                .size(DecorationItemsResponse.Size.builder().width(0.2187).build())
                .uiProperties(DecorationItemsResponse.UiProperties.builder().bottomSheetPadding(12.0).build())
                .isPaid(false)
                .price(0)
                .build());
        
        // 모던 바 손잡이
        handleItems.add(DecorationItemsResponse.HandleItem.builder()
                .id("handle_1")
                .name("모던 바 손잡이")
                .previewImageUrl(generateAssetsUrl("handle_1_grey.svg"))
                .variants(Map.of(
                        "purple", generateAssetsUrl("handle_1_purple.svg"),
                        "green", generateAssetsUrl("handle_1_green.svg"),
                        "wood", generateAssetsUrl("handle_1_wood.svg")
                ))
                .position(DecorationItemsResponse.Position.builder().top(0.512).left(0.10).build())
                .size(DecorationItemsResponse.Size.builder().width(0.1983).build())
                .uiProperties(DecorationItemsResponse.UiProperties.builder().bottomSheetPadding(8.0).build())
                .isPaid(false)
                .price(0)
                .build());
        
        // 작은 손잡이
        handleItems.add(DecorationItemsResponse.HandleItem.builder()
                .id("handle_2")
                .name("작은 손잡이")
                .previewImageUrl(generateAssetsUrl("handle_2_grey.svg"))
                .variants(Map.of(
                        "purple", generateAssetsUrl("handle_2_purple.svg"),
                        "green", generateAssetsUrl("handle_2_green.svg"),
                        "wood", generateAssetsUrl("handle_2_wood.svg")
                ))
                .position(DecorationItemsResponse.Position.builder().top(0.51).left(0.095).build())
                .size(DecorationItemsResponse.Size.builder().width(0.0933).build())
                .uiProperties(DecorationItemsResponse.UiProperties.builder().bottomSheetPadding(20.0).build())
                .isPaid(false)
                .price(0)
                .build());
        
        // 장식 손잡이
        handleItems.add(DecorationItemsResponse.HandleItem.builder()
                .id("handle_3")
                .name("장식 손잡이")
                .previewImageUrl(generateAssetsUrl("handle_3_grey.svg"))
                .variants(Map.of(
                        "purple", generateAssetsUrl("handle_3_purple.svg"),
                        "green", generateAssetsUrl("handle_3_green.svg"),
                        "wood", generateAssetsUrl("handle_3_wood.svg")
                ))
                .position(DecorationItemsResponse.Position.builder().top(0.428).left(0.10).build())
                .size(DecorationItemsResponse.Size.builder().width(0.2128).build())
                .uiProperties(DecorationItemsResponse.UiProperties.builder().bottomSheetPadding(15.0).build())
                .isPaid(false)
                .price(0)
                .build());
        
        return handleItems;
    }
    
    /**
     * 사인 아이템 목록 생성 (하드코딩)
     */
    private List<DecorationItemsResponse.SignItem> createSignItems() {
        List<DecorationItemsResponse.SignItem> signItems = new ArrayList<>();
        
        // 표지판 A
        signItems.add(DecorationItemsResponse.SignItem.builder()
                .id("sign_0")
                .name("표지판 A")
                .previewImageUrl(generateAssetsUrl("sign_0.png"))
                .assetUrl(generateAssetsUrl("sign_0.png"))
                .width(0.2685)
                .aspectRatio(2.3149032419703443)
                .isPaid(false)
                .price(0)
                .build());
        
        // 표지판 B
        signItems.add(DecorationItemsResponse.SignItem.builder()
                .id("sign_1")
                .name("표지판 B")
                .previewImageUrl(generateAssetsUrl("sign_1.png"))
                .assetUrl(generateAssetsUrl("sign_1.png"))
                .width(0.1043)
                .aspectRatio(0.7154)
                .isPaid(false)
                .price(0)
                .build());
        
        // 표지판 C
        signItems.add(DecorationItemsResponse.SignItem.builder()
                .id("sign_2")
                .name("표지판 C")
                .previewImageUrl(generateAssetsUrl("sign_2.png"))
                .assetUrl(generateAssetsUrl("sign_2.png"))
                .width(0.3425)
                .aspectRatio(0.6710243407672205)
                .isPaid(false)
                .price(0)
                .build());
        
        return signItems;
    }
    
    /**
     * Assets URL 생성
     * 파일명을 기반으로 assets 시스템을 통한 URL을 생성
     * 
     * @param fileName 파일명 (예: "door_purple.png")
     * @return assets URL (예: "/assets/encrypted_file_name")
     */
    private String generateAssetsUrl(String fileName) {
        try {
            Assets asset = assetsService.findAssetsByFileName(fileName);
            return asset.getFullUrl();
        } catch (Exception e) {
            // Assets에 없는 경우 기본 URL 반환 (개발 단계용)
            log.warn("Assets에서 파일을 찾을 수 없습니다: {}. 기본 URL을 사용합니다.", fileName);
            return "/assets/" + fileName.replace(".", "_");
        }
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
     * Door 엔티티를 DoorDetailResponse DTO로 변환
     * 
     * @param door Door 엔티티
     * @return DoorDetailResponse DTO
     */
    private DoorDetailResponse convertToDoorDetailResponse(Door door) {
        DoorDetailResponse response = doorMapper.toDoorDetailResponse(door);
        return DoorDetailResponse.builder()
                .userId(response.getUserId())
                .userName(response.getUserName())
                .userCode(response.getUserCode())
                .profileImageUrl(response.getProfileImageUrl())
                .color(response.getColor())
                .patternId(response.getPatternId())
                .handleId(response.getHandleId())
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