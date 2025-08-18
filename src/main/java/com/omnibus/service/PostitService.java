package com.omnibus.service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.omnibus.domain.Door;
import com.omnibus.domain.me.User;
import com.omnibus.dto.postit.PostitCreateRequest;
import com.omnibus.dto.postit.PostitHiddenRangesUpdateRequest;
import com.omnibus.dto.postit.PostitHiddenRangesUpdateResponse;
import com.omnibus.dto.postit.PostitPositionUpdateRequest;
import com.omnibus.dto.postit.PostitPositionUpdateResponse;
import com.omnibus.dto.postit.PostitResponse;
import com.omnibus.exception.ForbiddenException;
import com.omnibus.exception.NotFoundException;
import com.omnibus.repository.DoorRepository;
import com.omnibus.repository.UserRepository;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

/**
 * 포스트잇 관련 비즈니스 로직을 처리하는 서비스
 * 포스트잇 생성, 수정, 삭제 등을 담당
 */
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
@Slf4j
public class PostitService {
    
    private final DoorRepository doorRepository;
    private final UserRepository userRepository;
    private final ObjectMapper objectMapper;
    
    /**
     * 포스트잇 생성
     * 피드에서 보이는 다른 사용자의 문에 포스트잇을 생성하여 붙임
     * 
     * @param doorOwnerUserId 포스트잇을 붙일 문 주인의 사용자 ID
     * @param authorUserId 포스트잇을 작성하는 사용자 ID
     * @param createRequest 포스트잇 생성 요청 데이터
     * @return 생성된 포스트잇 정보
     * @throws NotFoundException 문 주인이나 작성자를 찾을 수 없는 경우
     */
    @Transactional
    public PostitResponse createPostit(String doorOwnerUserId, String authorUserId, PostitCreateRequest createRequest) {
        // 문 주인 사용자 ID 유효성 검증
        UUID doorOwnerUuid;
        try {
            doorOwnerUuid = UUID.fromString(doorOwnerUserId);
        } catch (IllegalArgumentException e) {
            throw new NotFoundException("잘못된 문 주인 사용자 ID 형식입니다: " + doorOwnerUserId);
        }
        
        // 작성자 사용자 ID 유효성 검증
        UUID authorUuid;
        try {
            authorUuid = UUID.fromString(authorUserId);
        } catch (IllegalArgumentException e) {
            throw new NotFoundException("잘못된 작성자 사용자 ID 형식입니다: " + authorUserId);
        }
        
        // 문 주인의 문 조회
        Door door = doorRepository.findByUserId(doorOwnerUuid);
        if (door == null) {
            throw new NotFoundException("해당 사용자의 문을 찾을 수 없습니다: " + doorOwnerUserId);
        }
        
        // 작성자 정보 조회
        User author = userRepository.findById(authorUuid)
                .orElseThrow(() -> new NotFoundException("작성자를 찾을 수 없습니다: " + authorUserId));
        
        // 새로운 포스트잇 데이터 생성
        PostitData newPostit = createNewPostit(door.getUser(), author, createRequest);
        
        // 기존 포스트잇 목록에 추가
        List<PostitData> existingPostits = parseExistingPostits(door.getPostitsJson());
        existingPostits.add(newPostit);
        
        // JSON으로 변환하여 Door 엔티티 업데이트
        try {
            String updatedPostitsJson = objectMapper.writeValueAsString(existingPostits);
            door.updatePostits(updatedPostitsJson);
            doorRepository.save(door);
        } catch (Exception e) {
            log.error("포스트잇 JSON 변환 실패: {}", e.getMessage());
            throw new RuntimeException("포스트잇 저장 중 오류가 발생했습니다", e);
        }
        
        // 응답 DTO 변환 후 반환
        return convertToPostitResponse(newPostit);
    }
    
