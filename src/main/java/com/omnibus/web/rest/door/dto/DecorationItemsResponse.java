package com.omnibus.web.rest.door.dto;

import java.util.List;
import java.util.Map;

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
     * 페인트 아이템 목록
     */
    private List<PaintItem> paints;
    
    /**
     * 손잡이 아이템 목록
     */
    private List<HandleItem> handles;
    
    /**
     * 표지판 아이템 목록
     */
    private List<SignItem> signs;
    
    /**
     * 페인트 아이템 정보 DTO
     */
    @Getter
    @Builder
    public static class PaintItem {
        /**
         * 페인트 ID
         */
        private String id;
        
        /**
         * 페인트 이름
         */
        private String name;
        
        /**
         * 문 이미지 URL
         */
        private String doorImageUrl;
        
        /**
         * 손잡이 색상 이름
         */
        private String handleColorName;
        
        /**
         * 그라디언트 정보
         */
        private Gradient gradient;
        
        /**
         * 유료 여부
         */
        private Boolean isPaid;
        
        /**
         * 가격
         */
        private Integer price;
    }
    
    /**
     * 그라디언트 정보 DTO
     */
    @Getter
    @Builder
    public static class Gradient {
        /**
         * 시작점 좌표
         */
        private Coordinate begin;
        
        /**
         * 끝점 좌표
         */
        private Coordinate end;
        
        /**
         * 색상 정지점
         */
        private List<Double> stops;
        
        /**
         * 색상 배열
         */
        private List<String> colors;
    }
    
    /**
     * 좌표 정보 DTO
     */
    @Getter
    @Builder
    public static class Coordinate {
        /**
         * X 좌표
         */
        private Double x;
        
        /**
         * Y 좌표
         */
        private Double y;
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
         * 미리보기 이미지 URL
         */
        private String previewImageUrl;
        
        /**
         * 색상별 변형 이미지 URL
         */
        private Map<String, String> variants;
        
        /**
         * 위치 정보
         */
        private Position position;
        
        /**
         * 크기 정보
         */
        private Size size;
        
        /**
         * UI 속성
         */
        private UiProperties uiProperties;
        
        /**
         * 유료 여부
         */
        private Boolean isPaid;
        
        /**
         * 가격
         */
        private Integer price;
    }
    
    /**
     * 위치 정보 DTO
     */
    @Getter
    @Builder
    public static class Position {
        /**
         * 상단 위치 (비율)
         */
        private Double top;
        
        /**
         * 좌측 위치 (비율)
         */
        private Double left;
    }
    
    /**
     * 크기 정보 DTO
     */
    @Getter
    @Builder
    public static class Size {
        /**
         * 너비 (비율)
         */
        private Double width;
    }
    
    /**
     * UI 속성 DTO
     */
    @Getter
    @Builder
    public static class UiProperties {
        /**
         * 바텀 시트 패딩
         */
        private Double bottomSheetPadding;
    }
    
    /**
     * 표지판 아이템 정보 DTO
     */
    @Getter
    @Builder
    public static class SignItem {
        /**
         * 표지판 ID
         */
        private String id;
        
        /**
         * 표지판 이름
         */
        private String name;
        
        /**
         * 미리보기 이미지 URL
         */
        private String previewImageUrl;
        
        /**
         * 에셋 URL
         */
        private String assetUrl;
        
        /**
         * 너비 (비율)
         */
        private Double width;
        
        /**
         * 가로세로 비율
         */
        private Double aspectRatio;
        
        /**
         * 유료 여부
         */
        private Boolean isPaid;
        
        /**
         * 가격
         */
        private Integer price;
    }
}