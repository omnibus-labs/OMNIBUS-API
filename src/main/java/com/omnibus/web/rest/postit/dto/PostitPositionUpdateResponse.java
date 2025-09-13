package com.omnibus.web.rest.postit.dto;

import lombok.Builder;
import lombok.Getter;

/**
 * 포스트잇 위치 수정 응답 DTO
 * PATCH /mydoor/postits/{postitId}/position API의 응답 데이터 구조
 */
@Getter
@Builder
public class PostitPositionUpdateResponse {
    
    /**
     * 수정된 포스트잇의 위치 정보
     */
    private Position position;
    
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
}