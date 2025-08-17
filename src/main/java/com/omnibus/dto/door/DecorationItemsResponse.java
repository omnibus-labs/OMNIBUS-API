package com.omnibus.dto.door;

import java.util.List;

import lombok.Builder;
import lombok.Getter;

/**
 * 문 꾸미기 아이템 목록 조회 응답 DTO
 * GET /doors/decoration-items API의 응답 데이터 구조
 */
@Getter
@Builder
public class DecorationItemsResponse {
    
    /**
     * 패턴 아이템 목록
     */
    private List<PatternItem> patterns;
    
    /**
     * 손잡이 아이템 목록
     */
    private List<HandleItem> handles;
    
    /**
     * 패턴 아이템 정보 DTO
     */
    @Getter
    @Builder
    public static class PatternItem {
        /**
         * 패턴 ID
         */
        private String id;
        
        /**
         * 패턴 이름
         */
        private String name;
        
        /**
         * 패턴 이미지 URL
         */
        private String imageUrl;
        
        /**
         * 가격 (0이면 무료)
         */
        private Integer price;
    }
    
    /**
     * 손잡이 아이템 정보 DTO
     */
    @Getter
    @Builder
    public static class HandleItem {
        /**
         * 손잡이 ID
         */
        private String id;
        
        /**
         * 손잡이 이름
         */
        private String name;
        
        /**
         * 손잡이 이미지 URL
         */
        private String imageUrl;
        
        /**
         * 가격 (0이면 무료)
         */
        private Integer price;
    }
}