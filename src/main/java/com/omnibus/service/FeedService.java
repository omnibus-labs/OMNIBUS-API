package com.omnibus.service;

import java.util.Collections;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.omnibus.domain.Door;
import com.omnibus.dto.feed.FeedDoorsResponse;
import com.omnibus.dto.feed.FeedSequenceResponse;
import com.omnibus.repository.DoorRepository;

import lombok.RequiredArgsConstructor;

/** 피드 서비스 */
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class FeedService {
    
    private final DoorRepository doorRepository;
    
    /** 피드용 문 목록 조회 */
    public FeedDoorsResponse getDoorsForFeed(Integer limit) {
        // limit이 null이거나 0 이하인 경우 기본값 50 설정
        int pageSize = (limit != null && limit > 0) ? limit : 50;
        
        // 성능을 위해 최대 100개로 제한
        if (pageSize > 100) {
            pageSize = 100;
        }
        
        Pageable pageable = PageRequest.of(0, pageSize);
        List<Door> doors = doorRepository.findDoorsForFeed(pageable);
        
        // Door 엔티티를 DTO로 변환
        List<FeedDoorsResponse.DoorInfo> doorInfos = doors.stream()
                .map(this::convertToDoorInfo)
                .collect(Collectors.toList());
        
        return FeedDoorsResponse.builder()
                .doors(doorInfos)
                .build();
    }
    
    /**
     * 피드 순서 조회
     * 사용자가 문을 선택했을 때, 앞으로 스와이프할 전체 피드의 순서를 반환
     * 
     * @param startWithUserId 피드의 시작점이 될 사용자 ID (nullable)
     * @return 사용자 ID 순서 배열
     */
    public FeedSequenceResponse getFeedSequence(String startWithUserId) {
        // 전체 활성 사용자 ID 목록 조회 (사망하지 않은 사용자들)
        List<String> allUserIds = doorRepository.findAllActiveUserIds();
        
        // 시작점 사용자 ID가 지정된 경우 해당 ID를 맨 앞으로 이동
        if (startWithUserId != null && !startWithUserId.trim().isEmpty()) {
            UUID startUserId;
            try {
                startUserId = UUID.fromString(startWithUserId.trim());
            } catch (IllegalArgumentException e) {
                // 잘못된 UUID 형식인 경우 그냥 무시하고 전체 목록 반환
                return FeedSequenceResponse.builder()
                        .sequence(allUserIds)
                        .build();
            }
            
            String startUserIdStr = startUserId.toString();
            
            // 해당 사용자 ID가 목록에 있는지 확인
            if (allUserIds.contains(startUserIdStr)) {
                // 기존 위치에서 제거
                allUserIds.remove(startUserIdStr);
                // 맨 앞에 추가
                allUserIds.add(0, startUserIdStr);
            }
        }
        
        return FeedSequenceResponse.builder()
                .sequence(allUserIds)
                .build();
    }
    
    /** Door 엔티티를 DTO로 변환 */
    private FeedDoorsResponse.DoorInfo convertToDoorInfo(Door door) {
        return FeedDoorsResponse.DoorInfo.builder()
                .userId(door.getUser().getId().toString())
                .color(door.getColor())
                .patternImageUrl(door.getPattern() != null ? door.getPattern().getImageUrl() : null)
                .handleImageUrl(door.getHandle() != null ? door.getHandle().getImageUrl() : null)
                .build();
    }
}