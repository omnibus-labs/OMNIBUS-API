package com.omnibus.web.rest.postit.dto;

import java.time.LocalDateTime;
import java.util.List;

import com.fasterxml.jackson.annotation.JsonFormat;

import lombok.Builder;
import lombok.Getter;

/**
 * 포스트잇 내용 가리기 응답 DTO
 * PATCH /postits/{postitId} API의 응답 데이터 구조
 */
@Getter
@Builder
public class PostitHiddenRangesUpdateResponse {
    
    /**
     * 포스트잇 고유 ID
     */
    private String id;
    
    /**
     * 문 주인 ID
     */
    private String doorOwnerId;
    
    /**
     * 작성자 ID
     */
    private String authorUserId;
    
    /**
     * 작성자 이름
     */
    private String authorUserName;
    
    /**
     * 작성자의 프로필 이미지 URL (nullable)
     */
    private String authorUserProfileImageUrl;
    
    /**
     * 포스트잇 내용
     */
    private String message;
    
    /**
     * 포스트잇 색상
     */
    private String color;
    
    /**
     * 상대 좌표
     */
    private Position position;
    
    /**
     * 가려진 텍스트 범위 (수정된 값)
     */
    private List<HiddenRange> hiddenRanges;
    
    /**
     * 생성 일시 (UTC)
     */
    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss'Z'")
    private LocalDateTime createdAt;
    
    /**
     * 수정 일시 (UTC)
     */
    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss'Z'")
    private LocalDateTime updatedAt;
    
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