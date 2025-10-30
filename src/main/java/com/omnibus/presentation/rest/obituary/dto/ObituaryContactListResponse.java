package com.omnibus.presentation.rest.obituary.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * 부고 연락처 목록 조회 응답 DTO
 */
@Getter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ObituaryContactListResponse {
    
    /**
     * 부고 연락처 목록
     */
    private List<ObituaryContactResponse> contacts;
}