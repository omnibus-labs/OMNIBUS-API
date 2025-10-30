package com.omnibus.presentation.rest.obituary.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

import jakarta.validation.constraints.NotBlank;

/**
 * 부고 연락처 생성 요청 DTO
 */
@Getter
@NoArgsConstructor
@AllArgsConstructor
public class ObituaryContactCreateRequest {
    
    /**
     * 수신자의 이름 (필수)
     */
    @NotBlank(message = "이름은 필수입니다.")
    private String name;
    
    /**
     * 일반 연락처 (옴니버스 비회원)
     * phoneNumber와 targetUserId 중 하나는 반드시 존재해야 함
     */
    private String phoneNumber;
    
    /**
     * 옴니버스 회원일 경우 해당 유저의 ID
     * phoneNumber와 targetUserId 중 하나는 반드시 존재해야 함
     */
    private String targetUserId;
    
    /**
     * phoneNumber나 targetUserId 중 하나는 반드시 존재하는지 검증
     */
    public boolean hasValidContact() {
        return (phoneNumber != null && !phoneNumber.trim().isEmpty()) || 
               (targetUserId != null && !targetUserId.trim().isEmpty());
    }
}