    /**
     * 내 문의 포스트잇 위치 수정
     * 내 문에 붙어있는 특정 포스트잇의 위치만 수정
     * 
     * @param currentUserId 현재 로그인한 사용자 ID (문 주인)
     * @param postitId 위치를 수정할 포스트잇 ID
     * @param updateRequest 새로운 위치 정보
     * @return 수정된 위치 정보
     * @throws NotFoundException 문이나 포스트잇을 찾을 수 없는 경우
     */
    @Transactional
    public PostitPositionUpdateResponse updatePostitPosition(String currentUserId, String postitId, PostitPositionUpdateRequest updateRequest) {
        // 현재 사용자 ID 유효성 검증
        UUID userUuid;
        try {
            userUuid = UUID.fromString(currentUserId);
        } catch (IllegalArgumentException e) {
            throw new NotFoundException("잘못된 사용자 ID 형식입니다: " + currentUserId);
        }
        
        // 현재 사용자의 문 조회
        Door door = doorRepository.findByUserId(userUuid);
        if (door == null) {
            throw new NotFoundException("해당 사용자의 문을 찾을 수 없습니다: " + currentUserId);
        }
        
        // 기존 포스트잇 목록 파싱
        List<PostitData> existingPostits = parseExistingPostits(door.getPostitsJson());
        
        // 해당 포스트잇 찾기 및 위치 수정
        boolean postitFound = false;
        PostitData.Position updatedPosition = null;
        
        for (PostitData postit : existingPostits) {
            if (postitId.equals(postit.getId())) {
                // 포스트잇 위치 업데이트
                postit.getPosition().setDx(updateRequest.getPosition().getDx());
                postit.getPosition().setDy(updateRequest.getPosition().getDy());
                updatedPosition = postit.getPosition();
                postitFound = true;
                break;
            }
        }
        
        if (!postitFound) {
            throw new NotFoundException("해당 포스트잇을 찾을 수 없습니다: " + postitId);
        }
        
        // JSON으로 변환하여 Door 엔티티 업데이트
        try {
            String updatedPostitsJson = objectMapper.writeValueAsString(existingPostits);
            door.updatePostits(updatedPostitsJson);
            doorRepository.save(door);
        } catch (Exception e) {
            log.error("포스트잇 위치 수정 JSON 변환 실패: {}", e.getMessage());
            throw new RuntimeException("포스트잇 위치 수정 중 오류가 발생했습니다", e);
        }
        
        // 응답 DTO 생성 후 반환
        return PostitPositionUpdateResponse.builder()
                .position(PostitPositionUpdateResponse.Position.builder()
                        .dx(updatedPosition.getDx())
                        .dy(updatedPosition.getDy())
                        .build())
                .build();
    }
    
