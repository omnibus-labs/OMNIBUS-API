-- users 를 가리키는 FK 에 ON DELETE 동작을 건다. 탈퇴(users 하드 삭제)가 이 표들 때문에 1451 로 막혔다.
--
-- 지금까지는 UserJpaDeleter 가 탈퇴 전에 표마다 명시적으로 지웠다. 그 목록에 새 표를 더하지 않으면 그 표에 행이 있는
-- 사용자만 탈퇴가 막히고, 활동이 없는 신규 가입자는 통과해 한동안 드러나지 않는다. 아래 표들이 그렇게 빠져 있었다.
-- 정리 규칙을 FK 에 선언하면 새 표마다 목록에 더할 일이 없고, 이 파일의 표는 JPA 를 거치지 않는 삭제에도 같게 정리된다.
-- 다만 users 행만 지운다고 탈퇴가 끝나지는 않는다. 기존 표들(secrets·timeline·postIt·relation·device_tokens)은
-- 여전히 UserJpaDeleter 가 지우고, 문(door)은 users 가 가리키는 쪽이라 Users 엔티티 cascade 가 지운다.
--
-- 명시적 삭제를 택했던 이유는 테스트의 H2 스키마가 엔티티 매핑에서 만들어져 CASCADE 를 따라가지 않는다는 것이었다
-- (V2026.09.18). 엔티티에 같은 @OnDelete 를 달아 H2 에도 같은 FK 가 생기게 한다. ddl-mode validate 는 ON DELETE 를
-- 검사하지 않으므로, 이 파일과 @OnDelete 가 어긋나지 않는지는 UserDeleteCascadeTest 가 행 단위로 확인한다.
--
-- CASCADE  : 탈퇴자의 기록. 상대가 있는 기록은 탈퇴자가 어느 쪽이든 지운다.
--            노크·포스트잇 크레딧·주인공개 권한은 오픈 베타 동안 결제가 아니라 광고 리워드라 함께 지운다.
--            실결제(PG)가 붙으면 거래 기록 보존 때문에 SET NULL 로 다시 본다.
-- SET NULL : 남겨야 하는 행. 리워드 콜백 기록(V2026.09.21)과 남의 문 전단지의 삭제자.
--
-- 레거시 doodle 은 엔티티가 없다. 남이 내 문에 남긴 행이 문 삭제를 막지 않도록 owner_door_id 도 CASCADE 로 둔다.
-- news_reads.user_id 는 엔티티에 연관이 없어(복합 키 컬럼) H2 에는 FK 가 없다. MySQL 에만 건다.
--
-- 이미 UserJpaDeleter 가 지우는 표(secrets·timeline·postIt·relation·device_tokens)는 건드리지 않는다.
-- 제약 이름은 원래 이름을 그대로 쓴다. V1 의 Hibernate 생성 이름만 읽을 수 있는 이름으로 바꾼다.

ALTER TABLE omnibus.user_blocks
    DROP FOREIGN KEY `fk_user_blocks_blocker`,
    DROP FOREIGN KEY `fk_user_blocks_blocked`;
ALTER TABLE omnibus.user_blocks
    ADD CONSTRAINT `fk_user_blocks_blocker` FOREIGN KEY (`blocker_user_id`) REFERENCES omnibus.`users` (`id`) ON DELETE CASCADE,
    ADD CONSTRAINT `fk_user_blocks_blocked` FOREIGN KEY (`blocked_user_id`) REFERENCES omnibus.`users` (`id`) ON DELETE CASCADE;

ALTER TABLE omnibus.knocks
    DROP FOREIGN KEY `fk_knocks_knocker`,
    DROP FOREIGN KEY `fk_knocks_door_owner`;
ALTER TABLE omnibus.knocks
    ADD CONSTRAINT `fk_knocks_knocker` FOREIGN KEY (`knocker_user_id`) REFERENCES omnibus.`users` (`id`) ON DELETE CASCADE,
    ADD CONSTRAINT `fk_knocks_door_owner` FOREIGN KEY (`door_owner_user_id`) REFERENCES omnibus.`users` (`id`) ON DELETE CASCADE;

ALTER TABLE omnibus.room_visits
    DROP FOREIGN KEY `fk_room_visits_owner`,
    DROP FOREIGN KEY `fk_room_visits_visitor`;
ALTER TABLE omnibus.room_visits
    ADD CONSTRAINT `fk_room_visits_owner` FOREIGN KEY (`owner_user_id`) REFERENCES omnibus.`users` (`id`) ON DELETE CASCADE,
    ADD CONSTRAINT `fk_room_visits_visitor` FOREIGN KEY (`visitor_user_id`) REFERENCES omnibus.`users` (`id`) ON DELETE CASCADE;

