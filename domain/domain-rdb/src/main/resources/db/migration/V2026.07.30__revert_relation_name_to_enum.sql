-- LSH
-- Relation.relationName 을 RelationName enum 매핑으로 되돌리면서 relation_name 컬럼 타입을 enum 으로 맞춘다.
--
-- 기존 DB 는 baseline-version=1 로 태깅되어 V1__init.sql 이 실행되지 않았으므로 컬럼이 여전히 enum 이고,
-- 신규 DB 는 V1__init.sql 이 varchar(20) 으로 생성한다. 두 출발점이 다르므로 아래처럼 varchar 를 경유한다.
-- (enum -> enum 직접 변경은 멤버 순서가 다를 때 값이 인덱스로 재해석될 수 있어 피한다.)

-- 1) 출발 상태와 무관하게 문자열 기준으로 값을 보존하기 위해 varchar 로 통일한다.
ALTER TABLE omnibus.relation
    MODIFY COLUMN `relation_name` varchar(20) NOT NULL;

-- 2) 표시값(한국어)으로 저장된 값을 enum 상수명으로 되돌린다.
UPDATE omnibus.relation
SET `relation_name` = CASE `relation_name`
                          WHEN '친구' THEN 'FRIEND'
                          WHEN '동료' THEN 'COLLEAGUE'
                          WHEN '가족' THEN 'FAMILY'
    END
WHERE `relation_name` IN ('친구', '동료', '가족');

-- 3) 지원하지 않는 값은 기본값으로 회수한다.
--    자유 입력으로 저장된 관계명, enum 삽입 실패로 남은 빈 문자열이 대상이다.
--    그대로 두면 RelationName.of() 가 RELATION-006 을 던져 목록 조회 자체가 실패한다.
UPDATE omnibus.relation
SET `relation_name` = 'FRIEND'
WHERE `relation_name` NOT IN ('FRIEND', 'COLLEAGUE', 'FAMILY');

-- 4) enum 으로 확정한다. 멤버는 Hibernate 가 생성하는 순서(알파벳)를 따른다.
ALTER TABLE omnibus.relation
    MODIFY COLUMN `relation_name` enum ('COLLEAGUE','FAMILY','FRIEND') NOT NULL;