    /**
     * 포스트잇 내용 가리기 수정
     * 내가 작성한 포스트잇의 hiddenRanges 정보를 업데이트
     * 
     * @param currentUserId 현재 로그인한 사용자 ID (포스트잇 작성자)
     * @param postitId 수정할 포스트잇 ID
     * @param updateRequest 새로운 hiddenRanges 정보
     * @return 수정된 포스트잇 정보
     * @throws NotFoundException 포스트잇을 찾을 수 없는 경우
     * @throws ForbiddenException 포스트잇 작성자가 아닌 경우
     */
    @Transactional
    public PostitHiddenRangesUpdateResponse updatePostitHiddenRanges(String currentUserId, String postitId, PostitHiddenRangesUpdateRequest updateRequest) {
        // 현재 사용자 ID 유효성 검증
        UUID userUuid;
        try {
            userUuid = UUID.fromString(currentUserId);
        } catch (IllegalArgumentException e) {
            throw new NotFoundException("잘못된 사용자 ID 형식입니다: " + currentUserId);
        }
        
        // 모든 문에서 해당 포스트잇 찾기
        PostitData foundPostit = null;
        Door foundDoor = null;
        List<PostitData> allPostits = null;
        
        // 모든 문을 조회하여 해당 포스트잇 찾기
        List<Door> allDoors = doorRepository.findAll();
        for (Door door : allDoors) {
            List<PostitData> postits = parseExistingPostits(door.getPostitsJson());
            for (PostitData postit : postits) {
                if (postitId.equals(postit.getId())) {
                    foundPostit = postit;
                    foundDoor = door;
                    allPostits = postits;
                    break;
                }
            }
            if (foundPostit != null) break;
        }
        
        if (foundPostit == null) {
            throw new NotFoundException("해당 포스트잇을 찾을 수 없습니다: " + postitId);
        }
        
        // 권한 확인: 현재 사용자가 포스트잇 작성자인지 확인
        if (!currentUserId.equals(foundPostit.getAuthorUserId())) {
            throw new ForbiddenException("포스트잇 작성자만 내용을 가릴 수 있습니다");
        }
        
        // hiddenRanges 업데이트
        List<PostitData.HiddenRange> newHiddenRanges = updateRequest.getHiddenRanges().stream()
                .map(range -> {
                    PostitData.HiddenRange hiddenRange = new PostitData.HiddenRange();
                    hiddenRange.setStart(range.getStart());
                    hiddenRange.setEnd(range.getEnd());
                    return hiddenRange;
                })
                .toList();
        
        foundPostit.setHiddenRanges(newHiddenRanges);
        
        // JSON으로 변환하여 Door 엔티티 업데이트
        try {
            String updatedPostitsJson = objectMapper.writeValueAsString(allPostits);
            foundDoor.updatePostits(updatedPostitsJson);
            doorRepository.save(foundDoor);
        } catch (Exception e) {
            log.error("포스트잇 내용 가리기 JSON 변환 실패: {}", e.getMessage());
            throw new RuntimeException("포스트잇 내용 가리기 중 오류가 발생했습니다", e);
        }
        
        // 응답 DTO 생성 후 반환
        return PostitHiddenRangesUpdateResponse.builder()
                .id(foundPostit.getId())
                .doorOwnerId(foundPostit.getDoorOwnerId())
                .authorUserId(foundPostit.getAuthorUserId())
                .authorUserName(foundPostit.getAuthorUserName())
                .authorUserProfileImageUrl(foundPostit.getAuthorUserProfileImageUrl())
                .message(foundPostit.getMessage())
                .color(foundPostit.getColor())
                .position(PostitHiddenRangesUpdateResponse.Position.builder()
                        .dx(foundPostit.getPosition().getDx())
                        .dy(foundPostit.getPosition().getDy())
                        .build())
                .hiddenRanges(foundPostit.getHiddenRanges().stream()
                        .map(range -> PostitHiddenRangesUpdateResponse.HiddenRange.builder()
                                .start(range.getStart())
                                .end(range.getEnd())
                                .build())
                        .toList())
                .createdAt(foundPostit.getCreatedAt())
                .updatedAt(LocalDateTime.now())
                .build();
    }
    
    /**
     * 포스트잇 삭제
     * 내 문에 붙어있거나 내가 작성한 포스트잇을 삭제
     * 
     * @param currentUserId 현재 로그인한 사용자 ID
     * @param postitId 삭제할 포스트잇 ID
     * @throws NotFoundException 포스트잇을 찾을 수 없는 경우
     * @throws ForbiddenException 포스트잇 작성자도 문 주인도 아닌 경우
     */
    @Transactional
    public void deletePostit(String currentUserId, String postitId) {
        // 현재 사용자 ID 유효성 검증
        UUID userUuid;
        try {
            userUuid = UUID.fromString(currentUserId);
        } catch (IllegalArgumentException e) {
            throw new NotFoundException("잘못된 사용자 ID 형식입니다: " + currentUserId);
        }
        
        // 모든 문에서 해당 포스트잇 찾기
        PostitData foundPostit = null;
        Door foundDoor = null;
        List<PostitData> allPostits = null;
        
        // 모든 문을 조회하여 해당 포스트잇 찾기
        List<Door> allDoors = doorRepository.findAll();
        for (Door door : allDoors) {
            List<PostitData> postits = parseExistingPostits(door.getPostitsJson());
            for (PostitData postit : postits) {
                if (postitId.equals(postit.getId())) {
                    foundPostit = postit;
                    foundDoor = door;
                    allPostits = postits;
                    break;
                }
            }
            if (foundPostit != null) break;
        }
        
        if (foundPostit == null) {
            throw new NotFoundException("해당 포스트잇을 찾을 수 없습니다: " + postitId);
        }
        
        // 권한 확인: 현재 사용자가 포스트잇 작성자이거나 문 주인인지 확인
        boolean isAuthor = currentUserId.equals(foundPostit.getAuthorUserId());
        boolean isDoorOwner = currentUserId.equals(foundPostit.getDoorOwnerId());
        
        if (!isAuthor && !isDoorOwner) {
            throw new ForbiddenException("포스트잇 작성자 또는 문 주인만 삭제할 수 있습니다");
        }
        
        // 포스트잇 목록에서 해당 포스트잇 제거
        allPostits.removeIf(postit -> postitId.equals(postit.getId()));
        
        // JSON으로 변환하여 Door 엔티티 업데이트
        try {
            String updatedPostitsJson = objectMapper.writeValueAsString(allPostits);
            foundDoor.updatePostits(updatedPostitsJson);
            doorRepository.save(foundDoor);
        } catch (Exception e) {
            log.error("포스트잇 삭제 JSON 변환 실패: {}", e.getMessage());
            throw new RuntimeException("포스트잇 삭제 중 오류가 발생했습니다", e);
        }
    }
    
