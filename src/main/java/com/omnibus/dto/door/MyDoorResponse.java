package com.omnibus.dto.door;

import java.util.List;

import lombok.Builder;
import lombok.Getter;

/**
 * 내 문(My Door) 정보 조회 응답 DTO
 * GET /mydoor API의 응답 데이터 구조
 */
@Getter
@Builder
public class MyDoorResponse {
    
    /**
     * 문 주인 ID
     */
    private String userId;
    
    /**
     * 문 주인 이름
     */
    private String userName;
    
    /**
     * 문 주인 공개 식별자 (예: F8X9K3)
     */
    private String userCode;
    
    /**
     * 문 주인 프로필 이미지 URL
     */
    private String profileImageUrl;
    
    /**
     * 인연 여부
     */
    private Boolean isInyeon;
    
    /**
     * 페인트 인덱스
     */
    private Integer paintIndex;
    
    /**
     * 손잡이 인덱스
     */
    private Integer handleIndex;
    
    /**
     * 사인 아이템 배열
     */
    private List<SignInfo> signs;
    
    /**
     * 낙서 데이터 배열
     */
    private List<DoodleInfo> doodles;
    
    /**
     * 포스트잇 데이터 배열
     */
    private List<PostitInfo> postits;
    
    /**
     * 광고 데이터 배열
     */
    private List<AdInfo> ads;
    
    /**
     * 소유한 아이템 ID 배열
     */
    private List<String> ownedItemIds;
    
    /**
     * 사인 정보 DTO
     */
    @Getter
    @Builder
    public static class SignInfo {
        /**
         * 아이템 UUID
         */
        private String id;
        
        /**
         * 에셋 경로
         */
        private String assetPath;
        
        /**
         * 상단 위치 (비율)
         */
        private Double top;
        
        /**
         * 좌측 위치 (비율)
         */
        private Double left;
        
        /**
         * 너비 (비율)
         */
        private Double width;
        
        /**
         * 가로세로 비율
         */
        private Double aspectRatio;
    }
    
    /**
     * 낙서 정보 DTO
     */
    @Getter
    @Builder
    public static class DoodleInfo {
        /**
         * 낙서 작성자 사용자 ID
         */
        private String authorUserId;
        
        /**
         * 좌표 경로
         */
        private List<DoodleCoordinate> path;
        
        /**
         * 색상
         */
        private String color;
        
        /**
         * 두께
         */
        private Double width;
    }
    
    /**
     * 낙서 좌표 DTO
     */
    @Getter
    @Builder
    public static class DoodleCoordinate {
        /**
         * x 좌표 (상대 좌표)
         */
        private Double dx;
        
        /**
         * y 좌표 (상대 좌표)
         */
        private Double dy;
    }
    
    /**
     * 포스트잇 정보 DTO
     */
    @Getter
    @Builder
    public static class PostitInfo {
        /**
         * 포스트잇 UUID
         */
        private String postItId;
        
        /**
         * 발송자 사용자 ID
         */
        private String senderUserId;
        
        /**
         * 발송자 사용자명
         */
        private String senderUsername;
        
        /**
         * 발송자 프로필 이미지 URL
         */
        private String senderUserProfileImageUrl;
        
        /**
         * 내용
         */
        private String content;
        
        /**
         * 포스트잇 색상명
         */
        private String postItColorName;
        
        /**
         * X 위치 (비율)
         */
        private Double positionX;
        
        /**
         * Y 위치 (비율)
         */
        private Double positionY;
        
        /**
         * 생성 일시 (ISO 8601 형식)
         */
        private String createdAt;
    }
    
    /**
     * 광고 정보 DTO
     */
    @Getter
    @Builder
    public static class AdInfo {
        /**
         * 광고 UUID
         */
        private String adId;
        
        /**
         * 이미지 URL
         */
        private String imageUrl;
        
        /**
         * 링크 URL
         */
        private String linkUrl;
        
        /**
         * X 위치 (비율)
         */
        private Double positionX;
        
        /**
         * Y 위치 (비율)
         */
        private Double positionY;
    }
}