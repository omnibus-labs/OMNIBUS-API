package com.omnibus.application.obituary;

import com.omnibus.domain.obituary.ObituaryContact;
import com.omnibus.domain.obituary.mapper.ObituaryContactMapper;
import com.omnibus.domain.users.Users;
import com.omnibus.infra.exception.NotFoundException;
import com.omnibus.infra.repository.ObituaryContactRepository;
import com.omnibus.infra.repository.UserRepository;
import com.omnibus.web.rest.obituary.dto.ObituaryContactCreateRequest;
import com.omnibus.web.rest.obituary.dto.ObituaryContactListResponse;
import com.omnibus.web.rest.obituary.dto.ObituaryContactResponse;
import com.omnibus.web.rest.obituary.dto.ObituaryContactUpdateRequest;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

/**
 * 부고 연락처 관련 비즈니스 로직을 담당하는 서비스
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class ObituaryContactService {
    
    private final ObituaryContactRepository obituaryContactRepository;
    private final UserRepository userRepository;
    private final ObituaryContactMapper obituaryContactMapper;
    
    /**
     * 부고 연락처 생성
     * 
     * @param ownerUserId 부고 연락처 소유자의 사용자 ID
     * @param request 부고 연락처 생성 요청 정보
     * @return 생성된 부고 연락처 정보
     */
    @Transactional
    public ObituaryContactResponse createObituaryContact(String ownerUserId, ObituaryContactCreateRequest request) {
        // 요청 유효성 검증
        if (!request.hasValidContact()) {
            throw new IllegalArgumentException("phoneNumber나 targetUserId 중 하나는 반드시 입력해야 합니다.");
        }
        
        // 소유자 사용자 조회 (임시로 공개 식별자로 조회)
        Users ownerUser = userRepository.findByPublicIdentifier(ownerUserId)
                .orElseThrow(() -> new NotFoundException("소유자 사용자를 찾을 수 없습니다: " + ownerUserId));
        
        // 대상 사용자 조회 (targetUserId가 있는 경우)
        Users targetUser = null;
        if (request.getTargetUserId() != null && !request.getTargetUserId().trim().isEmpty()) {
            targetUser = userRepository.findByPublicIdentifier(request.getTargetUserId().trim())
                    .orElseThrow(() -> new NotFoundException("대상 사용자를 찾을 수 없습니다: " + request.getTargetUserId()));
        }
        
        // 부고 연락처 생성
        ObituaryContact obituaryContact = ObituaryContact.builder()
                .ownerUser(ownerUser)
                .name(request.getName().trim())
                .phoneNumber(request.getPhoneNumber() != null ? request.getPhoneNumber().trim() : null)
                .targetUser(targetUser)
                .build();
        
        // 데이터베이스에 저장
        ObituaryContact savedContact = obituaryContactRepository.save(obituaryContact);
        
        log.info("부고 연락처 생성 완료 - 소유자: {}, 연락처 ID: {}, 이름: {}", 
                ownerUserId, savedContact.getId(), savedContact.getName());
        
        return obituaryContactMapper.toResponse(savedContact);
    }
    
    /**
     * 부고 연락처 목록 조회
     * 
     * @param ownerUserId 부고 연락처 소유자의 사용자 ID
     * @return 부고 연락처 목록
     */
    @Transactional(readOnly = true)
    public ObituaryContactListResponse getObituaryContacts(String ownerUserId) {
        // 소유자 사용자 조회 (임시로 공개 식별자로 조회)
        Users ownerUser = userRepository.findByPublicIdentifier(ownerUserId)
                .orElseThrow(() -> new NotFoundException("소유자 사용자를 찾을 수 없습니다: " + ownerUserId));
        
        // 부고 연락처 목록 조회 (생성일시 내림차순)
        List<ObituaryContact> contacts = obituaryContactRepository.findByOwnerUserOrderByCreatedAtDesc(ownerUser);
        
        // DTO로 변환
        List<ObituaryContactResponse> contactResponses = contacts.stream()
                .map(obituaryContactMapper::toResponse)
                .toList();
        
        log.info("부고 연락처 목록 조회 완료 - 소유자: {}, 연락처 개수: {}", 
                ownerUserId, contactResponses.size());
        
        return ObituaryContactListResponse.builder()
                .contacts(contactResponses)
                .build();
    }
    
    /**
     * 부고 연락처 수정
     * 
     * @param ownerUserId 부고 연락처 소유자의 사용자 ID
     * @param contactId 수정할 부고 연락처 ID
     * @param request 부고 연락처 수정 요청 정보
     * @return 수정된 부고 연락처 정보
     */
    @Transactional
    public ObituaryContactResponse updateObituaryContact(String ownerUserId, String contactId, ObituaryContactUpdateRequest request) {
        // 요청 유효성 검증
        if (!request.hasValidContact()) {
            throw new IllegalArgumentException("phoneNumber나 targetUserId 중 하나는 반드시 입력해야 합니다.");
        }
        
        // 소유자 사용자 조회 (임시로 공개 식별자로 조회)
        Users ownerUser = userRepository.findByPublicIdentifier(ownerUserId)
                .orElseThrow(() -> new NotFoundException("소유자 사용자를 찾을 수 없습니다: " + ownerUserId));
        
        // 부고 연락처 ID를 UUID로 변환
        UUID contactUuid;
        try {
            contactUuid = UUID.fromString(contactId);
        } catch (IllegalArgumentException e) {
            throw new NotFoundException("잘못된 부고 연락처 ID 형식입니다: " + contactId);
        }
        
        // 부고 연락처 조회 및 소유자 검증
        ObituaryContact obituaryContact = obituaryContactRepository.findById(contactUuid)
                .orElseThrow(() -> new NotFoundException("부고 연락처를 찾을 수 없습니다: " + contactId));
        
        // 소유자 검증
        if (!obituaryContact.getOwnerUser().getId().equals(ownerUser.getId())) {
            throw new NotFoundException("해당 부고 연락처에 대한 권한이 없습니다: " + contactId);
        }
        
        // 대상 사용자 조회 (targetUserId가 있는 경우)
        Users targetUser = null;
        if (request.getTargetUserId() != null && !request.getTargetUserId().trim().isEmpty()) {
            targetUser = userRepository.findByPublicIdentifier(request.getTargetUserId().trim())
                    .orElseThrow(() -> new NotFoundException("대상 사용자를 찾을 수 없습니다: " + request.getTargetUserId()));
        }
        
        // 부고 연락처 정보 업데이트
        obituaryContact.updateContact(
                request.getName(),
                request.getPhoneNumber() != null ? request.getPhoneNumber().trim() : null,
                targetUser
        );
        
        // 데이터베이스에 저장
        ObituaryContact updatedContact = obituaryContactRepository.save(obituaryContact);
        
        log.info("부고 연락처 수정 완료 - 소유자: {}, 연락처 ID: {}, 이름: {}", 
                ownerUserId, updatedContact.getId(), updatedContact.getName());
        
        return obituaryContactMapper.toResponse(updatedContact);
    }
    
    /**
     * 부고 연락처 삭제
     * 
     * @param ownerUserId 부고 연락처 소유자의 사용자 ID
     * @param contactId 삭제할 부고 연락처 ID
     */
    @Transactional
    public void deleteObituaryContact(String ownerUserId, String contactId) {
        // 소유자 사용자 조회 (임시로 공개 식별자로 조회)
        Users ownerUser = userRepository.findByPublicIdentifier(ownerUserId)
                .orElseThrow(() -> new NotFoundException("소유자 사용자를 찾을 수 없습니다: " + ownerUserId));
        
        // 부고 연락처 ID를 UUID로 변환
        UUID contactUuid;
        try {
            contactUuid = UUID.fromString(contactId);
        } catch (IllegalArgumentException e) {
            throw new NotFoundException("잘못된 부고 연락처 ID 형식입니다: " + contactId);
        }
        
        // 부고 연락처 조회 및 소유자 검증c
        ObituaryContact obituaryContact = obituaryContactRepository.findById(contactUuid)
                .orElseThrow(() -> new NotFoundException("부고 연락처를 찾을 수 없습니다: " + contactId));
        
        // 소유자 검증
        if (!obituaryContact.getOwnerUser().getId().equals(ownerUser.getId())) {
            throw new NotFoundException("해당 부고 연락처에 대한 권한이 없습니다: " + contactId);
        }
        
        // 부고 연락처 삭제
        obituaryContactRepository.delete(obituaryContact);
        
        log.info("부고 연락처 삭제 완료 - 소유자: {}, 연락처 ID: {}, 이름: {}", 
                ownerUserId, obituaryContact.getId(), obituaryContact.getName());
    }
    
    /**
     * 부고 연락처 개수 조회
     * 
     * @param ownerUserId 부고 연락처 소유자의 사용자 ID
     * @return 부고 연락처 개수
     */
    @Transactional(readOnly = true)
    public int getObituaryContactCount(String ownerUserId) {
        // 소유자 사용자 조회 (임시로 공개 식별자로 조회)
        Users ownerUser = userRepository.findByPublicIdentifier(ownerUserId)
                .orElseThrow(() -> new NotFoundException("소유자 사용자를 찾을 수 없습니다: " + ownerUserId));
        
        // 부고 연락처 개수 조회
        int count = obituaryContactRepository.countByOwnerUser(ownerUser);
        
        log.info("부고 연락처 개수 조회 완료 - 소유자: {}, 개수: {}", ownerUserId, count);
        
        return count;
    }
    
}