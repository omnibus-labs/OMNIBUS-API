package com.omnibus.presentation.rest.advertisement.dto;

import lombok.Builder;
import lombok.Getter;

/**
 * 광고 전단지 위치 수정 응답 DTO
 * PATCH /mydoor/ads/{doorAdId}/position API의 응답 데이터 구조
 */
@Getter
@Builder
public class AdvertisementPositionUpdateResponse {

    /**
     * 업데이트된 위치 정보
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