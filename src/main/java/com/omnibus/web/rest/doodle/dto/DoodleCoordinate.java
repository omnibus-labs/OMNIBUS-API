package com.omnibus.web.rest.doodle.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

/**
 * 낙서 좌표 DTO
 * 낙서 선을 구성하는 개별 좌표 정보
 */
@Getter
@NoArgsConstructor
@AllArgsConstructor
public class DoodleCoordinate {
    
    /**
     * X 좌표 (상대 좌표, 0.0 ~ 1.0)
     */
    private Double dx;
    
    /**
     * Y 좌표 (상대 좌표, 0.0 ~ 1.0)
     */
    private Double dy;
}