    /**
     * 새로운 포스트잇 데이터 생성
     * 
     * @param doorOwner 문 주인
     * @param author 작성자
     * @param createRequest 생성 요청 데이터
     * @return 생성된 포스트잇 데이터
     */
    private PostitData createNewPostit(User doorOwner, User author, PostitCreateRequest createRequest) {
        return PostitData.builder()
                .id(UUID.randomUUID().toString())
                .doorOwnerId(doorOwner.getId().toString())
                .authorUserId(author.getId().toString())
                .authorUserName(author.getName())
                .authorUserProfileImageUrl(author.getProfileImageUrl())
                .message(createRequest.getMessage())
                .color(createRequest.getColor())
                .position(PostitData.Position.builder()
                        .dx(createRequest.getPosition().getDx())
                        .dy(createRequest.getPosition().getDy())
                        .build())
                .hiddenRanges(new ArrayList<>()) // 초기에는 빈 배열
                .createdAt(LocalDateTime.now())
                .build();
    }
    
    /**
     * 기존 포스트잇 JSON 파싱
     * 
     * @param postitsJson 포스트잇 JSON 문자열
     * @return 포스트잇 데이터 리스트
     */
    private List<PostitData> parseExistingPostits(String postitsJson) {
        if (postitsJson == null || postitsJson.trim().isEmpty()) {
            return new ArrayList<>();
        }
        
        try {
            return objectMapper.readValue(postitsJson, new TypeReference<List<PostitData>>() {});
        } catch (Exception e) {
            log.warn("기존 포스트잇 JSON 파싱 실패: {}", e.getMessage());
            return new ArrayList<>();
        }
    }
    
    /**
     * PostitData를 PostitResponse DTO로 변환
     * 
     * @param postit 포스트잇 데이터
     * @return PostitResponse DTO
     */
    private PostitResponse convertToPostitResponse(PostitData postit) {
        return PostitResponse.builder()
                .id(postit.getId())
                .doorOwnerId(postit.getDoorOwnerId())
                .authorUserId(postit.getAuthorUserId())
                .authorUserName(postit.getAuthorUserName())
                .authorUserProfileImageUrl(postit.getAuthorUserProfileImageUrl())
                .message(postit.getMessage())
                .color(postit.getColor())
                .position(PostitResponse.Position.builder()
                        .dx(postit.getPosition().getDx())
                        .dy(postit.getPosition().getDy())
                        .build())
                .hiddenRanges(postit.getHiddenRanges().stream()
                        .map(range -> PostitResponse.HiddenRange.builder()
                                .start(range.getStart())
                                .end(range.getEnd())
                                .build())
                        .toList())
                .createdAt(postit.getCreatedAt())
                .build();
    }
    
    /**
     * JSON 저장용 포스트잇 데이터 클래스
     */
    @lombok.Data
    @lombok.Builder
    @lombok.NoArgsConstructor
    @lombok.AllArgsConstructor
    private static class PostitData {
        private String id;
        private String doorOwnerId;
        private String authorUserId;
        private String authorUserName;
        private String authorUserProfileImageUrl;
        private String message;
        private String color;
        private Position position;
        private List<HiddenRange> hiddenRanges;
        private LocalDateTime createdAt;
        
        @lombok.Data
        @lombok.Builder
        @lombok.NoArgsConstructor
        @lombok.AllArgsConstructor
        private static class Position {
            private Double dx;
            private Double dy;
        }
        
        @lombok.Data
        @lombok.Builder
        @lombok.NoArgsConstructor
        @lombok.AllArgsConstructor
        private static class HiddenRange {
            private Integer start;
            private Integer end;
        }
    }
}