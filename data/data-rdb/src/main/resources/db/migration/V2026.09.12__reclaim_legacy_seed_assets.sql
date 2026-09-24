-- LSH
-- 옛 시드가 남긴 공용 자산(asset) 중복 행을 회수한다.
--
-- V2026.09.11 이 옛 카탈로그 행을 걷어냈다. 그 행들이 물고 있던 asset 행은 남아 있다.
--
-- 옛 시드는 카탈로그뿐 아니라 asset 도 매번 새로 만들었다. 아래처럼 파일 이름을 무작위
-- UUID 로 짓고 asset_id 도 따로 무작위로 뽑았기 때문에, 같은 이미지라도 시드를 돌릴 때마다
-- 다른 행 + 다른 오브젝트 키가 생겼다.
--
--     // seed-launcher (5adbce64 이전) FileCommand#of
--     .id(UUID.randomUUID())
--     .fileName(imageFile.uuidFileName())   // UUID.randomUUID() + 원본 이름
--
-- 이미지가 46 장이므로 시드를 n 번 돌린 환경에는 asset 이 46n 행, 버킷에는 46n 개의
-- 오브젝트가 쌓여 있다. 본서버가 200 건대인 것이 이 때문이다.
--
-- 지금 시드는 asset_id 를 파일 이름에서 유도하고(SeedId#of), 저장 이름을 그 아이디로 짓는다.
--
--     storedFileName = assetId.toString() + fileName
--
-- 그래서 「지금 시드가 만든 행」은 file_name 앞 36 자가 자기 asset_id 와 같다는 성질을 가진다.
-- 옛 행은 두 값이 서로 다른 무작위 UUID 라 같을 수 없다. 이름 46 개를 적어 넣는 대신 이
-- 성질로 가른다. 이미지를 추가해도 조건이 그대로 성립한다.
--
-- 사용자 업로드는 건드리지 않는다. 두 겹으로 막는다.
--   1. uploader_id IS NULL — 시드가 넣은 공용 자산에는 업로더가 없다(V2026.09.10 과 같은 기준).
--   2. asset_type <> 'SERVICE' — 사용자 업로드가 쓰는 갈래다(AssetCommand).
-- 사용자 업로드도 file_name 앞 36 자가 asset_id 와 다르므로, 이 두 조건이 없으면 함께 걸린다.
--
-- 참조가 하나라도 남아 있으면 대상에서 뺀다. V2026.09.11 이 옛 카탈로그를 이미 지웠으므로
-- 옛 asset 은 자연히 참조가 없고, 지금 시드가 심은 asset 은 카탈로그가 붙들고 있어 남는다.
-- 엔티티가 붙지 않는 이미지(wall_0.png)도 「지금 시드가 만든 행」이라 조건 자체에 걸리지 않는다.
--
-- 지우지 않고 deleted_at 만 채운다. asset 의 기존 회수 방식과 같다(V2026.09.10). 이 표시 하나로
-- 사용 용량 합계와 조회 대상에서 빠지고, 무엇을 지우려 했는지가 남아 버킷 정리가 실패해도
-- 되짚을 수 있다. 버킷 오브젝트는 시드의 정리 단계(LegacyResourceSweeper)가 이 표시를 보고 지운다.
--
-- 여러 번 돌려도 결과가 같다. 이미 회수된 행은 deleted_at 조건에서 빠진다.

UPDATE omnibus.asset a
SET a.deleted_at = CURRENT_TIMESTAMP
WHERE a.deleted_at IS NULL
  AND a.uploader_id IS NULL
  AND a.asset_type <> 'SERVICE'
  AND a.file_name IS NOT NULL
  AND CHAR_LENGTH(a.file_name) > 36
  AND LEFT(a.file_name, 36) <> BIN_TO_UUID(a.asset_id)
  AND NOT EXISTS (SELECT 1 FROM omnibus.interior r WHERE r.image_id = a.asset_id)
  AND NOT EXISTS (SELECT 1 FROM omnibus.interior_variant_option r WHERE r.image_id = a.asset_id)
  AND NOT EXISTS (SELECT 1 FROM omnibus.door_decoration r WHERE r.image_id = a.asset_id)
  AND NOT EXISTS (SELECT 1 FROM omnibus.door_decoration r WHERE r.sign_asset_id = a.asset_id)
  AND NOT EXISTS (SELECT 1 FROM omnibus.handle_variant r WHERE r.image_id = a.asset_id)
  AND NOT EXISTS (SELECT 1 FROM omnibus.ad_image r WHERE r.image_id = a.asset_id)
  AND NOT EXISTS (SELECT 1 FROM omnibus.door r WHERE r.doodle_image_asset_id = a.asset_id)
  AND NOT EXISTS (SELECT 1 FROM omnibus.users r WHERE r.image_id = a.asset_id)
  AND NOT EXISTS (SELECT 1 FROM omnibus.secrets_image_map r WHERE r.asset_id = a.asset_id)
  AND NOT EXISTS (SELECT 1 FROM omnibus.timeline_image_map r WHERE r.asset_id = a.asset_id);
