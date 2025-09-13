package com.omnibus.web.rest.feed.dto;

import java.util.List;

import lombok.Builder;
import lombok.Getter;

/**
 * 피드 조회 응답 DTO
 * GET /universe/doors API의 응답 데이터 구조
 */
@Getter
@Builder
public class FeedDoorsResponse {
    
    /**
     * 가벼운 문 정보 객체의 배열
     */
    private List<DoorInfo> doors;

    /**
     * 개별 문 정보 DTO
     */
    @Getter
    @Builder
    public static class DoorInfo {
        
        /**
         * 문 주인의 ID
         * 피드 시작점으로 사용될 핵심 값
         */
        private String userId;
        
        /**
         * 문 색상 HEX 코드
         */
        private String color;
        
        /**
         * 적용된 패턴의 이미지 URL
         */
        private String patternImageUrl;
        
        /**
         * 적용된 손잡이의 이미지 URL
         */
        private String handleImageUrl;
    }
}