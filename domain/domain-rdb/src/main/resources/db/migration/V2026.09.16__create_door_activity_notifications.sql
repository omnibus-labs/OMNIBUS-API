-- 앱 내 알림함(inbox) 중 「활동 탭 > 포스트잇·낙서」 표 추가.
--
-- 포스트잇 행을 그대로 알림으로 쓰지 않고 표를 따로 두는 이유는 두 가지다.
--
--   1) 낙서에는 대응하는 행이 없다. 낙서는 문의 자산 한 칸(door.doodle_image_asset_id)을 갈아 끼우는
--      방식이라 「누가 언제 남겼다」는 사건이 어디에도 남지 않는다. 포스트잇만 알림이 되고 낙서는
--      안 되는 절름발이 목록이 된다.
--   2) 읽음·삭제는 받는 사람 쪽 상태다. 포스트잇을 지웠다고 알림까지 사라지면 안 되고, 알림을 치웠다고
--      문에 붙은 포스트잇이 떨어지면 안 된다. 두 수명은 처음부터 다르다.
--
-- 노크(knocks)와 같은 inbox 규칙을 쓴다 — 목록 · 미읽음 수 · 일괄 읽음 · 개별 삭제.
-- 다른 점은 기한이다. 노크는 24시간이 지나면 목록에서 빠지지만 문에 남은 흔적은 만료되지 않는다.
--
-- related_entity_id 에는 외래 키를 걸지 않는다. 가리키는 표가 종류마다 다르고(postIt / asset),
-- 포스트잇은 완전 삭제가 있으며 낙서 이미지는 교체될 때 회수 대상이 되어 대상이 먼저 사라질 수 있다.
-- 알림은 「그런 일이 있었다」는 기록이라 대상이 사라져도 남는다.
--
-- 삭제는 하드 딜리트를 쓰지 않는다. 행이 사라지면 「이미 알림을 만들었는가」를 알 수 없어 같은 사건으로
-- 알림이 다시 만들어질 여지가 생긴다. 치운 쪽에서만 빠지도록 dismissed_at 을 둔다.
-- DELETED_AT 은 BasicTime 이 공통으로 매핑하는 컬럼이라 형태만 맞춰 두고 쓰지 않는다.
--
-- 차단은 컬럼으로 남기지 않는다. 알림을 받은 뒤에 차단할 수도 있어 조회 시점에 user_blocks 를 보고
-- 거른다. 노크(KnockRepository.findReceivedKnocks)와 같은 판정이다.
CREATE TABLE IF NOT EXISTS `door_activity_notifications` (
    `door_activity_notification_id` binary(16) NOT NULL,
    `CREATED_AT` datetime(6) NOT NULL,
    `UPDATED_AT` datetime(6) NOT NULL,
    `DELETED_AT` datetime(6) DEFAULT NULL,
    `recipient_user_id` binary(16) NOT NULL,
    `actor_user_id` binary(16) NOT NULL,
    `activity_type` varchar(20) NOT NULL,
    `related_entity_id` binary(16) DEFAULT NULL,
    `read_at` datetime(6) DEFAULT NULL,
    `dismissed_at` datetime(6) DEFAULT NULL,
    PRIMARY KEY (`door_activity_notification_id`),
    -- 목록 조회: 받는 사람 → 치우지 않은 것 → 최근 순. 세 컬럼이 조회 순서 그대로다.
    KEY `idx_door_activity_inbox` (`recipient_user_id`,`dismissed_at`,`CREATED_AT`),
    -- 미읽음 수(MyDoor 뱃지): 문을 여는 화면마다 부르는 조회라 따로 덮어 둔다.
    KEY `idx_door_activity_unread` (`recipient_user_id`,`dismissed_at`,`read_at`),
    CONSTRAINT `fk_door_activity_recipient` FOREIGN KEY (`recipient_user_id`) REFERENCES `users` (`id`),
    CONSTRAINT `fk_door_activity_actor` FOREIGN KEY (`actor_user_id`) REFERENCES `users` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
