-- 앱 진입(로그인·세션 복구) 시 잠금 해제 요구 여부를 사용자 설정에 더한다.
-- 기존 사용자도 신규 가입자와 같은 1 로 시작한다. ADD COLUMN 의 DEFAULT 가 기존 행을 채운다.
-- 롤백: ALTER TABLE omnibus.users DROP COLUMN `require_app_lock_on_launch`;
ALTER TABLE omnibus.users
    ADD COLUMN `require_app_lock_on_launch` tinyint(1) DEFAULT '1' AFTER `receive_non_relation_obituary`;
