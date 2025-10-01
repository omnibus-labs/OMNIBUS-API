package com.omnibus.application.door;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

/**
 * 문과 광고 전단지 연동 서비스
 * Door의 ads_json 필드를 Advertisement 엔티티와 동기화
 */
@Service
@RequiredArgsConstructor
@Slf4j
@Transactional(readOnly = true)
public class DoorAdvertisementService {
}