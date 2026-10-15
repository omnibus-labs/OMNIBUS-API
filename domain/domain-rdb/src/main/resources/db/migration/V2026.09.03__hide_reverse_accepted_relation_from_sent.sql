-- 수락으로 생긴 역방향 관계 행을 '보낸 요청 목록'에서 숨긴다.
--
-- 보낸 요청 목록이 수락된 요청도 노출하도록 바뀌면서, 수락 시점에 만들어지는 역방향 행
-- (수락자 -> 요청자) 까지 수락자의 '내가 보낸 요청' 으로 잡히게 되었다.
-- 이 행은 사용자가 보낸 적 없는 요청이므로 발신자 쪽 숨김 플래그(dismissed)로 목록에서만 제외한다.
-- 관계 자체는 그대로 두므로 인연 목록(GET /api/relation/friendships)과 정원 계산에는 영향이 없다.
--
-- 애플리케이션은 이후 생성되는 역방향 행을 dismissed=1 로 만들지만 이미 쌓인 행은 그대로이므로 여기서 정리한다.
-- 짝지어진 두 ACCEPTED 행 중 나중에 만들어진 쪽이 역방향 행이다.
-- CREATED_AT 이 같은 경우(같은 트랜잭션에서 만들어진 행)까지 한쪽만 남도록 relation_id 로 한 번 더 가른다.
UPDATE omnibus.relation AS reverse_relation
    JOIN omnibus.relation AS request
    ON request.relation_owner_user_id = reverse_relation.relation_target_user_id
        AND request.relation_target_user_id = reverse_relation.relation_owner_user_id
        AND request.`status` = 'accepted'
SET reverse_relation.dismissed = 1
WHERE reverse_relation.`status` = 'accepted'
  AND reverse_relation.dismissed = 0
  AND (request.CREATED_AT, request.relation_id) < (reverse_relation.CREATED_AT, reverse_relation.relation_id);
