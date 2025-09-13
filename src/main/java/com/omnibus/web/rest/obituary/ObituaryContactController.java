package com.omnibus.web.rest.obituary;

import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.omnibus.application.obituary.ObituaryContactService;
import com.omnibus.core.dto.ApiEntity;
import com.omnibus.web.rest.obituary.dto.ObituaryContactCountResponse;
import com.omnibus.web.rest.obituary.dto.ObituaryContactCreateRequest;
import com.omnibus.web.rest.obituary.dto.ObituaryContactListResponse;
import com.omnibus.web.rest.obituary.dto.ObituaryContactResponse;
import com.omnibus.web.rest.obituary.dto.ObituaryContactUpdateRequest;
import com.omnibus.web.rest.obituary.swagger.ObituaryContactControllerSwagger;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

/**
 * 부고 연락처 관련 API 컨트롤러
 * 부고 연락처 추가, 조회, 수정, 삭제 등을 담당
 */
@RestController
@RequiredArgsConstructor
@RequestMapping("/me/obituary-contacts")
public class ObituaryContactController implements ObituaryContactControllerSwagger {
    
    private final ObituaryContactService obituaryContactService;
    
    @Override
    @PostMapping
    public ApiEntity<ObituaryContactResponse> createObituaryContact(
            @RequestHeader("Authorization") String authorization,
            @Valid @RequestBody ObituaryContactCreateRequest request) {
        
        // TODO: Authorization 토큰에서 실제 사용자 ID를 추출해야 함
        // 현재는 인증 구현이 안되어 있어서 임시로 첫 번째 사용자 사용
        // 추후 인증 시스템 구현 시 다음과 같이 변경:
        // String currentUserId = jwtTokenProvider.getUserIdFromToken(authorization);
        
        // 임시: 첫 번째 사용자를 부고 연락처 소유자로 사용 (테스트용)
        // 실제로는 토큰에서 추출한 사용자 ID를 사용해야 함
        String tempOwnerUserId = "TEMP_USER_FOR_TESTING"; // 실제 구현 시 토큰에서 추출
        
        ObituaryContactResponse response = obituaryContactService.createObituaryContact(tempOwnerUserId, request);
        return ApiEntity.ok(response);
    }
    
    @Override
    @GetMapping
    public ApiEntity<ObituaryContactListResponse> getObituaryContacts(
            @RequestHeader("Authorization") String authorization) {
        
        // TODO: Authorization 토큰에서 실제 사용자 ID를 추출해야 함
        // 현재는 인증 구현이 안되어 있어서 임시로 첫 번째 사용자 사용
        // 추후 인증 시스템 구현 시 다음과 같이 변경:
        // String currentUserId = jwtTokenProvider.getUserIdFromToken(authorization);
        
        // 임시: 첫 번째 사용자의 부고 연락처 목록 조회 (테스트용)
        // 실제로는 토큰에서 추출한 사용자 ID를 사용해야 함
        String tempOwnerUserId = "TEMP_USER_FOR_TESTING"; // 실제 구현 시 토큰에서 추출
        
        ObituaryContactListResponse response = obituaryContactService.getObituaryContacts(tempOwnerUserId);
        return ApiEntity.ok(response);
    }
    
    @Override
    @PutMapping("/{contactId}")
    public ApiEntity<ObituaryContactResponse> updateObituaryContact(
            @RequestHeader("Authorization") String authorization,
            @PathVariable("contactId") String contactId,
            @Valid @RequestBody ObituaryContactUpdateRequest request) {
        
        // TODO: Authorization 토큰에서 실제 사용자 ID를 추출해야 함
        // 현재는 인증 구현이 안되어 있어서 임시로 첫 번째 사용자 사용
        // 추후 인증 시스템 구현 시 다음과 같이 변경:
        // String currentUserId = jwtTokenProvider.getUserIdFromToken(authorization);
        
        // 임시: 첫 번째 사용자를 부고 연락처 소유자로 사용 (테스트용)
        // 실제로는 토큰에서 추출한 사용자 ID를 사용해야 함
        String tempOwnerUserId = "TEMP_USER_FOR_TESTING"; // 실제 구현 시 토큰에서 추출
        
        ObituaryContactResponse response = obituaryContactService.updateObituaryContact(tempOwnerUserId, contactId, request);
        return ApiEntity.ok(response);
    }
    
    @Override
    @DeleteMapping("/{contactId}")
    public ApiEntity<Void> deleteObituaryContact(
            @RequestHeader("Authorization") String authorization,
            @PathVariable("contactId") String contactId) {
        
        // TODO: Authorization 토큰에서 실제 사용자 ID를 추출해야 함
        // 현재는 인증 구현이 안되어 있어서 임시로 첫 번째 사용자 사용
        // 추후 인증 시스템 구현 시 다음과 같이 변경:
        // String currentUserId = jwtTokenProvider.getUserIdFromToken(authorization);
        
        // 임시: 첫 번째 사용자를 부고 연락처 소유자로 사용 (테스트용)
        // 실제로는 토큰에서 추출한 사용자 ID를 사용해야 함
        String tempOwnerUserId = "TEMP_USER_FOR_TESTING"; // 실제 구현 시 토큰에서 추출
        
        obituaryContactService.deleteObituaryContact(tempOwnerUserId, contactId);
        return ApiEntity.ok(null);
    }
    
    @Override
    @GetMapping("/count")
    public ApiEntity<ObituaryContactCountResponse> getObituaryContactCount(
            @RequestHeader("Authorization") String authorization) {
        
        // TODO: Authorization 토큰에서 실제 사용자 ID를 추출해야 함
        // 현재는 인증 구현이 안되어 있어서 임시로 첫 번째 사용자 사용
        // 추후 인증 시스템 구현 시 다음과 같이 변경:
        // String currentUserId = jwtTokenProvider.getUserIdFromToken(authorization);
        
        // 임시: 첫 번째 사용자의 부고 연락처 개수 조회 (테스트용)
        // 실제로는 토큰에서 추출한 사용자 ID를 사용해야 함
        String tempOwnerUserId = "TEMP_USER_FOR_TESTING"; // 실제 구현 시 토큰에서 추출
        
        int count = obituaryContactService.getObituaryContactCount(tempOwnerUserId);
        ObituaryContactCountResponse response = ObituaryContactCountResponse.builder()
                .count(count)
                .build();
        
        return ApiEntity.ok(response);
    }
}