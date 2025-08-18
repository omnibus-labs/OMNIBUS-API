package com.omnibus.dto.door;

import java.time.LocalDateTime;
import java.util.List;

import com.fasterxml.jackson.annotation.JsonFormat;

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
         * 포스트잇 고유 ID
         */
        private String id;
        
        /**
         * 작성자 사용자 ID
         */
        private String authorUserId;
        
        /**
         * 작성자 사용자 이름
         */
        private String authorUserName;
        
        /**
         * 작성자 프로필 이미지 URL (nullable)
         */
        private String authorUserProfileImageUrl;
        
        /**
         * 포스트잇 내용
         */
        private String message;
        
        /**
         * 포스트잇 색상 이름 (pink, yellow 등)
         */
        private String color;
        
        /**
         * 문 위에서의 상대 좌표
         */
        private Position position;
        
        /**
         * 가려진 텍스트의 범위 목록
         */
        private List<HiddenRange> hiddenRanges;
        
        /**
         * 생성 일시 (UTC)
         */
        @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss'Z'")
        private LocalDateTime createdAt;
        
        /**
         * 위치 정보 DTO
         */
        @Getter
        @Builder
        public static class Position {
            /**
             * x 좌표 (상대 좌표, 0.0 ~ 1.0)
             */
            private Double dx;
            
            /**
             * y 좌표 (상대 좌표, 0.0 ~ 1.0)
             */
            private Double dy;
        }
        
        /**
         * 가려진 텍스트 범위 DTO
         */
        @Getter
        @Builder
        public static class HiddenRange {
            /**
             * 시작 인덱스
             */
            private Integer start;
            
            /**
             * 끝 인덱스
             */
            private Integer end;
        }
    }
    
    /**
     * 광고 정보 DTO
     */
    @Getter
    @Builder
    public static class AdInfo {
        /**
         * 문에 붙은 광고의 고유 ID
         */
        private String id;
        
        /**
         * 광고 이미지 마스터 데이터 ID
         */
        private String adImageId;
        
        /**
         * 실제 표시될 광고 전단지 이미지 URL
         */
        private String imageUrl;
        
        /**
         * 광고 클릭 시 이동할 외부 링크 (nullable)
         */
        private String linkUrl;
        
        /**
         * 문 위에서의 상대 좌표
         */
        private Position position;
        
        /**
         * 위치 정보 DTO
         */
        @Getter
        @Builder
        public static class Position {
            /**
             * x 좌표 (픽셀 단위)
             */
            private Integer positionX;
            
            /**
             * y 좌표 (픽셀 단위)
             */
            private Integer positionY;
        }
    }
}