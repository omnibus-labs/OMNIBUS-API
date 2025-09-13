package com.omnibus.web.rest.feed.dto;

import java.util.List;

import lombok.Builder;
import lombok.Getter;

/**
 * 피드 순서 조회 응답 DTO
 * GET /feed/sequence API의 응답 데이터 구조
 */
@Getter
@Builder
public class FeedSequenceResponse {
    
    /**
     * 피드 순서 배열 (사용자 ID 목록)
     * 첫 번째 요소가 시작점 사용자 ID
     */
    private List<String> sequence;
}