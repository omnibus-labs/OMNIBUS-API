-- LSH
-- Relation.relationName 을 enum 3종(FRIEND/COLLEAGUE/FAMILY)에서 사용자 자유 라벨로 되돌린다.
-- 앱은 「관계 수정」을 최대 10자 자유 입력으로 제공하므로 서버도 같은 폭(varchar(10))으로 맞춘다.
--
-- V2026.07.30 에서 자유 라벨을 enum 으로 되돌리며 지원하지 않는 값은 모두 'FRIEND' 로 회수했다.
-- 그때 사라진 라벨은 복구할 수 없으므로, 여기서는 남아 있는 enum 상수명만 표시값으로 되돌린다.

-- 1) enum 을 문자열로 푼다. enum 컬럼을 varchar 로 MODIFY 하면 인덱스가 아닌 라벨 문자열이 그대로 남는다.
ALTER TABLE omnibus.relation
    MODIFY COLUMN `relation_name` varchar(20) NOT NULL;

-- 2) enum 상수명을 사용자에게 보여주던 한국어 표시값으로 바꾼다.
UPDATE omnibus.relation
SET `relation_name` = CASE `relation_name`
                          WHEN 'FRIEND' THEN '친구'
                          WHEN 'COLLEAGUE' THEN '동료'
                          WHEN 'FAMILY' THEN '가족'
    END
WHERE `relation_name` IN ('FRIEND', 'COLLEAGUE', 'FAMILY');

-- 3) 폭을 줄이기 전에 새 제약(1~10자)을 벗어난 값을 기본 라벨로 회수한다.
--    그대로 두면 3) 의 MODIFY 가 값을 잘라내거나(strict 모드에서는 실패) 빈 라벨이 조회에 노출된다.
UPDATE omnibus.relation
SET `relation_name` = '친구'
WHERE TRIM(`relation_name`) = ''
   OR CHAR_LENGTH(TRIM(`relation_name`)) > 10;

-- 4) 자유 라벨 폭으로 확정한다. 기본값은 엔티티(Relation.relationName)와 동일하게 '친구'.
ALTER TABLE omnibus.relation
    MODIFY COLUMN `relation_name` varchar(10) NOT NULL DEFAULT '친구';
