package com.omnibus.presentation.rest.advertisement.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * 광고 전단지 위치 수정 요청 DTO
 * PATCH /mydoor/ads/{doorAdId}/position API의 요청 데이터 구조
 */
@Getter
@Setter
@NoArgsConstructor
public class AdvertisementPositionUpdateRequest {

    /**
     * 새로 적용할 상대 좌표
     */
    @NotNull(message = "위치 정보는 필수입니다")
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
        @NotNull(message = "dx 값은 필수입니다")
        private Double dx;

        /**
         * y 좌표 (상대 좌표, 0.0 ~ 1.0)
         */
        @NotNull(message = "dy 값은 필수입니다")
        private Double dy;
    }
}