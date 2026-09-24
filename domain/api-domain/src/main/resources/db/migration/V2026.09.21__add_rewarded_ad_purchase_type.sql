-- 보상형 광고 리워드에 「무엇을 위한 리워드인가」와 「누구에게 쓸 것인가」를 더한다.
--
-- 이 표는 전단지 삭제 하나만 보고 만들어졌다. 오픈 베타 동안 인앱 결제(PG) 자리를 광고 시청이 대신하면서
-- 포스트잇 추가 작성 · 문 주인에게만 공개 · 유료 노크 · 피드 낙서 · 유료 지우개가 같은 표를 쓴다.
-- 구분이 없으면 리워드 한 종류가 모든 기능에 통해, 값이 싼 광고를 본 리워드로 비싼 기능을 열 수 있다.
--
-- purchase_type   custom_data 의 purchaseType. SSV 콜백에는 상품 id 에 해당하는 칸이 없어,
--                 앱이 광고를 띄울 때 적어 둔 문자열을 Google 이 그대로 돌려주는 것이 유일한 증거다.
--                 DOOR_AD_DELETE / POSTIT_ATTACH / POSTIT_OWNER_ONLY / KNOCK / DOODLE / PAID_ERASER
-- target_user_id  포스트잇 추가 작성 · 노크 · 낙서의 상대 사용자.
--                 door_ad_id 와 같은 이유로 FK 를 걸지 않는다 — 앱이 보낸 값이라 존재하지 않거나
--                 이미 탈퇴한 사용자일 수 있고, 그때도 콜백 기록 자체는 남겨야 한다.
--
-- 둘 다 NULL 을 허용한다. custom_data 가 비었거나 깨진 콜백도 행은 남겨야 하기 때문이다(Google 은
-- 200 을 받지 못하면 영영 재시도한다). 비어 있는 행은 어느 기능의 대상 확인에도 맞지 않아 쓰이지 않는다 —
-- 안전한 쪽으로 자연히 떨어진다.
--
-- 기존 행은 전부 전단지 삭제다. 이 표가 생긴 뒤 전단지 삭제 외에는 아무것도 리워드를 쓰지 않았고,
-- door_ad_id 가 채워져 있다는 것이 「앱이 전단지를 지목하고 광고를 띄웠다」는 뜻이다. 그 행들을 비워 두면
-- 배포 순간 아직 안 쓴 리워드가 전부 죽어, 광고를 보고 삭제를 기다리던 사용자가 AD-006 을 받는다.
-- 반대로 door_ad_id 가 없는 행은 그때도 쓸 수 없던 행이라 그대로 둔다 — 없는 자격을 배포가 만들지 않는다.
--
-- 새 조회 인덱스는 「이 사용자의, 이 기능의, 아직 안 쓴 리워드」를 받는다. 기존
-- idx_reward_verification_user_consumed 로는 기능을 가릴 수 없어 사용자가 쌓아 둔 리워드를 전부 읽은 뒤
-- 걸러야 한다. 소비 조회는 비관적 잠금으로 도는 자리라 읽는 행 수가 곧 잠그는 행 수다.
ALTER TABLE `rewarded_ad_verification`
    ADD COLUMN `purchase_type` varchar(30) DEFAULT NULL AFTER `custom_data`,
    ADD COLUMN `target_user_id` binary(16) DEFAULT NULL AFTER `door_ad_id`,
    ADD KEY `idx_reward_verification_claim` (`login_user_id`,`purchase_type`,`consumed_at`);

UPDATE `rewarded_ad_verification`
SET `purchase_type` = 'DOOR_AD_DELETE'
WHERE `purchase_type` IS NULL
  AND `door_ad_id` IS NOT NULL;
