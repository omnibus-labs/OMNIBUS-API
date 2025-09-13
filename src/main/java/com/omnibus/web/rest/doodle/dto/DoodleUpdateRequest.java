package com.omnibus.web.rest.doodle.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * 낙서 업데이트 요청 DTO
 * 문에 낙서를 생성하거나 수정할 때 사용
 */
@Getter
@NoArgsConstructor
@AllArgsConstructor
public class DoodleUpdateRequest {
    
    /**
     * 최종적으로 저장될 문의 전체 낙서 데이터 배열
     */
    private List<DoodleLine> doodleLines;
}