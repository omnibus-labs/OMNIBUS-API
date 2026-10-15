-- 포스트잇 일일 작성 한도(비인연 × 문 주인, KST 1일 1회 무료 + 유료 추가) 테이블 추가.
--
-- 지금까지 한도는 앱 로컬(SharedPreferences)에만 있어 재설치·다른 클라이언트에서 그대로 풀렸다.
-- 서버가 판정할 근거를 남긴다.
--
-- 한 행이 「이 문에 포스트잇 1회」다. 무료와 유료가 같은 행 모양을 쓴다(knocks 와 같은 방식).
--   무료: free_attached_on = 쓴 날(KST), consumed_at = 쓴 시각. 쓰는 순간 만들어진다.
--   유료: payment_id = 결제 식별자, consumed_at 은 쓸 때 찍힌다. 결제로 먼저 적립된다.
--
-- 포스트잇 행으로 세지 않는 것은 포스트잇이 hard delete 이기 때문이다. 쓰고 지우면 무료가 되살아나고,
-- 문 주인이 지워도 작성자의 기회가 돌아온다. 한 번 쓴 기회는 지워도 쓴 것이다.
-- 같은 이유로 어떤 포스트잇이 이 행을 썼는지는 남기지 않는다(FK 를 걸면 삭제가 막힌다).
--
-- uk_postit_attach_free_daily 가 「같은 문에 하루 무료 1회」를 DB 에서 막는다.
-- 유니크 키는 NULL 을 중복으로 보지 않으므로 유료 행(free_attached_on NULL)은 몇 개든 들어간다.
-- 애플리케이션 검사만으로는 연타·재시도가 겹칠 때 무료가 두 번 쓰인다. knocks 의 uk_knocks_free_daily 와 같은 이유다.
-- 이 키의 앞 두 컬럼이 「오늘 이 문에 무료를 썼는지」 조회를 그대로 짚는다.
--
-- uk_postit_attach_payment 는 같은 결제 식별자로 크레딧이 두 번 적립되는 것을 막는다(멱등).
--
-- idx_postit_attach_paid_balance 는 「이 문에 안 쓴 크레딧」의 잔여 조회와 차감(가장 오래된 행 잠금)이 함께 탄다.
--
-- 크레딧은 문(문 주인) 하나에 묶이고 계정 공통이 아니다. 앱이 「이 문에 1회 더」로 판다.
-- 「문 주인에게만 공개」 권한(postit_owner_only_entitlements)과는 다른 상품이라 테이블을 나눈다.
--
-- DELETED_AT 은 BasicTime 이 공통으로 매핑하는 컬럼이라 형태만 맞춰 두고 쓰지 않는다.
CREATE TABLE IF NOT EXISTS `postit_attach_credits` (
    `credit_id` binary(16) NOT NULL,
    `CREATED_AT` datetime(6) NOT NULL,
    `UPDATED_AT` datetime(6) NOT NULL,
    `DELETED_AT` datetime(6) DEFAULT NULL,
    `author_user_id` binary(16) NOT NULL,
    `door_owner_user_id` binary(16) NOT NULL,
    `free_attached_on` date DEFAULT NULL,
    `payment_id` varchar(100) DEFAULT NULL,
    `consumed_at` datetime(6) DEFAULT NULL,
    PRIMARY KEY (`credit_id`),
    UNIQUE KEY `uk_postit_attach_free_daily` (`author_user_id`,`door_owner_user_id`,`free_attached_on`),
    UNIQUE KEY `uk_postit_attach_payment` (`payment_id`),
    KEY `idx_postit_attach_paid_balance` (`author_user_id`,`door_owner_user_id`,`consumed_at`,`CREATED_AT`),
    CONSTRAINT `fk_postit_attach_author` FOREIGN KEY (`author_user_id`) REFERENCES `users` (`id`),
    CONSTRAINT `fk_postit_attach_door_owner` FOREIGN KEY (`door_owner_user_id`) REFERENCES `users` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
