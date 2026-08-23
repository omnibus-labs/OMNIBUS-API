-- LSH
-- 1) interior 에 꾸미기 탭 노출 순서 추가.
--    지금까지 벽·바닥·소품 목록(GET /api/interior)은 ORDER BY 없이 나갔다.
--    정렬 기준이 없으면 반환 순서는 보장되지 않고, 실제로 재기동마다 달라졌다.
--    앱은 배열 위치로 벽 테마(wallIndex)와 색상(colorIndex)을 고르기 때문에
--    순서가 흔들리면 기획과 다른 항목이 탭에 그려진다.
--
--    벽·바닥·소품이 한 테이블(단일 테이블 상속)이라 컬럼도 하나로 둔다.
--    갈래별로 따로 매기고 응답에서 세 배열로 나눠 담는다.
--
--    기존 행은 순서를 모르므로 0 으로 두고 시드가 명세 순서대로 덮는다.
ALTER TABLE omnibus.interior
    ADD COLUMN `display_order` int NOT NULL DEFAULT 0 AFTER `price`;

-- 2) interior_variant_option 에 색상칩(swatch)과 팔레트 순서 추가.
--    소품 색상 팔레트는 지금까지 option 의 이미지를 원형으로 크롭해 그렸다.
--    소품 그림에서 잘라낸 조각이라 색 구분이 어렵고 기획이 정한 색과도 다르다.
--    색 자체를 내려주면 앱이 이미지를 크롭할 이유가 없어진다.
--
--    순서는 별도 컬럼이 필요하다. 기본키가 (image_id, interior_variant_id) 라
--    기획이 정한 색 순서를 담을 자리가 없다.
--
--    기존 행의 swatch 는 NULL(= 앱이 이미지 폴백), 순서는 0 으로 두고 시드가 덮는다.
ALTER TABLE omnibus.interior_variant_option
    ADD COLUMN `option_swatch_color` varchar(9) DEFAULT NULL AFTER `option_name`,
    ADD COLUMN `option_sort_order`   int NOT NULL DEFAULT 0 AFTER `option_swatch_color`;
