-- 이 파일은 처음에 V2026.09.14 로 들어왔다가 V2026.09.15 로 올라왔다.
-- 같은 날 머지된 V2026.09.14__prop_palette_order_from_planning_mockup.sql 과 번호가 겹쳐,
-- Flyway 가 <Found more than one migration with version 2026.09.14> 로 기동에서 멈췄다.
-- 팔레트 쪽을 올리지 않고 이쪽을 올린 것은 그 파일이 저장된 colorIndex 를 1 - x 로 뒤집는,
-- 두 번 돌리면 안 되는 문장을 담고 있기 때문이다. 반면 이 파일은 CREATE TABLE IF NOT EXISTS 라
-- 이미 적용된 환경에서 다시 돌아도 아무 일이 일어나지 않는다.
--
-- AdMob 보상형 광고 서버 사이드 검증(SSV) 기록.
--
-- Google 이 서명한 콜백 1건 = 이 표의 1행이고, 전단지 삭제 1회가 그 행을 소비한다.
-- 지금까지 서버는 앱이 보낸 rewardedAdCompleted 를 그대로 믿었다. 그 값은 앱이 만드는 boolean 이라
-- 광고를 보지 않고도 true 를 보낼 수 있었고, 그러면 전단지 삭제가 사실상 무료였다.
-- Google 이 「리워드를 지급했다」고 서명해 준 사실만 여기 남기고, 삭제는 그 사실 하나당 한 번만 허용한다.
--
-- transaction_id UNIQUE 가 두 가지를 동시에 막는다.
--   * 같은 콜백이 두 번 도착해도 행이 하나만 생긴다(Google 재전송 대비 멱등)
--   * 애플리케이션 조회만으로는 동시 도착 시 두 행이 들어간다. 키가 있어야 경합까지 막힌다
--
-- consumed_at 이 NULL 인 행이 「아직 쓰지 않은 리워드」다. 행을 지우거나 덮지 않고 시각만 찍는 것은,
-- 「언제 받아서 언제 어느 전단지에 썼는지」가 광고 정산·CS 의 근거이기 때문이다.
--
-- signature_verified 는 저장된 행에서 항상 TRUE 다. 서명 검증에 실패한 콜백은 저장하지 않는다.
-- 이 엔드포인트는 인증이 없어 누구나 부를 수 있고, 실패한 것까지 남기면 아무나 이 표를 무한히 불릴 수 있다.
-- 그런데도 컬럼을 두는 것은 삭제 가드가 「서명이 검증된 리워드인가」를 <추측>이 아니라 <기록>으로 읽어야
-- 하기 때문이다. 나중에 실패 콜백을 감사 목적으로 남기기로 해도 가드는 그대로 맞다.
--
-- login_user_id 는 앱이 SSV 옵션에 넣은 로그인 UUID 이며 users FK 다. 다만 NULL 을 허용한다.
-- Google 은 앱이 넣어 준 문자열을 그대로 돌려주므로, 탈퇴한 사용자나 UUID 가 아닌 값이 올 수 있다.
-- 그때 콜백을 통째로 거절하면 Google 이 영영 재시도하고 기록도 남지 않는다. 행은 남기되 사용자를 비워 두면
-- 그 리워드는 삭제 가드의 「본인 확인」에서 걸려 쓸 수 없다 — 안전한 쪽으로 자연히 떨어진다.
--
-- door_ad_id 는 custom_data 에서 뽑은 대상 전단지다. FK 를 걸지 않는다.
-- 앱이 보낸 값이라 존재하지 않는 id 일 수 있고, 그 경우에도 콜백 기록 자체는 남겨야 한다.
-- 실제로 어느 전단지를 지웠는지는 consumed_door_ad_id 가 따로 적는다. 둘은 삭제 시점에 일치해야 한다.
--
-- door_ad 쪽에 reward_verification_id 를 되걸지 않는다(요청서의 「선택」 항목).
-- 연결은 consumed_door_ad_id 한 방향으로 이미 완결되고, 양쪽에 두면 같은 사실이 두 곳에 적혀
-- 어긋날 자리가 생긴다. 「이 전단지를 지운 리워드」 조회는 idx_reward_verification_consumed_ad 가 받는다.
CREATE TABLE IF NOT EXISTS `rewarded_ad_verification` (
    `reward_verification_id` binary(16) NOT NULL,
    `CREATED_AT` datetime(6) NOT NULL,
    `UPDATED_AT` datetime(6) NOT NULL,
    `DELETED_AT` datetime(6) DEFAULT NULL,
    -- Google SSV transaction_id. 앱이 삭제 요청에 그대로 실어 보낸다.
    `transaction_id` varchar(100) NOT NULL,
    `ad_unit_id` varchar(100) DEFAULT NULL,
    `reward_amount` int DEFAULT NULL,
    `reward_item` varchar(100) DEFAULT NULL,
    -- Google 이 보낸 epoch milliseconds. 우리 시각 기준으로 바꾸지 않고 받은 그대로 둔다.
    `ssv_timestamp` bigint DEFAULT NULL,
    `login_user_id` binary(16) DEFAULT NULL,
    `custom_data` varchar(500) DEFAULT NULL,
    `door_ad_id` binary(16) DEFAULT NULL,
    `delete_source` varchar(20) DEFAULT NULL,
    `signature_verified` tinyint(1) NOT NULL DEFAULT '0',
    `consumed_at` datetime(6) DEFAULT NULL,
    `consumed_door_ad_id` binary(16) DEFAULT NULL,
    PRIMARY KEY (`reward_verification_id`),
    UNIQUE KEY `uk_reward_verification_transaction` (`transaction_id`),
    -- 「이 사용자가 아직 쓰지 않은 리워드」 조회. CS 문의와 잔여 확인이 함께 탄다.
    KEY `idx_reward_verification_user_consumed` (`login_user_id`,`consumed_at`),
    -- 「이 전단지를 지운 리워드」 역방향 조회. door_ad 에 컬럼을 되걸지 않는 대신 여기서 받는다.
    KEY `idx_reward_verification_consumed_ad` (`consumed_door_ad_id`),
    CONSTRAINT `fk_reward_verification_user` FOREIGN KEY (`login_user_id`) REFERENCES `users` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
