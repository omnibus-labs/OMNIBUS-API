package com.omnibus.application.obituary;

import com.omnibus.domain.obituary.ObituaryContact;
import com.omnibus.domain.obituary.mapper.ObituaryContactMapper;
import com.omnibus.domain.users.Users;
import com.omnibus.infrastructure.exception.NotFoundException;
import com.omnibus.infrastructure.persistence.ObituaryContactRepository;
import com.omnibus.infrastructure.persistence.UserRepository;
import com.omnibus.presentation.rest.obituary.dto.ObituaryContactCreateRequest;
import com.omnibus.presentation.rest.obituary.dto.ObituaryContactListResponse;
import com.omnibus.presentation.rest.obituary.dto.ObituaryContactResponse;
import com.omnibus.presentation.rest.obituary.dto.ObituaryContactUpdateRequest;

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

}