-- 앱 잠금 비밀번호(4자리)를 사용자당 한 행으로 둔다. 평문 대신 bcrypt 해시만 남긴다.
-- uk_user_lock_passwords_user 가 동시에 들어온 최초 설정을 하나만 받는다.
-- failed_attempts·locked_until 은 연속 실패 잠금 상태다. 4자리는 경우의 수가 1만이라 시도 제한이 실제 방어선이다.
-- 탈퇴(users 하드 삭제) 시 함께 지운다. 엔티티의 @OnDelete 와 같다.
-- 롤백: DROP TABLE omnibus.user_lock_passwords;
CREATE TABLE IF NOT EXISTS `user_lock_passwords` (
    `user_lock_password_id` binary(16) NOT NULL,
    `CREATED_AT` datetime(6) NOT NULL,
    `UPDATED_AT` datetime(6) NOT NULL,
    `DELETED_AT` datetime(6) DEFAULT NULL,
    `user_id` binary(16) NOT NULL,
    `password_hash` varchar(100) NOT NULL,
    `failed_attempts` int NOT NULL DEFAULT '0',
    `locked_until` datetime(6) DEFAULT NULL,
    PRIMARY KEY (`user_lock_password_id`),
    UNIQUE KEY `uk_user_lock_passwords_user` (`user_id`),
    CONSTRAINT `fk_user_lock_passwords_user` FOREIGN KEY (`user_id`) REFERENCES `users` (`id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
