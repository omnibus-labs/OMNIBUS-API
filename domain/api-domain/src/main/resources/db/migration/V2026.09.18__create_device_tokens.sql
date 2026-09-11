-- FCM 시스템 푸시를 받을 기기 토큰 표 추가.
--
-- 토큰 하나에 행 하나다(uk_device_tokens_token). 같은 기기에서 계정을 바꾸면 토큰은 그대로이고
-- 주인(user_id)만 바뀌어야 한다. 사용자별로 행을 두면 이전 계정의 행이 남아, 로그아웃한 사람의
-- 알림이 지금 쓰는 사람의 잠금화면에 뜬다.
--
-- token 은 ascii_bin 으로 둔다. FCM 토큰은 대소문자가 섞인 값이라 기본 콜레이션(utf8mb4_0900_ai_ci)
-- 으로 두면 대소문자만 다른 두 토큰이 유니크 키에서 같은 값으로 부딪힌다. 영숫자와 기호뿐이라
-- ascii 로 충분하고, 유니크 인덱스도 utf8mb4 의 4분의 1 크기가 된다.
--
-- last_registered_at 은 FCM 이 권하는 「토큰과 함께 남기는 시각」이다. 앱이 켜질 때마다 갱신되므로
-- 오래 갱신되지 않은 토큰은 지운 앱이나 버려진 기기의 것이다. 사용자당 상한(5개)을 넘으면 이 값이
-- 가장 오래된 것부터 지운다 — idx_device_tokens_user 가 그 조회를 받는다.
--
-- 탈퇴 시에는 UserJpaDeleter 가 명시적으로 지운다(다른 표와 같은 삭제 순서 규칙). ON DELETE CASCADE 로
-- 두지 않는 것은 테스트가 쓰는 H2 스키마가 엔티티 매핑에서 만들어져 그 동작을 따라가지 않기 때문이다.
-- DELETED_AT 은 BasicTime 이 공통으로 매핑하는 컬럼이라 형태만 맞춰 두고 쓰지 않는다.
CREATE TABLE IF NOT EXISTS `device_tokens` (
    `device_token_id` binary(16) NOT NULL,
    `CREATED_AT` datetime(6) NOT NULL,
    `UPDATED_AT` datetime(6) NOT NULL,
    `DELETED_AT` datetime(6) DEFAULT NULL,
    `user_id` binary(16) NOT NULL,
    `token` varchar(512) CHARACTER SET ascii COLLATE ascii_bin NOT NULL,
    `platform` varchar(10) NOT NULL,
    `last_registered_at` datetime(6) NOT NULL,
    PRIMARY KEY (`device_token_id`),
    UNIQUE KEY `uk_device_tokens_token` (`token`),
    KEY `idx_device_tokens_user` (`user_id`,`last_registered_at`),
    CONSTRAINT `fk_device_tokens_user` FOREIGN KEY (`user_id`) REFERENCES `users` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
