-- LSH
-- 1) 동의 증적 테이블 신규 생성.
--    users 와 FK 로 묶지 않는다. 증적 테이블을 대상 엔티티의 생명주기와 분리해 두어야
--    탈퇴(UserJpaDeleter) 의 삭제 순서에 제약을 만들지 않는다.
--    탈퇴 시에는 개인정보 파기 원칙에 따라 UserJpaDeleter 가 명시적으로 함께 지운다.
CREATE TABLE IF NOT EXISTS omnibus.user_consent_history
(
    `user_consent_history_id` binary(16)   NOT NULL,
    `CREATED_AT`              datetime(6)  NOT NULL,
    `UPDATED_AT`              datetime(6)  NOT NULL,
    `DELETED_AT`              datetime(6)           DEFAULT NULL,
    `user_id`                 binary(16)   NOT NULL,
    `consent_type`            enum ('AD','MARKETING','PRIVACY','TERMS') NOT NULL,
    `agreed`                  tinyint(1)   NOT NULL,
    -- 선택 동의(MARKETING/AD) 는 대응 문서가 없어 NULL 이다.
    `version`                 varchar(255)          DEFAULT NULL,
    `consented_at`            datetime(6)  NOT NULL,
    -- IPv6 최대 45자
    `ip_address`              varchar(45)           DEFAULT NULL,
    `user_agent`              varchar(512)          DEFAULT NULL,
    PRIMARY KEY (`user_consent_history_id`),
    KEY `idx_user_consent_history_user_id` (`user_id`),
    KEY `idx_user_consent_history_user_type` (`user_id`, `consent_type`)
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4
  COLLATE = utf8mb4_0900_ai_ci;

-- 2) 광고 수신 동의 컬럼 추가 (Setting VO 의 adConsent).
--    컬럼명은 이웃한 marketing_consent 와 결을 맞춘다.
ALTER TABLE omnibus.users
    ADD COLUMN `ad_consent` tinyint(1) DEFAULT '0' AFTER `marketing_consent`;

-- 3) 기존 사용자 설정값 백필.
--    Users.setting / primarySetting 이 가입 로직에서 초기화된 적이 없어(UserMapper.niceMap 미설정)
--    Hibernate 가 embeddable 의 모든 컬럼에 명시적 NULL 을 INSERT 해 왔다.
--    컬럼 DEFAULT 는 INSERT 목록에서 빠질 때만 적용되므로 무효였다.
--    설정 조회/수정 API 가 NULL 을 만나 NPE 를 내지 않도록 false 로 채운다.
UPDATE omnibus.users
SET `allow_phone_search`            = COALESCE(`allow_phone_search`, 0),
    `marketing_consent`             = COALESCE(`marketing_consent`, 0),
    `ad_consent`                    = COALESCE(`ad_consent`, 0),
    `receive_non_relation_obituary` = COALESCE(`receive_non_relation_obituary`, 0),
    `inyeon_request`                = COALESCE(`inyeon_request`, 0),
    `inyeon_acceptance`             = COALESCE(`inyeon_acceptance`, 0),
    `new_memo`                      = COALESCE(`new_memo`, 0),
    `new_doodle`                    = COALESCE(`new_doodle`, 0),
    `flyer_deleted`                 = COALESCE(`flyer_deleted`, 0),
    `obi_app_noti`                  = COALESCE(`obi_app_noti`, 0),
    `obi_sms_noti`                  = COALESCE(`obi_sms_noti`, 0),
    `event_noti`                    = COALESCE(`event_noti`, 0),
    `is_premium`                    = COALESCE(`is_premium`, 0),
    `is_deceased`                   = COALESCE(`is_deceased`, 0),
    `is_admin`                      = COALESCE(`is_admin`, 0)
WHERE `allow_phone_search` IS NULL
   OR `marketing_consent` IS NULL
   OR `ad_consent` IS NULL
   OR `receive_non_relation_obituary` IS NULL
   OR `inyeon_request` IS NULL
   OR `inyeon_acceptance` IS NULL
   OR `new_memo` IS NULL
   OR `new_doodle` IS NULL
   OR `flyer_deleted` IS NULL
   OR `obi_app_noti` IS NULL
   OR `obi_sms_noti` IS NULL
   OR `event_noti` IS NULL
   OR `is_premium` IS NULL
   OR `is_deceased` IS NULL
   OR `is_admin` IS NULL;
