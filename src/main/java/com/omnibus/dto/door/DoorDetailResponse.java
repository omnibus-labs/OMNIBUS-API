package com.omnibus.dto.door;

import java.util.List;

import lombok.Builder;
import lombok.Getter;

/**
 * 문 상세 정보 조회 응답 DTO
 * GET /doors/by-user/{userId} API의 응답 데이터 구조
 */
@Getter
@Builder
public class DoorDetailResponse {
    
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
     * 문 색상 HEX 코드
     */
    private String color;
    
    /**
     * 적용된 패턴의 ID
     */
    private String patternId;
    
    /**
     * 적용된 손잡이의 ID
     */
    private String handleId;
    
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
         * 낙서 경로 데이터 (JSON 형태의 좌표 배열)
         */
        private Object path;
    }
    
    /**
     * 포스트잇 정보 DTO
     */
    @Getter
    @Builder
    public static class PostitInfo {
        /**
         * 포스트잇 ID
         */
        private String id;
        
        /**
         * 작성자 사용자 이름
         */
        private String authorUserName;
        
        /**
         * 포스트잇 메시지
         */
        private String message;
        
        /**
         * 작성자 프로필 이미지 URL
         */
        private String authorUserProfileImageUrl;
    }
    
    /**
     * 광고 정보 DTO
     */
    @Getter
    @Builder
    public static class AdInfo {
        /**
         * 광고 ID
         */
        private String id;
        
        /**
         * 광고 이미지 URL
         */
        private String imageUrl;
    }
}