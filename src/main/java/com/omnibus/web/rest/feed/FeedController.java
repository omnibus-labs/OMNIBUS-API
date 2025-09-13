package com.omnibus.web.rest.feed;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.omnibus.application.feed.FeedService;
import com.omnibus.core.dto.ApiEntity;
import com.omnibus.web.rest.feed.dto.FeedDoorsResponse;
import com.omnibus.web.rest.feed.dto.FeedSequenceResponse;
import com.omnibus.web.rest.feed.swagger.FeedControllerSwagger;

import lombok.RequiredArgsConstructor;

/**
 * 피드 관련 API 컨트롤러
 * 우주 화면의 문 목록 조회 등을 담당
 */
@RestController
@RequiredArgsConstructor
@RequestMapping
public class FeedController implements FeedControllerSwagger {
    
    private final FeedService feedService;
    
    /**
     * 피드 조회 (시각 정보)
     * 우주 화면에 떠다니는 여러 개의 문을 표시하기 위한 가벼운 시각 정보 목록을 조회
     * 
     * @param authorization 사용자 인증 토큰
     * @param limit 한 번에 가져올 문 개수 (기본값: 50)
     * @return 피드용 문 목록
     */
    @Override
    @GetMapping("/universe/doors")
    public ApiEntity<FeedDoorsResponse> getDoorsForFeed(
            //@RequestHeader("Authorization") String authorization,
            @RequestParam(value = "limit", required = false) Integer limit) {
        
        // TODO: Authorization 토큰 검증 로직 추가 필요
        // 현재는 인증 구현이 안되어 있어서 토큰 검증 생략
        
        FeedDoorsResponse response = feedService.getDoorsForFeed(limit);
        return ApiEntity.ok(response);
    }
    
    /**
     * 피드 순서 조회
     * 사용자가 문을 선택했을 때, 앞으로 스와이프할 전체 피드의 순서를 조회
     * 
     * @param startWithUserId 피드의 시작점이 될 사용자 ID (선택사항)
     * @return 사용자 ID 순서 배열
     */
    @Override
    @GetMapping("/feed/sequence")
    public ApiEntity<FeedSequenceResponse> getFeedSequence(
            @RequestParam(value = "startWithUserId", required = false) String startWithUserId) {
        
        FeedSequenceResponse response = feedService.getFeedSequence(startWithUserId);
        return ApiEntity.ok(response);
    }
}