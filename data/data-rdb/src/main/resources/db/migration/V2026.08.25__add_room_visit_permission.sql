-- 방문 권한(My Room 「권한」) 컬럼 추가.
--
-- 피드에서 문 손잡이를 누른 시점에 서버가 입장 가부를 다시 판단해야 하는데,
-- 그 기준값을 담을 곳이 없었다. 값은 VisitPermission enum 의 이름을 그대로 쓴다.
--
-- 기존 방은 DEFAULT 로 'OPEN_TO_ALL' 이 채워진다.
-- 지금까지 입장 제한이 없었으므로 기본값을 「모두 개방」이 아닌 값으로 두면
-- 배포 순간 이미 오가던 방문이 끊긴다. 제한은 사용자가 직접 켜야 한다.
ALTER TABLE omnibus.room
    ADD COLUMN `visit_permission` varchar(20) NOT NULL DEFAULT 'OPEN_TO_ALL';
