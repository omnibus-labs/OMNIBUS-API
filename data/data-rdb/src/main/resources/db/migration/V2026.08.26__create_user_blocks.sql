-- 사용자 차단(설정 > 차단 목록, 피드 「차단하기」) 테이블 추가.
--
-- 지금까지 차단은 클라이언트 in-memory 라 기기·세션을 바꾸면 사라졌고,
-- 서버가 피드를 만들 때 참고할 수 없었다. 차단 관계를 서버에 남긴다.
--
-- 한 행은 「blocker 가 blocked 를 차단했다」는 한 방향 사실이다.
-- 상호작용을 양방향으로 막을지는 읽는 쪽(피드 조회)이 정한다.
--
-- uk_user_blocks_pair 로 같은 상대를 두 번 차단해도 행이 늘지 않는다.
-- idx_user_blocks_blocked 는 차단당한 쪽에서 시작하는 조회(피드 역방향 제외)를 받는다.
--
-- 해제는 hard delete 다. DELETED_AT 은 BasicTime 이 공통으로 매핑하는 컬럼이라 형태만 맞춰 두고 쓰지 않는다.
-- soft delete 로 바꾸려면 유니크 키가 해제된 행까지 잡으므로 재차단이 막힌다.
CREATE TABLE IF NOT EXISTS `user_blocks` (
    `user_block_id` binary(16) NOT NULL,
    `CREATED_AT` datetime(6) NOT NULL,
    `UPDATED_AT` datetime(6) NOT NULL,
    `DELETED_AT` datetime(6) DEFAULT NULL,
    `blocker_user_id` binary(16) NOT NULL,
    `blocked_user_id` binary(16) NOT NULL,
    PRIMARY KEY (`user_block_id`),
    UNIQUE KEY `uk_user_blocks_pair` (`blocker_user_id`,`blocked_user_id`),
    KEY `idx_user_blocks_blocked` (`blocked_user_id`),
    CONSTRAINT `fk_user_blocks_blocker` FOREIGN KEY (`blocker_user_id`) REFERENCES `users` (`id`),
    CONSTRAINT `fk_user_blocks_blocked` FOREIGN KEY (`blocked_user_id`) REFERENCES `users` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
