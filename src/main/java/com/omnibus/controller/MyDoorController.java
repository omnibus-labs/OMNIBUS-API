package com.omnibus.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.omnibus.controller.swagger.MyDoorControllerSwagger;
import com.omnibus.dto.ApiEntity;
import com.omnibus.dto.door.MyDoorResponse;
import com.omnibus.service.MyDoorService;

import lombok.RequiredArgsConstructor;

/**
 * 내 문(My Door) 관련 API 컨트롤러
 * 내 문 정보 조회를 담당
 */
@RestController
@RequiredArgsConstructor
@RequestMapping
public class MyDoorController implements MyDoorControllerSwagger {
    
    private final MyDoorService myDoorService;
    
    /**
     * 내 문(My Door) 정보 조회
     * 현재 로그인한 사용자의 문에 대한 모든 정보를 조회
     * 
     * @param authorization 사용자 인증 토큰
     * @return 내 문 정보
     */
    @Override
    @GetMapping("/mydoor")
    public ApiEntity<MyDoorResponse> getMyDoor(
            @RequestHeader("Authorization") String authorization) {
        
        // TODO: Authorization 토큰에서 실제 사용자 ID를 추출해야 함
        // 현재는 인증 구현이 안되어 있어서 임시로 첫 번째 사용자 사용
        // 추후 인증 시스템 구현 시 다음과 같이 변경:
        // String currentUserId = jwtTokenProvider.getUserIdFromToken(authorization);
        
        // 임시: 첫 번째 사용자의 문 조회 (테스트용)
        // 실제로는 토큰에서 추출한 사용자 ID를 사용해야 함
        String tempUserId = "TEMP_USER_FOR_TESTING"; // 실제 구현 시 토큰에서 추출
        
        MyDoorResponse response = myDoorService.getMyDoor(tempUserId);
        return ApiEntity.ok(response);
    }
}