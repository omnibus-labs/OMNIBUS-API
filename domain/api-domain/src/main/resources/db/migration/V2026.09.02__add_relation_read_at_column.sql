-- 받은 인연 요청을 수신자가 확인(읽음)한 시각.
-- 보낸 쪽 상태인 dismissed(V2026.07.29) 와 짝이 되는, 받은 쪽(relation_target_user_id) 전용 컬럼이다.
-- 요청 한 건의 수신자는 항상 한 명이므로 행마다 시각 하나면 충분하고, 별도 읽음 테이블을 두지 않는다.
-- NULL = 미확인. 확인 여부(isRead)와 확인 시각(readAt)을 컬럼 하나로 함께 표현한다.
ALTER TABLE omnibus.relation
    ADD COLUMN `read_at` datetime(6) DEFAULT NULL AFTER `dismissed`;

-- 백필하지 않는다. 배포 이전에 받은 요청은 확인 여부를 알 수 없으므로 모두 미확인으로 남는다.
--
-- 미확인 건수는 (relation_target_user_id, status, read_at) 로 좁혀 세지만 전용 인덱스는 두지 않는다.
-- 수신자 기준 FK 인덱스가 이미 있고, 사용자당 관계 행은 인연 정원(50명)과
-- 동일 상대 요청 누적 제한(3회)으로 묶여 있어 남는 행을 훑는 비용이 작다.
