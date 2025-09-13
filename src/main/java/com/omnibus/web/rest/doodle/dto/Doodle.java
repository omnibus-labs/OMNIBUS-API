package com.omnibus.web.rest.doodle.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * 낙서 DTO
 * 개별 낙서 작품 정보 (작성자별로 구분)
 */
@Getter
@NoArgsConstructor
@AllArgsConstructor
public class Doodle {
    
    /**
     * 낙서 고유 ID
     */
    private String id;
    
    /**
     * 낙서 작성자의 사용자 ID
     */
    private String authorUserId;
    
    /**
     * 낙서를 구성하는 선들
     */
    private List<DoodleLine> doodleLines;
    
    /**
     * 낙서 생성 시간 (ISO 8601 형식)
     */
    private String createdAt;
}