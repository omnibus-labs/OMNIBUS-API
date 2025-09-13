package com.omnibus.web.rest.doodle.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * 낙서 조회 응답용 DTO
 * 문 상세 정보 조회 시 포함되는 개별 낙서 선 정보
 */
@Getter
@NoArgsConstructor
@AllArgsConstructor
public class DoodleResponseInfo {
    
    /**
     * 이 선을 그린 작성자의 고유 ID
     */
    private String authorUserId;
    
    /**
     * 선을 구성하는 상대 좌표(dx, dy) 객체의 배열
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