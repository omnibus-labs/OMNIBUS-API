-- 알림 설정에 노크 2종(노크 수신 · 방문 허가)을 더한다.
--
-- 지금까지 노크는 푸시를 보내지 않았다. 알림 설정에 끌 칸이 없어 끌 수 없는 푸시가 되기 때문이다(FCM_PUSH_SPEC v1.0 §9).
-- 이 두 칸이 그 전제를 없앤다.
--   knock_received      문 주인 쪽 — 다른 사용자가 내 문에 노크했을 때
--   knock_visit_granted 노크한 쪽 — 내 노크에 문 주인이 방문을 허가했을 때
--
-- 나머지 알림 8종과 같은 자리(users 테이블의 setting embeddable)에 같은 모양으로 둔다.
--
-- 백필하지 않는다. DEFAULT 0 이라 기존 사용자는 전부 꺼진 채로 남는다.
-- 알림 설정은 opt-out 이지만 그것은 「가입할 때 켠다」는 뜻이고, 이미 가입한 사용자의 설정을 배포로 켜는 것은 다르다.
-- 켠 적 없는 푸시가 어느 날 잠금화면에 뜨는 일이 없어야 한다. 신규 가입자는 NotificationSetting.allEnabled() 가 켠다.
ALTER TABLE omnibus.users
    ADD COLUMN `knock_received` tinyint(1) DEFAULT '0' AFTER `inyeon_request`,
    ADD COLUMN `knock_visit_granted` tinyint(1) DEFAULT '0' AFTER `knock_received`;
