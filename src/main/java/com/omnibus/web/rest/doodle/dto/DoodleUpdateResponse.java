package com.omnibus.web.rest.doodle.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * 낙서 업데이트 응답 DTO
 * 낙서 생성/수정 후 반환되는 최신 낙서 정보
 */
@Getter
@NoArgsConstructor
@AllArgsConstructor
public class DoodleUpdateResponse {
    
    /**
     * 업데이트된 문의 전체 낙서 목록
     */
    private List<Doodle> doodles;
}