-- 방문 권한 컬럼 기본값을 「나만 보기」로 낮춘다.
--
-- 방문 권한은 피드에서 문 손잡이로 타인이 내 방에 들어올 수 있는지를 가른다.
-- 사용자가 직접 열기 전에는 가장 제한적인 값이 기본이어야 한다는 제품 결정이다.
--
-- 이미 있는 행은 건드리지 않는다. V2026.08.25 가 'OPEN_TO_ALL' 로 채운 방들은
-- 그 값으로 오가던 방문이 있고, 여기서 일괄 UPDATE 하면 사용자가 바꾼 적 없는
-- 설정 때문에 방문이 끊긴다. 좁히는 쪽은 사용자가 직접 눌러야 한다.
--
-- MODIFY COLUMN 대신 ALTER COLUMN SET DEFAULT 를 쓴다. MODIFY 는 생략한 속성을
-- 떨어뜨리고 테이블을 다시 쓸 수 있지만, 이쪽은 데이터 딕셔너리만 고치는
-- ALGORITHM=INSTANT 변경이라 room 행 수와 무관하게 즉시 끝난다.
ALTER TABLE omnibus.room
    ALTER COLUMN `visit_permission` SET DEFAULT 'PRIVATE_ONLY';
