package com.omnibus.web.rest.postit.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * 포스트잇 위치 수정 요청 DTO
 * PATCH /mydoor/postits/{postitId}/position API의 요청 데이터 구조
 */
@Getter
@Setter
@NoArgsConstructor
public class PostitPositionUpdateRequest {
    
    /**
     * 새로 적용할 상대 좌표 (dx, dy)
     */
    @NotNull(message = "포스트잇 위치는 필수입니다")
    @Valid
    private Position position;
    
    /**
     * 위치 정보 DTO
     */
    @Getter
    @Setter
    @NoArgsConstructor
    public static class Position {
        /**
         * x 좌표 (상대 좌표, 0.0 ~ 1.0)
         */
        @NotNull(message = "x 좌표는 필수입니다")
        private Double dx;
        
        /**
         * y 좌표 (상대 좌표, 0.0 ~ 1.0)
         */
        @NotNull(message = "y 좌표는 필수입니다")
        private Double dy;
    }
}