-- 무료 지우개 잔량(door.eraser_count)을 NOT NULL 로 고정한다.
--
-- 이 컬럼은 V1 부터 있었지만 NULL 을 허용했다. 값을 읽기만 할 때는 드러나지 않았는데,
-- 차감 API(POST /api/mydoor/eraser/use)가 이 컬럼을 조건이자 피연산자로 쓰면서 문제가 된다.
-- MySQL 에서 NULL 은 `eraser_count > 0` 을 만족하지 않아 차감이 조용히 0 행으로 끝나고,
-- 사용자는 잔량이 남아 있는데도 「무료 지우개가 없습니다」를 받는다.
-- 응답 계약도 "없으면 0" 이라 NULL 이 그대로 내려가면 앱이 잔량 표시를 그리지 못한다.
--
-- 기존 행의 NULL 은 0 이 아니라 지급 기본값(3)으로 채운다.
-- 컬럼 기본값이 처음부터 3 이었으므로 NULL 은 「다 썼다」가 아니라 「값을 넣지 않았다」는 뜻이고,
-- 아직 차감 API 가 없어 지금까지 무료 지우개를 쓴 사용자가 있을 수 없다.
UPDATE omnibus.door
SET eraser_count = 3
WHERE eraser_count IS NULL;

ALTER TABLE omnibus.door
    MODIFY COLUMN `eraser_count` int NOT NULL DEFAULT 3;

-- 음수 방지용 CHECK 는 두지 않는다.
-- 차감은 `set eraser_count = eraser_count - 1 where eraser_count > 0` 한 문장으로만 이뤄져
-- 조건과 갱신이 같은 잠금 안에서 평가되므로 동시 요청에도 0 아래로 내려가지 않는다.
-- CHECK 를 두면 같은 보장을 한 번 더 사면서 위반 시 도메인 예외 대신 DB 오류로 나간다.
