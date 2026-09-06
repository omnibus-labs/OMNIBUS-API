-- 「문 주인에게만 공개」(visibleToPublic=false) 유료 권한 테이블 추가.
--
-- 비인연이 이 공개 범위를 고르려면 인연이거나 유료 권한이 있어야 한다(postIt-005).
-- 지금까지 유료 권한은 PrimarySetting.isPremium 플래그 하나였는데, 그 플래그를 켜 주는 경로가
-- 서비스 어디에도 없어 실제로 통과하는 것은 인연뿐이었다. 결제로 권한을 사는 자리를 만든다.
--
-- 잔액 컬럼(users.owner_only_credits 같은 것) 대신 행을 쌓는다. 결제 한 건이 한 행이고,
-- 쓰면 consumed_at 이 찍힌다. 남은 횟수는 consumed_at IS NULL 인 행의 수다.
--   * 잔액 하나만 두면 「언제 사서 언제 썼는지」가 남지 않아 CS·환불 문의에 답할 근거가 없다.
--   * 증감이 UPDATE 한 줄이라 동시 요청이 겹치면 갱신이 통째로 덮인다. 행이면 겹칠 자리가 없다.
--
-- uk_postit_owner_only_payment 는 같은 결제 식별자로 권한이 두 번 적립되는 것을 막는다(멱등).
-- 결제 성공 뒤 응답을 못 받아 앱이 재시도하는 경우가 있어, 한 번의 결제가 두 번의 크레딧이 되지 않게 한다.
-- 애플리케이션 조회만으로는 연타·재시도가 겹칠 때 두 행이 들어간다. knocks 의 uk_knocks_payment 와 같은 이유다.
--
-- idx_postit_owner_only_balance 는 「이 사람의 안 쓴 권한」 조회를 그대로 짚는다.
-- 잔여 조회와 차감(가장 오래된 미사용 행 잠금)이 모두 이 키를 탄다.
--
-- 소비한 포스트잇 id 는 남기지 않는다. 포스트잇 삭제가 hard delete 라 FK 를 걸면 삭제가 막히고,
-- FK 없이 두면 가리키는 대상이 사라진 값이 남는다. 「언제 썼는지」로 CS 에 필요한 시점은 충분히 잡힌다.
--
-- DELETED_AT 은 BasicTime 이 공통으로 매핑하는 컬럼이라 형태만 맞춰 두고 쓰지 않는다.
-- 권한 이력은 지우지 않는다. 지우면 남은 횟수 판정의 근거가 함께 사라진다.
CREATE TABLE IF NOT EXISTS `postit_owner_only_entitlements` (
    `entitlement_id` binary(16) NOT NULL,
    `CREATED_AT` datetime(6) NOT NULL,
    `UPDATED_AT` datetime(6) NOT NULL,
    `DELETED_AT` datetime(6) DEFAULT NULL,
    `user_id` binary(16) NOT NULL,
    `payment_id` varchar(100) NOT NULL,
    `consumed_at` datetime(6) DEFAULT NULL,
    PRIMARY KEY (`entitlement_id`),
    UNIQUE KEY `uk_postit_owner_only_payment` (`payment_id`),
    KEY `idx_postit_owner_only_balance` (`user_id`,`consumed_at`,`CREATED_AT`),
    CONSTRAINT `fk_postit_owner_only_user` FOREIGN KEY (`user_id`) REFERENCES `users` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
