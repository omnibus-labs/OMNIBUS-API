package com.omnibus.application.doodle;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.omnibus.domain.door.Door;
import com.omnibus.infra.exception.NotFoundException;
import com.omnibus.infra.repository.DoorRepository;
import com.omnibus.web.rest.doodle.dto.Doodle;
import com.omnibus.web.rest.doodle.dto.DoodleLine;
import com.omnibus.web.rest.doodle.dto.DoodleUpdateRequest;
import com.omnibus.web.rest.doodle.dto.DoodleUpdateResponse;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * 낙서 관련 비즈니스 로직을 담당하는 서비스
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class DoodleService {
    
    private final DoorRepository doorRepository;
    private final ObjectMapper objectMapper;
    
    /**
     * 낙서 업데이트
     * 클라이언트에서 보내준 최종 낙서 데이터를 데이터베이스에 저장
     * 
     * @param doorOwnerUserId 문 주인의 사용자 ID
     * @param authorUserId 낙서 작성자의 사용자 ID
     * @param request 업데이트할 낙서 데이터
     * @return 업데이트된 전체 낙서 정보
     */
    @Transactional
    public DoodleUpdateResponse updateDoodles(String doorOwnerUserId, String authorUserId, DoodleUpdateRequest request) {
        // 문 주인의 문 조회
        Door door = doorRepository.findByUser_PublicIdentifier(doorOwnerUserId)
                .orElseThrow(() -> new NotFoundException("문을 찾을 수 없습니다."));
        
        // 기존 낙서 데이터 파싱
        List<Doodle> existingDoodles = parseDoodlesFromJson(door.getDoodlesJson());
        
        // 새로운 낙서 생성 (현재 작성자의 낙서)
        Doodle newDoodle = createNewDoodle(authorUserId, request.getDoodleLines());
        
        // 기존 낙서에서 현재 작성자의 낙서 제거 (덮어쓰기)
        existingDoodles.removeIf(doodle -> doodle.getAuthorUserId().equals(authorUserId));
        
        // 새로운 낙서가 비어있지 않다면 추가
        if (!request.getDoodleLines().isEmpty()) {
            existingDoodles.add(newDoodle);
        }
        
        // JSON으로 변환하여 데이터베이스에 저장
        String updatedDoodlesJson = convertDoodlesToJson(existingDoodles);
        door.updateDoodles(updatedDoodlesJson);
        doorRepository.save(door);
        
        log.info("낙서 업데이트 완료 - 문 주인: {}, 작성자: {}, 낙서 개수: {}", 
                doorOwnerUserId, authorUserId, existingDoodles.size());
        
        return new DoodleUpdateResponse(existingDoodles);
    }
    
    /**
     * JSON 문자열을 낙서 목록으로 파싱
     * 
     * @param doodlesJson JSON 문자열
     * @return 낙서 목록
     */
    private List<Doodle> parseDoodlesFromJson(String doodlesJson) {
        if (doodlesJson == null || doodlesJson.trim().isEmpty()) {
            return new ArrayList<>();
        }
        
        try {
            return objectMapper.readValue(doodlesJson, new TypeReference<List<Doodle>>() {});
        } catch (JsonProcessingException e) {
            log.warn("낙서 JSON 파싱 실패: {}", e.getMessage());
            return new ArrayList<>();
        }
    }
    
    /**
     * 낙서 목록을 JSON 문자열로 변환
     * 
     * @param doodles 낙서 목록
     * @return JSON 문자열
     */
    private String convertDoodlesToJson(List<Doodle> doodles) {
        if (doodles == null || doodles.isEmpty()) {
            return "[]";
        }
        
        try {
            return objectMapper.writeValueAsString(doodles);
        } catch (JsonProcessingException e) {
            log.error("낙서 JSON 변환 실패: {}", e.getMessage());
            return "[]";
        }
    }
    
    /**
     * 새로운 낙서 객체 생성
     * 
     * @param authorUserId 작성자 ID
     * @param doodleLines 낙서 선들
     * @return 새로운 낙서 객체
     */
    private Doodle createNewDoodle(String authorUserId, List<DoodleLine> doodleLines) {
        String doodleId = UUID.randomUUID().toString();
        String createdAt = Instant.now().toString();
        
        return new Doodle(doodleId, authorUserId, doodleLines, createdAt);
    }
}