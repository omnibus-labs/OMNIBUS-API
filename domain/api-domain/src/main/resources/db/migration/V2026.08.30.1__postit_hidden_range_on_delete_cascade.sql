-- 포스트잇 마스킹 구간(postit_hidden_range) FK 에 ON DELETE CASCADE 를 건다.
--
-- 기존 FK 는 ON DELETE 동작이 없어(RESTRICT) 부모 postIt 행을 지우려 하면 자식 행이 남아 있는 한
-- MySQL 이 1451 로 막는다. 계정 탈퇴 경로의 벌크 삭제가 여기에 걸렸다.
--
-- 애플리케이션은 엔티티 삭제(em.remove) 경로로 바꿔 자식 행을 먼저 지우지만, DB 쪽에도 같은 규칙을 둔다.
-- 벌크 SQL 이나 수동 정리처럼 JPA 를 거치지 않는 삭제까지 고아 행 없이 끝나야 한다.
--
-- 제약 이름은 V1__init.sql 이 만든 Hibernate 생성 이름이다. 다시 만들 때는 읽을 수 있는 이름을 준다.
ALTER TABLE omnibus.postit_hidden_range
    DROP FOREIGN KEY `FK4d5lpvlq3c7r16rqyndmsovnk`;

ALTER TABLE omnibus.postit_hidden_range
    ADD CONSTRAINT `fk_postit_hidden_range_postit`
        FOREIGN KEY (`postit_id`) REFERENCES omnibus.`postIt` (`postit_id`)
        ON DELETE CASCADE;
