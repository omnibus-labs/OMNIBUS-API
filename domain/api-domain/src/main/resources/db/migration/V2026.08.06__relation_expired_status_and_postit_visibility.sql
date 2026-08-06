-- LSH
-- 1) 친구 요청 만료(EXPIRED) 상태 추가.
--    status 컬럼은 enum 이므로 새 멤버를 추가하지 않으면 만료 배치가 'EXPIRED' 를 쓰는 순간
--    MySQL 이 Data truncated 로 실패한다. 멤버 순서는 Hibernate 가 생성하는 순서(알파벳)를 따른다.
ALTER TABLE omnibus.relation
    MODIFY COLUMN `status` enum ('ACCEPTED','EXPIRED','PENDING','REJECTED') NOT NULL;

-- 2) 포스트잇 공개 범위 컬럼 추가.
--    기존 포스트잇은 모두 전체 공개였으므로 기본값 1(true) 로 채운다.
ALTER TABLE omnibus.postIt
    ADD COLUMN `visible_to_public` TINYINT(1) NOT NULL DEFAULT 1;
