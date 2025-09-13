package com.omnibus.web.rest.door;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.omnibus.application.door.MyDoorService;
import com.omnibus.core.dto.ApiEntity;
import com.omnibus.web.rest.door.dto.MyDoorResponse;
import com.omnibus.web.rest.door.swagger.MyDoorControllerSwagger;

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
     * @return 내 문 정보
     */
    @Override
    @GetMapping("/mydoor")
    public ApiEntity<MyDoorResponse> getMyDoor() {
        
        // TODO: SecurityContextHolder에서 현재 로그인한 사용자 ID 추출
        // String currentUserId = SecurityContextHolder.getContext().getAuthentication().getName();
        
        // 임시: 첫 번째 사용자의 문 조회 (테스트용)
        // 실제로는 토큰에서 추출한 사용자 ID를 사용해야 함
        String tempUserId = "TEMP_USER_FOR_TESTING"; // 실제 구현 시 토큰에서 추출
        
        MyDoorResponse response = myDoorService.getMyDoor(tempUserId);
        return ApiEntity.ok(response);
    }
}