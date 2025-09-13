package com.omnibus.web.rest.postit.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * 포스트잇 생성 요청 DTO
 * POST /doors/{userId}/postits API의 요청 데이터 구조
 */
@Getter
@Setter
@NoArgsConstructor
public class PostitCreateRequest {
    
    /**
     * 포스트잇 내용 (최대 200자)
     */
    @NotBlank(message = "포스트잇 내용은 필수입니다")
    @Size(max = 200, message = "포스트잇 내용은 최대 200자까지 입력 가능합니다")
    private String message;
    
    /**
     * 포스트잇 색상 이름 (pink, yellow 등)
     */
    @NotBlank(message = "포스트잇 색상은 필수입니다")
    private String color;
    
    /**
     * 문 위에서의 상대 좌표 (dx, dy)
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