package com.omnibus.web.rest.postit.dto;

import java.util.List;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * 포스트잇 내용 가리기 요청 DTO
 * PATCH /postits/{postitId} API의 요청 데이터 구조
 */
@Getter
@Setter
@NoArgsConstructor
public class PostitHiddenRangesUpdateRequest {
    
    /**
     * 가려진 텍스트의 범위 목록
     */
    @NotNull(message = "가려진 범위 목록은 필수입니다")
    @Valid
    private List<HiddenRange> hiddenRanges;
    
    /**
     * 가려진 텍스트 범위 DTO
     */
    @Getter
    @Setter
    @NoArgsConstructor
    public static class HiddenRange {
        /**
         * 시작 인덱스
         */
        @NotNull(message = "시작 인덱스는 필수입니다")
        private Integer start;
        
        /**
         * 끝 인덱스
         */
        @NotNull(message = "끝 인덱스는 필수입니다")
        private Integer end;
    }
}