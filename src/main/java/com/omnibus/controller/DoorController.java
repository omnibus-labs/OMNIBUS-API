package com.omnibus.controller;

import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.omnibus.controller.swagger.DoorControllerSwagger;
import com.omnibus.dto.ApiEntity;
import com.omnibus.dto.door.DecorationItemsResponse;
import com.omnibus.dto.door.DoorDecorationUpdateRequest;
import com.omnibus.dto.door.DoorDetailResponse;
import com.omnibus.dto.doodle.DoodleUpdateRequest;
import com.omnibus.dto.doodle.DoodleUpdateResponse;
import com.omnibus.dto.postit.PostitPositionUpdateRequest;
import com.omnibus.dto.postit.PostitPositionUpdateResponse;
import com.omnibus.service.DoorService;
import com.omnibus.service.DoodleService;
import com.omnibus.service.PostitService;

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
    private final DoodleService doodleService;
    private final PostitService postitService;
    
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
    
    /**
     * 문 꾸미기 아이템 목록 조회
     * 문 꾸미기 UI에 필요한 모든 선택 가능 아이템(패턴, 손잡이 등)의 목록을 조회
     * 
     * @param authorization 사용자 인증 토큰
     * @return 꾸미기 아이템 목록
     */
    @Override
    @GetMapping("/decoration-items")
    public ApiEntity<DecorationItemsResponse> getDecorationItems(
            @RequestHeader("Authorization") String authorization) {
        
        // TODO: Authorization 토큰 검증 로직 추가 필요
        // 현재는 인증 구현이 안되어 있어서 토큰 검증 생략
        
        DecorationItemsResponse response = doorService.getDecorationItems();
        return ApiEntity.ok(response);
    }
    
    /**
     * 내 문(My Door) 정보 조회
     * 현재 로그인한 사용자의 문에 대한 모든 정보를 조회
     * 
     * @param authorization 사용자 인증 토큰
     * @return 내 문 상세 정보
     */
    @Override
    @GetMapping("/mydoor")
    public ApiEntity<DoorDetailResponse> getMyDoorDetail(
            @RequestHeader("Authorization") String authorization) {
        
        // TODO: Authorization 토큰에서 실제 사용자 ID를 추출해야 함
        // 현재는 인증 구현이 안되어 있어서 임시로 첫 번째 사용자 사용
        // 추후 인증 시스템 구현 시 다음과 같이 변경:
        // String currentUserId = jwtTokenProvider.getUserIdFromToken(authorization);
        
        // 임시: 첫 번째 사용자의 문 조회 (테스트용)
        // 실제로는 토큰에서 추출한 사용자 ID를 사용해야 함
        String tempUserId = "TEMP_USER_FOR_TESTING"; // 실제 구현 시 토큰에서 추출
        
        DoorDetailResponse response = doorService.getMyDoorDetail(tempUserId);
        return ApiEntity.ok(response);
    }
    
    /**
     * 내 문 꾸미기 수정
     * 내 문의 기본 꾸미기 정보(색상, 패턴, 손잡이)를 업데이트
     * 
     * @param authorization 사용자 인증 토큰
     * @param updateRequest 수정할 꾸미기 정보
     * @return 수정된 문 상세 정보
     */
    @Override
    @PutMapping("/mydoor/decoration")
    public ApiEntity<DoorDetailResponse> updateMyDoorDecoration(
            @RequestHeader("Authorization") String authorization,
            @RequestBody DoorDecorationUpdateRequest updateRequest) {
        
        // TODO: Authorization 토큰에서 실제 사용자 ID를 추출해야 함
        // 현재는 인증 구현이 안되어 있어서 임시로 첫 번째 사용자 사용
        // 추후 인증 시스템 구현 시 다음과 같이 변경:
        // String currentUserId = jwtTokenProvider.getUserIdFromToken(authorization);
        
        // 임시: 첫 번째 사용자의 문 수정 (테스트용)
        // 실제로는 토큰에서 추출한 사용자 ID를 사용해야 함
        String tempUserId = "TEMP_USER_FOR_TESTING"; // 실제 구현 시 토큰에서 추출
        
        DoorDetailResponse response = doorService.updateMyDoorDecoration(tempUserId, updateRequest);
        return ApiEntity.ok(response);
    }
    
    /**
     * 내 문의 포스트잇 위치 수정
     * 내 문에 붙어있는 특정 포스트잇의 위치만 수정
     * 
     * @param authorization 사용자 인증 토큰
     * @param postitId 위치를 수정할 포스트잇의 고유 ID
     * @param updateRequest 새로운 위치 정보
     * @return 수정된 위치 정보
     */
    @PatchMapping("/mydoor/postits/{postitId}/position")
    public ApiEntity<PostitPositionUpdateResponse> updatePostitPosition(
            @RequestHeader("Authorization") String authorization,
            @PathVariable("postitId") String postitId,
            @RequestBody PostitPositionUpdateRequest updateRequest) {
        
        // TODO: Authorization 토큰에서 실제 사용자 ID를 추출해야 함
        // 현재는 인증 구현이 안되어 있어서 임시로 첫 번째 사용자 사용
        // 추후 인증 시스템 구현 시 다음과 같이 변경:
        // String currentUserId = jwtTokenProvider.getUserIdFromToken(authorization);
        
        // 임시: 첫 번째 사용자의 포스트잇 위치 수정 (테스트용)
        // 실제로는 토큰에서 추출한 사용자 ID를 사용해야 함
        String tempUserId = "TEMP_USER_FOR_TESTING"; // 실제 구현 시 토큰에서 추출
        
        PostitPositionUpdateResponse response = postitService.updatePostitPosition(tempUserId, postitId, updateRequest);
        return ApiEntity.ok(response);
    }
    
    /**
     * 포스트잇 삭제
     * 내 문에 붙어있거나 내가 작성한 포스트잇을 삭제
     * 
     * @param authorization 사용자 인증 토큰
     * @param postitId 삭제할 포스트잇의 고유 ID
     * @return 성공 시 본문 없이 상태 코드만 반환
     */
    @DeleteMapping("/mydoor/postits/{postitId}")
    public ApiEntity<Void> deletePostit(
            @RequestHeader("Authorization") String authorization,
            @PathVariable("postitId") String postitId) {
        
        // TODO: Authorization 토큰에서 실제 사용자 ID를 추출해야 함
        // 현재는 인증 구현이 안되어 있어서 임시로 첫 번째 사용자 사용
        // 추후 인증 시스템 구현 시 다음과 같이 변경:
        // String currentUserId = jwtTokenProvider.getUserIdFromToken(authorization);
        
        // 임시: 첫 번째 사용자의 포스트잇 삭제 (테스트용)
        // 실제로는 토큰에서 추출한 사용자 ID를 사용해야 함
        String tempUserId = "TEMP_USER_FOR_TESTING"; // 실제 구현 시 토큰에서 추출
        
        postitService.deletePostit(tempUserId, postitId);
        return ApiEntity.ok(null);
    }
    
    /**
     * 낙서 생성·수정
     * 피드(Feed)에서 보이는 다른 사용자의 문에 낙서를 생성한 뒤,
     * 해당 문의 전체 최신 낙서 데이터로 덮어씀
     * 
     * @param authorization 행위자(낙서하는 사람/지우는 사람)의 인증 토큰
     * @param userId 문 주인의 사용자 ID
     * @param request 최종적으로 저장될 문의 전체 낙서 데이터 배열
     * @return 업데이트된 문의 전체 낙서 목록
     */
    @PutMapping("/{userId}/doodles")
    public ApiEntity<DoodleUpdateResponse> updateDoodles(
            @RequestHeader("Authorization") String authorization,
            @PathVariable("userId") String userId,
            @RequestBody DoodleUpdateRequest request) {
        
        // TODO: Authorization 토큰에서 실제 사용자 ID를 추출해야 함
        // 현재는 인증 구현이 안되어 있어서 임시로 첫 번째 사용자 사용
        // 추후 인증 시스템 구현 시 다음과 같이 변경:
        // String currentUserId = jwtTokenProvider.getUserIdFromToken(authorization);
        
        // 임시: 첫 번째 사용자를 낙서 작성자로 사용 (테스트용)
        // 실제로는 토큰에서 추출한 사용자 ID를 사용해야 함
        String tempAuthorUserId = "TEMP_USER_FOR_TESTING"; // 실제 구현 시 토큰에서 추출
        
        DoodleUpdateResponse response = doodleService.updateDoodles(userId, tempAuthorUserId, request);
        return ApiEntity.ok(response);
    }
}