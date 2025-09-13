package com.omnibus.web.rest.door.dto;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * 문 꾸미기 수정 요청 DTO
 * PUT /mydoor/decoration API의 요청 데이터 구조
 */
@Getter
@Setter
@NoArgsConstructor
public class DoorDecorationUpdateRequest {
    
    /**
     * 새로운 문 색상 HEX 코드 (nullable)
     * 예: "#FFFFFF", "#FF5733"
     */
    private String color;
    
    /**
     * 새로 적용할 패턴의 ID (nullable)
     * null이면 패턴 제거
     */
    private String patternId;
    
    /**
     * 새로 적용할 손잡이의 ID (nullable)
     * null이면 손잡이 제거
     */
    private String handleId;
}