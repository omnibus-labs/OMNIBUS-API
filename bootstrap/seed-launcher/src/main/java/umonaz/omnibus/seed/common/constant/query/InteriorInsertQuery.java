package umonaz.omnibus.seed.common.constant.query;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

/**
 * 인테리어 벌크 INSERT 문.
 *
 * <p>선언 순서가 곧 실행 순서다. 외래키 때문에 interior_variant 가 prop 보다, prop 이 option 보다 먼저 들어가야 한다.
 *
 * <p>전부 INSERT IGNORE 라 이미 들어간 행은 건너뛴다.
 */
@Getter
@RequiredArgsConstructor(access = AccessLevel.PACKAGE)
public enum InteriorInsertQuery {
    INTERIOR_VARIANT_QUERY(
            """
        INSERT IGNORE INTO
        interior_variant (interior_variant_id, variant_type, variant_default_option_name, CREATED_AT, UPDATED_AT)
        VALUES (:id, :type, :defaultOptionName, :createdAt, :updatedAt)
        """,
            "interior_variant",
            "interior_variant 엔티티의 벌크용 쿼리"),

    PROP_QUERY(
            """
        INSERT IGNORE INTO
        interior (interior_id, INTERIOR_TYPE, name, image_id, is_paid, price ,interior_variant_id, prop_width, prop_dx, prop_dy, prop_aspect_ratio, prop_ui_properties, prop_layer_order, CREATED_AT, UPDATED_AT )
        VALUES (:id, 'prop', :name, :imageId, :isPaid, :price, :variantId, :width, :propDx, :propDy, :propAspectRatio, :propUiProperties, :layerOrder, :createdAt, :updatedAt )
        """,
            "interior",
            "interior 엔티티의 자식(prop)의 벌크용 쿼리"),

    INTERIOR_VARIANT_OPTION_QUERY(
            """
        INSERT IGNORE INTO
        interior_variant_option (interior_variant_id, image_id, option_name, option_is_paid, option_price)
        VALUES (:variantId, :imageId, :name, :isPaid, :price)
        """,
            "interior_variant_option",
            "interior_variant_option 엔티티의 벌크용 쿼리"),

    WALL_QUERY(
            """
        INSERT IGNORE INTO interior (interior_id, interior_type, name, image_id, is_paid, price, wall_aspect_ratio, begin_x, begin_y, end_x, end_y, stops, colors, wall_ui_properties, created_at, updated_at)
        VALUES (:id, 'wall', :name, :imageId, :isPaid, :price, :aspectRatio, :beginX, :beginY, :endX, :endY, :stops, :colors, :uiProperties, :createdAt, :updatedAt)
        """,
            "interior",
            "interior 엔티티의 자식(wall)의 벌크용 쿼리"),

    FLOOR_QUERY(
            """
        INSERT IGNORE INTO interior (interior_id, interior_type, name, image_id, is_paid, price, floor_type, floor_pattern, floor_aspect_ratio, created_at, updated_at)
        VALUES (:id, 'floor', :name, :imageId, :isPaid, :price, :floorType, :pattern, :aspectRatio, :createdAt, :updatedAt)
        """,
            "interior",
            "interior 엔티티의 자식(floor)의 벌크용 쿼리");

    private final String query;

    /** 삽입 건수를 세는 대상 테이블. */
    private final String table;

    private final String description;
}
