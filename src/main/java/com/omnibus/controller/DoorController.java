package com.omnibus.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.omnibus.controller.swagger.DoorControllerSwagger;
import com.omnibus.dto.ApiEntity;
import com.omnibus.dto.door.DoorDetailResponse;
import com.omnibus.service.DoorService;

import lombok.RequiredArgsConstructor;

/**
 * 문 관련 API 컨트롤러
 * 문 상세 정보 조회 등을 담당
 */
@RestController
@RequiredArgsConstructor
@RequestMapping("/doors")
public class DoorController implements DoorControllerSwagger {
    
    private final DoorService doorService;
    
    /**
     * 피드 상세 정보 조회
     * 피드에서 특정 사용자의 문에 대한 모든 상세 정보를 조회
     * 
     * @param authorization 조회하는 사람(나)의 인증 토큰
     * @param userId 조회할 문 주인의 사용자 ID
     * @return 문 상세 정보
     */
    @Override
    @GetMapping("/by-user/{userId}")
    public ApiEntity<DoorDetailResponse> getDoorDetailByUserId(
            @RequestHeader("Authorization") String authorization,
            @PathVariable("userId") String userId) {
        
        // TODO: Authorization 토큰 검증 로직 추가 필요
        // 현재는 인증 구현이 안되어 있어서 토큰 검증 생략
        
        DoorDetailResponse response = doorService.getDoorDetailByUserId(userId);
        return ApiEntity.ok(response);
    }
}