package com.omnibus.dto.obituary;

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
    private UserInfo user;
    
    /**
     * 옴니버스 회원 정보 DTO
     */
    @Getter
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class UserInfo {
        /**
         * 사용자 ID
         */
        private String id;
        
        /**
         * 사용자 이름
         */
        private String name;
        
        /**
         * 사용자 공개 식별자
         */
        private String publicIdentifier;
        
        /**
         * 프로필 이미지 URL
         */
        private String profileImageUrl;
    }
}