-- 짝이 사라진 수락 관계(relation) 행을 정리한다.
--
-- 인연은 수락 시점에 방향별 두 행(owner→target, target→owner)으로 저장되는데,
-- DELETE /api/relation/{id} 가 호출자 행만 지우고 있었다. 그 결과 한쪽만 끊은 인연은
-- 상대방 행이 ACCEPTED 로 남아 상대의 인연 목록에 계속 노출되고, 남은 행 때문에
-- 재신청도 RELATION-002(이미 등록된 인연)로 막혔다.
--
-- 애플리케이션은 양방향 삭제로 고쳤지만 이미 쌓인 행은 그대로이므로 여기서 회수한다.
-- 지우는 대상은 "역방향에 ACCEPTED 짝이 없는 ACCEPTED 행"뿐이다.
-- PENDING/REJECTED/EXPIRED 는 원래 단방향 행이므로 건드리지 않는다.
-- (재요청 횟수 제한이 이 이력을 세므로 함께 지우면 제한이 초기화된다.)
--
-- MySQL 은 DELETE 대상 테이블을 서브쿼리에서 직접 참조할 수 없어 파생 테이블로 한 번 감싼다.
DELETE
FROM omnibus.relation
WHERE `status` = 'ACCEPTED'
  AND (relation_owner_user_id, relation_target_user_id) NOT IN (
    SELECT *
    FROM (SELECT relation_target_user_id AS relation_owner_user_id,
                 relation_owner_user_id  AS relation_target_user_id
          FROM omnibus.relation
          WHERE `status` = 'ACCEPTED') AS mirror
);
