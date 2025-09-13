package com.omnibus.web.rest.doodle.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * 낙서 선 DTO
 * 하나의 연속된 선을 나타내는 정보
 */
@Getter
@NoArgsConstructor
@AllArgsConstructor
public class DoodleLine {
    
    /**
     * 선을 구성하는 좌표 배열
     */
    private List<DoodleCoordinate> path;
    
    /**
     * 선의 HEX 색상 코드 (예: "#FF7AA9")
     */
    private String color;
    
    /**
     * 선의 굵기
     */
    private Double width;
}