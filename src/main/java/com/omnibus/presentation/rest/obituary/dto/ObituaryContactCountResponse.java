package com.omnibus.presentation.rest.obituary.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

/**
 * 부고 연락처 개수 응답 DTO
 */
@Getter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ObituaryContactCountResponse {
    
    /**
     * 부고 연락처 총 개수
     */
    private int count;
}