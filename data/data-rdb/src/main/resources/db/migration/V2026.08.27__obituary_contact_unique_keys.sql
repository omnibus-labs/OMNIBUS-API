-- 부고 연락처(설정 > 주소록) 중복 등록 방지 유니크 키 추가.
--
-- obituary_contacts 는 V1 부터 있었지만 쓰는 API 가 없어 지금까지 한 행도 들어오지 않았다.
-- 주소록 API 가 붙으면서 같은 사람이 두 번 실리는 경로가 생긴다.
-- 앱은 목록을 새로 고치지 않은 화면에서도 추가를 누르고, 네트워크 재시도로 같은 요청이 두 번 온다.
--
-- 한 행은 phone_number 와 target_user_id 중 하나만 채운다(도메인 규칙).
-- 그래서 유니크 키도 두 벌로 나눈다. MySQL 유니크 인덱스는 NULL 을 서로 다른 값으로 보므로
-- 회원 연락처(phone_number IS NULL)끼리, 비회원 연락처(target_user_id IS NULL)끼리 충돌하지 않는다.
--
-- 애플리케이션도 추가 전에 중복을 검사해 409 로 돌려주지만, 그 검사와 INSERT 사이의 경합은 막지 못한다.
-- 여기가 마지막 방어선이다.
--
-- 소유자별 목록·개수 조회는 기존 FK 인덱스(owner_user_id)가 그대로 받는다.
-- uk_obituary_contacts_owner_phone 의 선행 컬럼도 owner_user_id 라 추가 인덱스는 두지 않는다.
--
-- 삭제는 hard delete 다. DELETED_AT 은 BasicTime 이 공통으로 매핑하는 컬럼이라 형태만 맞춰 두고 쓰지 않는다.
-- soft delete 로 바꾸면 유니크 키가 지워진 행까지 잡아 같은 사람을 다시 등록할 수 없다.
ALTER TABLE omnibus.obituary_contacts
    ADD CONSTRAINT `uk_obituary_contacts_owner_phone` UNIQUE (`owner_user_id`, `phone_number`),
    ADD CONSTRAINT `uk_obituary_contacts_owner_target` UNIQUE (`owner_user_id`, `target_user_id`);
