package com.omnibus.application.door;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

/**
 * 문 관련 비즈니스 로직을 처리하는 서비스
 * 문 상세 정보 조회 등을 담당
 */
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
@Slf4j
public class DoorService {
    
}