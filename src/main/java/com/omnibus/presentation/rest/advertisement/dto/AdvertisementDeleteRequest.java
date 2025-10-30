package com.omnibus.presentation.rest.advertisement.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * 광고 전단지 삭제 요청 DTO
 * DELETE /doors/ads/{doorAdId} API의 요청 데이터 구조
 */
@Getter
@Setter
@NoArgsConstructor
public class AdvertisementDeleteRequest {

    /**
     * 애드몹 서버 사이드 검증(SSV)을 위한 고유 토큰
     */
    @NotBlank(message = "리워드 토큰은 필수입니다")
    private String rewardToken;
}