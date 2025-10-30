package com.omnibus.presentation.rest.obituary.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

/**
 * 부고 연락처 응답 DTO
 */
@Getter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ObituaryContactResponse {
    
    /**
     * 부고 연락처 고유 ID
     */
    private String id;
    
    /**
     * 수신자의 이름
     */
    private String name;
    
    /**
     * 일반 연락처 (옴니버스 비회원)
     */
    private String phoneNumber;
    
    /**
     * 옴니버스 회원 정보
     */
    private OmnibusUser omnibusUser;
    
    /**
     * 옴니버스 회원 정보 DTO
     */
    @Getter
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class OmnibusUser {
        /**
         * 사용자 ID
         */
        private String userId;
        
        /**
         * 사용자 코드
         */
        private String userCode;
    }
}