-- 노크(피드 > 문 두드리기)와 방문 허가 테이블 추가.
--
-- 노크·노크 알림·방문 허가를 한 행으로 둔다. 셋은 같은 사건의 단계일 뿐이라
-- 테이블을 나누면 「알림 id 와 노크 id 가 어긋나 허가 API 를 못 부른다」는 문제가 그대로 생긴다.
-- 한 행이면 클라이언트가 받는 알림 id 가 곧 노크 id 이고, 허가·삭제가 같은 키로 이어진다.
--   문 주인이 보는 「받은 노크」 = 이 행 (상대는 knocker)
--   방문자가 보는 「방문 허가」 = granted_at 이 찍힌 이 행 (상대는 door_owner)
--
-- 시각은 모두 KST(Asia/Seoul) 벽시계로 적는다. 무료 노크 1회가 KST 자정에 초기화되므로
-- 날짜와 만료 시각의 기준이 갈리면 자정 근처에서 판정이 어긋난다. 기준을 하나로 둔다.
--
-- free_knocked_on 은 무료 노크일 때만 KST 날짜가 들어가고 유료 노크는 NULL 이다.
-- uk_knocks_free_daily 가 「같은 사람에게 하루 무료 1회」를 DB 에서 막는다.
-- MySQL 유니크 키는 NULL 을 중복으로 보지 않으므로 유료 노크는 몇 번이든 들어간다.
-- 애플리케이션 검사만으로는 연타·재시도가 겹칠 때 두 행이 들어간다.
--
-- uk_knocks_payment 는 같은 결제 식별자로 노크가 두 번 만들어지는 것을 막는다(멱등).
--
-- 삭제는 hard delete 를 쓰지 않는다. 행이 사라지면 무료 1회 판정과 방문 가능 여부까지 함께 사라진다.
-- 지운 쪽의 목록에서만 빠지도록 knocker_deleted_at / owner_deleted_at 을 따로 둔다.
-- DELETED_AT 은 BasicTime 이 공통으로 매핑하는 컬럼이라 형태만 맞춰 두고 쓰지 않는다.
--
-- 차단은 컬럼으로 남기지 않는다. 노크 이후에 차단할 수도 있어 조회 시점에 user_blocks 를 보고 거른다.
CREATE TABLE IF NOT EXISTS `knocks` (
    `knock_id` binary(16) NOT NULL,
    `CREATED_AT` datetime(6) NOT NULL,
    `UPDATED_AT` datetime(6) NOT NULL,
    `DELETED_AT` datetime(6) DEFAULT NULL,
    `knocker_user_id` binary(16) NOT NULL,
    `door_owner_user_id` binary(16) NOT NULL,
    `free_knocked_on` date DEFAULT NULL,
    `payment_id` varchar(100) DEFAULT NULL,
    `expires_at` datetime(6) NOT NULL,
    `granted_at` datetime(6) DEFAULT NULL,
    `visit_expires_at` datetime(6) DEFAULT NULL,
    `knocker_deleted_at` datetime(6) DEFAULT NULL,
    `owner_deleted_at` datetime(6) DEFAULT NULL,
    PRIMARY KEY (`knock_id`),
    UNIQUE KEY `uk_knocks_free_daily` (`knocker_user_id`,`door_owner_user_id`,`free_knocked_on`),
    UNIQUE KEY `uk_knocks_payment` (`payment_id`),
    KEY `idx_knocks_owner_inbox` (`door_owner_user_id`,`expires_at`),
    KEY `idx_knocks_visit_access` (`knocker_user_id`,`door_owner_user_id`,`visit_expires_at`),
    CONSTRAINT `fk_knocks_knocker` FOREIGN KEY (`knocker_user_id`) REFERENCES `users` (`id`),
    CONSTRAINT `fk_knocks_door_owner` FOREIGN KEY (`door_owner_user_id`) REFERENCES `users` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
