-- 방 방문 기록 테이블 추가. 「누가 · 누구 방을 · 며칠에」 한 행이다.
--
-- 방 주인이 슬라이드 메뉴에서 보는 Today / Total 의 원본이다. 행 하나가 곧 중복 제거의
-- 단위라, 오늘 조회수는 오늘 날짜 행을 세고 누적 조회수는 전체 행을 센다. 조회할 때
-- DISTINCT 로 거를 필요도, 집계 배치를 따로 둘 필요도 없다.
--
-- uk_room_visits_daily 가 「같은 사람이 같은 방을 하루 한 번」을 DB 에서 막는다.
-- 애플리케이션에서 오늘 기록을 조회한 뒤 저장하면 문을 연달아 두드릴 때 두 요청이 같은
-- 답을 읽어 두 행이 들어간다. 저장은 이 키에 기대는 INSERT IGNORE 한 문장으로 한다.
--
-- 날짜는 KST 벽시계다. 앱이 「오늘」로 표시하는 날과 기준이 갈리면 자정 근처에서 Today
-- 가 사용자가 보는 날짜와 어긋난다. 노크의 무료 1회 초기화도 같은 기준이다.
--
-- idx_room_visits_today 는 Today 집계가 짚는 키다. 누적 집계는 이 키의 앞자리만 쓴다.
-- 주인·방문자 순서를 뒤집지 않는 것은 조회가 언제나 주인 기준이기 때문이다.
--
-- 방이 아니라 주인 사용자를 가리킨다. 아직 방을 만들지 않은 사용자도 방문될 수 있고,
-- 그때 방 식별자가 없어 방 기준으로는 기록할 자리가 없다.
CREATE TABLE IF NOT EXISTS `room_visits` (
    `room_visit_id` binary(16) NOT NULL,
    `CREATED_AT` datetime(6) NOT NULL,
    `UPDATED_AT` datetime(6) NOT NULL,
    `DELETED_AT` datetime(6) DEFAULT NULL,
    `owner_user_id` binary(16) NOT NULL,
    `visitor_user_id` binary(16) NOT NULL,
    `visited_on` date NOT NULL,
    PRIMARY KEY (`room_visit_id`),
    UNIQUE KEY `uk_room_visits_daily` (`owner_user_id`,`visitor_user_id`,`visited_on`),
    KEY `idx_room_visits_today` (`owner_user_id`,`visited_on`),
    CONSTRAINT `fk_room_visits_owner` FOREIGN KEY (`owner_user_id`) REFERENCES `users` (`id`),
    CONSTRAINT `fk_room_visits_visitor` FOREIGN KEY (`visitor_user_id`) REFERENCES `users` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
