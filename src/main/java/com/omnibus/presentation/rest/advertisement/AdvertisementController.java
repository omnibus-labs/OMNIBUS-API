package com.omnibus.presentation.rest.advertisement;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RestController;

import com.omnibus.application.advertisement.AdvertisementService;
import com.omnibus.presentation.rest.advertisement.dto.AdvertisementDeleteRequest;
import com.omnibus.presentation.rest.advertisement.dto.AdvertisementPositionUpdateRequest;
import com.omnibus.presentation.rest.advertisement.dto.AdvertisementPositionUpdateResponse;
import com.omnibus.presentation.rest.advertisement.swagger.AdvertisementControllerSwagger;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

/**
 * 광고 전단지 관련 API 컨트롤러
 */
@RestController
@RequiredArgsConstructor
@Slf4j
public class AdvertisementController implements AdvertisementControllerSwagger {

    private final AdvertisementService advertisementService;

    /**
     * 내 문의 광고 전단지 위치 수정
     * 
     * @param doorAdId 광고 ID
     * @param authorization Bearer 토큰
     * @param request 위치 수정 요청
     * @return 위치 수정 응답
     */
    @PatchMapping("/mydoor/ads/{doorAdId}/position")
    public ResponseEntity<AdvertisementPositionUpdateResponse> updateAdvertisementPosition(
            @PathVariable("doorAdId") String doorAdId,
            @RequestHeader("Authorization") String authorization,
            @Valid @RequestBody AdvertisementPositionUpdateRequest request) {

        log.info("광고 위치 수정 요청 - doorAdId: {}, position: dx={}, dy={}", 
                doorAdId, 
                request.getPosition().getDx(), 
                request.getPosition().getDy());

        // TODO: JWT 토큰에서 사용자 ID 추출
        // 현재는 임시로 하드코딩된 사용자 ID 사용
        String currentUserId = extractUserIdFromToken(authorization);

        AdvertisementPositionUpdateResponse response = advertisementService.updateAdvertisementPosition(
                doorAdId, currentUserId, request);

        log.info("광고 위치 수정 완료 - doorAdId: {}, userId: {}", doorAdId, currentUserId);

        return ResponseEntity.ok(response);
    }

    /**
     * 광고 전단지 삭제 (리워드 광고 시청 후)
     * 
     * @param doorAdId 광고 ID
     * @param authorization Bearer 토큰
     * @param request 삭제 요청 (리워드 토큰 포함)
     * @return 성공 시 204 No Content
     */
    @DeleteMapping("/doors/ads/{doorAdId}")
    public ResponseEntity<Void> deleteAdvertisement(
            @PathVariable("doorAdId") String doorAdId,
            @RequestHeader("Authorization") String authorization,
            @Valid @RequestBody AdvertisementDeleteRequest request) {

        log.info("광고 전단지 삭제 요청 - doorAdId: {}, rewardToken: {}", 
                doorAdId, maskToken(request.getRewardToken()));

        // TODO: JWT 토큰에서 사용자 ID 추출
        String currentUserId = extractUserIdFromToken(authorization);

        advertisementService.deleteAdvertisement(doorAdId, currentUserId, request);

        log.info("광고 전단지 삭제 완료 - doorAdId: {}, userId: {}", doorAdId, currentUserId);

        return ResponseEntity.noContent().build();
    }

    /**
     * Authorization 헤더에서 사용자 ID 추출
     * TODO: 실제 JWT 토큰 파싱 로직 구현 필요
     * 
     * @param authorization Bearer 토큰
     * @return 사용자 ID
     */
    private String extractUserIdFromToken(String authorization) {
        // 임시 구현 - 실제로는 JWT 토큰을 파싱해서 사용자 ID를 추출해야 함
        if (authorization != null && authorization.startsWith("Bearer ")) {
            String token = authorization.substring(7);
            // TODO: JWT 토큰 파싱 및 사용자 ID 추출
            // 현재는 임시로 통일된 사용자 ID 반환
            log.warn("임시 사용자 ID 사용 중 - JWT 토큰 파싱 로직 구현 필요");
            return "TEMP_USER_FOR_TESTING";
        }
        throw new IllegalArgumentException("유효하지 않은 Authorization 헤더입니다");
    }

    /**
     * 토큰을 마스킹하여 로그에 안전하게 출력
     * 
     * @param token 원본 토큰
     * @return 마스킹된 토큰
     */
    private String maskToken(String token) {
        if (token == null || token.length() <= 8) {
            return "***";
        }
        return token.substring(0, 4) + "***" + token.substring(token.length() - 4);
    }
}