ALTER TABLE omnibus.door_activity_notifications
    DROP FOREIGN KEY `fk_door_activity_recipient`,
    DROP FOREIGN KEY `fk_door_activity_actor`;
ALTER TABLE omnibus.door_activity_notifications
    ADD CONSTRAINT `fk_door_activity_recipient` FOREIGN KEY (`recipient_user_id`) REFERENCES omnibus.`users` (`id`) ON DELETE CASCADE,
    ADD CONSTRAINT `fk_door_activity_actor` FOREIGN KEY (`actor_user_id`) REFERENCES omnibus.`users` (`id`) ON DELETE CASCADE;

ALTER TABLE omnibus.postit_attach_credits
    DROP FOREIGN KEY `fk_postit_attach_author`,
    DROP FOREIGN KEY `fk_postit_attach_door_owner`;
ALTER TABLE omnibus.postit_attach_credits
    ADD CONSTRAINT `fk_postit_attach_author` FOREIGN KEY (`author_user_id`) REFERENCES omnibus.`users` (`id`) ON DELETE CASCADE,
    ADD CONSTRAINT `fk_postit_attach_door_owner` FOREIGN KEY (`door_owner_user_id`) REFERENCES omnibus.`users` (`id`) ON DELETE CASCADE;

ALTER TABLE omnibus.postit_owner_only_entitlements
    DROP FOREIGN KEY `fk_postit_owner_only_user`;
ALTER TABLE omnibus.postit_owner_only_entitlements
    ADD CONSTRAINT `fk_postit_owner_only_user` FOREIGN KEY (`user_id`) REFERENCES omnibus.`users` (`id`) ON DELETE CASCADE;

ALTER TABLE omnibus.news_reads
    DROP FOREIGN KEY `fk_news_reads_user`;
ALTER TABLE omnibus.news_reads
    ADD CONSTRAINT `fk_news_reads_user` FOREIGN KEY (`user_id`) REFERENCES omnibus.`users` (`id`) ON DELETE CASCADE;

-- 한 행은 phone_number 와 target_user_id 중 하나만 채우므로 target 도 비우지 않고 지운다(V2026.08.27).
ALTER TABLE omnibus.obituary_contacts
    DROP FOREIGN KEY `FKgtqarkq0gk0b38gv252t1rrrj`,
    DROP FOREIGN KEY `FKot90l53aqi0o0u6ohsgly7yus`;
ALTER TABLE omnibus.obituary_contacts
    ADD CONSTRAINT `fk_obituary_contacts_owner` FOREIGN KEY (`owner_user_id`) REFERENCES omnibus.`users` (`id`) ON DELETE CASCADE,
    ADD CONSTRAINT `fk_obituary_contacts_target` FOREIGN KEY (`target_user_id`) REFERENCES omnibus.`users` (`id`) ON DELETE CASCADE;

ALTER TABLE omnibus.door_ad
    DROP FOREIGN KEY `fk_door_ad_owner`,
    DROP FOREIGN KEY `fk_door_ad_deleted_by`;
ALTER TABLE omnibus.door_ad
    ADD CONSTRAINT `fk_door_ad_owner` FOREIGN KEY (`door_owner_user_id`) REFERENCES omnibus.`users` (`id`) ON DELETE CASCADE,
    ADD CONSTRAINT `fk_door_ad_deleted_by` FOREIGN KEY (`deleted_by_user_id`) REFERENCES omnibus.`users` (`id`) ON DELETE SET NULL;

ALTER TABLE omnibus.rewarded_ad_verification
    DROP FOREIGN KEY `fk_reward_verification_user`;
ALTER TABLE omnibus.rewarded_ad_verification
    ADD CONSTRAINT `fk_reward_verification_user` FOREIGN KEY (`login_user_id`) REFERENCES omnibus.`users` (`id`) ON DELETE SET NULL;

ALTER TABLE omnibus.doodle
    DROP FOREIGN KEY `FKfmr2yu6hhahq7tlbv0crxinh6`,
    DROP FOREIGN KEY `FKoq0jdjcu9vijo4kw5vagsj6cf`;
ALTER TABLE omnibus.doodle
    ADD CONSTRAINT `fk_doodle_author` FOREIGN KEY (`author_user_id`) REFERENCES omnibus.`users` (`id`) ON DELETE CASCADE,
    ADD CONSTRAINT `fk_doodle_owner_door` FOREIGN KEY (`owner_door_id`) REFERENCES omnibus.`door` (`door_id`) ON DELETE CASCADE;
